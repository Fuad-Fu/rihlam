# Rihlam

A personal goal tracker app. Set a plan of any length, then track what you're doing each day, what you're proving each week, and who you're becoming across the whole journey.

## Features

**Today** - Daily actions with optional times and Done / Minimum / Missed states. A reflection dialog opens automatically when all actions are settled. Rest days are supported as a first-class state.

**Week** - Commit to a subset of goals each week, skip what doesn't fit, write a specific target for each. Mark targets hit or missed. Unresolved weeks must be closed before advancing to the next.

**Goal** - Manage the fixed goal set. Assign tiers (Primary / Secondary / Optional). Mark a goal as achieved. Edit plan dates — start locked, end flexible.

**Progress** - Heatmap of every plan day with a day-detail sheet on tap. Weekly proof matrix by goal. Stats for full, partial, missed, rest, and empty days.

## Tech Stack

| | |
|---|---|
| Language | Kotlin 2.4.21 |
| UI | Jetpack Compose (BOM 2026.09.00) |
| Persistence | Room 3.0.3 (`androidx.room3`), DataStore Preferences |
| Navigation | Navigation 3 |
| Build | AGP 9.4.0 with Gradle version catalog |
| SDK | minSdk 23 · targetSdk 37 |
| Java | 17 |

## Project Structure

```
app/src/main/java/com/fuad/rihlam/
├── MainActivity.kt          Entry point and ViewModel wiring
├── navigation/              Navigation 3 backstack and bottom bar
├── data/
│   ├── local/               Room: entities, DAOs, database
│   └── preferences/         DataStore: plan configuration
├── domain/                  PlanConfig — date math for any range
└── ui/
    ├── theme/               Design tokens (color, type, shape, spacing)
    ├── components/          Shared composables
    ├── today/               Today screen
    ├── week/                Week screen
    ├── goal/                Goal screen
    ├── progress/            Progress screen
    └── setup/               First-run and recovery flows
```

## Architecture

Unidirectional data flow throughout.

- **Data.** Room and DataStore are the source of truth.
- **State.** ViewModels combine repository Flows into `StateFlow<UiState>`, collected via `collectAsStateWithLifecycle`.
- **UI.** Compose screens are stateless. User events go back to the ViewModel; state flows down.

Plan configuration is exposed as a reactive Flow. Editing the end date updates the heatmap, week boundaries, and day counters live — no restart.

