"""User profile & privacy preferences endpoints (`GET` & `PUT /api/v1/profile/preferences`)."""

from __future__ import annotations

from fastapi import APIRouter, Depends

from app.auth import get_current_user
from app.config import get_settings
from app.database import db_session, utc_now_iso
from app.schemas import UserPreferences, UserProfile

router = APIRouter(prefix="/profile", tags=["Profile & Preferences"])


@router.get("/preferences", response_model=UserPreferences)
def get_preferences(
    current_user: UserProfile = Depends(get_current_user),
) -> UserPreferences:
    """Return current user language, appearance, notification, and privacy preferences."""
    return current_user.preferences


@router.put("/preferences", response_model=UserPreferences)
def update_preferences(
    payload: UserPreferences,
    current_user: UserProfile = Depends(get_current_user),
) -> UserPreferences:
    """Update language (`az`, `en`, `tr`, `ru`), appearance (`system`, `light`, `dark`),
    notifications, and privacy consent (`allow_photo_retention`, `model_training_opt_in`)."""
    cfg = get_settings()
    now = utc_now_iso()
    with db_session(cfg.database_path) as conn:
        conn.execute(
            """
            INSERT INTO user_preferences (
                user_id, language, appearance, notifications_enabled,
                allow_photo_retention, model_training_opt_in, updated_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(user_id) DO UPDATE SET
                language = excluded.language,
                appearance = excluded.appearance,
                notifications_enabled = excluded.notifications_enabled,
                allow_photo_retention = excluded.allow_photo_retention,
                model_training_opt_in = excluded.model_training_opt_in,
                updated_at = excluded.updated_at
            """,
            (
                current_user.user_id,
                payload.language,
                payload.appearance,
                1 if payload.notifications_enabled else 0,
                1 if payload.allow_photo_retention else 0,
                1 if payload.model_training_opt_in else 0,
                now,
            ),
        )
    return payload
