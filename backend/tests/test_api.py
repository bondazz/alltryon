"""Comprehensive API & AI pipeline verification suite for TRYON Backend."""

from __future__ import annotations

import io
import os
from pathlib import Path
from typing import Iterator

import pytest
from fastapi.testclient import TestClient
from PIL import Image, ImageDraw

from app.main import create_app


def make_test_jpeg(
    width: int = 768,
    height: int = 1024,
    bg_rgb: tuple[int, int, int] = (232, 226, 218),
    subject_rgb: tuple[int, int, int] = (72, 66, 62),
    orientation: int | None = None,
) -> bytes:
    """Create a realistic synthetic portrait photo with a central silhouette for testing."""
    img = Image.new("RGB", (width, height), bg_rgb)
    draw = ImageDraw.Draw(img)
    cx = width // 2
    # Head silhouette in identity zone
    head_r = max(12, int(width * 0.09))
    draw.ellipse(
        [cx - head_r, int(height * 0.08), cx + head_r, int(height * 0.08) + head_r * 2],
        fill=(210, 178, 156),
    )
    # Torso + legs silhouette
    draw.rounded_rectangle(
        [int(width * 0.28), int(height * 0.24), int(width * 0.72), int(height * 0.88)],
        radius=18,
        fill=subject_rgb,
    )
    buf = io.BytesIO()
    if orientation is not None:
        exif = img.getexif()
        exif[274] = orientation  # Orientation tag
        exif[305] = "PrivateCameraSoftware-GPS-Test"
        img.save(buf, format="JPEG", quality=90, exif=exif.tobytes())
    else:
        img.save(buf, format="JPEG", quality=90)
    return buf.getvalue()


@pytest.fixture()
def client(tmp_path: Path, monkeypatch: pytest.MonkeyPatch) -> Iterator[TestClient]:
    """Provide a clean isolated SQLite database and storage directory per test."""
    db_file = tmp_path / "test_tryon.sqlite3"
    storage_dir = tmp_path / "storage"
    monkeypatch.setenv("TRYON_DATABASE_PATH", str(db_file))
    monkeypatch.setenv("TRYON_STORAGE_DIR", str(storage_dir))
    monkeypatch.setenv("TRYON_BASE_URL", "http://testserver")
    monkeypatch.setenv("TRYON_STAGE_DELAY_MS", "0")
    monkeypatch.delenv("REPLICATE_API_TOKEN", raising=False)
    monkeypatch.delenv("FAL_KEY", raising=False)

    app = create_app()
    with TestClient(app) as tc:
        yield tc


def test_health_endpoint_honest_local_cv_contract(client: TestClient) -> None:
    """Verify GET /api/v1/health reports local_cv_pipeline and local_cv_preview_contract when no cloud keys exist."""
    resp = client.get("/api/v1/health")
    assert resp.status_code == 200
    data = resp.json()
    assert data["status"] == "ok"
    assert data["configured_provider"] == "local_cv_pipeline"
    assert data["integration_mode"] == "local_cv_preview_contract"
    assert data["cloud_credentials_configured"] is False
    assert set(data["supported_languages"]) == {"az", "en", "tr", "ru"}
    assert set(data["supported_categories"]) == {
        "tops",
        "shirts",
        "jackets",
        "dresses",
        "pants",
        "skirts",
        "outfits",
    }


def test_health_endpoint_cloud_provider_detection(
    tmp_path: Path, monkeypatch: pytest.MonkeyPatch
) -> None:
    """Verify GET /api/v1/health switches to replicate_idm_vton & cloud_inference when REPLICATE_API_TOKEN is set."""
    monkeypatch.setenv("TRYON_DATABASE_PATH", str(tmp_path / "cloud.sqlite3"))
    monkeypatch.setenv("TRYON_STORAGE_DIR", str(tmp_path / "cloud_storage"))
    monkeypatch.setenv("REPLICATE_API_TOKEN", "r8_test_token_12345")

    app = create_app()
    with TestClient(app) as tc:
        resp = tc.get("/api/v1/health")
        assert resp.status_code == 200
        body = resp.json()
        assert body["configured_provider"] == "replicate_idm_vton"
        assert body["integration_mode"] == "cloud_inference"
        assert body["cloud_credentials_configured"] is True


def test_guest_auth_and_profile_preferences(client: TestClient) -> None:
    """Verify POST /api/v1/auth/guest creates session with privacy-safe defaults and PUT /profile/preferences updates them."""
    guest_resp = client.post(
        "/api/v1/auth/guest",
        json={"device_name": "iPhone 16 Pro", "preferred_language": "az"},
    )
    assert guest_resp.status_code == 201
    auth_data = guest_resp.json()
    token = auth_data["access_token"]
    user = auth_data["user"]
    assert user["is_guest"] is True
    assert user["auth_provider"] == "guest"
    assert user["preferences"]["language"] == "az"
    assert user["preferences"]["allow_photo_retention"] is False
    assert user["preferences"]["model_training_opt_in"] is False

    headers = {"Authorization": f"Bearer {token}"}
    pref_get = client.get("/api/v1/profile/preferences", headers=headers)
    assert pref_get.status_code == 200
    assert pref_get.json()["language"] == "az"

    pref_put = client.put(
        "/api/v1/profile/preferences",
        headers=headers,
        json={
            "language": "tr",
            "appearance": "dark",
            "notifications_enabled": False,
            "allow_photo_retention": True,
            "model_training_opt_in": False,
        },
    )
    assert pref_put.status_code == 200
    updated = pref_put.json()
    assert updated["language"] == "tr"
    assert updated["appearance"] == "dark"
    assert updated["notifications_enabled"] is False
    assert updated["allow_photo_retention"] is True
    assert updated["model_training_opt_in"] is False


def test_email_apple_google_login_flows(client: TestClient) -> None:
    """Verify POST /api/v1/auth/login supports email/password, Apple Sign-In, and Google Sign-In."""
    # 1. Email registration & re-login
    email_resp = client.post(
        "/api/v1/auth/login",
        json={
            "provider": "email",
            "email": "leyla@atelier.az",
            "password": "QuietLuxury2026!",
            "display_name": "Leyla M.",
            "preferred_language": "az",
        },
    )
    assert email_resp.status_code == 200
    user_id = email_resp.json()["user"]["user_id"]
    assert email_resp.json()["user"]["is_guest"] is False

    # Wrong password rejected
    bad_pw = client.post(
        "/api/v1/auth/login",
        json={
            "provider": "email",
            "email": "leyla@atelier.az",
            "password": "WrongPassword999",
        },
    )
    assert bad_pw.status_code == 401

    # Correct password returns same user_id
    relogin = client.post(
        "/api/v1/auth/login",
        json={
            "provider": "email",
            "email": "leyla@atelier.az",
            "password": "QuietLuxury2026!",
        },
    )
    assert relogin.status_code == 200
    assert relogin.json()["user"]["user_id"] == user_id

    # 2. Apple Sign-In
    apple_resp = client.post(
        "/api/v1/auth/login",
        json={
            "provider": "apple",
            "identity_token": "apple_jwt_id_token_sample_xyz",
            "display_name": "Apple Atelier User",
        },
    )
    assert apple_resp.status_code == 200
    assert apple_resp.json()["user"]["auth_provider"] == "apple"

    # 3. Google Sign-In
    google_resp = client.post(
        "/api/v1/auth/login",
        json={
            "provider": "google",
            "identity_token": "google_oauth_id_token_sample_abc",
            "display_name": "Google Atelier User",
        },
    )
    assert google_resp.status_code == 200
    assert google_resp.json()["user"]["auth_provider"] == "google"


def test_catalog_filtering_localization_and_custom_garment_upload(
    client: TestClient,
) -> None:
    """Verify GET /api/v1/catalog/garments supports category, gender, search, localization, and custom garment upload."""
    all_resp = client.get("/api/v1/catalog/garments?lang=en")
    assert all_resp.status_code == 200
    items = all_resp.json()["items"]
    assert len(items) >= 7
    categories_present = {it["category"] for it in items}
    assert {
        "tops",
        "shirts",
        "jackets",
        "dresses",
        "pants",
        "skirts",
        "outfits",
    }.issubset(categories_present)

    # Verify generated catalog image is downloadable via /media/...
    first_img_path = items[0]["image_url"].replace("http://testserver", "")
    media_resp = client.get(first_img_path)
    assert media_resp.status_code == 200
    assert media_resp.headers["content-type"] == "image/jpeg"

    # Filter by category & language
    jackets_az = client.get("/api/v1/catalog/garments?category=jackets&lang=az")
    assert jackets_az.status_code == 200
    j_items = jackets_az.json()["items"]
    assert len(j_items) >= 1
    assert all(it["category"] == "jackets" for it in j_items)
    assert j_items[0]["title"] == j_items[0]["localized_titles"]["az"]

    # Filter by gender (women includes women + unisex)
    women_resp = client.get("/api/v1/catalog/garments?gender=women")
    assert women_resp.status_code == 200
    assert all(it["gender"] in ("women", "unisex") for it in women_resp.json()["items"])

    # Search filter
    search_resp = client.get("/api/v1/catalog/garments?search=Cashmere")
    assert search_resp.status_code == 200
    assert len(search_resp.json()["items"]) >= 1

    # Upload custom garment
    guest = client.post("/api/v1/auth/guest").json()
    headers = {"Authorization": f"Bearer {guest['access_token']}"}
    garment_bytes = make_test_jpeg(600, 800, bg_rgb=(245, 242, 235), subject_rgb=(40, 75, 65))
    upload_resp = client.post(
        "/api/v1/catalog/garments/upload",
        headers=headers,
        files={"file": ("emerald_silk_top.jpg", garment_bytes, "image/jpeg")},
        data={
            "title": "Emerald Silk Tunic",
            "brand": "Baku Silk House",
            "category": "tops",
            "gender": "women",
        },
    )
    assert upload_resp.status_code == 201
    custom_item = upload_resp.json()
    assert custom_item["is_custom_upload"] is True
    assert custom_item["title"] == "Emerald Silk Tunic"
    assert custom_item["color_hex"].startswith("#")


def test_photo_upload_exif_normalization_validation_and_deletion(
    client: TestClient,
) -> None:
    """Verify POST /api/v1/photos/upload normalizes EXIF orientation, strips metadata, validates framing, and deletes cleanly."""
    guest = client.post("/api/v1/auth/guest").json()
    headers = {"Authorization": f"Bearer {guest['access_token']}"}

    # Upload a portrait image with EXIF Orientation=6 (rotated 90 CW: 1024x768 -> normalized to 768x1024)
    rotated_bytes = make_test_jpeg(width=1024, height=768, orientation=6)
    up_resp = client.post(
        "/api/v1/photos/upload",
        headers=headers,
        files={"file": ("portrait_exif.jpg", rotated_bytes, "image/jpeg")},
    )
    assert up_resp.status_code == 201
    photo = up_resp.json()
    assert photo["width"] == 768
    assert photo["height"] == 1024
    assert photo["quality_feedback"]["exif_orientation_normalized"] is True
    assert photo["quality_feedback"]["metadata_stripped"] is True
    assert photo["pose_detected"] is True
    assert 0.1 <= photo["lighting_score"] <= 1.0
    assert photo["framing_status"] == "optimal"

    # Verify stored file has EXIF stripped
    media_path = photo["image_url"].replace("http://testserver", "")
    saved_bytes = client.get(media_path).content
    with Image.open(io.BytesIO(saved_bytes)) as verify_img:
        assert not verify_img.getexif()

    # Upload a tiny invalid image (< 64x64) -> 422
    tiny_bytes = make_test_jpeg(width=32, height=32)
    tiny_resp = client.post(
        "/api/v1/photos/upload",
        headers=headers,
        files={"file": ("tiny.jpg", tiny_bytes, "image/jpeg")},
    )
    assert tiny_resp.status_code == 422

    # List photos
    list_resp = client.get("/api/v1/photos", headers=headers)
    assert list_resp.status_code == 200
    assert list_resp.json()["total"] == 1

    # Delete photo
    del_resp = client.delete(f"/api/v1/photos/{photo['photo_id']}", headers=headers)
    assert del_resp.status_code == 200
    assert client.get("/api/v1/photos", headers=headers).json()["total"] == 0


def test_tryon_job_lifecycle_cancel_retry_and_wardrobe(client: TestClient) -> None:
    """Verify full async try-on lifecycle: creation, completion, result image generation,
    cancellation, retry, and saving to wardrobe."""
    guest = client.post("/api/v1/auth/guest").json()
    headers = {"Authorization": f"Bearer {guest['access_token']}"}

    # Upload person photo
    p_bytes = make_test_jpeg(720, 960)
    photo_id = client.post(
        "/api/v1/photos/upload",
        headers=headers,
        files={"file": ("person.jpg", p_bytes, "image/jpeg")},
    ).json()["photo_id"]

    # Pick a curated garment
    garments = client.get("/api/v1/catalog/garments").json()["items"]
    garment_id = garments[0]["garment_id"]

    # Create Try-On Job
    create_resp = client.post(
        "/api/v1/tryon/jobs",
        headers=headers,
        json={
            "person_photo_id": photo_id,
            "garment_id": garment_id,
            "category": garments[0]["category"],
            "preserve_identity": True,
        },
    )
    assert create_resp.status_code == 202
    job_id = create_resp.json()["job_id"]

    # Poll job status (TestClient runs BackgroundTasks before returning)
    status_resp = client.get(f"/api/v1/tryon/jobs/{job_id}?lang=ru", headers=headers)
    assert status_resp.status_code == 200
    job = status_resp.json()
    assert job["status"] == "completed"
    assert job["progress_percent"] == 100
    assert job["integration_mode"] == "local_cv_preview_contract"
    assert job["provider_name"] == "local_cv_pipeline"
    assert job["result_image_url"] is not None
    assert job["quality_metrics"]["passed_quality_gate"] is True
    assert job["quality_metrics"]["identity_preservation_score"] >= 0.95

    stages_recorded = [s["stage"] for s in job["stage_history"]]
    for expected_stage in (
        "queued",
        "detecting_pose",
        "segmenting_body",
        "aligning_garment",
        "generating_tryon",
        "validating_quality",
        "completed",
    ):
        assert expected_stage in stages_recorded

    # Verify generated try-on image is downloadable and valid JPEG matching person dimensions
    res_path = job["result_image_url"].replace("http://testserver", "")
    res_img_resp = client.get(res_path)
    assert res_img_resp.status_code == 200
    with Image.open(io.BytesIO(res_img_resp.content)) as rendered:
        assert rendered.size == (720, 960)

    # Test Cancel & Retry endpoints
    cancel_resp = client.post(f"/api/v1/tryon/jobs/{job_id}/cancel", headers=headers)
    assert cancel_resp.status_code == 200
    assert cancel_resp.json()["status"] == "cancelled"

    retry_resp = client.post(f"/api/v1/tryon/jobs/{job_id}/retry", headers=headers)
    assert retry_resp.status_code == 200
    after_retry = client.get(f"/api/v1/tryon/jobs/{job_id}", headers=headers).json()
    assert after_retry["status"] == "completed"

    # Save completed result to Wardrobe
    w_save = client.post(
        "/api/v1/wardrobe",
        headers=headers,
        json={
            "item_type": "tryon_result",
            "tryon_job_id": job_id,
            "garment_id": garment_id,
            "title": "Autumn Editorial Look",
            "notes": "Great shoulder fit",
            "tags": ["editorial", "cashmere"],
            "is_favorite": True,
        },
    )
    assert w_save.status_code == 201
    w_item = w_save.json()
    assert w_item["title"] == "Autumn Editorial Look"
    assert w_item["result_image_url"] is not None

    # List wardrobe
    w_list = client.get("/api/v1/wardrobe", headers=headers)
    assert w_list.status_code == 200
    assert w_list.json()["total"] == 1

    # Delete wardrobe item
    w_del = client.delete(f"/api/v1/wardrobe/{w_item['item_id']}", headers=headers)
    assert w_del.status_code == 200
    assert client.get("/api/v1/wardrobe", headers=headers).json()["total"] == 0


def test_gdpr_account_deletion_erases_all_user_data(client: TestClient) -> None:
    """Verify DELETE /api/v1/auth/account permanently removes user, photos, jobs, wardrobe, and revokes access."""
    guest = client.post("/api/v1/auth/guest").json()
    headers = {"Authorization": f"Bearer {guest['access_token']}"}

    # Upload photo, create job, save wardrobe item
    p_bytes = make_test_jpeg(600, 800)
    photo = client.post(
        "/api/v1/photos/upload",
        headers=headers,
        files={"file": ("me.jpg", p_bytes, "image/jpeg")},
    ).json()

    garment_id = client.get("/api/v1/catalog/garments").json()["items"][1]["garment_id"]
    job = client.post(
        "/api/v1/tryon/jobs",
        headers=headers,
        json={"person_photo_id": photo["photo_id"], "garment_id": garment_id},
    ).json()

    client.post(
        "/api/v1/wardrobe",
        headers=headers,
        json={
            "item_type": "tryon_result",
            "tryon_job_id": job["job_id"],
            "garment_id": garment_id,
        },
    )

    # Delete account
    del_resp = client.delete("/api/v1/auth/account", headers=headers)
    assert del_resp.status_code == 200
    summary = del_resp.json()
    assert summary["status"] == "deleted"
    assert summary["deleted_photos_count"] == 1
    assert summary["deleted_tryon_jobs_count"] == 1
    assert summary["deleted_wardrobe_items_count"] == 1

    # Subsequent calls with deleted user's token must return 401
    after_resp = client.get("/api/v1/photos", headers=headers)
    assert after_resp.status_code == 401
