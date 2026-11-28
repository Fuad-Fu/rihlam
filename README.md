<h1 align="center">Rihlam</h1>

<p align="center">
  A personal goal tracker app. Set a plan of any length, then track what you're doing each day, what you're proving each week, and what you're achieving over the whole journey.
</p>

<p align="center">
  <img alt="minSdk" src="https://img.shields.io/badge/Android-6.0%2B-0A0A0A?style=for-the-badge&logo=android&logoColor=34D17A"/>
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.4.21-0A0A0A?style=for-the-badge&logo=kotlin&logoColor=34D17A"/>
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-2026.09-0A0A0A?style=for-the-badge&logo=jetpackcompose&logoColor=34D17A"/>
  <img alt="Room" src="https://img.shields.io/badge/Room-3.0.3-0A0A0A?style=for-the-badge&logo=sqlite&logoColor=34D17A"/>
</p>

<p align="center">
  <img src="docs/screenshots/goal_screen.jpg" width="230" alt="Goal screen"/>
    &nbsp;
  <img src="docs/screenshots/week_screen.jpg" width="230" alt="Week screen"/>
   &nbsp;
  <img src="docs/screenshots/today_screen.jpg" width="230" alt="Today screen"/>
</p>

---

## Why Rihlam

Goals don’t get achieved by occasional sprints. They’re the result of steps taken consistently.

Most goal trackers force you to choose between two incomplete views: a daily to-do list that slowly forgets where you’re heading, or a big-picture vision that feels inspiring but leaves you lost on ordinary days.

Rihlam keeps them in view, so the next step always has a reason.

- **The destination.** Your goals.
- **The stretch.** The piece of road you will cover next, with specific targets you can keep or miss.
- **The step.** The one thing you do today.


## How it works

**Today**
Daily actions with optional times and **Done / Minimum / Missed** states. A reflection dialog opens automatically once every action is settled. Rest days are a first-class state, not a failure.

**Week**
Commit to a subset of your goals each week, skip what does not fit, and write a specific target for each. Mark targets hit or missed. An unresolved week must be closed before you move on to the next.

**Goal**
Manage a fixed goal set with tiers (Primary, Secondary, Optional). Mark a goal as achieved, and celebrate when all of them are. Edit the plan dates: the start is locked, the end is flexible.

**Progress**
A heatmap of every plan day, with a day-detail sheet on tap. A weekly proof matrix by goal. Stats for full, partial, missed, rest, and empty days.

## Tech stack

| | |
|---|---|
| Language | Kotlin 2.4.21 |
| UI | Jetpack Compose (BOM 2026.09.00) |
| Persistence | Room 3.0.3 (`androidx.room3`), DataStore Preferences |
| Navigation | Navigation 3 |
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

## Privacy

All data stays on your device. There is no account, no analytics, and no network access.
