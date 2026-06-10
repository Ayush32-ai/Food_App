# FoodieAI Architecture Documentation

## 🏛️ Architecture Overview

FoodieAI follows **Clean Architecture** principles with clear separation of concerns across three main layers.

```
┌─────────────────────────────────────────────────────────────┐
│                     PRESENTATION LAYER                       │
│  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐  │
│  │  Jetpack      │  │  ViewModels   │  │  Navigation   │  │
│  │  Compose UI   │  │  (UI Logic)   │  │  Graph        │  │
│  └───────┬───────┘  └───────┬───────┘  └───────────────┘  │
└──────────┼──────────────────┼─────────────────────────────┘
           │                  │
           │                  ▼
           │         ┌─────────────────┐
           │         │   State Flow    │
           │         │   UI State      │
           │         └─────────────────┘
           │
┌──────────┼──────────────────────────────────────────────────┐
│          │              DOMAIN LAYER                         │
│          ▼                                                   │
│  ┌───────────────┐  ┌───────────────┐  ┌───────────────┐  │
│  │   Business    │  │   Use Cases   │  │    Models     │  │
│  │   Models      │  │  (Optional)   │  │  (Entities)   │  │
│  └───────────────┘  └───────────────┘  └───────────────┘  │
└──────────────────────────────┬───────────────────────────────┘
                               │
┌──────────────────────────────┼───────────────────────────────┐
│                              │       DATA LAYER              │
│                              ▼                               │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Repositories                            │   │
│  │  (Single source of truth, data orchestration)       │   │
│  └─────┬──────────────────────────────────┬───────────┘   │
│        │                                  │                │
│        ▼                                  ▼                │
│  ┌──────────┐                      ┌──────────┐          │
│  │  Remote  │                      │  Local   │          │
│  │  Data    │                      │  Data    │          │
│  │  Source  │                      │  Source  │          │
│  └────┬─────┘                      └────┬─────┘          │
│       │                                 │                 │
│       ▼                                 ▼                 │
│  ┌──────────┐                      ┌──────────┐          │
│  │ Retrofit │                      │   Room   │          │
│  │   API    │                      │ Database │          │
│  └──────────┘                      └──────────┘          │
└─────────────────────────────────────────────────────────────┘
```

## 📦 Layer Details

### 1. Presentation Layer

**Responsibility**: Display data and capture user interactions

**Components**:
- **Composables**: UI components (Screens, Cards, Buttons)
- **ViewModels**: Manage UI state and business logic
- **UI State**: Data classes representing screen state
- **Navigation**: Screen routing and deep links

**Key Files**:
```
presentation/
├── home/
│   ├── HomeScreen.kt          # UI composables
│   └── HomeViewModel.kt       # State management
├── search/
│   ├── SearchScreen.kt
│   └── SearchViewModel.kt
├── grouporder/
│   ├── GroupOrderScreen.kt
│   └── GroupOrderViewModel.kt
├── profile/
│   └── ProfileScreen.kt
├── navigation/
│   └── FoodieNavGraph.kt      # Navigation setup
└── theme/
    ├── Color.kt               # Color palette
    ├── Theme.kt               # Material theme
    └── Type.kt                # Typography
```

**Pattern**: MVVM (Model-View-ViewModel)

**State Management**: 
- `StateFlow` for observable state
- `LaunchedEffect` for side effects
- Unidirectional data flow

### 2. Domain Layer

**Responsibility**: Business logic and rules

**Components**:
- **Models**: Business entities (Restaurant, Dish, User)
- **Use Cases**: Optional, for complex business logic
- **Interfaces**: Repository contracts

**Key Files**:
```
domain/
└── model/
    ├── Restaurant.kt          # Restaurant entity
    ├── Dish.kt               # Dish with nutrition
    ├── User.kt               # User preferences
    ├── GroupOrder.kt         # Group ordering
    ├── Review.kt             # Reviews & ratings
    ├── Recommendation.kt     # AI recommendations
    └── SearchQuery.kt        # Search intents
```

**Principles**:
- Platform-independent
- No framework dependencies
- Pure Kotlin
- Immutable data classes

### 3. Data Layer

**Responsibility**: Data access and management

**Components**:
- **Repositories**: Coordinate data sources
- **API Services**: Network calls (Retrofit)
- **DTOs**: Data transfer objects
- **Database**: Local persistence (Room)
- **Mock Data**: Testing support

**Key Files**:
```
data/
├── api/
│   └── FoodieApiService.kt    # API endpoints
├── dto/
│   ├── RestaurantDto.kt       # API models
│   ├── DishDto.kt
│   ├── GroupOrderDto.kt
│   ├── SearchDto.kt
│   └── ReviewDto.kt
├── repository/
│   ├── RestaurantRepository.kt
│   ├── SearchRepository.kt
│   ├── GroupOrderRepository.kt
│   └── RecommendationRepository.kt
└── mock/
    └── MockDataProvider.kt    # Test data
```

**Pattern**: Repository Pattern

**Data Flow**:
```
API Response → DTO → Domain Model → UI State
```

## 🔄 Data Flow

### Example: Loading Restaurants

```
1. User opens app
   ↓
2. HomeScreen triggers HomeViewModel.loadHomeData()
   ↓
3. ViewModel calls RestaurantRepository.getRestaurants()
   ↓
4. Repository makes API call via Retrofit
   ↓
5. API returns List<RestaurantDto>
   ↓
6. Repository converts DTO → Domain Model
   ↓
7. Repository emits Result<List<Restaurant>>
   ↓
8. ViewModel updates StateFlow<HomeUiState>
   ↓
9. HomeScreen observes state and recomposes
   ↓
10. UI displays restaurant list
```

### Code Flow:
```kotlin
// 1. User interaction
HomeScreen() {
    LaunchedEffect(Unit) {
        viewModel.loadHomeData(lat, lng, userId)
    }
}

// 2. ViewModel processes request
class HomeViewModel @Inject constructor(
    private val repository: RestaurantRepository
) {
    fun loadHomeData(lat: Double, lng: Double, userId: String) {
        viewModelScope.launch {
            repository.getRestaurants(lat, lng)
                .collect { result ->
                    _uiState.value = when (result) {
                        is Result.Success -> HomeUiState.Success(result.data)
                        is Result.Error -> HomeUiState.Error(result.message)
                        is Result.Loading -> HomeUiState.Loading
                    }
                }
        }
    }
}

// 3. Repository fetches data
class RestaurantRepository @Inject constructor(
    private val apiService: FoodieApiService
) {
    fun getRestaurants(lat: Double, lng: Double): Flow<Result<List<Restaurant>>> = flow {
        emit(Result.Loading)
        try {
            val response = apiService.getRestaurants(lat, lng)
            if (response.isSuccessful) {
                val restaurants = response.body()!!.map { it.toDomain() }
                emit(Result.Success(restaurants))
            }
        } catch (e: Exception) {
            emit(Result.Error(e.message ?: "Unknown error"))
        }
    }
}

// 4. UI observes and reacts
@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    
    when (uiState) {
        is HomeUiState.Success -> RestaurantList(...)
        is HomeUiState.Loading -> LoadingIndicator()
        is HomeUiState.Error -> ErrorMessage(...)
    }
}
```

## 🔌 Dependency Injection

**Framework**: Hilt (built on Dagger)

**Module Structure**:
```
di/
└── NetworkModule.kt           # Provides API dependencies

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit { ... }
    
    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): FoodieApiService { ... }
}
```

**Injection Points**:
- ViewModels (automatic with `@HiltViewModel`)
- Repositories (constructor injection)
- Use Cases (if implemented)

## 🎯 Design Patterns Used

### 1. Repository Pattern
- Single source of truth for data
- Abstracts data sources
- Handles caching logic

### 2. MVVM (Model-View-ViewModel)
- Clear separation of UI and logic
- Testable ViewModels
- Reactive state management

### 3. Observer Pattern
- StateFlow for reactive updates
- Collect state in UI
- Automatic recomposition

### 4. Factory Pattern
- Retrofit builders
- ViewModel factories (Hilt)

### 5. Singleton Pattern
- Repositories
- API services
- Network client

## 🧪 Testing Strategy

### Unit Tests
```
data/repository/
├── RestaurantRepositoryTest.kt
├── SearchRepositoryTest.kt
└── GroupOrderRepositoryTest.kt

presentation/
├── HomeViewModelTest.kt
├── SearchViewModelTest.kt
└── GroupOrderViewModelTest.kt
```

**Test**:
- Repository logic
- ViewModel state changes
- Data transformations
- Error handling

### Integration Tests
```
androidTest/
├── RestaurantFlowTest.kt
├── SearchFlowTest.kt
└── GroupOrderFlowTest.kt
```

**Test**:
- End-to-end flows
- API integration
- Database operations

### UI Tests
```
androidTest/ui/
├── HomeScreenTest.kt
├── SearchScreenTest.kt
└── GroupOrderScreenTest.kt
```

**Test**:
- User interactions
- Navigation
- UI state changes

## 🔐 Security Considerations

### API Security
- HTTPS only
- API key in headers
- Request signing (optional)
- Certificate pinning (production)

### Data Security
- Encrypted SharedPreferences
- Secure Room database
- No sensitive data in logs
- ProGuard/R8 obfuscation

### User Privacy
- Minimal permissions
- Location only when needed
- Clear data usage policy
- GDPR compliant

## ⚡ Performance Optimizations

### UI Performance
- LazyColumn for lists
- Image caching (Coil)
- Stable keys for recomposition
- Remember expensive calculations

### Network
- Response caching
- Request deduplication
- Retry with exponential backoff
- Offline-first for favorites

### Memory
- Avoid memory leaks
- Cancel coroutines properly
- Weak references where needed
- Profile with Android Profiler

## 📈 Scalability

### Horizontal Scaling
- Modular architecture
- Feature modules possible
- Easy to add new screens
- Reusable components

### Vertical Scaling
- Room for local caching
- Pagination support
- Lazy loading
- Background processing

## 🔮 Future Enhancements

### Architecture Improvements
- [ ] Use Cases layer for complex logic
- [ ] Multi-module structure
- [ ] Feature modules
- [ ] Offline-first architecture
- [ ] GraphQL instead of REST

### Technology Upgrades
- [ ] Kotlin Multiplatform
- [ ] Compose Multiplatform
- [ ] gRPC for APIs
- [ ] WebSocket for real-time

## 📚 References

- [Android Architecture Guide](https://developer.android.com/topic/architecture)
- [Clean Architecture by Uncle Bob](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
- [Jetpack Compose Guidelines](https://developer.android.com/jetpack/compose/architecture)
- [Kotlin Coroutines Best Practices](https://kotlinlang.org/docs/coroutines-guide.html)

---

**Last Updated**: November 2024
