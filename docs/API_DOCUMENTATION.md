# FoodieAI API Documentation

## Base URL
```
https://api.foodieai.com/v1
```

## Authentication
All API requests require an API key in the header:
```
Authorization: Bearer YOUR_API_KEY
```

---

## Endpoints

### 1. Restaurants

#### Get Nearby Restaurants
```http
GET /restaurants
```

**Query Parameters:**
- `lat` (required): Latitude
- `lng` (required): Longitude
- `radius` (optional): Radius in km (default: 5.0)

**Response:**
```json
[
  {
    "id": "rest_1",
    "name": "Pizza Paradise",
    "image_url": "https://...",
    "cuisines": ["Italian", "Pizza"],
    "rating": 4.5,
    "delivery_time": 25,
    "delivery_fee": 40.0,
    "latitude": 28.6139,
    "longitude": 77.2090,
    "address": "Connaught Place, New Delhi",
    "is_open": true,
    "crowd_level": "MODERATE",
    "price_range": "MODERATE",
    "distance_km": 2.3,
    "total_reviews": 1250
  }
]
```

#### Get Restaurant Details
```http
GET /restaurants/{id}
```

**Response:** Same as restaurant object above

#### Get Restaurant Menu
```http
GET /restaurants/{id}/menu
```

**Response:**
```json
[
  {
    "id": "dish_1",
    "name": "Margherita Pizza",
    "description": "Classic pizza...",
    "price": 299.0,
    "image_url": "https://...",
    "restaurant_id": "rest_1",
    "restaurant_name": "Pizza Paradise",
    "category": "MAIN_COURSE",
    "is_veg": true,
    "is_vegan": false,
    "spice_level": "MILD",
    "rating": 4.6,
    "review_count": 342,
    "nutrition": {
      "calories": 850,
      "protein": 35.0,
      "carbs": 110.0,
      "fat": 28.0,
      "fiber": 5.0,
      "sodium": 1200
    },
    "health_score": {
      "score": 65,
      "category": "MODERATE",
      "description": "Moderate in calories...",
      "is_good_for_goal": false
    },
    "tags": ["Italian", "Cheese", "Classic"]
  }
]
```

#### Get Crowd Level
```http
GET /restaurants/{id}/crowd-level
```

**Response:**
```json
{
  "restaurant_id": "rest_1",
  "crowd_level": "MODERATE",
  "noise_level": "MODERATE",
  "wait_time_minutes": 10,
  "prediction_confidence": 0.85
}
```

---

### 2. Search

#### Smart Search
```http
POST /search/smart
```

**Request Body:**
```json
{
  "query": "₹250, spicy veg, 25 min",
  "user_id": "user_123",
  "latitude": 28.6139,
  "longitude": 77.2090
}
```

**Response:**
```json
{
  "parsed_intent": {
    "budget": 250.0,
    "cuisine": null,
    "spice_level": "SPICY",
    "max_delivery_time": 25,
    "dietary_requirement": "VEGETARIAN"
  },
  "restaurants": [...],
  "dishes": [...]
}
```

---

### 3. Recommendations

#### Get Personalized Recommendations
```http
GET /recommendations
```

**Query Parameters:**
- `userId` (required): User ID
- `lat` (required): Latitude
- `lng` (required): Longitude

**Response:**
```json
[
  {
    "id": "rec_1",
    "type": "PERSONALIZED",
    "dish": {...},
    "restaurant": null,
    "score": 0.92,
    "reasoning": "Based on your love for spicy food...",
    "context_factors": [
      {
        "factor": "Cuisine Preference Match",
        "weight": 0.35
      }
    ]
  }
]
```

**Recommendation Types:**
- `PERSONALIZED` - Based on user history
- `TRENDING` - Popular right now
- `WEATHER_BASED` - Suitable for current weather
- `TIME_BASED` - Based on time patterns
- `HEALTH_FOCUSED` - Matches health goals
- `BUDGET_FRIENDLY` - Within budget

---

### 4. Group Orders

#### Create Group Order
```http
POST /group-orders
```

**Request Body:**
```json
{
  "restaurant_id": "rest_1",
  "creator_id": "user_123"
}
```

**Response:**
```json
{
  "id": "group_order_123",
  "restaurant_id": "rest_1",
  "restaurant_name": "Pizza Paradise",
  "creator_id": "user_123",
  "creator_name": "John Doe",
  "participants": [
    {
      "id": "user_123",
      "name": "John Doe",
      "avatar_url": null,
      "has_ordered": false,
      "amount_owed": 0.0
    }
  ],
  "items": [],
  "status": "ACTIVE",
  "created_at": 1699564800000,
  "scheduled_delivery_time": null,
  "total_amount": 0.0,
  "shareable_link": "https://foodieai.com/group/group_order_123"
}
```

#### Get Group Order
```http
GET /group-orders/{id}
```

**Response:** Same as create group order response

#### Add Item to Group Order
```http
PUT /group-orders/{id}/items
```

**Request Body:**
```json
{
  "dish_id": "dish_1",
  "dish_name": "Margherita Pizza",
  "price": 299.0,
  "quantity": 1,
  "user_id": "user_123",
  "user_name": "John Doe",
  "customizations": "Extra cheese"
}
```

**Response:** Updated group order object

**Group Order Status:**
- `ACTIVE` - People are still adding items
- `READY_TO_PLACE` - Ready to be placed
- `PLACED` - Order placed with restaurant
- `PREPARING` - Restaurant is preparing
- `OUT_FOR_DELIVERY` - On the way
- `DELIVERED` - Completed
- `CANCELLED` - Cancelled

---

### 5. Nutrition & Health

#### Analyze Nutrition
```http
POST /nutrition/analyze
```

**Request Body:**
```json
{
  "dish_name": "Chicken Tikka Masala",
  "ingredients": ["chicken", "tomatoes", "cream", "spices"]
}
```

**Response:**
```json
{
  "calories": 450,
  "protein": 32.0,
  "carbs": 18.0,
  "fat": 28.0,
  "fiber": 3.5,
  "sodium": 850
}
```

#### Calculate Health Score
```http
POST /health-score
```

**Request Body:**
```json
{
  "dish_id": "dish_1",
  "user_goals": "WEIGHT_LOSS"
}
```

**Response:**
```json
{
  "score": 65,
  "category": "MODERATE",
  "description": "Moderate calorie content, good protein",
  "is_good_for_goal": false
}
```

**Health Score Categories:**
- `EXCELLENT` (80-100): Highly nutritious
- `GOOD` (60-79): Balanced nutrition
- `MODERATE` (40-59): Acceptable
- `POOR` (0-39): Not recommended

---

### 6. Reviews

#### Get Dish Reviews
```http
GET /dishes/{id}/reviews
```

**Query Parameters:**
- `page` (optional): Page number (default: 1)

**Response:**
```json
[
  {
    "id": "review_1",
    "user_id": "user_456",
    "user_name": "Jane Smith",
    "user_avatar": "https://...",
    "restaurant_id": "rest_1",
    "dish_id": "dish_1",
    "dish_name": "Margherita Pizza",
    "rating": 5.0,
    "comment": "Absolutely delicious! Best pizza in town.",
    "timestamp": 1699564800000,
    "images": ["https://..."],
    "helpful_count": 15,
    "sentiment_score": 0.95,
    "is_trusted": true,
    "tags": ["delicious", "fresh", "authentic"]
  }
]
```

---

## Error Responses

All errors follow this format:
```json
{
  "error": {
    "code": "INVALID_REQUEST",
    "message": "Missing required parameter: lat",
    "details": {}
  }
}
```

**Error Codes:**
- `INVALID_REQUEST` - Bad request parameters
- `UNAUTHORIZED` - Invalid or missing API key
- `NOT_FOUND` - Resource not found
- `RATE_LIMIT_EXCEEDED` - Too many requests
- `INTERNAL_ERROR` - Server error

---

## Rate Limiting

- **Free Tier**: 100 requests/hour
- **Pro Tier**: 1000 requests/hour
- **Enterprise**: Custom limits

Rate limit info is in response headers:
```
X-RateLimit-Limit: 1000
X-RateLimit-Remaining: 999
X-RateLimit-Reset: 1699564800
```

---

## Webhooks (Optional)

Register webhooks for real-time updates:

**Events:**
- `order.placed`
- `order.delivered`
- `group_order.updated`
- `crowd_level.changed`

**Webhook Payload:**
```json
{
  "event": "order.placed",
  "timestamp": 1699564800000,
  "data": {...}
}
```

---

## SDKs

- **Kotlin/Android**: Built-in with Retrofit
- **iOS**: Coming soon
- **JavaScript**: Coming soon

---

## Support

- Email: api-support@foodieai.com
- Slack: foodieai-developers
- Status: https://status.foodieai.com
