"""FastAPI application entrypoint for TRYON AI Virtual Try-On Backend."""

from __future__ import annotations

from contextlib import asynccontextmanager
from pathlib import Path
from typing import AsyncIterator

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import FileResponse

from app.config import get_settings
from app.database import init_db
from app.routers import auth, catalog, health, photos, profile, tryon, wardrobe
from app.services.catalog_seed import seed_curated_catalog


def initialize_backend() -> None:
    """Initialize directories, SQLite tables, and curated Quiet Luxury catalog."""
    cfg = get_settings()
    cfg.ensure_directories()
    init_db(cfg.database_path)
    seed_curated_catalog(cfg)


@asynccontextmanager
async def lifespan(_app: FastAPI) -> AsyncIterator[None]:
    """Ensure SQLite database and curated editorial catalog are initialized on startup."""
    initialize_backend()
    yield


def create_app() -> FastAPI:
    """Construct and configure the FastAPI application."""
    cfg = get_settings()
    initialize_backend()

    app = FastAPI(
        title=cfg.app_name,
        version=cfg.app_version,
        description=(
            "Shared production backend for TRYON native iOS (SwiftUI) and Android "
            "(Jetpack Compose) AI Virtual Try-On mobile applications."
        ),
        lifespan=lifespan,
    )

    app.add_middleware(
        CORSMiddleware,
        allow_origins=["*"],
        allow_credentials=True,
        allow_methods=["*"],
        allow_headers=["*"],
    )

    prefix = cfg.api_v1_prefix
    app.include_router(health.router, prefix=prefix)
    app.include_router(auth.router, prefix=prefix)
    app.include_router(catalog.router, prefix=prefix)
    app.include_router(photos.router, prefix=prefix)
    app.include_router(tryon.router, prefix=prefix)
    app.include_router(wardrobe.router, prefix=prefix)
    app.include_router(profile.router, prefix=prefix)

    @app.get("/media/{subpath:path}", tags=["Media"])
    def serve_media(subpath: str) -> FileResponse:
        """Serve generated catalog cards, uploaded photos, thumbnails, and try-on results."""
        storage_root = get_settings().storage_dir.resolve()
        requested = (storage_root / subpath).resolve()
        if not str(requested).startswith(str(storage_root)) or not requested.is_file():
            raise HTTPException(status_code=404, detail="Media file not found.")
        return FileResponse(requested, media_type="image/jpeg")

    return app


app = create_app()
