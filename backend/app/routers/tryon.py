"""Asynchronous AI Virtual Try-On Job endpoints: create, poll status, cancel, and retry."""

from __future__ import annotations

import json
import uuid

from fastapi import APIRouter, BackgroundTasks, Depends, HTTPException, Query, status

from app.auth import get_current_user
from app.config import get_settings
from app.database import db_session, json_loads_safe, utc_now_iso
from app.schemas import (
    CreateTryOnJobRequest,
    SupportedLanguage,
    TryOnJobResponse,
    UserProfile,
)
from app.services.ai_pipeline import get_localized_stage
from app.services.job_runner import (
    build_tryon_job_response,
    clear_job_cancellation,
    execute_tryon_job,
    request_job_cancellation,
)

router = APIRouter(prefix="/tryon", tags=["Virtual Try-On Jobs"])


@router.post(
    "/jobs",
    response_model=TryOnJobResponse,
    status_code=status.HTTP_202_ACCEPTED,
)
async def create_tryon_job(
    payload: CreateTryOnJobRequest,
    background_tasks: BackgroundTasks,
    current_user: UserProfile = Depends(get_current_user),
) -> TryOnJobResponse:
    """Create an asynchronous AI Virtual Try-On job and dispatch background inference."""
    cfg = get_settings()

    with db_session(cfg.database_path) as conn:
        photo_row = conn.execute(
            "SELECT * FROM photos WHERE photo_id = ? AND user_id = ?",
            (payload.person_photo_id, current_user.user_id),
        ).fetchone()
        if photo_row is None:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"Personal photo '{payload.person_photo_id}' not found for current user.",
            )

        garment_row = conn.execute(
            """
            SELECT * FROM garments
            WHERE garment_id = ? AND (is_custom_upload = 0 OR owner_user_id = ?)
            """,
            (payload.garment_id, current_user.user_id),
        ).fetchone()
        if garment_row is None:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"Garment '{payload.garment_id}' not found in catalog or personal archive.",
            )

        resolved_category = payload.category or garment_row["category"]
        job_id = f"job_{uuid.uuid4().hex[:12]}"
        now = utc_now_iso()
        loc_queued = get_localized_stage("queued")

        provider_name = cfg.resolved_provider
        integration_mode = cfg.integration_mode
        if integration_mode == "cloud_inference":
            notice = f"Scheduled for external cloud VTON inference ({provider_name})."
        else:
            notice = (
                "Scheduled via local CV studio preview contract (local_cv_preview_contract). "
                "External cloud VTON credentials are not configured."
            )

        initial_history = [
            {
                "stage": "queued",
                "label": loc_queued.en,
                "timestamp": now,
            }
        ]

        conn.execute(
            """
            INSERT INTO tryon_jobs (
                job_id, user_id, person_photo_id, garment_id, category,
                preserve_identity, status, progress_percent,
                stage_description, localized_stage_json,
                provider_name, integration_mode, honest_execution_notice,
                result_image_path, result_thumbnail_path,
                quality_metrics_json, stage_history_json,
                error_code, error_message, created_at, updated_at, completed_at
            ) VALUES (?, ?, ?, ?, ?, ?, 'queued', 5, ?, ?, ?, ?, ?, NULL, NULL, NULL, ?, NULL, NULL, ?, ?, NULL)
            """,
            (
                job_id,
                current_user.user_id,
                payload.person_photo_id,
                payload.garment_id,
                resolved_category,
                1 if payload.preserve_identity else 0,
                loc_queued.en,
                json.dumps(loc_queued.model_dump(), ensure_ascii=False),
                provider_name,
                integration_mode,
                notice,
                json.dumps(initial_history, ensure_ascii=False),
                now,
                now,
            ),
        )
        job_row = conn.execute(
            "SELECT * FROM tryon_jobs WHERE job_id = ?", (job_id,)
        ).fetchone()
        response = build_tryon_job_response(
            conn, job_row, cfg, lang=current_user.preferences.language
        )

    background_tasks.add_task(execute_tryon_job, job_id, cfg)
    return response


@router.get("/jobs/{job_id}", response_model=TryOnJobResponse)
def get_tryon_job(
    job_id: str,
    lang: SupportedLanguage | None = Query(default=None),
    current_user: UserProfile = Depends(get_current_user),
) -> TryOnJobResponse:
    """Retrieve real-time job status, stage description, quality metrics, and result image URL."""
    cfg = get_settings()
    resolved_lang = lang or current_user.preferences.language
    with db_session(cfg.database_path) as conn:
        job_row = conn.execute(
            "SELECT * FROM tryon_jobs WHERE job_id = ? AND user_id = ?",
            (job_id, current_user.user_id),
        ).fetchone()
        if job_row is None:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"Try-on job '{job_id}' not found.",
            )
        return build_tryon_job_response(conn, job_row, cfg, lang=resolved_lang)


@router.post("/jobs/{job_id}/cancel", response_model=TryOnJobResponse)
def cancel_tryon_job(
    job_id: str,
    current_user: UserProfile = Depends(get_current_user),
) -> TryOnJobResponse:
    """Cancel an in-flight or queued try-on job."""
    cfg = get_settings()
    request_job_cancellation(job_id)

    with db_session(cfg.database_path) as conn:
        job_row = conn.execute(
            "SELECT * FROM tryon_jobs WHERE job_id = ? AND user_id = ?",
            (job_id, current_user.user_id),
        ).fetchone()
        if job_row is None:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"Try-on job '{job_id}' not found.",
            )

        if job_row["status"] not in ("cancelled",):
            now = utc_now_iso()
            loc_cancelled = get_localized_stage("cancelled")
            history = json_loads_safe(job_row["stage_history_json"], [])
            history.append(
                {
                    "stage": "cancelled",
                    "label": loc_cancelled.en,
                    "timestamp": now,
                }
            )
            conn.execute(
                """
                UPDATE tryon_jobs
                SET status = 'cancelled',
                    stage_description = ?,
                    localized_stage_json = ?,
                    stage_history_json = ?,
                    updated_at = ?
                WHERE job_id = ? AND user_id = ?
                """,
                (
                    loc_cancelled.en,
                    json.dumps(loc_cancelled.model_dump(), ensure_ascii=False),
                    json.dumps(history, ensure_ascii=False),
                    now,
                    job_id,
                    current_user.user_id,
                ),
            )
            job_row = conn.execute(
                "SELECT * FROM tryon_jobs WHERE job_id = ?", (job_id,)
            ).fetchone()

        return build_tryon_job_response(
            conn, job_row, cfg, lang=current_user.preferences.language
        )


@router.post("/jobs/{job_id}/retry", response_model=TryOnJobResponse)
async def retry_tryon_job(
    job_id: str,
    background_tasks: BackgroundTasks,
    current_user: UserProfile = Depends(get_current_user),
) -> TryOnJobResponse:
    """Retry a failed or cancelled try-on job."""
    cfg = get_settings()
    clear_job_cancellation(job_id)

    with db_session(cfg.database_path) as conn:
        job_row = conn.execute(
            "SELECT * FROM tryon_jobs WHERE job_id = ? AND user_id = ?",
            (job_id, current_user.user_id),
        ).fetchone()
        if job_row is None:
            raise HTTPException(
                status_code=status.HTTP_404_NOT_FOUND,
                detail=f"Try-on job '{job_id}' not found.",
            )

        now = utc_now_iso()
        loc_queued = get_localized_stage("queued")
        history = json_loads_safe(job_row["stage_history_json"], [])
        history.append(
            {
                "stage": "queued",
                "label": f"Retry: {loc_queued.en}",
                "timestamp": now,
            }
        )
        conn.execute(
            """
            UPDATE tryon_jobs
            SET status = 'queued',
                progress_percent = 5,
                stage_description = ?,
                localized_stage_json = ?,
                stage_history_json = ?,
                error_code = NULL,
                error_message = NULL,
                updated_at = ?,
                completed_at = NULL
            WHERE job_id = ? AND user_id = ?
            """,
            (
                loc_queued.en,
                json.dumps(loc_queued.model_dump(), ensure_ascii=False),
                json.dumps(history, ensure_ascii=False),
                now,
                job_id,
                current_user.user_id,
            ),
        )
        job_row = conn.execute(
            "SELECT * FROM tryon_jobs WHERE job_id = ?", (job_id,)
        ).fetchone()
        response = build_tryon_job_response(
            conn, job_row, cfg, lang=current_user.preferences.language
        )

    background_tasks.add_task(execute_tryon_job, job_id, cfg)
    return response
