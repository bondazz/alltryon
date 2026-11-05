"""SQLite database persistence layer for TRYON backend."""

from __future__ import annotations

import json
import sqlite3
from contextlib import contextmanager
from datetime import datetime, timezone
from pathlib import Path
from typing import Any, Iterator

from app.config import get_settings


def utc_now_iso() -> str:
    """Return current UTC timestamp in ISO-8601 format."""
    return datetime.now(timezone.utc).isoformat()


SCHEMA_SQL = """
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS users (
    user_id TEXT PRIMARY KEY,
    email TEXT UNIQUE,
    password_hash TEXT,
    display_name TEXT NOT NULL,
    auth_provider TEXT NOT NULL DEFAULT 'guest',
    is_guest INTEGER NOT NULL DEFAULT 1,
    created_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS user_preferences (
    user_id TEXT PRIMARY KEY,
    language TEXT NOT NULL DEFAULT 'en',
    appearance TEXT NOT NULL DEFAULT 'system',
    notifications_enabled INTEGER NOT NULL DEFAULT 1,
    allow_photo_retention INTEGER NOT NULL DEFAULT 0,
    model_training_opt_in INTEGER NOT NULL DEFAULT 0,
    updated_at TEXT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS garments (
    garment_id TEXT PRIMARY KEY,
    owner_user_id TEXT,
    brand TEXT NOT NULL,
    category TEXT NOT NULL,
    gender TEXT NOT NULL DEFAULT 'unisex',
    localized_titles_json TEXT NOT NULL,
    localized_descriptions_json TEXT NOT NULL,
    fabric_composition TEXT NOT NULL,
    fit_notes TEXT NOT NULL,
    color_name TEXT NOT NULL,
    color_hex TEXT NOT NULL,
    image_path TEXT NOT NULL,
    thumbnail_path TEXT NOT NULL,
    editorial_tag TEXT NOT NULL,
    price_display TEXT,
    is_custom_upload INTEGER NOT NULL DEFAULT 0,
    width INTEGER NOT NULL DEFAULT 900,
    height INTEGER NOT NULL DEFAULT 1200,
    aspect_ratio REAL NOT NULL DEFAULT 0.75,
    created_at TEXT NOT NULL,
    FOREIGN KEY (owner_user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS photos (
    photo_id TEXT PRIMARY KEY,
    user_id TEXT NOT NULL,
    image_path TEXT NOT NULL,
    thumbnail_path TEXT NOT NULL,
    width INTEGER NOT NULL,
    height INTEGER NOT NULL,
    aspect_ratio REAL NOT NULL,
    lighting_score REAL NOT NULL,
    contrast_score REAL NOT NULL,
    sharpness_score REAL NOT NULL,
    framing_status TEXT NOT NULL,
    pose_detected INTEGER NOT NULL,
    estimated_body_ratio REAL NOT NULL,
    exif_orientation_normalized INTEGER NOT NULL DEFAULT 0,
    warnings_json TEXT NOT NULL DEFAULT '[]',
    recommendations_json TEXT NOT NULL DEFAULT '[]',
    created_at TEXT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS tryon_jobs (
    job_id TEXT PRIMARY KEY,
    user_id TEXT NOT NULL,
    person_photo_id TEXT NOT NULL,
    garment_id TEXT NOT NULL,
    category TEXT NOT NULL,
    preserve_identity INTEGER NOT NULL DEFAULT 1,
    status TEXT NOT NULL,
    progress_percent INTEGER NOT NULL DEFAULT 0,
    stage_description TEXT NOT NULL,
    localized_stage_json TEXT NOT NULL,
    provider_name TEXT NOT NULL,
    integration_mode TEXT NOT NULL,
    honest_execution_notice TEXT NOT NULL,
    result_image_path TEXT,
    result_thumbnail_path TEXT,
    quality_metrics_json TEXT,
    stage_history_json TEXT NOT NULL DEFAULT '[]',
    error_code TEXT,
    error_message TEXT,
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL,
    completed_at TEXT,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (person_photo_id) REFERENCES photos(photo_id) ON DELETE CASCADE,
    FOREIGN KEY (garment_id) REFERENCES garments(garment_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS wardrobe_items (
    item_id TEXT PRIMARY KEY,
    user_id TEXT NOT NULL,
    item_type TEXT NOT NULL,
    tryon_job_id TEXT,
    garment_id TEXT NOT NULL,
    title TEXT NOT NULL,
    notes TEXT,
    tags_json TEXT NOT NULL DEFAULT '[]',
    is_favorite INTEGER NOT NULL DEFAULT 1,
    created_at TEXT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (tryon_job_id) REFERENCES tryon_jobs(job_id) ON DELETE SET NULL,
    FOREIGN KEY (garment_id) REFERENCES garments(garment_id) ON DELETE CASCADE
);
"""


def get_connection(db_path: Path | None = None) -> sqlite3.Connection:
    """Create a configured SQLite connection with Row factory and WAL mode."""
    target_path = db_path or get_settings().database_path
    target_path.parent.mkdir(parents=True, exist_ok=True)
    conn = sqlite3.connect(str(target_path), check_same_thread=False, timeout=30.0)
    conn.row_factory = sqlite3.Row
    conn.execute("PRAGMA foreign_keys = ON;")
    conn.execute("PRAGMA journal_mode = WAL;")
    return conn


@contextmanager
def db_session(db_path: Path | None = None) -> Iterator[sqlite3.Connection]:
    """Context manager yielding a transactional SQLite connection."""
    conn = get_connection(db_path)
    try:
        yield conn
        conn.commit()
    except Exception:
        conn.rollback()
        raise
    finally:
        conn.close()


def init_db(db_path: Path | None = None) -> None:
    """Initialize database schema."""
    with db_session(db_path) as conn:
        conn.executescript(SCHEMA_SQL)


def json_loads_safe(raw: str | None, default: Any) -> Any:
    """Safely deserialize JSON text from SQLite columns."""
    if not raw:
        return default
    try:
        return json.loads(raw)
    except Exception:
        return default
