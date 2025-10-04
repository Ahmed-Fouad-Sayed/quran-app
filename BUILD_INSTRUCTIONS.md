# Build Instructions 🛠️

## Quick Start (Recommended)

### Option 1: Android Studio (Easiest)

1. **Open Android Studio**
2. **File → Open** and select this project directory
3. **Wait for Gradle sync** (automatic)
4. **Click Run** button (green play icon) or press `Cmd+R`

That's it! The app will build and install on your device/emulator.

## Troubleshooting Build Issues

### Issue 1: Kotlin KAPT Plugin Error
**Fixed!** ✅ We've corrected the Gradle plugin configuration.

### Issue 2: Missing Dependencies
If you see missing dependencies:
1. **File → Sync Project with Gradle Files**
2. **Build → Clean Project**
3. **Build → Rebuild Project**

### Issue 3: Database Not Found
The SQLite database (1.4GB) should be in `app/src/main/assets/quran.db`
- ✅ Already created from your parquet data
- Contains 88,588 verses and 79 tafsir sources

### Issue 4: Font Resources
Custom fonts are temporarily using system defaults.
To add custom Arabic fonts:
1. Download Amiri or similar Arabic fonts
2. Place in `app/src/main/res/font/`
3. Update `Type.kt` to reference them

## Build Configuration

### Gradle Files Status
- ✅ `build.gradle` (project) - Plugin versions configured
- ✅ `app/build.gradle` - Dependencies and build config
- ✅ `gradle.properties` - Build properties
- ✅ `settings.gradle` - Project settings

### Dependencies Included
- ✅ Jetpack Compose (UI)
- ✅ Room Database (SQLite)
- ✅ Hilt (Dependency Injection)
- ✅ Navigation Compose
- ✅ Kotlin Coroutines
- ✅ Material Design 3
- ✅ ViewModels & Lifecycle

## Verify Installation

After successful build, you should see:

1. **Loading Screen** → Daily reading loads
2. **20 Verses** displayed with Arabic text
3. **Tafsir interpretations** for each verse
4. **Navigation buttons** (Previous/Next day)
5. **Bookmark icons** on verses and tafsirs
6. **Islamic gold and blue** color scheme

## Manual Build (Advanced Users)

If Android Studio isn't available:

```bash
# Install Android SDK and set ANDROID_HOME
export ANDROID_HOME=/path/to/android-sdk

# Build debug APK
./gradlew assembleDebug

# Find APK in: app/build/outputs/apk/debug/
```

## Performance Notes

- **Database**: 1.4GB SQLite file loads on first run
- **Memory**: App optimized for 4GB+ RAM devices
- **Storage**: ~1.5GB required for full installation
- **Network**: No internet required (offline app)

## Architecture Overview

The app follows **Clean Architecture**:

```
📱 UI Layer (Jetpack Compose)
    ↕️
🔧 Domain Layer (Use Cases, Models)
    ↕️
💾 Data Layer (Room, Repository)
```

## Next Steps After Build

1. **Test basic functionality** - Navigate between days
2. **Try bookmarking** - Tap bookmark icons
3. **Explore tafsirs** - Tap "Show More" on interpretations
4. **Verify data** - Check that verses display correctly

## Support

If you encounter build issues:
1. Check Android Studio version (Arctic Fox+)
2. Verify JDK 11+ is installed
3. Clear Gradle cache: `./gradlew clean`
4. Invalidate caches: **File → Invalidate Caches and Restart**

---

**The project is ready to build and run!** 🎉
