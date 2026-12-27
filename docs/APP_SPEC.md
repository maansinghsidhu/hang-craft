# HangCraft (`hang-craft`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #20 of 150 (Wave 1 · Position #20/30)
- **Package ID:** `com.northfield.hangcraft`
- **Google Play Title (`<= 30` chars):** `HangCraft: Gallery Wall Ruler`
- **Cluster & Pillar:** `B5` — CameraX Optical Rulers, Spatial Layout, Diagram OCR & Assistive Vision (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **90/100**
- **Firebase Blaze Project:** `fleet-02-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `hang-craft-4zbae`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `hang-craft`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Preview framed art to scale on your wall and get exact nail-hook coordinates from the floor and trim.
- **Competitor Gap Verified:** Existing wall-art preview apps cause frames to float off textured walls, lock standard multi-frame grid templates behind expensive subscriptions, and omit exact nail-hook offset math from D-rings or sawtooth hangers.
- **Primary ASO Keyword:** `gallery wall layout planner`
- **Secondary ASO Keywords:** `picture hanging calculator`, `wall art frame preview`, `nail hook height measurer`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Spatial Pan/Zoom Canvas Studio**
- **Design Archetype:** Museum Curatorial Studio
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#FAF8F5` · Dark Surface: `#171615`
  - Primary Accent: `#B45309` · Secondary Accent: `#4D7C0F`
- **Typography Pairing:** Instrument Serif (editorial headings) + Plus Jakarta Sans (controls) + JetBrains Mono (nail X/Y offsets) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Multi-Frame Gap and Museum 57-Inch Eye-Level Centerline Canvas with Hardware D-Ring Offset Slider
- **Native Android Superpower:** Android Photo Picker Zero-Permission Art Import and Share-Target Framing from Gallery Apps
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Deterministic 2D wall-projection and hanging coordinate solver computing floor-to-nail Y, left-edge-to-nail X, sawtooth/wire-sag/D-ring drop offsets, uniform inter-frame gap distribution, and staircase rake-angle progression.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline live CameraX wall preview calibrated via standard light-switch or letter-paper reference with zero ads
- Single-wall multi-frame layout planner with museum 57-inch eye-level centerline and uniform gap lock
- Exact nail-hole X/Y coordinates factoring wire sag, sawtooth, or dual D-ring offsets
- Plain-text and annotated PNG wall-template measurement share

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`hangcraft_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`hangcraft_pro_yearly`): `$29.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`hangcraft_pro_lifetime`): `$49.99`
- **Pro Features:**
- Gemini 2.5 Flash wall-style and lighting curator recommending frame mat widths, spacing ratios, and balanced salon layouts from a room photo
- Multi-room cloud backup and client project sync via Firebase Auth and Cloud Firestore
- Printable 1:1 tiled PDF drilling-template and interior-designer client spec sheet
- Unlimited saved room walls, asymmetric salon-cluster presets, and staircase rake-wall templates
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal Gemini 2.5 Flash room-wall photo critique that reads sofa/furniture width, wall color, and daylight direction to output structured frame arrangement coordinates and mat proportions.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`users/{uid}/wall_projects`, `users/{uid}/frame_inventory`, `users/{uid}/room_presets`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-wall-reference-calibrate.yaml`
- `.maestro/02-multi-frame-gap-nail-coords.yaml`
- `.maestro/03-pro-salon-template-pdf.yaml`
