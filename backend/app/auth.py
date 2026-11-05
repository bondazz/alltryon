"""Authentication, HMAC token signing, and FastAPI user dependencies."""

from __future__ import annotations

import base64
import hashlib
import hmac
import json
import sqlite3
import time
import uuid
from typing import Any

from fastapi import Depends, HTTPException, status
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer

from app.config import Settings, get_settings
from app.database import db_session, utc_now_iso
from app.schemas import UserPreferences, UserProfile

bearer_scheme = HTTPBearer(auto_error=False)


def hash_password(password: str, secret: str) -> str:
    """Compute PBKDF2-HMAC-SHA256 password digest."""
    dk = hashlib.pbkdf2_hmac(
        "sha256",
        password.encode("utf-8"),
        secret.encode("utf-8"),
        100_000,
    )
    return base64.urlsafe_b64encode(dk).decode("ascii")


def create_access_token(user_id: str, settings: Settings | None = None) -> str:
    """Generate a signed HMAC-SHA256 bearer token encoding user_id and expiration."""
    cfg = settings or get_settings()
    payload = {
        "sub": user_id,
        "iat": int(time.time()),
        "exp": int(time.time()) + cfg.token_ttl_seconds,
        "jti": uuid.uuid4().hex[:12],
    }
    payload_bytes = json.dumps(payload, separators=(",", ":")).encode("utf-8")
    payload_b64 = base64.urlsafe_b64encode(payload_bytes).decode("ascii").rstrip("=")
    signature = hmac.new(
        cfg.secret_key.encode("utf-8"),
        payload_b64.encode("ascii"),
        hashlib.sha256,
    ).digest()
    sig_b64 = base64.urlsafe_b64encode(signature).decode("ascii").rstrip("=")
    return f"{payload_b64}.{sig_b64}"


def verify_access_token(token: str, settings: Settings | None = None) -> dict[str, Any]:
    """Verify HMAC signature and token expiration, returning the decoded payload."""
    cfg = settings or get_settings()
    try:
        parts = token.split(".")
        if len(parts) != 2:
            raise ValueError("Invalid token format")
        payload_b64, sig_b64 = parts
        expected_sig = hmac.new(
            cfg.secret_key.encode("utf-8"),
            payload_b64.encode("ascii"),
            hashlib.sha256,
        ).digest()
        expected_sig_b64 = (
            base64.urlsafe_b64encode(expected_sig).decode("ascii").rstrip("=")
        )
        if not hmac.compare_digest(sig_b64, expected_sig_b64):
            raise ValueError("Signature mismatch")

        padded = payload_b64 + "=" * (-len(payload_b64) % 4)
        payload = json.loads(base64.urlsafe_b64decode(padded).decode("utf-8"))
        if int(payload.get("exp", 0)) < int(time.time()):
            raise ValueError("Token expired")
        return payload
    except Exception as exc:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Invalid or expired authentication token.",
        ) from exc


def build_user_profile(conn: sqlite3.Connection, user_row: sqlite3.Row) -> UserProfile:
    """Construct a complete UserProfile response with joined preferences."""
    pref_row = conn.execute(
        "SELECT * FROM user_preferences WHERE user_id = ?",
        (user_row["user_id"],),
    ).fetchone()

    if pref_row is None:
        now = utc_now_iso()
        conn.execute(
            """
            INSERT INTO user_preferences (
                user_id, language, appearance, notifications_enabled,
                allow_photo_retention, model_training_opt_in, updated_at
            ) VALUES (?, 'en', 'system', 1, 0, 0, ?)
            """,
            (user_row["user_id"], now),
        )
        prefs = UserPreferences()
    else:
        prefs = UserPreferences(
            language=pref_row["language"],
            appearance=pref_row["appearance"],
            notifications_enabled=bool(pref_row["notifications_enabled"]),
            allow_photo_retention=bool(pref_row["allow_photo_retention"]),
            model_training_opt_in=bool(pref_row["model_training_opt_in"]),
        )

    return UserProfile(
        user_id=user_row["user_id"],
        email=user_row["email"],
        display_name=user_row["display_name"],
        auth_provider=user_row["auth_provider"],
        is_guest=bool(user_row["is_guest"]),
        created_at=user_row["created_at"],
        preferences=prefs,
    )


def get_current_user(
    credentials: HTTPAuthorizationCredentials | None = Depends(bearer_scheme),
) -> UserProfile:
    """FastAPI dependency that resolves and validates the bearer token."""
    if credentials is None or not credentials.credentials:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Authentication required. Provide a Bearer token.",
        )
    payload = verify_access_token(credentials.credentials)
    user_id = payload.get("sub")
    if not user_id:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Malformed authentication token subject.",
        )

    with db_session() as conn:
        row = conn.execute(
            "SELECT * FROM users WHERE user_id = ?", (user_id,)
        ).fetchone()
        if row is None:
            raise HTTPException(
                status_code=status.HTTP_401_UNAUTHORIZED,
                detail="User account no longer exists.",
            )
        return build_user_profile(conn, row)


def get_optional_user(
    credentials: HTTPAuthorizationCredentials | None = Depends(bearer_scheme),
) -> UserProfile | None:
    """FastAPI dependency returning UserProfile when authenticated or None for anonymous requests."""
    if credentials is None or not credentials.credentials:
        return None
    try:
        return get_current_user(credentials)
    except HTTPException:
        return None
