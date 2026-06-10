# FoodieAI Setup Checklist

Complete guide to get your FoodieAI app running from scratch.

## ✅ Prerequisites

### Required Software
- [ ] **Android Studio** Hedgehog (2023.1.1) or later
  - Download: https://developer.android.com/studio
- [ ] **JDK 17** or later
  - Bundled with Android Studio or download from https://adoptium.net/
- [ ] **Git** for version control
  - Download: https://git-scm.com/

### Recommended Tools
- [ ] **Android Emulator** or Physical Device
  - Min SDK: API 24 (Android 7.0)
  - Recommended: API 34 (Android 14)
- [ ] **Gradle 8.2+** (comes with Android Studio)
- [ ] **Kotlin 1.9.20+** (bundled)

---

## 📥 Step 1: Clone Repository

```bash
# Clone the project
git clone https://github.com/yourusername/foodieai.git

# Navigate to project directory
cd foodieai
```

**Verification**:
- [ ] Project folder exists
- [ ] All files downloaded successfully
- [ ] README.md is readable

---

## 🔧 Step 2: Configure Android Studio

### 2.1 Open Project
- [ ] Launch Android Studio
- [ ] Click "Open"
- [ ] Navigate to `foodieai` folder
- [ ] Click "OK"
- [ ] Wait for indexing to complete (1-2 minutes)

### 2.2 SDK Configuration
Android Studio should auto-detect your SDK. If not:

- [ ] File → Project Structure → SDK Location
- [ ] Set Android SDK path (usually: `~/Library/Android/sdk` on Mac or `%LOCALAPPDATA%\Android\Sdk` on Windows)
- [ ] Click "Apply"

### 2.3 Create local.properties
If not auto-generated:

```properties
# File: local.properties
sdk.dir=/path/to/your/Android/Sdk
```

**Verification**:
- [ ] `local.properties` file exists in project root
- [ ] SDK path is correct
- [ ] No red errors in Android Studio

---

## 📦 Step 3: Gradle Sync

### 3.1 Initial Sync
- [ ] Click "Sync Project with Gradle Files" in toolbar
- [ ] Wait for dependencies to download (3-10 minutes first time)
- [ ] Check "Build" tab for any errors

### 3.2 Troubleshooting Sync Issues

**If sync fails**:

```bash
# Clean project
./gradlew clean

# Try syncing again
./gradlew build --refresh-dependencies
```

Common issues:
- [ ] Check internet connection
- [ ] Clear Gradle cache: `~/.gradle/caches/`
- [ ] Invalidate caches: File → Invalidate Caches → Restart
- [ ] Update Gradle wrapper: `./gradlew wrapper --gradle-version 8.2`

**Verification**:
- [ ] "BUILD SUCCESSFUL" message appears
- [ ] No red errors in code
- [ ] Dependencies resolved in build.gradle.kts

---

## 📱 Step 4: Setup Emulator or Device

### Option A: Android Emulator

- [ ] Tools → Device Manager
- [ ] Click "Create Device"
- [ ] Select **Pixel 5** or similar
- [ ] Click "Next"
- [ ] Select System Image: **API 34** (Android 14)
- [ ] Click "Next" → "Finish"
- [ ] Launch emulator

**Emulator Settings**:
- RAM: 2048 MB (minimum)
- Graphics: Automatic or Hardware
- Enable keyboard input

### Option B: Physical Device

- [ ] Enable **Developer Options** on phone:
  - Settings → About Phone → Tap "Build Number" 7 times
- [ ] Enable **USB Debugging**:
  - Settings → Developer Options → USB Debugging
- [ ] Connect device via USB
- [ ] Accept "Allow USB Debugging" prompt
- [ ] Verify device appears in Android Studio toolbar

**Verification**:
- [ ] Device/Emulator appears in device dropdown
- [ ] Device shows "Online" status
- [ ] Can run `adb devices` and see device listed

---

## 🚀 Step 5: Build and Run

### 5.1 Build APK
```bash
# Debug build
./gradlew assembleDebug

# Or click "Build" → "Build Bundle(s) / APK(s)" → "Build APK(s)"
```

**Build output**: `app/build/outputs/apk/debug/app-debug.apk`

### 5.2 Run App
- [ ] Click ▶️ Run button (or Shift+F10)
- [ ] Select target device
- [ ] Wait for installation (30-60 seconds)
- [ ] App launches automatically

**Verification**:
- [ ] App icon appears on device
- [ ] Home screen loads with restaurants
- [ ] No crashes on launch
- [ ] Bottom navigation works

---

## 🎨 Step 6: Verify Features

### Feature Checklist
- [ ] **Home Screen**
  - Shows mock restaurants
  - AI recommendations section
  - Categories scroll
  - Crowd level badges
  - Health score badges

- [ ] **Search Screen**
  - Search bar functional
  - Smart search examples
  - Feature cards visible
  - Can type queries

- [ ] **Group Order Screen**
  - Initial empty state
  - Feature descriptions
  - FAB button visible

- [ ] **Profile Screen**
  - User info displayed
  - Health goals shown
  - Preferences listed
  - Menu items clickable

- [ ] **Navigation**
  - Bottom nav switches screens
  - No navigation crashes
  - Back button works

---

## 🔌 Step 7: API Configuration (Optional)

### For Development with Mock Data
Default setup uses mock data - **no changes needed**.

### For Production API
Update `NetworkModule.kt`:

```kotlin
// File: app/src/main/java/com/foodieai/app/di/NetworkModule.kt

private const val BASE_URL = "https://your-api-url.com/v1/"

// Add API key if needed
.addInterceptor { chain ->
    val request = chain.request().newBuilder()
        .addHeader("Authorization", "Bearer YOUR_API_KEY")
        .build()
    chain.proceed(request)
}
```

**Verification**:
- [ ] BASE_URL updated
- [ ] API key added (if required)
- [ ] Backend is running
- [ ] Can make test API calls

---

## 🧪 Step 8: Run Tests (Optional)

### Unit Tests
```bash
./gradlew test
```

### Instrumentation Tests
```bash
./gradlew connectedAndroidTest
```

**Verification**:
- [ ] All tests pass
- [ ] No failing tests
- [ ] Test report generated

---

## 📊 Step 9: Verify Logs

### Logcat Filters
In Android Studio Logcat:
- [ ] Set filter to "FoodieAI" or package name
- [ ] Check for errors (red lines)
- [ ] Verify API calls (if using real backend)

### Expected Logs
```
D/HomeViewModel: Loading home data...
D/RestaurantRepository: Fetching restaurants...
I/HomeScreen: Loaded 4 restaurants
```

---

## 🎯 Step 10: Final Checklist

### Build Verification
- [ ] Debug build completes successfully
- [ ] No build warnings (or only minor ones)
- [ ] APK size reasonable (< 50 MB)

### App Verification
- [ ] App launches in < 3 seconds
- [ ] No crashes during navigation
- [ ] All screens load properly
- [ ] Mock data displays correctly
- [ ] Images load (via Coil)
- [ ] Smooth scrolling (60 FPS)

### Development Setup
- [ ] Git configured
- [ ] Can commit changes
- [ ] IDE runs smoothly
- [ ] Code completion works
- [ ] Gradle sync is fast

---

## 🐛 Common Issues & Solutions

### Issue: Gradle Sync Fails
```bash
# Solution 1: Clean and rebuild
./gradlew clean build

# Solution 2: Clear cache
rm -rf ~/.gradle/caches/
```

### Issue: App Won't Install
```bash
# Solution: Uninstall old version
adb uninstall com.foodieai.app

# Then reinstall
./gradlew installDebug
```

### Issue: Compose Preview Not Working
- File → Invalidate Caches → Restart
- Ensure @Preview annotations present
- Check if Android Studio is up to date

### Issue: Device Not Recognized
```bash
# Check ADB
adb devices

# Restart ADB
adb kill-server
adb start-server
```

### Issue: Out of Memory
Edit `gradle.properties`:
```properties
org.gradle.jvmargs=-Xmx4096m
```

---

## 📚 Next Steps

### For Development
- [ ] Read `docs/ARCHITECTURE.md`
- [ ] Check `docs/API_DOCUMENTATION.md`
- [ ] Review code in `presentation/` folder
- [ ] Understand data flow
- [ ] Explore Compose components

### For Production
- [ ] Implement authentication
- [ ] Set up backend API
- [ ] Configure Firebase
- [ ] Add payment gateway
- [ ] Set up crash reporting
- [ ] Configure ProGuard
- [ ] Generate release key
- [ ] Prepare Play Store listing

### For Contribution
- [ ] Read `CONTRIBUTING.md`
- [ ] Create a branch
- [ ] Make changes
- [ ] Write tests
- [ ] Submit PR

---

## ✨ Success!

If you've completed all steps:
- ✅ FoodieAI is running on your device
- ✅ All features are working
- ✅ Development environment is ready
- ✅ You can start coding

## 🆘 Need Help?

- 📖 Check `README.md` for overview
- 📚 Read `docs/QUICK_START.md` for basics
- 🏗️ See `docs/ARCHITECTURE.md` for structure
- 🐛 Open GitHub issue for bugs
- 💬 Email: support@foodieai.com

---

**Happy Coding! 🚀**

Last Updated: November 2024
