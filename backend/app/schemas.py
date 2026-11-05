"""Pydantic v2 request and response schemas for the TRYON API contract."""

from __future__ import annotations

from typing import Any, Literal
from pydantic import BaseModel, ConfigDict, EmailStr, Field

SupportedLanguage = Literal["az", "en", "tr", "ru"]
AppearanceMode = Literal["system", "light", "dark"]
GarmentCategory = Literal[
    "tops", "shirts", "jackets", "dresses", "pants", "skirts", "outfits"
]
GenderFilter = Literal["women", "men", "unisex"]
TryOnJobStatus = Literal[
    "queued",
    "detecting_pose",
    "segmenting_body",
    "aligning_garment",
    "generating_tryon",
    "validating_quality",
    "completed",
    "failed",
    "cancelled",
]
ProviderName = Literal[
    "replicate_idm_vton", "fal_fashn", "vertex_vton", "local_cv_pipeline"
]
IntegrationMode = Literal["cloud_inference", "local_cv_preview_contract"]
FramingStatus = Literal["optimal", "acceptable", "suboptimal_framing", "low_resolution"]


class LocalizedText(BaseModel):
    """Multi-language string map supporting Azerbaijan, English, Turkish, and Russian."""

    model_config = ConfigDict(extra="ignore")

    az: str
    en: str
    tr: str
    ru: str

    def resolve(self, lang: str = "en") -> str:
        return getattr(self, lang, None) or self.en


class HealthResponse(BaseModel):
    """GET /api/v1/health response payload."""

    status: Literal["ok", "degraded"] = "ok"
    app_name: str
    version: str
    configured_provider: ProviderName
    integration_mode: IntegrationMode
    cloud_credentials_configured: bool
    supported_providers: list[ProviderName]
    supported_languages: list[SupportedLanguage] = ["az", "en", "tr", "ru"]
    supported_categories: list[GarmentCategory] = [
        "tops",
        "shirts",
        "jackets",
        "dresses",
        "pants",
        "skirts",
        "outfits",
    ]
    honest_disclosure: str


# --- Auth & User Profile ---


class GuestAuthRequest(BaseModel):
    """Optional metadata when creating a guest session."""

    device_name: str | None = Field(default="Mobile Client", max_length=120)
    preferred_language: SupportedLanguage = "en"


class LoginRequest(BaseModel):
    """POST /api/v1/auth/login payload supporting email/password, Apple, or Google."""

    provider: Literal["email", "apple", "google"] = "email"
    email: str | None = None
    password: str | None = None
    identity_token: str | None = None
    display_name: str | None = None
    preferred_language: SupportedLanguage = "en"


class UserPreferences(BaseModel):
    """GET/PUT /api/v1/profile/preferences schema."""

    language: SupportedLanguage = "en"
    appearance: AppearanceMode = "system"
    notifications_enabled: bool = True
    allow_photo_retention: bool = False
    model_training_opt_in: bool = False


class UserProfile(BaseModel):
    """Authenticated user profile."""

    user_id: str
    email: str | None = None
    display_name: str
    auth_provider: Literal["guest", "email", "apple", "google"]
    is_guest: bool
    created_at: str
    preferences: UserPreferences


class AuthResponse(BaseModel):
    """Authentication token + user profile response."""

    access_token: str
    token_type: str = "bearer"
    expires_in: int
    user: UserProfile


class DeleteAccountResponse(BaseModel):
    """DELETE /api/v1/auth/account response confirming GDPR/App Store data erasure."""

    status: Literal["deleted"] = "deleted"
    deleted_user_id: str
    deleted_photos_count: int
    deleted_tryon_jobs_count: int
    deleted_wardrobe_items_count: int
    deleted_custom_garments_count: int
    message: str


# --- Catalog & Garments ---


class GarmentItem(BaseModel):
    """Catalog or custom garment representation."""

    garment_id: str
    brand: str
    category: GarmentCategory
    gender: GenderFilter
    title: str
    description: str
    localized_titles: LocalizedText
    localized_descriptions: LocalizedText
    fabric_composition: str
    fit_notes: str
    color_name: str
    color_hex: str
    image_url: str
    thumbnail_url: str
    editorial_tag: str
    price_display: str | None = None
    is_custom_upload: bool = False
    aspect_ratio: float = 0.75
    width: int = 900
    height: int = 1200
    created_at: str


class GarmentListResponse(BaseModel):
    """GET /api/v1/catalog/garments response."""

    items: list[GarmentItem]
    total: int
    applied_filters: dict[str, Any]


# --- Personal Photos ---


class PhotoQualityFeedback(BaseModel):
    """Detailed photo validation & framing telemetry returned upon photo upload."""

    lighting_score: float = Field(
        ..., ge=0.0, le=1.0, description="Normalized 0..1 studio lighting score"
    )
    contrast_score: float = Field(
        ..., ge=0.0, le=1.0, description="Normalized 0..1 dynamic range contrast score"
    )
    sharpness_score: float = Field(
        ..., ge=0.0, le=1.0, description="Normalized 0..1 edge sharpness score"
    )
    framing_status: FramingStatus
    pose_detected: bool
    estimated_body_ratio: float
    exif_orientation_normalized: bool
    metadata_stripped: bool = True
    warnings: list[str] = Field(default_factory=list)
    recommendations: list[str] = Field(default_factory=list)


class PhotoItem(BaseModel):
    """Uploaded personal photo record."""

    photo_id: str
    user_id: str
    image_url: str
    thumbnail_url: str
    width: int
    height: int
    aspect_ratio: float
    lighting_score: float
    framing_status: FramingStatus
    pose_detected: bool
    warnings: list[str]
    quality_feedback: PhotoQualityFeedback
    created_at: str


class PhotoListResponse(BaseModel):
    """GET /api/v1/photos response."""

    items: list[PhotoItem]
    total: int


# --- Try-On Jobs ---


class CreateTryOnJobRequest(BaseModel):
    """POST /api/v1/tryon/jobs request."""

    person_photo_id: str
    garment_id: str
    category: GarmentCategory | None = None
    preserve_identity: bool = True


class TryOnQualityMetrics(BaseModel):
    """Post-generation quality & identity preservation verification metrics."""

    identity_preservation_score: float = Field(..., ge=0.0, le=1.0)
    garment_alignment_score: float = Field(..., ge=0.0, le=1.0)
    seam_blending_score: float = Field(..., ge=0.0, le=1.0)
    overall_confidence: float = Field(..., ge=0.0, le=1.0)
    passed_quality_gate: bool = True


class TryOnStageHistoryItem(BaseModel):
    """Timestamped record of a pipeline stage transition."""

    stage: TryOnJobStatus
    label: str
    timestamp: str


class TryOnJobResponse(BaseModel):
    """GET /api/v1/tryon/jobs/{job_id} & POST /api/v1/tryon/jobs response."""

    job_id: str
    user_id: str
    person_photo_id: str
    garment_id: str
    category: GarmentCategory
    preserve_identity: bool
    status: TryOnJobStatus
    progress_percent: int = Field(..., ge=0, le=100)
    stage_description: str
    localized_stage_descriptions: LocalizedText
    provider_name: ProviderName
    integration_mode: IntegrationMode
    honest_execution_notice: str
    person_image_url: str
    garment_image_url: str
    result_image_url: str | None = None
    result_thumbnail_url: str | None = None
    quality_metrics: TryOnQualityMetrics | None = None
    stage_history: list[TryOnStageHistoryItem] = Field(default_factory=list)
    error_code: str | None = None
    error_message: str | None = None
    created_at: str
    updated_at: str
    completed_at: str | None = None


# --- Wardrobe ---


class CreateWardrobeItemRequest(BaseModel):
    """POST /api/v1/wardrobe request."""

    item_type: Literal["tryon_result", "favorite_garment", "outfit"] = "tryon_result"
    tryon_job_id: str | None = None
    garment_id: str
    title: str | None = None
    notes: str | None = None
    tags: list[str] = Field(default_factory=list)
    is_favorite: bool = True


class WardrobeItemResponse(BaseModel):
    """Saved wardrobe entry."""

    item_id: str
    user_id: str
    item_type: Literal["tryon_result", "favorite_garment", "outfit"]
    tryon_job_id: str | None = None
    garment_id: str
    title: str
    brand: str
    category: GarmentCategory
    preview_image_url: str
    garment_image_url: str
    result_image_url: str | None = None
    notes: str | None = None
    tags: list[str] = Field(default_factory=list)
    is_favorite: bool
    integration_mode: IntegrationMode | None = None
    created_at: str


class WardrobeListResponse(BaseModel):
    """GET /api/v1/wardrobe response."""

    items: list[WardrobeItemResponse]
    total: int
