# FinTrack Android App

Personal Finance Management & Investment Tracking Platform

## Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK 34

## Setup

### 1. Clone & Open

Open this project in Android Studio.

### 2. Configure Supabase

Add your Supabase credentials to `local.properties`:

```properties
SUPABASE_URL=https://your-project.supabase.co
SUPABASE_ANON_KEY=your-anon-key
```

### 3. Run

Click "Run" or use `./gradlew assembleDebug`

## Project Structure

```
app/src/main/java/com/fintrack/
├── data/              # Data layer
│   ├── local/         # Room database
│   ├── remote/        # Supabase API
│   └── repository/    # Repository implementations
├── domain/            # Domain layer
│   ├── model/         # Data classes
│   └── usecase/       # Business logic
├── presentation/      # UI layer
│   ├── auth/          # Login, Signup
│   ├── home/          # Dashboard
│   ├── transactions/  # Transaction list & add
│   ├── budget/        # Budget management
│   ├── investments/   # Portfolio tracking
│   ├── components/    # Reusable UI components
│   └── theme/         # Colors, typography
└── di/               # Hilt modules
```

## Features (In Progress)

- [x] Project setup with Compose & Hilt
- [x] Supabase authentication
- [x] Home dashboard UI
- [x] Transaction management UI
- [x] Budget tracking UI
- [x] Investment portfolio UI
- [ ] Data persistence with Room
- [ ] Real Supabase integration
- [ ] Charts with Vico
- [ ] Receipt photo upload
- [ ] Push notifications

## Tech Stack

- **UI**: Jetpack Compose + Material 3
- **Architecture**: MVVM + Clean Architecture
- **DI**: Hilt
- **Backend**: Supabase (PostgreSQL + Auth + Storage)
- **Local DB**: Room
- **Networking**: Ktor
- **Charts**: Vico
