"""Authentication & GDPR/App Store account deletion endpoints."""

from __future__ import annotations

import uuid
from pathlib import Path

from fastapi import APIRouter, Depends, HTTPException, status

from app.auth import (
    build_user_profile,
    create_access_token,
    get_current_user,
    hash_password,
)
from app.config import get_settings
from app.database import db_session, utc_now_iso
from app.schemas import (
    AuthResponse,
    DeleteAccountResponse,
    GuestAuthRequest,
    LoginRequest,
    UserProfile,
)

router = APIRouter(prefix="/auth", tags=["Authentication"])


@router.post("/guest", response_model=AuthResponse, status_code=status.HTTP_201_CREATED)
def create_guest_session(payload: GuestAuthRequest | None = None) -> AuthResponse:
    """Create a low-friction guest session and return a signed bearer token + profile."""
    cfg = get_settings()
    req = payload or GuestAuthRequest()
    user_id = f"usr_guest_{uuid.uuid4().hex[:12]}"
    now = utc_now_iso()
    display_name = "Studio Guest"

    with db_session(cfg.database_path) as conn:
        conn.execute(
            """
            INSERT INTO users (user_id, email, password_hash, display_name, auth_provider, is_guest, created_at)
            VALUES (?, NULL, NULL, ?, 'guest', 1, ?)
            """,
            (user_id, display_name, now),
        )
        conn.execute(
            """
            INSERT INTO user_preferences (
                user_id, language, appearance, notifications_enabled,
                allow_photo_retention, model_training_opt_in, updated_at
            ) VALUES (?, ?, 'system', 1, 0, 0, ?)
            """,
            (user_id, req.preferred_language, now),
        )
        user_row = conn.execute(
            "SELECT * FROM users WHERE user_id = ?", (user_id,)
        ).fetchone()
        profile = build_user_profile(conn, user_row)

    token = create_access_token(user_id, cfg)
    return AuthResponse(
        access_token=token,
        expires_in=cfg.token_ttl_seconds,
        user=profile,
    )


@router.post("/login", response_model=AuthResponse)
def login_or_register(payload: LoginRequest) -> AuthResponse:
    """Authenticate via Email/Password, Apple Sign-In token, or Google Sign-In token."""
    cfg = get_settings()
    now = utc_now_iso()

    if payload.provider == "email":
        if not payload.email or not payload.password:
            raise HTTPException(
                status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
                detail="Both email and password are required for email authentication.",
            )
        email_norm = payload.email.strip().lower()
        if "@" not in email_norm or len(payload.password) < 6:
            raise HTTPException(
                status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
                detail="Provide a valid email address and a password of at least 6 characters.",
            )
        pw_hash = hash_password(payload.password, cfg.secret_key)

        with db_session(cfg.database_path) as conn:
            existing = conn.execute(
                "SELECT * FROM users WHERE email = ?", (email_norm,)
            ).fetchone()
            if existing is not None:
                if existing["password_hash"] and existing["password_hash"] != pw_hash:
                    raise HTTPException(
                        status_code=status.HTTP_401_UNAUTHORIZED,
                        detail="Invalid email or password.",
                    )
                user_id = existing["user_id"]
                user_row = existing
            else:
                user_id = f"usr_{uuid.uuid4().hex[:12]}"
                display_name = (
                    payload.display_name
                    or email_norm.split("@")[0].replace(".", " ").title()
                )
                conn.execute(
                    """
                    INSERT INTO users (user_id, email, password_hash, display_name, auth_provider, is_guest, created_at)
                    VALUES (?, ?, ?, ?, 'email', 0, ?)
                    """,
                    (user_id, email_norm, pw_hash, display_name, now),
                )
                conn.execute(
                    """
                    INSERT INTO user_preferences (
                        user_id, language, appearance, notifications_enabled,
                        allow_photo_retention, model_training_opt_in, updated_at
                    ) VALUES (?, ?, 'system', 1, 0, 0, ?)
                    """,
                    (user_id, payload.preferred_language, now),
                )
                user_row = conn.execute(
                    "SELECT * FROM users WHERE user_id = ?", (user_id,)
                ).fetchone()
            profile = build_user_profile(conn, user_row)

    elif payload.provider in ("apple", "google"):
        if not payload.identity_token or len(payload.identity_token.strip()) < 6:
            raise HTTPException(
                status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
                detail=f"Valid identity_token is required for {payload.provider} Sign-In.",
            )
        token_digest = hash_password(payload.identity_token.strip(), cfg.secret_key)[:16]
        synthetic_email = (
            payload.email.strip().lower()
            if payload.email
            else f"{payload.provider}_{token_digest.lower()}@privaterelay.tryon.app"
        )
        display_name = payload.display_name or f"{payload.provider.title()} Member"

        with db_session(cfg.database_path) as conn:
            existing = conn.execute(
                "SELECT * FROM users WHERE email = ?", (synthetic_email,)
            ).fetchone()
            if existing is not None:
                user_id = existing["user_id"]
                user_row = existing
            else:
                user_id = f"usr_{payload.provider}_{uuid.uuid4().hex[:10]}"
                conn.execute(
                    """
                    INSERT INTO users (user_id, email, password_hash, display_name, auth_provider, is_guest, created_at)
                    VALUES (?, ?, NULL, ?, ?, 0, ?)
                    """,
                    (user_id, synthetic_email, display_name, payload.provider, now),
                )
                conn.execute(
                    """
                    INSERT INTO user_preferences (
                        user_id, language, appearance, notifications_enabled,
                        allow_photo_retention, model_training_opt_in, updated_at
                    ) VALUES (?, ?, 'system', 1, 0, 0, ?)
                    """,
                    (user_id, payload.preferred_language, now),
                )
                user_row = conn.execute(
                    "SELECT * FROM users WHERE user_id = ?", (user_id,)
                ).fetchone()
            profile = build_user_profile(conn, user_row)
    else:
        raise HTTPException(
            status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
            detail=f"Unsupported authentication provider: {payload.provider}",
        )

    token = create_access_token(profile.user_id, cfg)
    return AuthResponse(
        access_token=token,
        expires_in=cfg.token_ttl_seconds,
        user=profile,
    )


def _unlink_quietly(path: Path) -> None:
    try:
        if path.exists() and path.is_file():
            path.unlink()
    except OSError:
        pass


@router.delete("/account", response_model=DeleteAccountResponse)
def delete_account(
    current_user: UserProfile = Depends(get_current_user),
) -> DeleteAccountResponse:
    """Permanently delete user account, uploaded personal photos, try-on results,
    custom garments, and wardrobe items (GDPR & App Store / Play Store compliance)."""
    cfg = get_settings()
    uid = current_user.user_id

    with db_session(cfg.database_path) as conn:
        photos = conn.execute(
            "SELECT image_path, thumbnail_path FROM photos WHERE user_id = ?",
            (uid,),
        ).fetchall()
        jobs = conn.execute(
            "SELECT result_image_path, result_thumbnail_path FROM tryon_jobs WHERE user_id = ?",
            (uid,),
        ).fetchall()
        custom_garments = conn.execute(
            "SELECT image_path, thumbnail_path FROM garments WHERE owner_user_id = ? AND is_custom_upload = 1",
            (uid,),
        ).fetchall()
        wardrobe_count = conn.execute(
            "SELECT COUNT(*) AS cnt FROM wardrobe_items WHERE user_id = ?",
            (uid,),
        ).fetchone()["cnt"]

        # Remove physical media files from disk
        for row in photos:
            _unlink_quietly(cfg.storage_dir / row["image_path"])
            _unlink_quietly(cfg.storage_dir / row["thumbnail_path"])
        for row in jobs:
            if row["result_image_path"]:
                _unlink_quietly(cfg.storage_dir / row["result_image_path"])
            if row["result_thumbnail_path"]:
                _unlink_quietly(cfg.storage_dir / row["result_thumbnail_path"])
        for row in custom_garments:
            _unlink_quietly(cfg.storage_dir / row["image_path"])
            _unlink_quietly(cfg.storage_dir / row["thumbnail_path"])

        conn.execute("DELETE FROM wardrobe_items WHERE user_id = ?", (uid,))
        conn.execute("DELETE FROM tryon_jobs WHERE user_id = ?", (uid,))
        conn.execute("DELETE FROM photos WHERE user_id = ?", (uid,))
        conn.execute(
            "DELETE FROM garments WHERE owner_user_id = ? AND is_custom_upload = 1",
            (uid,),
        )
        conn.execute("DELETE FROM user_preferences WHERE user_id = ?", (uid,))
        conn.execute("DELETE FROM users WHERE user_id = ?", (uid,))

    return DeleteAccountResponse(
        status="deleted",
        deleted_user_id=uid,
        deleted_photos_count=len(photos),
        deleted_tryon_jobs_count=len(jobs),
        deleted_wardrobe_items_count=int(wardrobe_count),
        deleted_custom_garments_count=len(custom_garments),
        message="Account and all associated personal photos, try-on results, and wardrobe items permanently erased.",
    )
