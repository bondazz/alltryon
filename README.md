# TRYON — Native AI Virtual Try-On Platform (`iOS` + `Android` + `AI Backend`)

> **Design Philosophy:** *Quiet Luxury × Apple-Level Precision × Contemporary Fashion Editorial*  
> *"Fashion meets technology, but the technology disappears."*

---

## Repository Structure

```
TryOn/
├── ios/                         # Fully Native iOS Application (Swift 6, SwiftUI, AVFoundation, Vision, Keychain)
├── android/                     # Fully Native Android Application (Kotlin, Jetpack Compose, Coroutines/Flow, CameraX, Keystore)
├── backend/                     # Modular AI Virtual Try-On & Editorial Catalog Service (FastAPI, Pluggable VTON Pipeline)
└── docs/                        # Product Architecture, Design System, OpenAPI 3.1 Contract & QA Strategy
    ├── PRODUCT_ARCHITECTURE_AND_DESIGN_SYSTEM.md
    ├── OPENAPI_CONTRACT.yaml
    └── PERFORMANCE_AND_QA_STRATEGY.md
```

---

## Key Highlights

1. **Two Genuine Native Applications (`/ios` & `/android`)**:
   - **Zero cross-platform frameworks** (No Flutter, React Native, Expo, or WebViews).
   - **iOS**: Built with Swift 6, SwiftUI, `async/await`, `AVFoundation` camera capture, Apple `Vision` (`VNDetectHumanBodyPoseRequest`) framing validation, and `Security` Keychain storage.
   - **Android**: Built with Kotlin, Jetpack Compose, Coroutines/`StateFlow`, `CameraX` live framing, and Android `Keystore` encrypted session storage.
2. **Universal Screen-Size Adaptation (Zero Overlap / Zero Overflow)**:
   - Engineered with dedicated responsive layout engines (`AdaptiveLayout.swift` on iOS and `AdaptiveLayout.kt` on Android) supporting all phone screen sizes from **4.7" compact displays** (`320–375pt/dp`) to **6.1" standard**, **6.9" Pro Max / Ultra flagships**, and **foldables**, with safe-area insets, dynamic canvas aspect clamping, and scrollable containers so no element ever overlaps or overflows off-screen.
3. **The Signature Experience — THE TRY-ON STUDIO**:
   - Features the original **Atelier Split-Curtain & Precision Loupe** interaction: wipe effortlessly between the original photo and the AI-synthesized outfit at 60–120 FPS, press-and-hold to inspect fabric weave/drape with an optical loupe, and pinch-to-zoom smoothly.
4. **4-Language Native Localization (`AZ`, `EN`, `TR`, `RU`)**:
   - Complete support for **Azerbaijani (`az`)**, **English (`en`)**, **Turkish (`tr`)**, and **Russian (`ru`)** with live in-app switching and zero hardcoded UI strings.
5. **Modular, Honest AI Virtual Try-On Pipeline (`/backend`)**:
   - Provider-independent architecture supporting cloud diffusion VTON models (`Replicate IDM-VTON`, `Fal.ai Fashn`) and a transparent local Computer Vision studio composition contract (`local_cv_preview_contract`) with explicit stage progression (`Pose Detection` → `Body Segmentation` → `Garment Alignment` → `Synthesis` → `Quality Validation`).

