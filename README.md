# FoodieAI - Advanced Food Delivery App

FoodieAI is a modern Android food delivery application built using Kotlin. It is designed to provide a smarter food ordering experience through AI-powered features, personalized recommendations, group ordering, and intelligent restaurant discovery.

The application combines modern Android development practices with AI-driven functionality to make food discovery and ordering more convenient.

## Key Features

### 1. Order Together - Group Ordering

- Create shared food carts with friends.
- Allow multiple users to add items simultaneously.
- Automatic bill splitting.
- Synchronized delivery scheduling.
- Shareable order links.

### 2. Real-Time Crowd and Noise Levels

- Live restaurant occupancy predictions.
- Crowd level indicators: Quiet, Moderate, Busy, and Very Crowded.
- Crowd estimation based on check-ins, bookings, and delivery volume data.

### 3. Personalized Health Impact Score

- AI-powered nutrition estimation for individual dishes.
- Nutritional information including calories, protein, carbohydrates, and fat.
- Health score ranging from 0 to 100 based on user goals.
- Support for different health goals:
  - Weight Loss
  - Muscle Gain
  - Maintain Weight
  - Balanced Diet

### 4. Dish-Level Ratings

- Individual ratings for dishes rather than only restaurant-level ratings.
- NLP-powered sentiment analysis of customer reviews.
- Fraud detection for improving review reliability.
- Helpful vote system for user reviews.

### 5. Smart Natural Language Search

Search for food using natural language queries.

Examples:

- "₹250, spicy vegetarian, 25 min delivery"
- "Healthy low calorie dinner under ₹400"
- "Best pizza with extra cheese near me"

Features include:

- AI-powered query understanding.
- Budget and cuisine detection.
- Spice level recognition.
- Delivery time constraints.
- Context-aware search results.

### 6. Hyper-Personalized AI Recommendations

- Learns meal timings and ordering patterns.
- Budget-aware food suggestions.
- Cuisine preference analysis.
- Weather-based recommendations.
- Time-of-day preferences.

## Architecture

The application follows Clean Architecture principles with three main layers.

### Presentation Layer

- Jetpack Compose UI.
- ViewModels.
- Screen-level UI components.
- Navigation.

### Domain Layer

- Business logic.
- Domain models.
- Application use cases.

### Data Layer

- Repository implementations.
- API services.
- Data Transfer Objects (DTOs).
- Data management.

## Technology Stack

| Category | Technologies |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose |
| Design System | Material 3 |
| Architecture | MVVM + Clean Architecture |
| Dependency Injection | Hilt (Dagger) |
| Networking | Retrofit + OkHttp |
| Asynchronous Programming | Kotlin Coroutines + Flow |
| Image Loading | Coil |
| Database | Room |
| Location Services | Google Play Services |

## Project Structure

```text
app/
├── data/
│   ├── api/              # Retrofit API services
│   ├── dto/              # Data Transfer Objects
│   └── repository/       # Repository implementations
│
├── domain/
│   └── model/            # Business models
│
├── presentation/
│   ├── home/             # Home screen
│   ├── search/           # Smart search
│   ├── grouporder/       # Group ordering
│   ├── profile/          # User profile
│   ├── navigation/       # Navigation graph
│   └── theme/            # Material theme
│
├── di/                   # Dependency Injection
└── util/                 # Utility classes
```

## Getting Started

### Prerequisites

Make sure the following tools are installed:

- Android Studio Hedgehog or later.
- JDK 17.
- Android SDK 34.
- Minimum SDK 24 (Android 7.0 or later).

### Installation

**1. Clone the Repository**

```bash
git clone https://github.com/yourusername/foodieai.git
```

Navigate to the project directory:

```bash
cd foodieai
```

**2. Configure local.properties**

Configure your Android SDK path in the `local.properties` file:

```properties
sdk.dir=/path/to/your/Android/Sdk
```

**3. Configure Backend API**

Update the `BASE_URL` in:

`app/src/main/java/com/foodieai/app/di/NetworkModule.kt`

```kotlin
private const val BASE_URL = "https://your-api-endpoint.com/v1/"
```

Replace the placeholder URL with the actual backend API endpoint.

**4. Build the Application**

Run the following command:

```bash
./gradlew assembleDebug
```

Alternatively, open the project in Android Studio, allow Gradle synchronization, and run the application on an Android emulator or physical device.

## API Integration

The application is designed to communicate with REST APIs for restaurant discovery, food search, recommendations, group ordering, and nutritional analysis.

### Restaurants

| Method | Endpoint | Description |
|---|---|---|
| GET | `/restaurants` | Get nearby restaurants |
| GET | `/restaurants/{id}` | Get restaurant details |
| GET | `/restaurants/{id}/menu` | Get restaurant menu |
| GET | `/restaurants/{id}/crowd-level` | Get restaurant crowd information |

### Smart Search

| Method | Endpoint | Description |
|---|---|---|
| POST | `/search/smart` | AI-powered natural language search |

### Recommendations

| Method | Endpoint | Description |
|---|---|---|
| GET | `/recommendations` | Get personalized food recommendations |

### Group Orders

| Method | Endpoint | Description |
|---|---|---|
| POST | `/group-orders` | Create a group order |
| GET | `/group-orders/{id}` | Get group order details |
| PUT | `/group-orders/{id}/items` | Add items to a group order |

### Nutrition and Health

| Method | Endpoint | Description |
|---|---|---|
| POST | `/nutrition/analyze` | Analyze dish nutrition |
| POST | `/health-score` | Calculate personalized health score |

For detailed API request and response structures, refer to `docs/api.md` if available.

## Design System

### Colors

| Color | Hex Code | Purpose |
|---|---|---|
| Primary | `#E23744` | Primary application color |
| Secondary | `#1C1C1C` | Dark gray |
| Accent | `#FFD700` | Accent elements |
| Success | `#4CAF50` | Success indicators |
| Error | `#E23744` | Error indicators |

### Typography

- Material 3 typography system.
- System default Roboto font.

### UI Components

- Material 3 components.
- Custom cards with rounded corners.
- Consistent spacing and layouts.
- Elevated surfaces with subtle shadows.

## Testing

### Unit Tests

Run unit tests using:

```bash
./gradlew test
```

### Instrumentation Tests

Run Android instrumentation tests using:

```bash
./gradlew connectedAndroidTest
```



## Author

**Ayush**

