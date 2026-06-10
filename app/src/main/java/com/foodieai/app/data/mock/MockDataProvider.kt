package com.foodieai.app.data.mock

import com.foodieai.app.domain.model.*

object MockDataProvider {

    private val cuisines = listOf("Indian", "Chinese", "Italian", "Mexican", "Japanese", "Continental", "Thai", "American", "Mediterranean", "Middle Eastern", "Sweets", "Egg", "Beverages")
    
    private val foodImages = mapOf(
        "Tikka" to "https://images.unsplash.com/photo-1599487488170-d11ec93a730d?w=500",
        "Paneer" to "https://images.unsplash.com/photo-1631452180519-c014fe946bc7?w=500",
        "Dal" to "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=500",
        "Biryani" to "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=500",
        "Dosa" to "https://images.unsplash.com/photo-1541014741259-de5294338496?w=500",
        "Pizza" to "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=500",
        "Pasta" to "https://images.unsplash.com/photo-1473093226795-af9932fe5856?w=500",
        "Burger" to "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=500",
        "Noodles" to "https://images.unsplash.com/photo-1585032226651-759b368d7246?w=500",
        "Sushi" to "https://images.unsplash.com/photo-1579871494447-9811cf80d66c?w=500",
        "Salad" to "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=500",
        "Soup" to "https://images.unsplash.com/photo-1547592166-23ac45744acd?w=500",
        "Manchurian" to "https://images.unsplash.com/photo-1539136788836-3bcad501f70d?w=500",
        "Tacos" to "https://images.unsplash.com/photo-1565299585323-38d6b0865b47?w=500",
        "Chicken" to "https://images.unsplash.com/photo-1606728035253-49df88d5c5ed?w=500",
        "Gulab Jamun" to "https://images.unsplash.com/photo-1589119908995-c6837fa14848?w=500",
        "Rasgulla" to "https://images.unsplash.com/photo-1589119908995-c6837fa14848?w=500",
        "Cake" to "https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=500",
        "Ice Cream" to "https://images.unsplash.com/photo-1563805042-7684c019e1cb?w=500",
        "Egg" to "https://images.unsplash.com/photo-1525351484163-7529414344d8?w=500",
        "Shake" to "https://images.unsplash.com/photo-1572490122747-3968b75cc699?w=500",
        "Juice" to "https://images.unsplash.com/photo-1613478223719-2ab80260f423?w=500",
        "Coffee" to "https://images.unsplash.com/photo-1541167760496-162955ed8a9f?w=500",
        "Tea" to "https://images.unsplash.com/photo-1544787210-2827443cb69e?w=500"
    )

    private val restaurantImages = listOf(
        "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=500",
        "https://images.unsplash.com/photo-1552566626-52f8b828add9?w=500",
        "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=500",
        "https://images.unsplash.com/photo-1414235077428-338989a2e8c0?w=500",
        "https://images.unsplash.com/photo-1514362545857-3bc16c4c7d1b?w=500"
    )

    private val vegDishNames = mapOf(
        "Indian" to listOf("Paneer Tikka", "Dal Tadka", "Veg Biryani", "Aloo Gobi", "Mixed Veg", "Masala Dosa", "Idli Sambhar", "Palak Paneer", "Veg Pulao", "Chole"),
        "Chinese" to listOf("Veg Noodles", "Veg Manchurian", "Dim Sum", "Spring Roll", "Fried Rice", "Clear Soup", "Manchow Soup"),
        "Italian" to listOf("Veg Pizza", "Pasta Marinara", "Mushroom Risotto", "Garlic Bread", "Salad", "Bruschetta"),
        "Japanese" to listOf("Veg Sushi", "Miso Soup", "Veg Ramen", "Edamame", "Cucumber Roll"),
        "Thai" to listOf("Veg Pad Thai", "Veg Green Curry", "Tom Yum Soup", "Som Tum Salad"),
        "Sweets" to listOf("Gulab Jamun", "Rasgulla", "Jalebi", "Barfi", "Rasmalai", "Ladoo", "Ice Cream", "Chocolate Cake", "Brownie", "Cheese Cake", "Pudding"),
        "Beverages" to listOf("Vanilla Shake", "Chocolate Shake", "Mango Juice", "Orange Juice", "Cold Coffee", "Masala Tea", "Lemonade", "Iced Tea", "Smoothie")
    )

    private val nonVegDishNames = mapOf(
        "Indian" to listOf("Chicken Tikka", "Butter Chicken", "Chicken Biryani", "Mutton Curry", "Fish Fry", "Egg Curry"),
        "Chinese" to listOf("Chicken Noodles", "Chicken Manchurian", "Chicken Dim Sum", "Kung Pao Chicken", "Chicken Soup"),
        "Italian" to listOf("Pepperoni Pizza", "Chicken Pasta", "Meat Lasagna", "Bolognese", "Chicken Salad"),
        "Japanese" to listOf("Salmon Sushi", "Chicken Ramen", "Shrimp Tempura", "Sashimi", "Chicken Yakitori"),
        "Thai" to listOf("Chicken Pad Thai", "Chicken Green Curry", "Shrimp Soup", "Basil Chicken")
    )

    private val eggDishNames = listOf("Egg Omelette", "Egg Bhurji", "Egg Curry", "Boiled Egg", "Egg Fried Rice", "Egg Roll", "Egg Sandwich", "Shakshuka")

    private val restaurants = (1..100).map { i ->
        val cuisine = cuisines.random()
        Restaurant(
            id = "rest_$i",
            name = when(cuisine) {
                "Sweets" -> "Sweet Treats $i"
                "Egg" -> "Egg World $i"
                "Beverages" -> "Drink Hub $i"
                else -> "${cuisine} Hub $i"
            },
            imageUrl = restaurantImages.random(),
            cuisines = listOf(cuisine),
            rating = (35..50).random() / 10.0,
            deliveryTime = (20..50).random(),
            deliveryFee = (10..50).random().toDouble(),
            location = Location(28.6139, 77.2090, "New Delhi", (1..5).random().toDouble()),
            isOpen = true,
            crowdLevel = CrowdLevel.entries.random(),
            priceRange = PriceRange.entries.random(),
            overallRating = 4.2,
            totalReviews = (100..2000).random()
        )
    }

    private val dishes = (1..1000).map { i ->
        val rest = restaurants.random()
        val cuisine = rest.cuisines.first()
        
        val isVeg = if (cuisine == "Sweets" || cuisine == "Beverages") true else if (cuisine == "Egg") false else (1..10).random() > 4
        val isEgg = cuisine == "Egg" || (cuisine == "Continental" && (1..10).random() > 7)
        
        val nameList = when {
            isEgg -> eggDishNames
            isVeg -> vegDishNames[cuisine] ?: vegDishNames.values.flatten()
            else -> nonVegDishNames[cuisine] ?: nonVegDishNames.values.flatten()
        }
        
        val baseName = nameList.random()
        val name = "$baseName $i"
        
        val calories = when (cuisine) {
            "Sweets" -> (200..600).random()
            "Beverages" -> (50..400).random()
            else -> if (i % 5 == 0 || baseName.contains("Soup") || baseName.contains("Salad")) {
                (50..150).random()
            } else {
                (300..900).random()
            }
        }

        val price = if (i % 7 == 0) (80..200).random().toDouble() else (201..800).random().toDouble()
        val hScore = if (calories < 250) (85..99).random() else (40..80).random()

        val imageUrl = foodImages.entries.find { name.contains(it.key, true) }?.value ?: foodImages.values.random()

        Dish(
            id = "dish_$i",
            name = name,
            description = "Authentic ${if(isVeg) "Veg" else if(isEgg) "Egg" else "Non-Veg"} $baseName.",
            price = price,
            imageUrl = imageUrl,
            restaurantId = rest.id,
            restaurantName = rest.name,
            category = when(cuisine) {
                "Sweets" -> DishCategory.DESSERT
                "Beverages" -> DishCategory.BEVERAGE
                else -> DishCategory.MAIN_COURSE
            },
            dietaryInfo = when {
                isVeg -> DietaryInfo.VEGETARIAN
                isEgg -> DietaryInfo.NON_VEGETARIAN
                else -> DietaryInfo.NON_VEGETARIAN
            },
            nutritionInfo = NutritionInfo(calories, 10.0, 40.0, 8.0, 3.0, 500),
            healthScore = HealthScore(hScore, HealthCategory.GOOD, "Fresh", hScore > 70),
            rating = 4.0,
            reviewCount = 50,
            isVeg = isVeg,
            isVegan = false,
            spiceLevel = SpiceLevel.entries.random(),
            tags = mutableListOf(cuisine, if (isVeg) "Veg" else if(isEgg) "Egg" else "Non-Veg").apply {
                if(cuisine == "Sweets") add("Sweet")
                if(cuisine == "Beverages") add("Drink")
                if(i % 3 == 0) add("Spicy")
            }
        )
    }

    fun getMockRestaurants(): List<Restaurant> = restaurants
    fun getMockDishes(): List<Dish> = dishes
    
    fun getDishesForRestaurant(restaurantId: String): List<Dish> {
        return dishes.filter { it.restaurantId == restaurantId }
    }

    fun getMockGroupOrder(): GroupOrder {
        val restaurant = restaurants.first()
        return GroupOrder(
            id = "group_order_mock",
            restaurantId = restaurant.id,
            restaurantName = restaurant.name,
            creatorId = "user_123",
            creatorName = "ayush kumar",
            participants = listOf(
                Participant("user_123", "ayush kumar", null, true, 0.0)
            ),
            items = emptyList(),
            status = GroupOrderStatus.ACTIVE,
            createdAt = System.currentTimeMillis(),
            scheduledDeliveryTime = null,
            totalAmount = 0.0,
            shareableLink = "https://foodieai.com/group/mock"
        )
    }

    fun getMockRecommendations(): List<Recommendation> {
        return dishes.shuffled().take(10).mapIndexed { i, dish ->
            Recommendation(
                id = "rec_$i",
                type = RecommendationType.PERSONALIZED,
                dish = dish,
                restaurant = null,
                score = 0.95,
                reasoning = "Based on your taste",
                contextFactors = listOf(
                    ContextFactor("Calorie Match", 0.4),
                    ContextFactor("Cuisine Preference", 0.6)
                )
            )
        }
    }
}
