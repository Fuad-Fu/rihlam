# Rihlam

*A personal practice, day by day.*

A personal goal tracker for any range - a month, a season, a year built around three horizons kept separate:

**who you're becoming · what you're proving this week · what you're doing today.**

Minimum counts. Skips are honorable. Rest is a choice. Proof locks once begun.

## Stack

| Component | Version | Why this version |
|---|---|---|
| Android Studio | Quail 3 (2026.1.3) | Current stable |
| AGP | 9.4.0 | Compose 1.12 requires ≥ 9.1.1 |
| Kotlin | 2.4.21 | Current stable |
| KSP | 2.3.12 | Decoupled from Kotlin versioning |
| Compose BOM | 2026.09.00 | Resolves Compose UI 1.12.1 |
| compileSdk / targetSdk | 37 | Compose 1.12 floor |
| minSdk | 23 | Hilt 2.60 floor |
| Room | 3.0.3 (`androidx.room3`) | **Not** `androidx.room` — different artifact |
| Hilt | 2.60.1 | AGP 9 + KSP only |
| Navigation Compose | 2.10.2 | Type-safe routes |
| core-splashscreen | 1.2.0 | Backports splash to API 23 |
| Java toolchain | 17 | Hilt + Compose requirement |
