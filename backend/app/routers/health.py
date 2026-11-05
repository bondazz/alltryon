"""GET /api/v1/health endpoint."""

from __future__ import annotations

from fastapi import APIRouter

from app.config import get_settings
from app.schemas import HealthResponse

router = APIRouter(tags=["Health"])


@router.get("/health", response_model=HealthResponse)
def get_health() -> HealthResponse:
    """Return server status, active AI inference provider, and integration mode."""
    cfg = get_settings()
    cloud_configured = cfg.integration_mode == "cloud_inference"
    if cloud_configured:
        disclosure = (
            f"External cloud VTON credentials active ({cfg.resolved_provider})."
        )
    else:
        disclosure = (
            "External cloud VTON credentials (REPLICATE_API_TOKEN / FAL_KEY) are not set. "
            "Running deterministic Pillow-based local CV studio preview contract "
            "('local_cv_preview_contract') with full lifecycle & quality validation."
        )

    return HealthResponse(
        status="ok",
        app_name=cfg.app_name,
        version=cfg.app_version,
        configured_provider=cfg.resolved_provider,
        integration_mode=cfg.integration_mode,
        cloud_credentials_configured=cloud_configured,
        supported_providers=[
            "replicate_idm_vton",
            "fal_fashn",
            "vertex_vton",
            "local_cv_pipeline",
        ],
        honest_disclosure=disclosure,
    )
