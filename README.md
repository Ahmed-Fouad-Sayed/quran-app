# My Quran App 📖

A minimalistic, interactive Android app that displays daily Quran readings with aggregated tafsir interpretations, built following Islamic design principles and SOLID architecture.

## ✨ Features

- **Daily Reading**: 20 verses displayed each day with rotating algorithm
- **Aggregated Tafsirs**: Multiple interpretations from renowned scholars (Ibn Kathir, Al-Jalalayn, etc.)
- **Islamic Design**: Beautiful UI with traditional manuscript aesthetics
- **Bookmarking**: Save verses and tafsir snippets for later reference
- **Highlighting**: Mark important parts of verses or tafsirs
- **Navigation**: Previous/Next day navigation with smooth transitions
- **Search**: Full-text search through verses and tafsirs
- **RTL Support**: Proper Arabic text rendering

## 🏛️ Architecture

This app follows **SOLID principles** with clean architecture:

- **Domain Layer**: Business logic, entities, and use cases
- **Data Layer**: Repository pattern with Room database
- **Presentation Layer**: MVVM with Jetpack Compose
- **Dependency Injection**: Hilt for modular design

## 🎨 Design System

**Islamic-inspired color palette:**
- Primary: Islamic Gold (#D4AF37)
- Secondary: Deep Blue (#1E3A8A)
- Backgrounds: Warm whites and soft gradients
- Cards: Geometric patterns with golden accents

## 📊 Data Source

- **Real Data**: 218,530 rows from parquet dataset converted to SQLite
- **88,588 unique verses** from the Holy Quran
- **79 tafsir sources** including classical and contemporary interpretations
- Database size: 1.4GB embedded in app assets

## 🚀 Getting Started

### Prerequisites

- **Android Studio** Arctic Fox or later
- **JDK 11** or higher
- **Android SDK** API level 26 (Android 8.0) or higher

### Building the App

1. **Open in Android Studio:**
   ```bash
   # Open Android Studio and select "Open an Existing Project"
   # Navigate to: /Users/ahmedfouad/AndroidStudioProjects/my_quran_app
   ```

2. **Sync Project:**
   - Android Studio will automatically sync Gradle dependencies
   - Wait for sync to complete

3. **Build & Run:**
   - Click the "Run" button or press `Ctrl+R` (Cmd+R on Mac)
   - Select your device/emulator

### Alternative Build (Command Line)

If you have Android SDK and Gradle installed:

```bash
# Navigate to project directory
cd /Users/ahmedfouad/AndroidStudioProjects/my_quran_app

# Build debug APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug
```

## 📱 App Structure

```
app/src/main/java/com/ahmedfouad/myquranapp/
├── data/
│   ├── local/          # Room database entities, DAOs
│   └── repository/     # Repository implementations
├── domain/
│   ├── model/          # Business entities
│   ├── repository/     # Repository interfaces
│   └── usecase/        # Business use cases
├── presentation/
│   ├── components/     # Reusable UI components
│   ├── screens/        # App screens
│   ├── theme/          # Material Design theme
│   └── viewmodel/      # ViewModels
└── di/                 # Dependency injection modules
```

## 🔧 Key Dependencies

- **Jetpack Compose**: Modern Android UI toolkit
- **Room**: SQLite object mapping library
- **Hilt**: Dependency injection
- **Kotlin Coroutines**: Asynchronous programming
- **Navigation Component**: Screen navigation
- **Material Design 3**: UI components

## 📈 Features Implemented

- ✅ Project setup with Kotlin & Jetpack Compose
- ✅ Real data integration from parquet dataset
- ✅ SOLID architecture with clean separation
- ✅ Domain models with defensive programming
- ✅ Repository pattern implementation
- ✅ Islamic-inspired design system
- ✅ Daily reading screen with Arabic text
- ✅ Aggregated tafsir interpretations
- ✅ Navigation system (previous/next days)
- ✅ Highlighting functionality
- ✅ Bookmark system
- ✅ Daily reading algorithm

## 🎯 Future Enhancements

- [ ] Unit tests (>80% coverage target)
- [ ] Search functionality enhancement
- [ ] Custom Arabic fonts integration
- [ ] Audio recitation support
- [ ] Prayer times integration
- [ ] Offline synchronization
- [ ] Multiple language support

## 🤝 Development Guidelines

- Follow **SOLID principles**
- Use **interface segregation**
- Implement **defensive programming** with validation
- Prefer **composition over inheritance**
- Document public APIs with **JSDoc format**
- Use **meaningful variable names**

## 📄 License

This project is created for educational purposes following Islamic teachings and values.

## 🙏 Acknowledgments

- Quran text and tafsir data from authentic Islamic sources
- Islamic geometric patterns inspiration from traditional manuscripts
- Material Design 3 for modern UI components

---

**"And We have indeed made the Quran easy to understand and remember"** - Quran 54:17
