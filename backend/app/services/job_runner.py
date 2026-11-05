"""Asynchronous Try-On Job Orchestrator.

Manages lifecycle transitions (`queued` -> `detecting_pose` -> `segmenting_body` ->
`aligning_garment` -> `generating_tryon` -> `validating_quality` -> `completed` /
`failed` / `cancelled`) with SQLite persistence and cancellation hooks.
"""

from __future__ import annotations

import asyncio
import json
import sqlite3
import time
from pathlib import Path
from typing import Any

from app.config import Settings, get_settings
from app.database import db_session, json_loads_safe, utc_now_iso
from app.schemas import (
    LocalizedText,
    TryOnJobResponse,
    TryOnJobStatus,
    TryOnQualityMetrics,
    TryOnStageHistoryItem,
)
from app.services.ai_pipeline import (
    TryOnGenerationInput,
    get_localized_stage,
    resolve_tryon_provider,
)

# In-memory set of job_ids that have requested cancellation
_CANCELLED_JOBS: set[str] = set()


def request_job_cancellation(job_id: str) -> None:
    """Signal a running job to abort at its next stage checkpoint."""
    _CANCELLED_JOBS.add(job_id)


def clear_job_cancellation(job_id: str) -> None:
    """Clear cancellation flag when retrying a job."""
    _CANCELLED_JOBS.discard(job_id)


def is_job_cancelled(job_id: str, db_path: Path | None = None) -> bool:
    """Check whether a job has been cancelled in memory or in SQLite."""
    if job_id in _CANCELLED_JOBS:
        return True
    with db_session(db_path) as conn:
        row = conn.execute(
            "SELECT status FROM tryon_jobs WHERE job_id = ?", (job_id,)
        ).fetchone()
        return bool(row and row["status"] == "cancelled")


def update_job_stage(
    job_id: str,
    stage: TryOnJobStatus,
    progress_percent: int,
    db_path: Path | None = None,
) -> bool:
    """Persist stage transition to SQLite unless the job was already cancelled.
    Returns False if cancelled so the provider can abort early."""
    if job_id in _CANCELLED_JOBS:
        return False

    with db_session(db_path) as conn:
        row = conn.execute(
            "SELECT status, stage_history_json FROM tryon_jobs WHERE job_id = ?",
            (job_id,),
        ).fetchone()
        if row is None or row["status"] == "cancelled":
            return False

        loc = get_localized_stage(stage)
        now = utc_now_iso()
        history: list[dict[str, Any]] = json_loads_safe(row["stage_history_json"], [])
        history.append(
            {
                "stage": stage,
                "label": loc.en,
                "timestamp": now,
            }
        )
        conn.execute(
            """
            UPDATE tryon_jobs
            SET status = ?,
                progress_percent = ?,
                stage_description = ?,
                localized_stage_json = ?,
                stage_history_json = ?,
                updated_at = ?
            WHERE job_id = ? AND status != 'cancelled'
            """,
            (
                stage,
                progress_percent,
                loc.en,
                json.dumps(loc.model_dump(), ensure_ascii=False),
                json.dumps(history, ensure_ascii=False),
                now,
                job_id,
            ),
        )
    return True


async def execute_tryon_job(job_id: str, settings: Settings | None = None) -> None:
    """Background worker executing the AI virtual try-on pipeline for `job_id`."""
    cfg = settings or get_settings()
    db_path = cfg.database_path
    delay_sec = max(0.0, cfg.stage_delay_ms / 1000.0)

    if is_job_cancelled(job_id, db_path):
        return

    with db_session(db_path) as conn:
        job_row = conn.execute(
            """
            SELECT j.*, p.image_path AS person_image_path,
                   g.image_path AS garment_image_path,
                   g.color_hex AS garment_color_hex,
                   g.brand AS garment_brand,
                   g.localized_titles_json AS garment_titles_json
            FROM tryon_jobs j
            JOIN photos p ON p.photo_id = j.person_photo_id
            JOIN garments g ON g.garment_id = j.garment_id
            WHERE j.job_id = ?
            """,
            (job_id,),
        ).fetchone()

    if job_row is None or job_row["status"] == "cancelled":
        return

    person_abs = cfg.storage_dir / job_row["person_image_path"]
    garment_abs = cfg.storage_dir / job_row["garment_image_path"]
    result_rel = f"results/{job_id}.jpg"
    result_thumb_rel = f"results/{job_id}_thumb.jpg"
    result_abs = cfg.storage_dir / result_rel
    result_thumb_abs = cfg.storage_dir / result_thumb_rel

    titles_dict = json_loads_safe(job_row["garment_titles_json"], {"en": "Garment"})
    garment_title = titles_dict.get("en", "Garment")

    provider = resolve_tryon_provider(cfg)

    def on_stage(stage: TryOnJobStatus, pct: int) -> bool:
        if delay_sec > 0:
            time.sleep(delay_sec)
        return update_job_stage(job_id, stage, pct, db_path)

    gen_input = TryOnGenerationInput(
        job_id=job_id,
        person_image_path=person_abs,
        garment_image_path=garment_abs,
        category=job_row["category"],
        garment_color_hex=job_row["garment_color_hex"],
        garment_title=garment_title,
        garment_brand=job_row["garment_brand"],
        preserve_identity=bool(job_row["preserve_identity"]),
        output_image_path=result_abs,
        output_thumb_path=result_thumb_abs,
    )

    try:
        result = await provider.generate_tryon(gen_input, on_progress=on_stage)

        if is_job_cancelled(job_id, db_path):
            return

        now = utc_now_iso()
        loc_completed = get_localized_stage("completed")
        with db_session(db_path) as conn:
            row = conn.execute(
                "SELECT status, stage_history_json FROM tryon_jobs WHERE job_id = ?",
                (job_id,),
            ).fetchone()
            if row and row["status"] != "cancelled":
                history: list[dict[str, Any]] = json_loads_safe(
                    row["stage_history_json"], []
                )
                history.append(
                    {
                        "stage": "completed",
                        "label": loc_completed.en,
                        "timestamp": now,
                    }
                )
                conn.execute(
                    """
                    UPDATE tryon_jobs
                    SET status = 'completed',
                        progress_percent = 100,
                        stage_description = ?,
                        localized_stage_json = ?,
                        provider_name = ?,
                        integration_mode = ?,
                        honest_execution_notice = ?,
                        result_image_path = ?,
                        result_thumbnail_path = ?,
                        quality_metrics_json = ?,
                        stage_history_json = ?,
                        error_code = NULL,
                        error_message = NULL,
                        updated_at = ?,
                        completed_at = ?
                    WHERE job_id = ? AND status != 'cancelled'
                    """,
                    (
                        loc_completed.en,
                        json.dumps(loc_completed.model_dump(), ensure_ascii=False),
                        result.provider_name,
                        result.integration_mode,
                        result.honest_execution_notice,
                        result_rel,
                        result_thumb_rel,
                        json.dumps(result.quality_metrics.model_dump()),
                        json.dumps(history, ensure_ascii=False),
                        now,
                        now,
                        job_id,
                    ),
                )
    except Exception as exc:
        if "TRYON_JOB_CANCELLED" in str(exc) or is_job_cancelled(job_id, db_path):
            return
        now = utc_now_iso()
        loc_failed = get_localized_stage("failed")
        with db_session(db_path) as conn:
            row = conn.execute(
                "SELECT stage_history_json FROM tryon_jobs WHERE job_id = ?",
                (job_id,),
            ).fetchone()
            history = json_loads_safe(
                row["stage_history_json"] if row else None, []
            )
            history.append(
                {
                    "stage": "failed",
                    "label": loc_failed.en,
                    "timestamp": now,
                }
            )
            conn.execute(
                """
                UPDATE tryon_jobs
                SET status = 'failed',
                    stage_description = ?,
                    localized_stage_json = ?,
                    stage_history_json = ?,
                    error_code = 'PIPELINE_EXECUTION_ERROR',
                    error_message = ?,
                    updated_at = ?
                WHERE job_id = ? AND status != 'cancelled'
                """,
                (
                    loc_failed.en,
                    json.dumps(loc_failed.model_dump(), ensure_ascii=False),
                    json.dumps(history, ensure_ascii=False),
                    str(exc),
                    now,
                    job_id,
                ),
            )


def build_tryon_job_response(
    conn: sqlite3.Connection,
    job_row: sqlite3.Row,
    settings: Settings | None = None,
    lang: str = "en",
) -> TryOnJobResponse:
    """Serialize a tryon_jobs row into a full TryOnJobResponse."""
    cfg = settings or get_settings()
    base = cfg.base_url.rstrip("/")

    photo_row = conn.execute(
        "SELECT image_path FROM photos WHERE photo_id = ?",
        (job_row["person_photo_id"],),
    ).fetchone()
    garment_row = conn.execute(
        "SELECT image_path FROM garments WHERE garment_id = ?",
        (job_row["garment_id"],),
    ).fetchone()

    person_url = (
        f"{base}/media/{photo_row['image_path']}" if photo_row else f"{base}/media/missing.jpg"
    )
    garment_url = (
        f"{base}/media/{garment_row['image_path']}"
        if garment_row
        else f"{base}/media/missing.jpg"
    )

    result_url = (
        f"{base}/media/{job_row['result_image_path']}"
        if job_row["result_image_path"]
        else None
    )
    result_thumb_url = (
        f"{base}/media/{job_row['result_thumbnail_path']}"
        if job_row["result_thumbnail_path"]
        else None
    )

    loc_dict = json_loads_safe(
        job_row["localized_stage_json"],
        get_localized_stage(job_row["status"]).model_dump(),
    )
    loc_text = LocalizedText(**loc_dict)

    metrics_dict = json_loads_safe(job_row["quality_metrics_json"], None)
    metrics = TryOnQualityMetrics(**metrics_dict) if metrics_dict else None

    history_raw = json_loads_safe(job_row["stage_history_json"], [])
    history = [TryOnStageHistoryItem(**item) for item in history_raw]

    return TryOnJobResponse(
        job_id=job_row["job_id"],
        user_id=job_row["user_id"],
        person_photo_id=job_row["person_photo_id"],
        garment_id=job_row["garment_id"],
        category=job_row["category"],
        preserve_identity=bool(job_row["preserve_identity"]),
        status=job_row["status"],
        progress_percent=int(job_row["progress_percent"]),
        stage_description=loc_text.resolve(lang),
        localized_stage_descriptions=loc_text,
        provider_name=job_row["provider_name"],
        integration_mode=job_row["integration_mode"],
        honest_execution_notice=job_row["honest_execution_notice"],
        person_image_url=person_url,
        garment_image_url=garment_url,
        result_image_url=result_url,
        result_thumbnail_url=result_thumb_url,
        quality_metrics=metrics,
        stage_history=history,
        error_code=job_row["error_code"],
        error_message=job_row["error_message"],
        created_at=job_row["created_at"],
        updated_at=job_row["updated_at"],
        completed_at=job_row["completed_at"],
    )
