<h1 align="center">Rihlam</h1>

<p align="center">
  A personal goal tracker for one plan, one week, one day at a time.<br/>
  Set a plan of any length, then track what you do each day, what you prove each week,<br/>
  and who you are becoming across the whole journey.
</p>

<p align="center">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&logoColor=white"/>
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-2026.09-4285F4?logo=jetpackcompose&logoColor=white"/>
  <img alt="minSdk" src="https://img.shields.io/badge/minSdk-23-3DDC84?logo=android&logoColor=white"/>
  <img alt="Offline first" src="https://img.shields.io/badge/data-on%20device-111111"/>
</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/today_screen.jpg">
    <img src="docs/screenshots/goal_screen.jpg" width="100%" alt="Today screen"/>
  </picture>
  &nbsp;&nbsp;
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/week_screen.jpg">
    <img src="docs/screenshots/target_screen.jpg" width="100%" alt="Week screen"/>
  </picture>
  &nbsp;&nbsp;
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/progress-dark.png">
    <img src="docs/screenshots/progress-light.png" width="230" alt="Progress screen"/>
  </picture>
</p>

---

## Why Rihlam

Most goal plans fail because they mix three different time horizons into one messy list. The daily task drowns the long-term direction, and the long-term direction makes the daily task feel pointless.

Rihlam keeps them apart, and connects them:

| Horizon | Question | Where |
|---|---|---|
| **The plan** | Who am I becoming? | **Goal** and **Progress** |
| **The week** | What am I proving? | **Week** |
| **The day** | What am I doing? | **Today** |

The rule that makes it survivable: **not perfect weeks, no zero weeks.** A minimum day still counts, and skipping is allowed.

## Screenshots

**Light**

|                             Today                             | Week | Goal | Progress |
|:-------------------------------------------------------------:|:---:|:---:|:---:|
| <img src="docs/screenshots/progress_screen.png" width="180"/> | <img src="docs/screenshots/week-light.png" width="180"/> | <img src="docs/screenshots/goal-light.png" width="180"/> | <img src="docs/screenshots/progress-light.png" width="180"/> |

**Dark**

|                           Today                            | Week | Goal | Progress |
|:----------------------------------------------------------:|:---:|:---:|:---:|
| <img src="docs/screenshots/today_screen.png" width="180"/> | <img src="docs/screenshots/week-dark.png" width="180"/> | <img src="docs/screenshots/goal-dark.png" width="180"/> | <img src="docs/screenshots/progress-dark.png" width="180"/> |

## Features

**Today**
Daily actions with optional times and **Done / Minimum / Missed** states. A reflection dialog opens automatically once every action is settled. Rest days are a first-class state, not a failure.

**Week**
Commit to a subset of your goals each week, skip what does not fit, and write a specific target for each. Mark targets hit or missed. An unresolved week must be closed before you move on to the next.

**Goal**
Manage a fixed goal set with tiers (Primary, Secondary, Optional). Mark a goal as achieved, and celebrate when all of them are. Edit the plan dates: the start is locked, the end is flexible.

**Progress**
A heatmap of every plan day, with a day-detail sheet on tap. A weekly proof matrix by goal. Stats for full, partial, missed, rest, and empty days.

## Design

- **Black, white, and green.** One solid green accent on clean surfaces, with light and dark themes that follow the system.
- **Doodle wallpaper.** A hand-drawn pattern of small goal-themed icons, drawn in code with Canvas so it recolors itself for light and dark mode.
- **Details.** A squiggle underline under every title, monospace labels for numbers and dates, a custom bottom bar with filled icons for the selected tab, and a confetti and achievement banner when every goal is done.

## Tech stack

| | |
|---|---|
| Language | Kotlin 2.4.21 |
| UI | Jetpack Compose (BOM 2026.09.00) |
| Persistence | Room 3.0.3 (`androidx.room3`), DataStore Preferences |
| Navigation | Navigation 3 |
| Build | AGP 9.4.0 with Gradle version catalog |
| SDK | minSdk 23 · targetSdk 37 |
| Java | 17 |

## Architecture

Unidirectional data flow throughout.

- **Data.** Room and DataStore are the source of truth.
- **State.** ViewModels combine repository Flows into `StateFlow<UiState>`, collected with `collectAsStateWithLifecycle`.
- **UI.** Compose screens are stateless. User events go back to the ViewModel, and state flows down.

Plan configuration is exposed as a reactive Flow. Editing the end date updates the heatmap, week boundaries, and day counters live, with no restart.

### Project structure

```
app/src/main/java/com/fuad/rihlam/
├── MainActivity.kt          Entry point and ViewModel wiring
├── navigation/              Navigation 3 backstack and bottom bar
├── data/
│   ├── local/               Room: entities, DAOs, database
│   └── preferences/         DataStore: plan configuration
├── domain/                  PlanConfig: date math for any range
└── ui/
    ├── theme/               Design tokens (color, type, shape, spacing)
    ├── components/          Shared composables (doodle background, squiggle)
    ├── today/               Today screen
    ├── week/                Week screen
    ├── goal/                Goal screen, confetti, achievement banner
    ├── progress/            Progress screen
    └── setup/               First-run and recovery flows
```

## Getting started

**Requirements:** a recent Android Studio that supports AGP 9.4, and JDK 17.

```bash
git clone https://github.com/<your-username>/rihlam.git
```

Open the folder in Android Studio, let Gradle sync, and run the `app` configuration on a device or emulator (Android 6.0, API 23, or newer).

To build a release APK: **Build → Generate Signed App Bundle / APK**.

## Privacy

All data stays on your device. There is no account, no analytics, and no network access.

## Roadmap

- [ ] Daily reminders for the morning plan
- [ ] Export and backup of your data
- [ ] Home-screen widget for today's actions
- [ ] Weekly review summary

## Author

Built by **[Your Name]**. Questions and feedback are welcome through [issues](../../issues).
