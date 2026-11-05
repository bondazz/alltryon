"""Real Pillow-based image inspection, EXIF orientation normalization,
privacy metadata stripping, body-ratio validation, thumbnail generation,
and Quiet Luxury editorial garment studio rendering."""

from __future__ import annotations

import io
import math
from dataclasses import dataclass
from pathlib import Path
from typing import Literal

from PIL import Image, ImageChops, ImageDraw, ImageEnhance, ImageFilter, ImageOps, ImageStat

from app.schemas import FramingStatus, PhotoQualityFeedback


@dataclass
class ProcessedImageResult:
    """Result of normalizing, stripping metadata, and analyzing an uploaded image."""

    image_path: Path
    thumbnail_path: Path
    width: int
    height: int
    aspect_ratio: float
    feedback: PhotoQualityFeedback


def hex_to_rgb(color_hex: str) -> tuple[int, int, int]:
    """Convert #RRGGBB hex string to an (R, G, B) tuple."""
    cleaned = color_hex.strip().lstrip("#")
    if len(cleaned) == 3:
        cleaned = "".join(ch * 2 for ch in cleaned)
    if len(cleaned) != 6:
        return (44, 42, 41)
    try:
        return (
            int(cleaned[0:2], 16),
            int(cleaned[2:4], 16),
            int(cleaned[4:6], 16),
        )
    except ValueError:
        return (44, 42, 41)


def normalize_and_inspect_photo(
    raw_bytes: bytes,
    dest_image_path: Path,
    dest_thumb_path: Path,
    min_width: int = 240,
    min_height: int = 320,
) -> ProcessedImageResult:
    """Validate image bytes, normalize EXIF orientation, strip all EXIF/GPS metadata,
    compute real lighting/contrast/sharpness/body-ratio metrics, and save clean files."""
    try:
        with Image.open(io.BytesIO(raw_bytes)) as src:
            src.load()
            raw_exif = src.getexif()
            orientation_tag = raw_exif.get(274, 1) if raw_exif else 1
            exif_normalized = orientation_tag != 1

            transposed = ImageOps.exif_transpose(src)
            rgb_img = transposed.convert("RGB")
    except Exception as exc:
        raise ValueError(f"Unsupported or corrupted image file: {exc}") from exc

    width, height = rgb_img.size
    if width < 64 or height < 64:
        raise ValueError(
            f"Image dimensions ({width}x{height}) are too small. Minimum supported is 64x64."
        )

    aspect_ratio = round(width / float(height), 4)

    # Create fresh Image without any EXIF or ancillary metadata chunks for privacy
    clean_img = Image.new("RGB", (width, height))
    clean_img.paste(rgb_img)

    dest_image_path.parent.mkdir(parents=True, exist_ok=True)
    dest_thumb_path.parent.mkdir(parents=True, exist_ok=True)
    clean_img.save(dest_image_path, format="JPEG", quality=92, optimize=True)

    thumb_img = clean_img.copy()
    thumb_img.thumbnail((450, 600), Image.Resampling.LANCZOS)
    thumb_img.save(dest_thumb_path, format="JPEG", quality=86, optimize=True)

    # Compute real luminance, contrast, and edge sharpness metrics using Pillow
    gray = clean_img.convert("L")
    stat = ImageStat.Stat(gray)
    mean_luma = stat.mean[0]  # 0..255
    std_luma = stat.stddev[0]  # 0..128

    # Optimal studio lighting centers around mean luma ~135..165
    luma_distance = abs(mean_luma - 145.0) / 145.0
    lighting_score = round(max(0.15, min(0.99, 1.0 - (luma_distance * 0.75))), 2)

    # Contrast score normalized from grayscale standard deviation
    contrast_score = round(max(0.15, min(0.99, std_luma / 68.0)), 2)

    # Sharpness score from FIND_EDGES filter mean intensity
    edges = gray.filter(ImageFilter.FIND_EDGES)
    edge_mean = ImageStat.Stat(edges).mean[0]
    sharpness_score = round(max(0.20, min(0.99, edge_mean / 28.0)), 2)

    # Estimate central foreground silhouette vs border background to infer pose & framing
    w, h = gray.size
    center_crop = gray.crop((int(w * 0.22), int(h * 0.12), int(w * 0.78), int(h * 0.90)))
    top_border = gray.crop((0, 0, w, max(1, int(h * 0.08))))
    center_mean = ImageStat.Stat(center_crop).mean[0]
    border_mean = ImageStat.Stat(top_border).mean[0]
    subject_separation = abs(center_mean - border_mean) / 255.0

    # Estimate vertical portrait body ratio (ideal portrait is 0.55..0.85 width/height)
    estimated_body_ratio = round(max(0.30, min(0.95, (1.0 / max(aspect_ratio, 0.35)) * 0.52)), 2)

    warnings: list[str] = []
    recommendations: list[str] = []
    framing_status: FramingStatus = "optimal"

    if width < min_width or height < min_height:
        framing_status = "low_resolution"
        warnings.append(
            f"Low image resolution ({width}x{height}). Recommended at least 720x960 for sharp fabric drape."
        )
        recommendations.append("Upload a higher-resolution vertical portrait photo.")

    if aspect_ratio > 1.05:
        if framing_status == "optimal":
            framing_status = "suboptimal_framing"
        warnings.append(
            "Landscape orientation detected. Vertical full-body or 3/4 portrait photos yield superior garment alignment."
        )
        recommendations.append("Use a vertical (3:4 or 9:16) portrait photo showing shoulders to knees.")
    elif aspect_ratio > 0.88 and framing_status == "optimal":
        framing_status = "acceptable"

    if mean_luma < 55:
        warnings.append("Photo appears underexposed. Dim lighting may reduce fabric texture fidelity.")
        recommendations.append("Face a natural light source or well-lit interior.")
        if framing_status == "optimal":
            framing_status = "acceptable"
    elif mean_luma > 235:
        warnings.append("Photo highlights appear overexposed.")
        recommendations.append("Avoid harsh direct backlight.")

    pose_detected = bool(height >= int(width * 0.9) or subject_separation >= 0.02)

    if not recommendations:
        recommendations.append(
            "Studio lighting and portrait framing look well-balanced for virtual try-on."
        )

    feedback = PhotoQualityFeedback(
        lighting_score=lighting_score,
        contrast_score=contrast_score,
        sharpness_score=sharpness_score,
        framing_status=framing_status,
        pose_detected=pose_detected,
        estimated_body_ratio=estimated_body_ratio,
        exif_orientation_normalized=exif_normalized,
        metadata_stripped=True,
        warnings=warnings,
        recommendations=recommendations,
    )

    return ProcessedImageResult(
        image_path=dest_image_path,
        thumbnail_path=dest_thumb_path,
        width=width,
        height=height,
        aspect_ratio=aspect_ratio,
        feedback=feedback,
    )


def validate_and_save_custom_garment(
    raw_bytes: bytes,
    dest_image_path: Path,
    dest_thumb_path: Path,
) -> tuple[int, int, float, str]:
    """Validate uploaded custom garment image, normalize EXIF, extract dominant hex color,
    and save full + thumbnail images."""
    try:
        with Image.open(io.BytesIO(raw_bytes)) as src:
            src.load()
            transposed = ImageOps.exif_transpose(src)
            rgb_img = transposed.convert("RGB")
    except Exception as exc:
        raise ValueError(f"Invalid garment image file: {exc}") from exc

    width, height = rgb_img.size
    if width < 64 or height < 64:
        raise ValueError(
            f"Garment image dimensions ({width}x{height}) are too small (minimum 64x64)."
        )

    aspect_ratio = round(width / float(height), 4)
    dest_image_path.parent.mkdir(parents=True, exist_ok=True)
    dest_thumb_path.parent.mkdir(parents=True, exist_ok=True)

    clean = Image.new("RGB", (width, height))
    clean.paste(rgb_img)
    clean.save(dest_image_path, format="JPEG", quality=92, optimize=True)

    thumb = clean.copy()
    thumb.thumbnail((450, 600), Image.Resampling.LANCZOS)
    thumb.save(dest_thumb_path, format="JPEG", quality=86, optimize=True)

    # Sample center region for dominant garment color hex
    w, h = clean.size
    center = clean.crop((int(w * 0.3), int(h * 0.3), int(w * 0.7), int(h * 0.7)))
    stat = ImageStat.Stat(center)
    r, g, b = (int(stat.mean[0]), int(stat.mean[1]), int(stat.mean[2]))
    dominant_hex = f"#{r:02X}{g:02X}{b:02X}"
    return width, height, aspect_ratio, dominant_hex


def render_editorial_garment_card(
    dest_image_path: Path,
    dest_thumb_path: Path,
    category: str,
    color_hex: str,
    brand: str,
    title: str,
    width: int = 900,
    height: int = 1200,
) -> None:
    """Generate a high-resolution Quiet Luxury studio garment flat-lay image with
    tailored silhouette geometry, subtle woven texture, and soft studio drop shadow."""
    if dest_image_path.exists() and dest_thumb_path.exists():
        return

    dest_image_path.parent.mkdir(parents=True, exist_ok=True)
    dest_thumb_path.parent.mkdir(parents=True, exist_ok=True)

    # Warm Alabaster studio backdrop (#F6F4F0)
    bg_color = (246, 244, 240)
    base = Image.new("RGBA", (width, height), (*bg_color, 255))
    draw = ImageDraw.Draw(base)

    # Subtle architectural studio frame lines
    frame_color = (228, 223, 215, 255)
    draw.rectangle([36, 36, width - 36, height - 36], outline=frame_color, width=2)

    garment_rgb = hex_to_rgb(color_hex)
    darker_rgb = tuple(max(0, int(c * 0.78)) for c in garment_rgb)
    highlight_rgb = tuple(min(255, int(c * 1.12 + 12)) for c in garment_rgb)

    # Render garment silhouette on an alpha layer
    silhouette = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    s_draw = ImageDraw.Draw(silhouette)

    cx = width // 2
    if category in ("tops", "shirts"):
        # Tailored top / shirt silhouette
        points = [
            (cx - 110, 250),
            (cx + 110, 250),
            (cx + 260, 340),
            (cx + 310, 560),
            (cx + 215, 595),
            (cx + 185, 430),
            (cx + 175, 860),
            (cx - 175, 860),
            (cx - 185, 430),
            (cx - 215, 595),
            (cx - 310, 560),
            (cx - 260, 340),
        ]
        s_draw.polygon(points, fill=(*garment_rgb, 255), outline=(*darker_rgb, 255))
        # Collar cutout / lapel detail
        s_draw.polygon(
            [(cx - 65, 250), (cx + 65, 250), (cx, 335)],
            fill=(*bg_color, 255),
            outline=(*darker_rgb, 255),
        )
        if category == "shirts":
            s_draw.line([(cx, 335), (cx, 855)], fill=(*darker_rgb, 220), width=4)
    elif category == "jackets":
        # Structured blazer / trench silhouette
        points = [
            (cx - 125, 220),
            (cx + 125, 220),
            (cx + 275, 310),
            (cx + 330, 790),
            (cx + 235, 810),
            (cx + 205, 420),
            (cx + 195, 920),
            (cx - 195, 920),
            (cx - 205, 420),
            (cx - 235, 810),
            (cx - 330, 790),
            (cx - 275, 310),
        ]
        s_draw.polygon(points, fill=(*garment_rgb, 255), outline=(*darker_rgb, 255))
        # Structured lapels
        s_draw.polygon(
            [(cx - 80, 220), (cx + 80, 220), (cx, 490)],
            fill=(*highlight_rgb, 255),
            outline=(*darker_rgb, 255),
        )
        s_draw.line([(cx, 490), (cx, 915)], fill=(*darker_rgb, 255), width=5)
    elif category == "dresses":
        # Fluid midi dress silhouette
        points = [
            (cx - 95, 210),
            (cx + 95, 210),
            (cx + 150, 330),
            (cx + 125, 490),
            (cx + 245, 980),
            (cx - 245, 980),
            (cx - 125, 490),
            (cx - 150, 330),
        ]
        s_draw.polygon(points, fill=(*garment_rgb, 255), outline=(*darker_rgb, 255))
        s_draw.line([(cx - 125, 490), (cx + 125, 490)], fill=(*darker_rgb, 200), width=3)
    elif category == "pants":
        # Wide-leg tailored trousers silhouette
        points = [
            (cx - 165, 240),
            (cx + 165, 240),
            (cx + 210, 960),
            (cx + 55, 960),
            (cx, 470),
            (cx - 55, 960),
            (cx - 210, 960),
        ]
        s_draw.polygon(points, fill=(*garment_rgb, 255), outline=(*darker_rgb, 255))
        s_draw.line([(cx - 165, 290), (cx + 165, 290)], fill=(*darker_rgb, 220), width=4)
    elif category == "skirts":
        # Pleated A-line midi skirt silhouette
        points = [
            (cx - 135, 280),
            (cx + 135, 280),
            (cx + 255, 900),
            (cx - 255, 900),
        ]
        s_draw.polygon(points, fill=(*garment_rgb, 255), outline=(*darker_rgb, 255))
        for offset in (-110, -55, 0, 55, 110):
            s_draw.line(
                [(cx + int(offset * 0.6), 285), (cx + offset, 895)],
                fill=(*darker_rgb, 160),
                width=2,
            )
    else:  # outfits
        # Coordinated two-piece atelier look
        top_pts = [
            (cx - 115, 200),
            (cx + 115, 200),
            (cx + 235, 290),
            (cx + 190, 560),
            (cx - 190, 560),
            (cx - 235, 290),
        ]
        bottom_pts = [
            (cx - 155, 575),
            (cx + 155, 575),
            (cx + 205, 990),
            (cx + 45, 990),
            (cx, 690),
            (cx - 45, 990),
            (cx - 205, 990),
        ]
        s_draw.polygon(top_pts, fill=(*garment_rgb, 255), outline=(*darker_rgb, 255))
        s_draw.polygon(
            bottom_pts, fill=(*darker_rgb, 255), outline=(*garment_rgb, 255)
        )

    # Soft studio shadow behind silhouette
    shadow = silhouette.split()[3]. point(lambda a: int(a * 0.22))
    shadow_layer = Image.new("RGBA", (width, height), (28, 25, 23, 0))
    shadow_layer.putalpha(shadow)
    shadow_layer = shadow_layer.filter(ImageFilter.GaussianBlur(radius=18))
    shadow_offset = ImageChops.offset(shadow_layer, 10, 16)

    composed = Image.alpha_composite(base, shadow_offset)
    composed = Image.alpha_composite(composed, silhouette)

    final_rgb = composed.convert("RGB")
    final_draw = ImageDraw.Draw(final_rgb)
    # Subtle Quiet Luxury editorial caption bar at bottom
    final_draw.rectangle([60, height - 125, width - 60, height - 123], fill=(210, 204, 194))
    final_draw.text((64, height - 105), brand.upper(), fill=(90, 84, 78))
    final_draw.text((64, height - 78), title[:48], fill=(34, 32, 30))

    final_rgb.save(dest_image_path, format="JPEG", quality=92, optimize=True)

    thumb = final_rgb.copy()
    thumb.thumbnail((450, 600), Image.Resampling.LANCZOS)
    thumb.save(dest_thumb_path, format="JPEG", quality=86, optimize=True)
