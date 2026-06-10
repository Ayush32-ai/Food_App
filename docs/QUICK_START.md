# Quick Start Guide

## 🚀 Get Started in 5 Minutes

### Step 1: Install Prerequisites

1. **Download Android Studio**
   - Visit: https://developer.android.com/studio
   - Install the latest version (Hedgehog or later)

2. **Install JDK 17**
   - Android Studio usually includes it
   - Or download from: https://adoptium.net/

### Step 2: Clone and Open Project

```bash
git clone https://github.com/yourusername/foodieai.git
cd foodieai
```

Open the project in Android Studio:
- File → Open → Select the `foodieai` folder

### Step 3: Configure SDK

1. Create `local.properties` file in project root:
```properties
sdk.dir=/path/to/your/Android/sdk
```

2. Or let Android Studio auto-configure it for you

### Step 4: Sync Gradle

- Click "Sync Project with Gradle Files" in the toolbar
- Wait for dependencies to download (first time takes 2-5 minutes)

### Step 5: Run the App

1. **Using Emulator:**
   - Tools → Device Manager → Create Virtual Device
   - Select Pixel 5 or similar
   - System Image: API 34 (Android 14)
   - Click Run ▶️

2. **Using Physical Device:**
   - Enable Developer Options on your phone
   - Enable USB Debugging
   - Connect via USB
   - Click Run ▶️

## 📱 First Launch

The app will start with mock data, showing:
- ✅ Home screen with restaurants
- ✅ AI recommendations
- ✅ Smart search functionality
- ✅ Group order feature
- ✅ User profile

## 🔧 Development Mode

### Using Mock Data (Default)
The app comes with built-in mock data for testing:
- 4 sample restaurants
- Multiple dishes with nutrition info
- AI recommendations
- Sample group order

### Connecting to Real API

1. **Update API Base URL**

Edit `app/src/main/java/com/foodieai/app/di/NetworkModule.kt`:

```kotlin
private const val BASE_URL = "https://your-api-url.com/v1/"
```

2. **Add API Key (if required)**

Update the OkHttpClient in NetworkModule:

```kotlin
.addInterceptor { chain ->
    val request = chain.request().newBuilder()
        .addHeader("Authorization", "Bearer YOUR_API_KEY")
        .build()
    chain.proceed(request)
}
```

3. **Deploy Backend**

You'll need to implement the backend API. Options:
- Node.js + Express
- Python + FastAPI
- Spring Boot
- Firebase Cloud Functions

See `docs/API_DOCUMENTATION.md` for API specifications.

## 🎯 Key Features to Test

### 1. Natural Language Search
Try these queries in the search tab:
- "₹250, spicy veg, 25 min"
- "Healthy low calorie dinner"
- "Best pizza under ₹400"

### 2. AI Recommendations
- Home screen shows personalized recommendations
- Based on: preferences, time, weather, budget

### 3. Group Orders
- Create a shared cart
- Add multiple items
- See auto-calculated split

### 4. Health Scores
- Each dish shows health score (0-100)
- Calories, protein, carbs, fat
- Aligned with user goals

### 5. Crowd Levels
- Real-time restaurant occupancy
- 4 levels: Quiet, Moderate, Busy, Very Crowded

## 🐛 Common Issues

### Build Failed
```bash
./gradlew clean
./gradlew build
```

### Gradle Sync Failed
- Check internet connection
- File → Invalidate Caches → Invalidate and Restart

### App Crashes on Launch
- Check `local.properties` exists
- Verify SDK path is correct
- Check logcat for error details

### Dependencies Not Resolving
- Update to latest Gradle: 8.2.0+
- Update Kotlin: 1.9.20+

## 📖 Next Steps

1. **Explore the Code**
   - Start with `MainActivity.kt`
   - Check out `HomeScreen.kt` for UI
   - Look at `RestaurantRepository.kt` for data layer

2. **Customize Theme**
   - Edit `app/src/main/java/.../theme/Color.kt`
   - Modify `Theme.kt` for design system

3. **Add Features**
   - Implement user authentication
   - Add payment integration
   - Build order tracking
   - Add notifications

4. **Backend Integration**
   - Follow API documentation
   - Implement endpoints
   - Deploy to cloud

## 🤝 Need Help?

- 📚 Read full documentation in `README.md`
- 🔍 Check API docs in `docs/API_DOCUMENTATION.md`
- 💬 Open an issue on GitHub
- 📧 Email: support@foodieai.com

## 🎉 You're Ready!

Start building the next generation food delivery platform!
