# Spendly

Android personal finance tracker focused on expense clarity, category-based insights, and fast day-to-day money management.

## Overview

Spendly is a native Android app built to help users track spending habits with minimal friction. It combines a modern Jetpack Compose UI with local persistence and navigation architecture to create a smooth, scalable mobile experience.

The project demonstrates app engineering fundamentals for production-grade Android products: clean screen flow, structured data storage, and maintainable UI/state management.

## Key Capabilities

- Add, edit, and organize expense records quickly.
- Category-based spending breakdown for better budgeting decisions.
- Local-first persistence using Room for reliable offline usage.
- Compose-driven responsive UI with Material 3 design system.
- Navigation Compose-based multi-screen flow.

## Technology Stack

- Language: Kotlin
- UI: Jetpack Compose + Material 3
- SDK: Android SDK 36 (min SDK 24)
- Build: Gradle Kotlin DSL
- Local Database: Room (runtime, ktx, compiler via KSP)
- Navigation: Navigation Compose
- Testing: JUnit + AndroidX test stack

## Architecture

Spendly follows a layered Android architecture with clear boundaries between:

- UI layer (Compose screens and state handling)
- Domain/business logic layer
- Data layer (Room entities, DAO, repository patterns)

Design goals:

- maintainability and testability
- predictable state updates
- fast UI rendering and smooth interactions

## Project Structure

```
Spendly/
|- app/
|  |- src/main/
|  |- build.gradle.kts
|- gradle/
|- build.gradle.kts
|- settings.gradle.kts
|- README.md
```

## Getting Started

### Prerequisites

- Android Studio (latest stable)
- JDK 11+

### Setup

1. Clone the repository.
2. Open in Android Studio.
3. Sync Gradle dependencies.
4. Run on emulator or Android device.

## Build and Run

```bash
./gradlew assembleDebug
./gradlew installDebug
```

On Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat installDebug
```

## Why This Project Stands Out

- Solves a universal, high-frequency user problem on mobile.
- Demonstrates practical use of Room + Compose + Navigation.
- Built with clean foundations for analytics, cloud sync, and future feature expansion.

## Author

Krishna Choudhary

## Repository

https://github.com/Byte-Maste/Spendly

## Shipped APK (Free Download)

https://github.com/Byte-Maste/Spendly/releases/tag/app-demo-v1.0.0
