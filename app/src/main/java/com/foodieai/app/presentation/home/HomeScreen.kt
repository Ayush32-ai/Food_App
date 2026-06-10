package com.foodieai.app.presentation.home

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.foodieai.app.domain.model.CrowdLevel
import com.foodieai.app.domain.model.Dish
import com.foodieai.app.domain.model.Recommendation
import com.foodieai.app.domain.model.Restaurant
import com.foodieai.app.presentation.search.SearchViewModel
import com.foodieai.app.presentation.search.SearchUiState
import com.foodieai.app.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel = hiltViewModel(),
    searchViewModel: SearchViewModel = hiltViewModel(),
    onNavigateToCart: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToRestaurant: (Restaurant) -> Unit
) {
    val homeUiState by homeViewModel.uiState.collectAsState()
    val recommendations by homeViewModel.recommendations.collectAsState()
    val searchQuery by searchViewModel.searchQuery.collectAsState()
    val searchState by searchViewModel.searchState.collectAsState()
    val selectedFilter by homeViewModel.selectedFilter.collectAsState()
    
    val context = LocalContext.current
    
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            data?.get(0)?.let { 
                searchViewModel.onSearchQueryChange(it)
                searchViewModel.performSearch("user_123", 28.6139, 77.2090)
            }
        }
    }

    val filters = listOf("Filters", "Veg", "Egg", "Non-veg", "Cuisine")

    LaunchedEffect(Unit) {
        homeViewModel.loadHomeData(28.6139, 77.2090, "user_123")
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            Column(modifier = Modifier.background(Color.White)) {
                // Address and Profile/Cart
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.LocationOn, null, tint = Color.Red, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Home", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 16.sp)
                                Icon(Icons.Default.KeyboardArrowDown, null, tint = Color.Black)
                            }
                            Text("New Delhi, India", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onNavigateToCart) {
                            Icon(Icons.Outlined.ShoppingCart, null, tint = Color.Black)
                        }
                        Surface(
                            modifier = Modifier
                                .size(36.dp)
                                .clickable { onNavigateToProfile() },
                            shape = CircleShape,
                            color = Color(0xFFEEEEEE)
                        ) {
                            Icon(Icons.Default.Person, null, tint = Color.Gray, modifier = Modifier.padding(4.dp))
                        }
                    }
                }

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { 
                        searchViewModel.onSearchQueryChange(it)
                        if (it.length > 2) searchViewModel.performSearch("user_123", 28.6139, 77.2090)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = { Text("Search \"tikka\"", color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Red) },
                    trailingIcon = { 
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchViewModel.onSearchQueryChange("") }) {
                                    Icon(Icons.Default.Clear, null, tint = Color.Black)
                                }
                            }
                            IconButton(onClick = { 
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Search for food...")
                                }
                                try {
                                    speechLauncher.launch(intent)
                                } catch (e: Exception) {
                                    // Handle if speech recognition is not available
                                }
                            }) {
                                Icon(Icons.Default.Mic, null, tint = Color.Red)
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedBorderColor = Color.LightGray,
                        unfocusedBorderColor = Color.LightGray
                    ),
                    singleLine = true
                )

                // Filters
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filters) { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { 
                                homeViewModel.onFilterSelected(filter)
                                searchViewModel.onFilterSelected(filter)
                            },
                            label = { Text(filter, color = if (selectedFilter == filter) Color.Red else Color.Black) },
                            border = FilterChipDefaults.filterChipBorder(
                                borderColor = Color.LightGray, 
                                selectedBorderColor = Color.Red
                            ),
                            shape = RoundedCornerShape(8.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color.White
                            )
                        )
                    }
                }
                Divider(color = Color.LightGray.copy(alpha = 0.5f))
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize().background(Color.White)) {
            if (searchQuery.isNotEmpty()) {
                SearchResultsContent(
                    searchState = searchState,
                    onAddToCart = { 
                        searchViewModel.addToCart(it)
                        onNavigateToCart()
                    },
                    onNavigateToRestaurant = onNavigateToRestaurant
                )
            } else {
                HomeMainContent(
                    homeUiState = homeUiState,
                    recommendations = recommendations,
                    onAddToCart = { 
                        homeViewModel.addToCart(it)
                        onNavigateToCart()
                    },
                    onNavigateToRestaurant = onNavigateToRestaurant
                )
            }
        }
    }
}

@Composable
fun HomeMainContent(
    homeUiState: HomeUiState,
    recommendations: List<Recommendation>,
    onAddToCart: (Recommendation) -> Unit,
    onNavigateToRestaurant: (Restaurant) -> Unit
) {
    when (homeUiState) {
        is HomeUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.Red)
            }
        }
        is HomeUiState.Success -> {
            LazyColumn(modifier = Modifier.fillMaxSize().background(Color.White)) {
                if (recommendations.isNotEmpty()) {
                    item {
                        Text(
                            "AI Recommendations",
                            modifier = Modifier.padding(16.dp),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.Black
                        )
                    }
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(recommendations) { rec ->
                                RecommendationCard(rec, onAddToCart)
                            }
                        }
                    }
                }
                
                item {
                    Text(
                        "All Restaurants",
                        modifier = Modifier.padding(16.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.Black
                    )
                }
                
                items(homeUiState.restaurants) { rest ->
                    RestaurantCardItem(rest, onNavigateToRestaurant)
                }
            }
        }
        else -> {}
    }
}

@Composable
fun SearchResultsContent(
    searchState: SearchUiState, 
    onAddToCart: (Dish) -> Unit,
    onNavigateToRestaurant: (Restaurant) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize().background(Color.White)) {
        when (searchState) {
            is SearchUiState.Success -> {
                if (searchState.dishes.isEmpty() && searchState.restaurants.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No results found for your search.", color = Color.Gray)
                        }
                    }
                } else {
                    if (searchState.dishes.isNotEmpty()) {
                        item {
                            Text(
                                "Dishes",
                                modifier = Modifier.padding(16.dp),
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.Black
                            )
                        }
                        item {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(searchState.dishes) { dish ->
                                    DishCard(dish, onAddToCart)
                                }
                            }
                        }
                    }

                    if (searchState.restaurants.isNotEmpty()) {
                        item {
                            Text(
                                "Restaurants",
                                modifier = Modifier.padding(16.dp),
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.Black
                            )
                        }
                        items(searchState.restaurants) { rest ->
                            RestaurantCardItem(rest, onNavigateToRestaurant)
                        }
                    }
                }
            }
            is SearchUiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.Red)
                    }
                }
            }
            else -> {}
        }
    }
}

@Composable
fun DishCard(dish: Dish, onAddToCart: (Dish) -> Unit) {
    Card(
        modifier = Modifier.width(200.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            AsyncImage(
                model = dish.imageUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().height(120.dp),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val iconColor = if (dish.isVeg) Color(0xFF4CAF50) else Color(0xFFD32F2F)
                    Surface(
                        modifier = Modifier.size(12.dp),
                        border = BorderStroke(1.dp, iconColor),
                        shape = RoundedCornerShape(2.dp),
                        color = Color.White
                    ) {
                        Box(modifier = Modifier.padding(2.dp).fillMaxSize().background(iconColor, CircleShape))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(dish.name, fontWeight = FontWeight.Bold, color = Color.Black, maxLines = 1, fontSize = 14.sp)
                }
                
                // CALORIE DISPLAY IN CARD
                Text("${dish.nutritionInfo.calories} cal", color = Color(0xFF4CAF50), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("₹${dish.price}", color = Color.Black, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onAddToCart(dish) },
                    modifier = Modifier.fillMaxWidth().height(36.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.Red),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("ADD", color = Color.Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun RecommendationCard(rec: Recommendation, onAddToCart: (Recommendation) -> Unit) {
    rec.dish?.let { dish ->
        DishCard(dish = dish, onAddToCart = { onAddToCart(rec) })
    }
}

@Composable
fun RestaurantCardItem(rest: Restaurant, onClick: (Restaurant) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick(rest) },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            AsyncImage(
                model = rest.imageUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().height(160.dp),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(rest.name, fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 18.sp)
                    Surface(color = Color(0xFF4CAF50), shape = RoundedCornerShape(4.dp)) {
                        Text("${rest.rating} ★", color = Color.White, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), fontSize = 12.sp)
                    }
                }
                Text(rest.cuisines.joinToString(", "), color = Color.Gray, fontSize = 14.sp)
            }
        }
    }
}
