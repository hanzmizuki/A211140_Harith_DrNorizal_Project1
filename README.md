<p align="center">
  <img src="docs/logo.jpg" width="110" alt="AquaFlow logo">
</p>

<h1 align="center">AquaFlow</h1>
<p align="center"><b>A water usage and billing companion for Malaysian households</b></p>

<p align="center">
  TM2213 Mobile Programming · Project 1<br>
  Harith (A211140) · Instructor: Dr Norizal
</p>

---

## About

AquaFlow helps a household keep track of its water: how much it uses each day and month, what it owes on its water bills, and how it can earn rewards for saving water.

Project 1 turns the single-screen layouts from Labs 1–3 into a **multi-screen Jetpack Compose app** (Lab 4). It uses **Navigation Compose** to move between screens and one shared **ViewModel** to hold the app's state. All screens read the same state, so a change on one screen shows up on the others. For example, logging usage on the Usage screen updates the summary on Home.

## SDG theme

**SDG 6: Clean Water and Sanitation.** Target 6.4 aims to substantially increase water-use efficiency.

Most households only see their water usage once a month, when the bill arrives, and by then it is too late to change anything. AquaFlow makes usage visible every day:

- a **daily budget** worked out from a monthly goal
- **progress bars** that change as you log usage
- **reward points** for good habits, such as logging usage and paying bills on time

## Screenshots

Home · Water Usage · My Bills · Bill Details · AquaRewardS · My Profile

![AquaFlow screens](docs/screens.png)

## Features

### Screens (6)

| # | Screen | What it does |
|---|---|---|
| 1 | **Home** | Greeting with the user's name, verified/unverified chip, points, an expandable account card with the outstanding amount, a usage summary for the month, and a rewards banner |
| 2 | **Water Usage** | Log today's litres (input validation), today and month totals, litres left for today, a daily budget and monthly progress bars, days left, an editable monthly goal, and **share a usage summary** through an Android share `Intent` |
| 3 | **My Bills** | Outstanding balance and bill history, with Paid/Unpaid badges |
| 4 | **Bill Details** | Full breakdown of one bill (account, meter, litres, due date) and a **Pay** button. The bill id is passed through the navigation route |
| 5 | **AquaRewardS** | Join the programme, see your points, ways to earn points, and redeem rewards (the button is disabled when you don't have enough points) |
| 6 | **My Profile** | Edit name, email and address, with validation (name required, valid email format). Saving an email marks the account as verified |

### What each lab added

| Lab | Concept | Where it shows in AquaFlow |
|---|---|---|
| Lab 1–2 | Compose layout and interaction | Cards, rows and columns, buttons, text fields, state with `remember` |
| Lab 3 | Material Design 3 | Custom colour scheme, typography scale (`Type.kt`), rounded shapes (`Shape.kt`), Elevated/Outlined cards, an expand/collapse animation on the account card |
| Lab 4 | Navigation + ViewModel | `NavHost` with 6 routes, a top app bar with Up button, a floating bottom navigation bar, route arguments (`BillDetail/{billId}`), a shared `AquaFlowViewModel` exposing `StateFlow<AquaFlowUiState>`, and a share `Intent` |

### Architecture

- **One source of truth:** `AquaFlowViewModel` holds a single `AquaFlowUiState` (profile, usage, goal, points, membership, bills) in a `MutableStateFlow`. Screens collect it and send events back as functions: `addUsage`, `setGoal`, `updateProfile`, `payBill`, `joinRewards`, `redeem`.
- **Calculated values:** progress, percent used and outstanding total are computed properties on the state, not stored separately.
- **Points rules:** logging usage gives +5 points and paying a bill gives +10, but only after joining AquaRewardS.
- **Stateless screens:** each screen receives state and lambdas as parameters, which keeps it easy to preview and test.

## Tech stack

| Area | Library / version |
|---|---|
| Language | Kotlin 2.2.10 |
| UI | Jetpack Compose (BoM 2026.02.01), Material 3 |
| Navigation | Navigation Compose 2.9.8 |
| State | ViewModel + StateFlow (lifecycle-viewmodel-compose) |
| Build | AGP 9.4.1, compileSdk / targetSdk 37, minSdk 24 |

## Project structure

```
app/src/main/java/com/example/a211140_harith_drnorizal_project1/
├── MainActivity.kt            Sets the theme and starts AquaFlowApp
├── AquaFlowScreen.kt          Routes (enum), NavHost, top bar, bottom nav, share Intent
├── data/
│   ├── AquaFlowUiState.kt     UI state, UserProfile, Bill, Reward, email validation
│   └── DataSource.kt          Sample profile, bills, rewards, point rules
└── ui/
    ├── AquaFlowViewModel.kt   All state changes
    ├── HomeScreen.kt
    ├── UsageScreen.kt
    ├── BillsScreen.kt         Bills + Bill Details
    ├── RewardsScreen.kt
    ├── ProfileScreen.kt
    ├── components/            Shared composables (top bar, chips, progress bar, ...)
    └── theme/                 Colours, typography, shapes
```

## Setup

### Requirements

- Android Studio (recent stable version, with AGP 9.4 support) and JDK 17 or newer
- An emulator or phone running Android 7.0 (API 24) or newer

### Steps

1. Clone the repository:
   ```bash
   git clone https://github.com/hanzmizuki/A211140_Harith_DrNorizal_Project1.git
   ```
2. Open the folder in Android Studio and wait for Gradle sync to finish.
3. Select an emulator or connected phone and press **Run ▶** (`app` configuration).

No API keys or extra setup are needed. All data is sample data held in the ViewModel, so it resets when the app is closed. Saving data permanently on the phone with Room comes in Project 2.

## What comes next

Project 2 continues this app ([A211140_Harith_DrNorizal_Project2](https://github.com/hanzmizuki/A211140_Harith_DrNorizal_Project2)). It adds Room, Firebase Firestore, a REST API, and the camera and GPS sensors.

## Acknowledgements

- Built on the Android Basics with Compose codelabs used in the TM2213 labs.
- AI assistance (Claude) was used for UI design ideas, debugging and code review. All code was reviewed and is understood by the author.
