"""Personal photo upload, quality validation, listing, and deletion endpoints."""

from __future__ import annotations

import json
import sqlite3
import uuid
from pathlib import Path

from fastapi import APIRouter, Depends, File, HTTPException, UploadFile, status

from app.auth import get_current_user
from app.config import Settings, get_settings
from app.database import db_session, json_loads_safe, utc_now_iso
from app.schemas import PhotoItem, PhotoListResponse, PhotoQualityFeedback, UserProfile
from app.services.image_processing import normalize_and_inspect_photo

router = APIRouter(prefix="/photos", tags=["Personal Photos"])


def row_to_photo_item(row: sqlite3.Row, settings: Settings) -> PhotoItem:
    """Convert SQLite `photos` row into PhotoItem response."""
    base = settings.base_url.rstrip("/")
    warnings = json_loads_safe(row["warnings_json"], [])
    recommendations = json_loads_safe(row["recommendations_json"], [])
    feedback = PhotoQualityFeedback(
        lighting_score=float(row["lighting_score"]),
        contrast_score=float(row["contrast_score"]),
        sharpness_score=float(row["sharpness_score"]),
        framing_status=row["framing_status"],
        pose_detected=bool(row["pose_detected"]),
        estimated_body_ratio=float(row["estimated_body_ratio"]),
        exif_orientation_normalized=bool(row["exif_orientation_normalized"]),
        metadata_stripped=True,
        warnings=warnings,
        recommendations=recommendations,
    )
    return PhotoItem(
        photo_id=row["photo_id"],
        user_id=row["user_id"],
        image_url=f"{base}/media/{row['image_path']}",
        thumbnail_url=f"{base}/media/{row['thumbnail_path']}",
        width=int(row["width"]),
        height=int(row["height"]),
        aspect_ratio=float(row["aspect_ratio"]),
        lighting_score=float(row["lighting_score"]),
        framing_status=row["framing_status"],
        pose_detected=bool(row["pose_detected"]),
        warnings=warnings,
        quality_feedback=feedback,
        created_at=row["created_at"],
    )


@router.post("/upload", response_model=PhotoItem, status_code=status.HTTP_201_CREATED)
async def upload_personal_photo(
    file: UploadFile = File(...),
    current_user: UserProfile = Depends(get_current_user),
) -> PhotoItem:
    """Upload a personal photo, strip EXIF/GPS metadata for privacy, normalize
    EXIF orientation, validate resolution & lighting/contrast metrics, and return
    `photo_id` with detailed quality/framing telemetry."""
    cfg = get_settings()
    raw_bytes = await file.read()
    if not raw_bytes:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Uploaded photo file is empty.",
        )

    photo_id = f"pht_{uuid.uuid4().hex[:12]}"
    img_rel = f"photos/{photo_id}.jpg"
    thumb_rel = f"thumbnails/{photo_id}_thumb.jpg"
    img_abs = cfg.storage_dir / img_rel
    thumb_abs = cfg.storage_dir / thumb_rel

    try:
        processed = normalize_and_inspect_photo(
            raw_bytes=raw_bytes,
            dest_image_path=img_abs,
            dest_thumb_path=thumb_abs,
        )
    except ValueError as exc:
        raise HTTPException(
            status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
            detail=str(exc),
        ) from exc

    now = utc_now_iso()
    fb = processed.feedback

    with db_session(cfg.database_path) as conn:
        conn.execute(
            """
            INSERT INTO photos (
                photo_id, user_id, image_path, thumbnail_path,
                width, height, aspect_ratio,
                lighting_score, contrast_score, sharpness_score,
                framing_status, pose_detected, estimated_body_ratio,
                exif_orientation_normalized, warnings_json, recommendations_json,
                created_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            (
                photo_id,
                current_user.user_id,
                img_rel,
                thumb_rel,
                processed.width,
                processed.height,
                processed.aspect_ratio,
                fb.lighting_score,
                fb.contrast_score,
                fb.sharpness_score,
                fb.framing_status,
                1 if fb.pose_detected else 0,
                fb.estimated_body_ratio,
                1 if fb.exif_orientation_normalized else 0,
                json.dumps(fb.warnings),
                json.dumps(fb.recommendations),
                now,
            ),
        )
        row = conn.execute(
            "SELECT * FROM photos WHERE photo_id = ?", (photo_id,)
        ).fetchone()

    return row_to_photo_item(row, cfg)


@router.get("", response_model=PhotoListResponse)
def list_personal_photos(
    current_user: UserProfile = Depends(get_current_user),
) -> PhotoListResponse:
    """List personal photos uploaded by the authenticated user."""
    cfg = get_settings()
    with db_session(cfg.database_path) as conn:
        rows = conn.execute(
            "SELECT * FROM photos WHERE user_id = ? ORDER BY created_at DESC",
            (current_user.user_id,),
        ).fetchall()

    items = [row_to_photo_item(r, cfg) for r in rows]
    return PhotoListResponse(items=items, total=len(items))


@router.delete("/{photo_id}", status_code=status.HTTP_200_OK)
def delete_personal_photo(
    photo_id: str,
    current_user: UserProfile = Depends(get_current_user),
) -> dict[str, str]:
    """Delete a specific personal photo and its physical image files."""
    cfg = get_settings()
    with db_session(cfg.database_path) as conn:
        row = conn.execute(
            "SELECT * FROM photos WHERE photo_id = ? AND user_id = ?",
            (photo_id, current_user.user_id),
        ).fetchone()
        if row is None:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"Photo '{photo_id}' not found.",
            )

        for rel_col in ("image_path", "thumbnail_path"):
            p = cfg.storage_dir / row[rel_col]
            try:
                if p.exists():
                    p.unlink()
            except OSError:
                pass

        conn.execute(
            "DELETE FROM photos WHERE photo_id = ? AND user_id = ?",
            (photo_id, current_user.user_id),
        )

    return {"status": "deleted", "photo_id": photo_id}
