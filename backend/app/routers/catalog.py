"""Catalog & Custom Garment upload endpoints."""

from __future__ import annotations

import json
import sqlite3
import uuid
from typing import Any

from fastapi import APIRouter, Depends, File, Form, HTTPException, Query, UploadFile, status

from app.auth import get_current_user, get_optional_user
from app.config import Settings, get_settings
from app.database import db_session, json_loads_safe, utc_now_iso
from app.schemas import (
    GarmentCategory,
    GarmentItem,
    GarmentListResponse,
    GenderFilter,
    LocalizedText,
    SupportedLanguage,
    UserProfile,
)
from app.services.image_processing import validate_and_save_custom_garment

router = APIRouter(prefix="/catalog", tags=["Catalog"])


def row_to_garment_item(
    row: sqlite3.Row,
    settings: Settings,
    lang: SupportedLanguage = "en",
) -> GarmentItem:
    """Convert a SQLite `garments` row into a localized GarmentItem."""
    base = settings.base_url.rstrip("/")
    titles_raw = json_loads_safe(
        row["localized_titles_json"],
        {"en": "Garment", "az": "Geyim", "tr": "Giysi", "ru": "Одежда"},
    )
    descs_raw = json_loads_safe(
        row["localized_descriptions_json"],
        {"en": "", "az": "", "tr": "", "ru": ""},
    )
    loc_titles = LocalizedText(**titles_raw)
    loc_descs = LocalizedText(**descs_raw)

    return GarmentItem(
        garment_id=row["garment_id"],
        brand=row["brand"],
        category=row["category"],
        gender=row["gender"],
        title=loc_titles.resolve(lang),
        description=loc_descs.resolve(lang),
        localized_titles=loc_titles,
        localized_descriptions=loc_descs,
        fabric_composition=row["fabric_composition"],
        fit_notes=row["fit_notes"],
        color_name=row["color_name"],
        color_hex=row["color_hex"],
        image_url=f"{base}/media/{row['image_path']}",
        thumbnail_url=f"{base}/media/{row['thumbnail_path']}",
        editorial_tag=row["editorial_tag"],
        price_display=row["price_display"],
        is_custom_upload=bool(row["is_custom_upload"]),
        aspect_ratio=float(row["aspect_ratio"]),
        width=int(row["width"]),
        height=int(row["height"]),
        created_at=row["created_at"],
    )


@router.get("/garments", response_model=GarmentListResponse)
def list_garments(
    category: GarmentCategory | None = Query(default=None),
    gender: GenderFilter | None = Query(default=None),
    search: str | None = Query(default=None, max_length=120),
    lang: SupportedLanguage = Query(default="en"),
    include_custom: bool = Query(default=True),
    current_user: UserProfile | None = Depends(get_optional_user),
) -> GarmentListResponse:
    """List curated Quiet Luxury editorial garments and (when authenticated) user's custom uploads."""
    cfg = get_settings()
    clauses = ["(is_custom_upload = 0"]
    params: list[Any] = []

    if include_custom and current_user is not None:
        clauses[0] += " OR owner_user_id = ?)"
        params.append(current_user.user_id)
    else:
        clauses[0] += ")"

    if category is not None:
        clauses.append("category = ?")
        params.append(category)

    if gender is not None:
        if gender in ("women", "men"):
            clauses.append("(gender = ? OR gender = 'unisex')")
            params.append(gender)
        else:
            clauses.append("gender = ?")
            params.append(gender)

    where_sql = " AND ".join(clauses)
    query_sql = f"SELECT * FROM garments WHERE {where_sql} ORDER BY is_custom_upload DESC, created_at ASC"

    with db_session(cfg.database_path) as conn:
        rows = conn.execute(query_sql, params).fetchall()

    items = [row_to_garment_item(r, cfg, lang=lang) for r in rows]

    if search and search.strip():
        q = search.strip().lower()
        items = [
            it
            for it in items
            if q in it.title.lower()
            or q in it.description.lower()
            or q in it.brand.lower()
            or q in it.color_name.lower()
            or q in it.fabric_composition.lower()
            or q in it.localized_titles.en.lower()
            or q in it.localized_titles.az.lower()
            or q in it.localized_titles.tr.lower()
            or q in it.localized_titles.ru.lower()
        ]

    return GarmentListResponse(
        items=items,
        total=len(items),
        applied_filters={
            "category": category,
            "gender": gender,
            "search": search,
            "lang": lang,
        },
    )


@router.post(
    "/garments/upload",
    response_model=GarmentItem,
    status_code=status.HTTP_201_CREATED,
)
async def upload_custom_garment(
    file: UploadFile = File(...),
    title: str = Form(default="Custom Atelier Piece"),
    brand: str = Form(default="Personal Archive"),
    category: GarmentCategory = Form(default="tops"),
    gender: GenderFilter = Form(default="unisex"),
    fabric_composition: str = Form(default="Custom Woven Fabric"),
    fit_notes: str = Form(default="User-uploaded custom garment."),
    color_name: str = Form(default="Custom Studio Tone"),
    current_user: UserProfile = Depends(get_current_user),
) -> GarmentItem:
    """Allow an authenticated user to upload their own garment image from gallery."""
    cfg = get_settings()
    raw_bytes = await file.read()
    if not raw_bytes:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Uploaded garment image file is empty.",
        )

    gid = f"grm_custom_{uuid.uuid4().hex[:12]}"
    img_rel = f"garments/custom_{gid}.jpg"
    thumb_rel = f"garments/custom_{gid}_thumb.jpg"
    img_abs = cfg.storage_dir / img_rel
    thumb_abs = cfg.storage_dir / thumb_rel

    try:
        width, height, aspect_ratio, dominant_hex = validate_and_save_custom_garment(
            raw_bytes=raw_bytes,
            dest_image_path=img_abs,
            dest_thumb_path=thumb_abs,
        )
    except ValueError as exc:
        raise HTTPException(
            status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
            detail=str(exc),
        ) from exc

    localized_titles = {
        "en": title,
        "az": title,
        "tr": title,
        "ru": title,
    }
    localized_descriptions = {
        "en": f"Custom {category} uploaded to personal wardrobe archive.",
        "az": f"Şəxsi qarderob arxivinə yüklənmiş fərdi {category}.",
        "tr": f"Kişisel gardırop arşivine yüklenen özel {category}.",
        "ru": f"Пользовательская вещь ({category}) из личного архива.",
    }
    now = utc_now_iso()

    with db_session(cfg.database_path) as conn:
        conn.execute(
            """
            INSERT INTO garments (
                garment_id, owner_user_id, brand, category, gender,
                localized_titles_json, localized_descriptions_json,
                fabric_composition, fit_notes, color_name, color_hex,
                image_path, thumbnail_path, editorial_tag, price_display,
                is_custom_upload, width, height, aspect_ratio, created_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'Custom Upload', NULL, 1, ?, ?, ?, ?)
            """,
            (
                gid,
                current_user.user_id,
                brand,
                category,
                gender,
                json.dumps(localized_titles, ensure_ascii=False),
                json.dumps(localized_descriptions, ensure_ascii=False),
                fabric_composition,
                fit_notes,
                color_name,
                dominant_hex,
                img_rel,
                thumb_rel,
                width,
                height,
                aspect_ratio,
                now,
            ),
        )
        row = conn.execute(
            "SELECT * FROM garments WHERE garment_id = ?", (gid,)
        ).fetchone()

    return row_to_garment_item(
        row, cfg, lang=current_user.preferences.language
    )
