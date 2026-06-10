package com.foodieai.app.presentation.navigation

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.foodieai.app.domain.model.Restaurant
import com.foodieai.app.presentation.cart.CartScreen
import com.foodieai.app.presentation.grouporder.GroupOrderScreen
import com.foodieai.app.presentation.home.HomeScreen
import com.foodieai.app.presentation.profile.ProfileScreen
import com.foodieai.app.presentation.restaurant.RestaurantDetailScreen
import com.google.gson.Gson

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Cart : Screen("cart")
    object GroupOrder : Screen("group_order")
    object Profile : Screen("profile")
    object RestaurantDetail : Screen("restaurant_detail/{restaurantJson}") {
        fun createRoute(restaurant: Restaurant): String {
            val json = Gson().toJson(restaurant)
            return "restaurant_detail/${java.net.URLEncoder.encode(json, "UTF-8")}"
        }
    }
}

@Composable
fun FoodieNavGraph() {
    val navController = rememberNavController()
    val gson = Gson()
    
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToCart = { navController.navigate(Screen.Cart.route) },
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                onNavigateToRestaurant = { restaurant ->
                    navController.navigate(Screen.RestaurantDetail.createRoute(restaurant))
                }
            )
        }
        composable(Screen.Cart.route) {
            CartScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToGroupOrder = { navController.navigate(Screen.GroupOrder.route) }
            )
        }
        composable(Screen.GroupOrder.route) {
            GroupOrderScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.RestaurantDetail.route,
            arguments = listOf(navArgument("restaurantJson") { type = NavType.StringType })
        ) { backStackEntry ->
            val json = backStackEntry.arguments?.getString("restaurantJson")
            val restaurant = json?.let { gson.fromJson(java.net.URLDecoder.decode(it, "UTF-8"), Restaurant::class.java) }
            if (restaurant != null) {
                RestaurantDetailScreen(
                    restaurant = restaurant,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToCart = { navController.navigate(Screen.Cart.route) }
                )
            }
        }
    }
}
