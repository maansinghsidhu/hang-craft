# HangCraft (`com.northfield.hangcraft`)

HangCraft is an offline-first professional gallery wall layout studio and precision nail coordinate calculator for Android, engineered for zero-marketing organic downloads.

## Architecture & Features

- **Spatial Pan/Zoom Canvas Studio**: Built with Jetpack Compose graphics and multi-touch gesture detectors, allowing users to arrange framed art with pixel-perfect precision on customizable wall dimensions.
- **Museum 57-Inch Eye-Level Centerline Rule**: Automatically calculates optimal hanging heights based on professional gallery standards (57 inches / 145 cm from floor to frame centerline).
- **Hardware Nail Coordinate Engine**: Precise offset mathematical models for sawtooth hangers, wire hangars, D-ring brackets, and dual-point cleats. Instantly outputs exact nail X/Y coordinates relative to wall top-left or floor reference.
- **Camera Wall Calibration**: Uses CameraX and reference measurement objects (credit card, tape measure, or AR markers) to calibrate exact wall scale ratios.
- **Gemini 2.5 Flash Wall Curator Pro**: On-device / cloud AI layout suggestions and frame color palette harmony recommendations.
- **1:1 Drilling PDF Blueprint Export**: Generates printable full-scale drilling templates that can be taped directly to the wall.
- **Play Billing v8 Pro Tier & Optional Firebase Cloud Sync**: Supports both local offline storage via Room and optional secure tenant synchronization via Firebase Firestore (`maani-apps`).

## Dual Flavors
- `foss`: 100% open-source, zero analytics, zero trackers, zero proprietary SDKs.
- `play`: Includes Google Credential Manager OAuth, Firebase Auth, and Play Billing support.

## Privacy Policy
[Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hang-craft)

## License
Apache License 2.0 - Copyright 2026 Northfield Software LTD
