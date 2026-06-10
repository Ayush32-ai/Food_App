# FoodieAI - Advanced Food Delivery App 🍕

A professional Zomato-like Android application built with Kotlin, featuring cutting-edge AI capabilities and modern architecture.

## 🌟 Key Features

### 1. **Order Together** - Group Ordering
- Create shared food carts with friends
- Multiple people can add items simultaneously
- Automatic bill splitting
- Synchronized delivery scheduling
- Shareable order links

### 2. **Real-Time Crowd & Noise Levels**
- Live restaurant occupancy predictions
- Crowd level indicators: Quiet, Moderate, Busy, Very Crowded
- Powered by check-ins, bookings, and delivery volume data

### 3. **Personalized Health Impact Score**
- AI-powered nutrition estimation for every dish
- Comprehensive metrics: Calories, Protein, Carbs, Fat
- Health score (0-100) based on user goals
- Goal types: Weight Loss, Muscle Gain, Maintain, Balanced Diet

### 4. **Dish-Level Ratings**
- Individual ratings for each dish, not just restaurants
- NLP-powered sentiment analysis from reviews
- Fraud detection for trusted reviews
- Helpful vote system

### 5. **Smart Natural Language Search**
- Query examples:
  - "₹250, spicy vegetarian, 25 min delivery"
  - "Healthy low calorie dinner under ₹400"
  - "Best pizza with extra cheese near me"
- AI parses budget, cuisine, spice level, time constraints
- Context-aware results

### 6. **Hyper-Personalized AI Recommendations**
- Learns meal timings and patterns
- Budget-aware suggestions
- Cuisine cycle analysis
- Weather-based recommendations
- Time-of-day preferences

## 🏗️ Architecture

**Clean Architecture** with three layers:
- **Presentation Layer**: Jetpack Compose UI + ViewModels
- **Domain Layer**: Business logic and models
- **Data Layer**: Repositories, API services, DTOs

### Tech Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Architecture**: MVVM + Clean Architecture
- **DI**: Hilt (Dagger)
- **Networking**: Retrofit + OkHttp
- **Async**: Kotlin Coroutines + Flow
- **Image Loading**: Coil
- **Database**: Room (for offline support)
- **Location**: Google Play Services

## 📦 Project Structure

```
app/
├── data/
│   ├── api/           # Retrofit API services
│   ├── dto/           # Data Transfer Objects
│   └── repository/    # Repository implementations
├── domain/
│   └── model/         # Business models
├── presentation/
│   ├── home/          # Home screen
│   ├── search/        # Smart search
│   ├── grouporder/    # Group ordering
│   ├── profile/       # User profile
│   ├── navigation/    # Navigation graph
│   └── theme/         # Material theme
├── di/                # Dependency Injection
└── util/              # Utilities
```

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog or later
- JDK 17
- Android SDK 34
- Minimum SDK 24 (Android 7.0+)

### Setup

1. **Clone the repository**
```bash
git clone https://github.com/yourusername/foodieai.git
cd foodieai
```

2. **Configure local.properties**
```properties
sdk.dir=/path/to/your/Android/Sdk
```

3. **Backend API Configuration**
Update `BASE_URL` in `app/src/main/java/com/foodieai/app/di/NetworkModule.kt`:
```kotlin
private const val BASE_URL = "https://your-api-endpoint.com/v1/"
```

4. **Build and Run**
```bash
./gradlew assembleDebug
```

Or open in Android Studio and click Run ▶️

## 🔌 API Integration

The app expects a REST API with the following endpoints:

### Restaurants
- `GET /restaurants` - Get nearby restaurants
- `GET /restaurants/{id}` - Get restaurant details
- `GET /restaurants/{id}/menu` - Get restaurant menu
- `GET /restaurants/{id}/crowd-level` - Get real-time crowd data

### Search
- `POST /search/smart` - AI-powered natural language search

### Recommendations
- `GET /recommendations` - Get personalized recommendations

### Group Orders
- `POST /group-orders` - Create group order
- `GET /group-orders/{id}` - Get group order details
- `PUT /group-orders/{id}/items` - Add items to group order

### Nutrition & Health
- `POST /nutrition/analyze` - Analyze dish nutrition
- `POST /health-score` - Calculate health score

See API documentation in `docs/api.md` for detailed schemas.

## 🎨 Design System

### Colors
- **Primary**: #E23744 (Zomato Red)
- **Secondary**: #1C1C1C (Dark Gray)
- **Accent**: #FFD700 (Gold)
- **Success**: #4CAF50 (Green)
- **Error**: #E23744 (Red)

### Typography
- Material 3 typography system
- Font: System Default (Roboto)

### Components
- Material 3 components throughout
- Custom cards with rounded corners (12dp)
- Elevated surfaces with subtle shadows

## 🧪 Testing

Run unit tests:
```bash
./gradlew test
```

Run instrumentation tests:
```bash
./gradlew connectedAndroidTest
```

## 📱 Screenshots

[Add screenshots here]

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👥 Authors

- Your Name - *Initial work*

## 🙏 Acknowledgments

- Inspired by Zomato's innovative food delivery platform
- Material Design 3 guidelines
- Android Jetpack libraries

## 📞 Support

For support, email support@foodieai.com or open an issue in the repository.

---

**Built with ❤️ and Kotlin**
