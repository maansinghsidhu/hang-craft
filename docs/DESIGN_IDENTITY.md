# HangCraft — Design Identity (`com.northfield.hangcraft`)

## 1. Aesthetic Archetype: Museum Curatorial Studio
HangCraft is designed as an archival gallery curation and architectural hanging instrument — warm museum linen and gallery chalk surfaces paired with precision drafting hairlines, burnt terracotta hardware markers, and laser-line sage eye-level guides. Never a generic SaaS dashboard or bottom-tab boilerplate.

## 2. Navigation Paradigm: Spatial Pan/Zoom Canvas Studio
- **Zero-Login Cold Start:** Launches directly into the full-bleed **Spatial Pan/Zoom Canvas Studio** with an active sample gallery wall (modifiable immediately) so first-time users get instant hanging coordinates in under 3 seconds.
- **Floating Curatorial Studio Bar (Top):** Project/wall switcher pill, live wall dimensions & `57"` museum centerline readout (`tnum`), Gemini Wall Curator button, and Settings/Sync/Pro button.
- **Infinite Pan & Pinch-Zoom Wall Canvas (Center):** Interactive 2D wall viewport supporting pinch-zoom (`0.5x`–`3.0x`), pan, zoom-to-fit reset, direct frame tap/drag repositioning, live uniform inter-frame gap badges, 57-inch eye-level laser centerline, optional staircase rake line, hardware nail/hook crosshairs, and optional live CameraX reference overlay.
- **Floating Curatorial Tool Dock (Bottom):** Context-aware studio modes (`Wall`, `Frames`, `Hardware`, `Nails`, `Export`) opening compact floating inspector sheets while keeping the interactive wall canvas visible above.

## 3. Verified Light & Dark Color System (`>= 4.5:1` WCAG AA Contrast)
- **Light Mode (Archival Gallery Linen):**
  - `Background` / `Surface`: `#FAF8F5` (Warm Gallery Chalk)
  - `SurfaceContainerLow`: `#F3EFE9` · `SurfaceContainer`: `#ECE6DD` · `SurfaceContainerHigh`: `#E2DBD0`
  - `OnSurface`: `#1C1917` (Archival Charcoal, `~17:1` on `#FAF8F5`)
  - `OnSurfaceVariant`: `#57534E` (Warm Slate, `~7.5:1` on `#FAF8F5`)
  - `Primary`: `#B45309` (Burnished Ochre — `4.74:1` on `#FAF8F5`, `5.03:1` with `#FFFFFF` `OnPrimary`)
  - `PrimaryContainer`: `#FEF3C7` · `OnPrimaryContainer`: `#451A03`
  - `Secondary`: `#4D7C0F` (Curatorial Laser Sage — `4.72:1` on `#FAF8F5`, `5.00:1` with `#FFFFFF` `OnSecondary`)
  - `SecondaryContainer`: `#ECFCCB` · `OnSecondaryContainer`: `#1A2E05`
  - `Error`: `#B91C1C` · `OnError`: `#FFFFFF`
- **Dark Mode (Gallery Evening Slate):**
  - `Background` / `Surface`: `#171615` (Gallery Evening Charcoal)
  - `SurfaceContainerLow`: `#1F1D1B` · `SurfaceContainer`: `#272522` · `SurfaceContainerHigh`: `#312E2A`
  - `OnSurface`: `#F5F2ED` (`~16:1` on `#171615`)
  - `OnSurfaceVariant`: `#B8B2A8` (`~8.4:1` on `#171615`)
  - `Primary`: `#F59E0B` (Luminous Amber — `8.4:1` on `#171615`) · `OnPrimary`: `#1C1202`
  - `PrimaryContainer`: `#5A2D06` · `OnPrimaryContainer`: `#FDE68A`
  - `Secondary`: `#A3E635` (Laser Chartreuse — `12.4:1` on `#171615`) · `OnSecondary`: `#132203`
  - `SecondaryContainer`: `#2B4608` · `OnSecondaryContainer`: `#D9F99D`
  - `Error`: `#F87171` · `OnError`: `#450A0A`
- **Dynamic Color:** Supported as an optional toggle in Settings (default `false` so HangCraft's curatorial studio identity remains signature out-of-the-box).

## 4. Typography Pairing
- **Editorial Display Headings (`Display`, `HeadlineLarge`):** `Instrument Serif` (`res/font/instrument_serif_regular.ttf`, `instrument_serif_italic.ttf`)
- **UI Controls & Studio Copy (`Title`, `Body`, `Label`):** `Plus Jakarta Sans` (`res/font/plus_jakarta_sans_variable.ttf` with weight variation `400/500/600/700`)
- **Precision Nail X/Y Offsets & Dimensions (`Mono`):** `JetBrains Mono` (`res/font/jetbrains_mono_variable.ttf` with `fontFeatureSettings = "tnum"` on every coordinate, gap readout, and ruler metric).
- **Accessibility:** Full `1.5x` `fontScale` resilience with scroll/wrap-safe layouts and minimum `48.dp` touch targets.

## 5. Signature Custom Compose Canvas & Motion
- **Interactive Multi-Frame Gap and Museum 57-Inch Eye-Level Centerline Canvas with Hardware D-Ring Offset Slider:**
  - Dragging frames snaps cleanly to the 57" centerline or staircase rake angle with `HapticFeedbackType.TextHandleMove` ticks.
  - Adjusting the Hardware D-Ring / Wire-Sag Offset Slider animates the exact nail crosshair drop inside the frame silhouette in real time and updates floor-to-nail `Y` and left-edge-to-nail `X` coordinates with `AnimatedContent`.

## 6. Native Android Superpowers
1. **Android Photo Picker Zero-Permission Art Import:** Import artwork photos directly into any frame or room photos into the AI Curator with zero storage permissions.
2. **Share-Target Framing (`ACTION_SEND` / `ACTION_SEND_MULTIPLE`):** Share any image from Google Photos, Gallery, or Files directly to HangCraft to create a framed piece on the wall canvas immediately.
3. **Jetpack Glance Home Screen Widget (`HangCraftWidget`):** Shows the active gallery wall name, frame count, and next floor-to-nail coordinate right on the home screen.
4. **App Shortcuts (`shortcuts.xml`):** Quick-launch actions for New Gallery Wall and Live Wall Calibrator.
