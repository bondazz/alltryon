"""Configuration and environment settings for TRYON Backend."""

from __future__ import annotations

import os
from pathlib import Path
from typing import Literal

from pydantic import Field
from pydantic_settings import BaseSettings, SettingsConfigDict

BASE_DIR = Path(__file__).resolve().parent.parent


class Settings(BaseSettings):
    """Application settings loaded from environment variables or .env file."""

    model_config = SettingsConfigDict(
        env_file=str(BASE_DIR / ".env"),
        env_file_encoding="utf-8",
        extra="ignore",
    )

    app_name: str = "TRYON Virtual Try-On API"
    app_version: str = "1.0.0"
    api_v1_prefix: str = "/api/v1"
    environment: Literal["development", "staging", "production", "test"] = "development"

    secret_key: str = Field(
        default="tryon-quiet-luxury-hmac-signing-secret-2026-prod-ready",
        description="HMAC signing key for session tokens",
    )
    token_ttl_seconds: int = 60 * 60 * 24 * 30  # 30 days

    database_path: Path = Field(
        default=BASE_DIR / "data" / "tryon.sqlite3",
        description="SQLite database file path",
    )
    storage_dir: Path = Field(
        default=BASE_DIR / "storage",
        description="Local directory for uploaded photos, garments, and rendered results",
    )
    base_url: str = Field(
        default="http://localhost:8000",
        description="Public base URL used to construct media URLs",
    )

    # AI Provider configuration
    tryon_provider: Literal[
        "auto",
        "replicate_idm_vton",
        "fal_fashn",
        "vertex_vton",
        "local_cv_pipeline",
    ] = "auto"

    replicate_api_token: str | None = Field(default=None, alias="REPLICATE_API_TOKEN")
    fal_key: str | None = Field(default=None, alias="FAL_KEY")
    vertex_project_id: str | None = Field(default=None, alias="VERTEX_PROJECT_ID")
    vertex_access_token: str | None = Field(default=None, alias="VERTEX_ACCESS_TOKEN")

    # Pipeline simulation / progression pacing (ms per stage for realistic UI feedback)
    stage_delay_ms: int = Field(
        default=40,
        description="Delay in milliseconds between pipeline stages in async worker",
    )

    def ensure_directories(self) -> None:
        """Create required database and media storage directories."""
        self.database_path.parent.mkdir(parents=True, exist_ok=True)
        for sub in ("photos", "thumbnails", "garments", "results", "catalog"):
            (self.storage_dir / sub).mkdir(parents=True, exist_ok=True)

    @property
    def resolved_provider(
        self,
    ) -> Literal["replicate_idm_vton", "fal_fashn", "vertex_vton", "local_cv_pipeline"]:
        """Determine active AI inference provider based on configuration and credentials."""
        req = self.tryon_provider
        if req == "replicate_idm_vton" and self.replicate_api_token:
            return "replicate_idm_vton"
        if req == "fal_fashn" and self.fal_key:
            return "fal_fashn"
        if req == "vertex_vton" and self.vertex_project_id and self.vertex_access_token:
            return "vertex_vton"
        if req == "local_cv_pipeline":
            return "local_cv_pipeline"

        # Auto-detection order when tryon_provider == "auto" or credentials missing
        if self.replicate_api_token:
            return "replicate_idm_vton"
        if self.fal_key:
            return "fal_fashn"
        if self.vertex_project_id and self.vertex_access_token:
            return "vertex_vton"
        return "local_cv_pipeline"

    @property
    def integration_mode(
        self,
    ) -> Literal["cloud_inference", "local_cv_preview_contract"]:
        """Explicitly declare whether external cloud VTON credentials are active."""
        if self.resolved_provider in ("replicate_idm_vton", "fal_fashn", "vertex_vton"):
            return "cloud_inference"
        return "local_cv_preview_contract"


def get_settings() -> Settings:
    """Return a fresh Settings instance reading current environment variables."""
    settings = Settings(
        database_path=Path(
            os.environ.get(
                "TRYON_DATABASE_PATH", str(BASE_DIR / "data" / "tryon.sqlite3")
            )
        ),
        storage_dir=Path(
            os.environ.get("TRYON_STORAGE_DIR", str(BASE_DIR / "storage"))
        ),
        base_url=os.environ.get("TRYON_BASE_URL", "http://localhost:8000"),
        tryon_provider=os.environ.get("TRYON_PROVIDER", "auto"),  # type: ignore[arg-type]
        REPLICATE_API_TOKEN=os.environ.get("REPLICATE_API_TOKEN") or None,
        FAL_KEY=os.environ.get("FAL_KEY") or None,
        VERTEX_PROJECT_ID=os.environ.get("VERTEX_PROJECT_ID") or None,
        VERTEX_ACCESS_TOKEN=os.environ.get("VERTEX_ACCESS_TOKEN") or None,
        stage_delay_ms=int(os.environ.get("TRYON_STAGE_DELAY_MS", "40")),
    )
    settings.ensure_directories()
    return settings
