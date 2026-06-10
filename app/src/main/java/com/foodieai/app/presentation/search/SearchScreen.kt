package com.foodieai.app.presentation.search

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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.foodieai.app.domain.model.Dish
import com.foodieai.app.domain.model.Restaurant
import com.foodieai.app.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchState by viewModel.searchState.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    
    val filters = listOf("Filters", "Veg", "Egg", "Non-veg", "Cuisine")
    
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            // Search Bar Area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.Black)
                }
                
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(
                            "Search \"tikka\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color.Red
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.clearSearch() }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.Black)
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
                
                IconButton(onClick = { /* More */ }) {
                    Icon(Icons.Default.MoreVert, contentDescription = null, tint = Color.Black)
                }
            }

            // Filter Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { viewModel.onFilterSelected(filter) },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (filter == "Veg") Icon(Icons.Default.Eco, null, tint = if(selectedFilter == filter) Color.Red else Color(0xFF4CAF50), modifier = Modifier.size(16.dp))
                                Text(filter, color = if(selectedFilter == filter) Color.Red else Color.Black)
                                if (filter == "Filters") Icon(Icons.Default.ArrowDropDown, null, tint = if(selectedFilter == filter) Color.Red else Color.Black)
                            }
                        },
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = Color.LightGray,
                            selectedBorderColor = FoodiePrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            selectedContainerColor = Color.White
                        )
                    )
                }
            }

            Divider(color = Color.LightGray.copy(alpha = 0.5f), thickness = 1.dp)

            // Search Results / Menu
            when (searchState) {
                is SearchUiState.Initial -> {
                    InitialMenuLayout()
                }
                is SearchUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = FoodiePrimary)
                    }
                }
                is SearchUiState.Success -> {
                    val state = searchState as SearchUiState.Success
                    if (state.dishes.isEmpty() && state.restaurants.isEmpty()) {
                        EmptySearchResult()
                    } else {
                        SearchResultsView(
                            restaurants = state.restaurants,
                            dishes = state.dishes,
                            onAddToCart = { viewModel.addToCart(it) }
                        )
                    }
                }
                is SearchUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = (searchState as SearchUiState.Error).message, color = Color.Red)
                    }
                }
            }
        }

        // Floating Menu Button
        ExtendedFloatingActionButton(
            onClick = { /* Open Menu */ },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 24.dp, end = 16.dp),
            containerColor = Color(0xFF333333),
            contentColor = Color.White,
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.RestaurantMenu, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Menu")
        }
    }
}

@Composable
fun InitialMenuLayout() {
    val categories = listOf("Kapoor Chicken Specials", "Starters", "Main Course", "Breads", "Rice and Biryani")
    
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(categories) { category ->
            MenuCategoryItem(category)
        }
    }
}

@Composable
fun MenuCategoryItem(title: String) {
    var expanded by remember { mutableStateOf(true) }
    
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Icon(
                if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = Color.Black
            )
        }
        
        if (expanded) {
            val subCategories = when (title) {
                "Starters" -> listOf("Veg Starters", "Non Veg Starters")
                "Main Course" -> listOf("Veg Main Course", "Non Veg Main Course")
                "Rice and Biryani" -> listOf("Rice", "Biryani")
                else -> emptyList()
            }
            
            subCategories.forEach { sub ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(sub, color = Color.Gray, fontSize = 16.sp)
                    Icon(Icons.Default.KeyboardArrowDown, null, tint = Color.Gray)
                }
            }
        }
        Divider(color = Color.LightGray.copy(alpha = 0.3f))
    }
}

@Composable
fun SearchResultsView(
    restaurants: List<Restaurant>,
    dishes: List<Dish>,
    onAddToCart: (Dish) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (dishes.isNotEmpty()) {
            item {
                Text(
                    text = "Dishes",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(dishes) { dish ->
                        SearchDishCardHorizontal(dish, onAddToCart)
                    }
                }
            }
        }
        
        if (restaurants.isNotEmpty()) {
            item {
                Text(
                    text = "Restaurants",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
                )
            }
            items(restaurants) { restaurant ->
                SearchRestaurantCard(restaurant, modifier = Modifier.padding(horizontal = 16.dp))
            }
        }
        
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun SearchDishCardHorizontal(dish: Dish, onAddToCart: (Dish) -> Unit) {
    Card(
        modifier = Modifier.width(200.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .border(BorderStroke(1.dp, iconColor), RoundedCornerShape(2.dp))
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(modifier = Modifier.size(4.dp).background(iconColor, CircleShape))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(dish.name, fontWeight = FontWeight.Bold, color = Color.Black, maxLines = 1, fontSize = 14.sp)
                }
                Text("₹${dish.price}", color = Color.Black, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                Text("${dish.nutritionInfo.calories} cal", color = Color(0xFF4CAF50), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onAddToCart(dish) },
                    modifier = Modifier.fillMaxWidth().height(32.dp),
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
fun SearchRestaurantCard(restaurant: Restaurant, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = restaurant.imageUrl,
                contentDescription = null,
                modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(restaurant.name, fontWeight = FontWeight.Bold, color = Color.Black)
                Text(restaurant.cuisines.joinToString(", "), style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, null, tint = FoodieGold, modifier = Modifier.size(16.dp))
                    Text(" ${restaurant.rating}", fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }
        }
    }
}

@Composable
fun EmptySearchResult() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("No results found. Try a different search!", color = Color.Black)
    }
}
