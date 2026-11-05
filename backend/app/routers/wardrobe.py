"""Wardrobe management endpoints: list, save, and delete saved try-ons, favorite garments, and outfits."""

from __future__ import annotations

import json
import sqlite3
import uuid

from fastapi import APIRouter, Depends, HTTPException, Query, status

from app.auth import get_current_user
from app.config import Settings, get_settings
from app.database import db_session, json_loads_safe, utc_now_iso
from app.schemas import (
    CreateWardrobeItemRequest,
    UserProfile,
    WardrobeItemResponse,
    WardrobeListResponse,
)

router = APIRouter(prefix="/wardrobe", tags=["Wardrobe"])


def build_wardrobe_item(
    conn: sqlite3.Connection,
    row: sqlite3.Row,
    settings: Settings,
) -> WardrobeItemResponse:
    """Hydrate a wardrobe_items SQLite row with linked garment and try-on result metadata."""
    base = settings.base_url.rstrip("/")
    garment_row = conn.execute(
        "SELECT * FROM garments WHERE garment_id = ?", (row["garment_id"],)
    ).fetchone()

    job_row = None
    if row["tryon_job_id"]:
        job_row = conn.execute(
            "SELECT * FROM tryon_jobs WHERE job_id = ?", (row["tryon_job_id"],)
        ).fetchone()

    garment_img_url = (
        f"{base}/media/{garment_row['image_path']}"
        if garment_row
        else f"{base}/media/missing.jpg"
    )
    result_img_url = (
        f"{base}/media/{job_row['result_image_path']}"
        if job_row and job_row["result_image_path"]
        else None
    )
    preview_url = result_img_url or garment_img_url

    brand = garment_row["brand"] if garment_row else "TRYON Atelier"
    category = garment_row["category"] if garment_row else "tops"
    integration_mode = job_row["integration_mode"] if job_row else None

    return WardrobeItemResponse(
        item_id=row["item_id"],
        user_id=row["user_id"],
        item_type=row["item_type"],
        tryon_job_id=row["tryon_job_id"],
        garment_id=row["garment_id"],
        title=row["title"],
        brand=brand,
        category=category,
        preview_image_url=preview_url,
        garment_image_url=garment_img_url,
        result_image_url=result_img_url,
        notes=row["notes"],
        tags=json_loads_safe(row["tags_json"], []),
        is_favorite=bool(row["is_favorite"]),
        integration_mode=integration_mode,
        created_at=row["created_at"],
    )


@router.get("", response_model=WardrobeListResponse)
def list_wardrobe_items(
    item_type: str | None = Query(default=None),
    current_user: UserProfile = Depends(get_current_user),
) -> WardrobeListResponse:
    """List saved try-on results, favorite garments, and outfits in the user's wardrobe."""
    cfg = get_settings()
    with db_session(cfg.database_path) as conn:
        if item_type:
            rows = conn.execute(
                "SELECT * FROM wardrobe_items WHERE user_id = ? AND item_type = ? ORDER BY created_at DESC",
                (current_user.user_id, item_type),
            ).fetchall()
        else:
            rows = conn.execute(
                "SELECT * FROM wardrobe_items WHERE user_id = ? ORDER BY created_at DESC",
                (current_user.user_id,),
            ).fetchall()
        items = [build_wardrobe_item(conn, r, cfg) for r in rows]

    return WardrobeListResponse(items=items, total=len(items))


@router.post(
    "",
    response_model=WardrobeItemResponse,
    status_code=status.HTTP_201_CREATED,
)
def save_wardrobe_item(
    payload: CreateWardrobeItemRequest,
    current_user: UserProfile = Depends(get_current_user),
) -> WardrobeItemResponse:
    """Save a completed try-on result, favorite garment, or outfit to the user's wardrobe."""
    cfg = get_settings()
    with db_session(cfg.database_path) as conn:
        garment_row = conn.execute(
            "SELECT * FROM garments WHERE garment_id = ?", (payload.garment_id,)
        ).fetchone()
        if garment_row is None:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"Garment '{payload.garment_id}' not found.",
            )

        if payload.tryon_job_id:
            job_row = conn.execute(
                "SELECT * FROM tryon_jobs WHERE job_id = ? AND user_id = ?",
                (payload.tryon_job_id, current_user.user_id),
            ).fetchone()
            if job_row is None:
                raise HTTPException(
                    status_code=status.HTTP_404_NOT_FOUND,
                    detail=f"Try-on job '{payload.tryon_job_id}' not found.",
                )

        titles_dict = json_loads_safe(
            garment_row["localized_titles_json"], {"en": "Atelier Piece"}
        )
        resolved_title = payload.title or titles_dict.get("en", "Atelier Piece")
        item_id = f"wrd_{uuid.uuid4().hex[:12]}"
        now = utc_now_iso()

        conn.execute(
            """
            INSERT INTO wardrobe_items (
                item_id, user_id, item_type, tryon_job_id, garment_id,
                title, notes, tags_json, is_favorite, created_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            (
                item_id,
                current_user.user_id,
                payload.item_type,
                payload.tryon_job_id,
                payload.garment_id,
                resolved_title,
                payload.notes,
                json.dumps(payload.tags, ensure_ascii=False),
                1 if payload.is_favorite else 0,
                now,
            ),
        )
        row = conn.execute(
            "SELECT * FROM wardrobe_items WHERE item_id = ?", (item_id,)
        ).fetchone()
        return build_wardrobe_item(conn, row, cfg)


@router.delete("/{item_id}", status_code=status.HTTP_200_OK)
def delete_wardrobe_item(
    item_id: str,
    current_user: UserProfile = Depends(get_current_user),
) -> dict[str, str]:
    """Remove an item from the user's wardrobe."""
    cfg = get_settings()
    with db_session(cfg.database_path) as conn:
        row = conn.execute(
            "SELECT item_id FROM wardrobe_items WHERE item_id = ? AND user_id = ?",
            (item_id, current_user.user_id),
        ).fetchone()
        if row is None:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"Wardrobe item '{item_id}' not found.",
            )
        conn.execute(
            "DELETE FROM wardrobe_items WHERE item_id = ? AND user_id = ?",
            (item_id, current_user.user_id),
        )

    return {"status": "deleted", "item_id": item_id}
