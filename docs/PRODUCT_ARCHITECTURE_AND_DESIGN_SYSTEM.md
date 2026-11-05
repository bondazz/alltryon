# TRYON — Product Architecture, Visual Identity & Responsive Engineering Specification

> *"Fashion meets technology, but the technology disappears."*

---

## 1. Product Vision & Architectural Overview

**TRYON** is a native AI-powered Virtual Try-On platform engineered from the ground up as two genuine native mobile applications (`/ios` in Swift 6 / SwiftUI and `/android` in Kotlin / Jetpack Compose) backed by a provider-independent AI inference and catalog microservice (`/backend` in FastAPI).

### Core Architectural Layers

```
┌────────────────────────────────────────────────────────────────────────────┐
│                     NATIVE PRESENTATION LAYER                              │
│  ┌──────────────────────────────────┐  ┌────────────────────────────────┐  │
│  │ iOS (/ios)                       │  │ Android (/android)             │  │
│  │ • Swift 6 + SwiftUI              │  │ • Kotlin + Jetpack Compose     │  │
│  │ • AdaptiveLayout (3.7" to 6.9")  │  │ • AdaptiveLayout (Compact→XL)  │  │
│  │ • AVFoundation Camera            │  │ • CameraX Live Framing         │  │
│  │ • Apple Vision Pose Analysis     │  │ • ML/Luminance Framing Check   │  │
│  │ • Keychain Secure Token Store    │  │ • Android Keystore AES-GCM     │  │
│  └───────────────┬──────────────────┘  └────────────────┬───────────────┘  │
└──────────────────┼──────────────────────────────────────┼──────────────────┘
                   │          HTTPS / REST JSON           │
                   └──────────────────┬───────────────────┘
                                      ▼
┌────────────────────────────────────────────────────────────────────────────┐
│                     MODULAR AI & APPLICATION BACKEND (/backend)            │
│  • Auth & Session Service (Guest, Sign in with Apple, Google, Email, GDPR) │
│  • Photo Validation & Privacy Stripping Service (EXIF scrub, aspect check) │
│  • Editorial Garment Catalog Service (Localized AZ / EN / TR / RU)         │
│  • Asynchronous Try-On Job Orchestrator & Pluggable VTON Provider Layer:   │
│    ├─ Replicate IDM-VTON / Kolors Provider (Cloud GPU Inference)           │
│    ├─ Fal.ai Fashn VTON Provider (Cloud GPU Inference)                     │
│    └─ Local CV Segmentation & Studio Alignment Engine (Explicit Contract)  │
└────────────────────────────────────────────────────────────────────────────┘
```

---

## 2. Information Architecture & User Journeys

### Primary Navigation Pillars
1. **Studio (`01`)** — The emotional centerpiece of TRYON. Provides immediate access to the active try-on canvas, personal photo framing, garment pairing, and the signature **Atelier Split-Curtain & Precision Loupe** comparison experience.
2. **Explore (`02`)** — Curated fashion editorial catalog spanning *Tops, Shirts, Jackets, Dresses, Pants, Skirts,* and *Complete Outfits*, plus custom garment upload from the user's photo library.
3. **Wardrobe (`03`)** — Personal archive of generated try-on looks, favorite garments, curated outfits, and reusable personal reference photos.
4. **Profile (`04`)** — Low-friction authentication (Guest-first, Apple, Google, Email), live 4-language switching (`AZ`, `EN`, `TR`, `RU`), appearance mode (`System`, `Light`, `Dark`), privacy/consent controls, and one-tap account & photo deletion.

### The 10 Core Screens
| Screen ID | Screen Name | Primary Purpose | Primary Action |
|-----------|-------------|-----------------|----------------|
| **Screen 01** | **Launch Experience** | Instant brand readiness with editorial monogram & zero artificial delay | Automatic seamless transition |
| **Screen 02** | **Welcome & Onboarding** | 3-step editorial walkthrough (*Add photo → Select clothing → See yourself wearing it*) | **Begin in Studio** or **Skip** (no login wall) |
| **Screen 03** | **Home / Studio Entry** | Calm editorial greeting, resume active look, curated inspiration, recent tries | **Try Something On** (Dominant Hero CTA) |
| **Screen 04** | **Personal Photo Setup** | Native camera with body-framing guide, gallery picker, lighting/posture validation | **Use This Photo** |
| **Screen 05** | **Garment Selection** | Editorial garment browser across 7 categories + custom garment upload | **Select for Studio** / **Upload Garment** |
| **Screen 06** | **AI Try-On Studio** | Full-bleed responsive canvas + **Atelier Split-Curtain & Precision Loupe** | **Generate Try-On** |
| **Screen 07** | **Generation Experience** | Honest 5-stage AI pipeline progress (`Pose` → `Segmentation` → `Alignment` → `Synthesis` → `Validation`) | Safe background navigation or **Cancel** |
| **Screen 08** | **Result Presentation** | High-resolution zoomable reveal, before/after comparison, fabric/sizing notes | **Save to Wardrobe** / **Share** / **Try Another** |
| **Screen 09** | **My Wardrobe** | Saved try-on results, favorite garments, outfits, and reference photos | Filter, Reuse in Studio, or Delete |
| **Screen 10** | **Profile & Settings** | Account, Localization (`AZ`/`EN`/`TR`/`RU`), Appearance, Privacy & GDPR Deletion | Manage Preferences & Data |

---

## 3. Original Design System: Quiet Luxury × Apple-Level Precision

### 3.1 Color Architecture

Both Light and Dark modes are custom-engineered for editorial calm and accurate garment color perception.

| Semantic Token | Light Mode Hex | Dark Mode Hex | Usage |
|----------------|----------------|---------------|-------|
| `canvasPrimary` | `#F8F8F6` | `#0D0D0F` | Primary screen background (Warm Alabaster / Obsidian) |
| `canvasSecondary` | `#F1F1EE` | `#161619` | Secondary grouped containers, editorial cards |
| `surfaceElevated` | `#FFFFFF` | `#1E1E22` | Floating sheets, garment cards, studio controls |
| `textPrimary` | `#19191B` | `#F4F4F1` | High-contrast headings, primary labels |
| `textSecondary` | `#77777C` | `#96969C` | Subtitles, fabric descriptions, secondary metadata |
| `borderHairline` | `#E6E6E3` | `#2A2A2F` | `1pt` / `1dp` architectural dividers and card strokes |
| `ctaPrimaryBg` | `#202024` | `#F4F4F1` | Dominant primary action button background |
| `ctaPrimaryFg` | `#F8F8F6` | `#111113` | Dominant primary action button label |
| `accentEditorial` | `#82768E` | `#A99BB8` | Muted Mauve-Slate accent for active studio indicators |
| `statusSuccess` | `#2E6F4E` | `#4FA87A` | Framing & lighting validation pass indicator |
| `statusWarning` | `#9E6B27` | `#D99B4E` | Lighting or posture adjustment guidance |
| `statusDanger` | `#A63A3A` | `#E06C6C` | Destructive actions & error recovery |

### 3.2 Typography System
- **Editorial Display / Screen Titles**: Refined serif display proportion (`.serif` design on iOS / `FontFamily.Serif` on Android) with tight tracking (`-0.3pt` to `-0.5pt`) for fashion-house authority.
- **UI Body & Controls**: Native SF Pro (iOS) and Geometric Sans (Android) with generous line height and full Dynamic Type / font-scale support.
- **Technical Metadata**: Monospaced numerals for progress timings, resolution badges, and stage counters.

### 3.3 Signature Interaction: The Atelier Split-Curtain & Precision Loupe
Inside **THE TRY-ON STUDIO (Screen 06)**:
1. **Atelier Split-Curtain**: A hairline vertical divider (`1.5pt`) with a tactile pill thumb allows the user to wipe smoothly between their original photograph and the AI-synthesized garment result at 60–120 FPS, triggering subtle haptic ticks at the `0%`, `50%`, and `100%` positions.
2. **Precision Fabric Loupe**: Pressing and holding on the garment area activates a circular optical loupe (`2.2×` magnification) so users can inspect collar alignment, sleeve drape, and fabric texture without leaving the canvas.

---

## 4. Universal Screen-Size Adaptation & Zero-Overlap Guarantee

To guarantee that **every screen looks balanced and zero UI elements ever overlap, collide, or overflow off-screen across all phone sizes (from 4.7" compact phones to 6.9" flagship phones and foldables)**:

1. **Breakpoint-Driven Adaptive Tokens (`AdaptiveLayout.swift` & `AdaptiveLayout.kt`)**:
   - **Compact (`width < 360pt/dp` or `height < 700pt/dp`)**: Compact horizontal padding (`16pt/dp`), reduced hero canvas ratio (`48%` of viewport height), adaptive 2-column grid with `135pt/dp` minimum card width, compact vertical spacing (`8pt/dp–12pt/dp`).
   - **Standard (`360–411pt/dp` width)**: Balanced padding (`20pt/dp`), `54%` studio canvas height ratio, `156pt/dp` minimum grid item width.
   - **Large / Pro Max (`> 412pt/dp` width)**: Generous editorial padding (`24pt/dp`), `58%` studio canvas height ratio, 2–3 column adaptive grid.
2. **No Hardcoded Fixed Heights on Text-Bearing Containers**:
   - Every card, banner, and sheet uses intrinsic content sizing (`fixedSize(horizontal: false, vertical: true)` in SwiftUI / `wrapContentHeight()` in Compose) combined with `.minimumScaleFactor(0.85)` and sensible `maxLines` + `TextOverflow.Ellipsis`.
3. **Safe-Area & Scrollable Architecture**:
   - Primary screens wrap content in vertical scroll containers (`ScrollView` / `verticalScroll` / `LazyColumn` / `LazyVerticalGrid`) with explicit bottom safe-area clearance (`safeAreaInset(edge: .bottom)` on iOS and `Scaffold` inner `PaddingValues` + `navigationBarsPadding()` on Android) so floating studio controls and bottom navigation bars never obscure content.
4. **Canvas-Bound Gesture Clipping**:
   - All zoom, pan, split-curtain, and loupe gestures in the Try-On Studio are strictly clipped (`clipped()` / `clipToBounds()`) to the studio canvas frame and clamped mathematically (`0.0 ... canvasWidth`), preventing any visual spill outside the frame.

