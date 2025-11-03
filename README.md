# Spello - Android Word Game App

A clean Android app built with Kotlin using MVVM architecture pattern.

## Project Structure

```
app/src/main/java/com/example/spellowordgame/
├── ui/                    # Activities, Fragments, Adapters
│   └── SplashActivity.kt
├── viewmodel/            # ViewModels
│   ├── BaseViewModel.kt
│   ├── SplashViewModel.kt
│   └── MainViewModel.kt
├── data/                 # API services, models, repositories
│   ├── api/
│   │   └── ApiService.kt
│   ├── models/
│   │   └── BaseResponse.kt
│   └── repository/
│       └── BaseRepository.kt
├── utils/               # Helper classes, constants
│   └── Constants.kt
└── MainActivity.kt
```

## Features

- ✅ **MVVM Architecture** with ViewModel and LiveData
- ✅ **Splash Screen** with app branding
- ✅ **Material Design 3** components
- ✅ **Jetpack Compose** UI framework
- ✅ **Retrofit** for networking
- ✅ **Gson** for JSON parsing
- ✅ **Kotlin Coroutines** for asynchronous operations
- ✅ **Minimum SDK 23+** support

## Dependencies

- **Architecture Components**: ViewModel, LiveData
- **Networking**: Retrofit, Gson
- **Async Operations**: Kotlin Coroutines
- **UI**: Jetpack Compose, Material Design 3
- **Testing**: JUnit, Espresso

## Getting Started

1. Open the project in Android Studio
2. Sync the project with Gradle files
3. Run the app on an emulator or device

The app will start with a splash screen showing "Spello" and then navigate to the main screen.

## Architecture

The app follows the MVVM (Model-View-ViewModel) pattern:

- **Model**: Data layer with repositories and API services
- **View**: UI components (Activities, Fragments, Composables)
- **ViewModel**: Business logic and data management

## Ready for Development

This is a clean app shell ready for feature implementation. The foundation includes:

- Proper folder structure
- Base classes for ViewModels and Repositories
- API service setup
- Constants and utilities
- MVVM pattern implementation
