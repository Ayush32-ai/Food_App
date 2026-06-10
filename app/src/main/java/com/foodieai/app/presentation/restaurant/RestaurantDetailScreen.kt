package com.foodieai.app.presentation.restaurant

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
fun RestaurantDetailScreen(
    restaurant: Restaurant,
    viewModel: RestaurantDetailViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onNavigateToCart: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(restaurant.id) {
        viewModel.loadRestaurantMenu(restaurant.id)
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            Column(modifier = Modifier.background(Color.White)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.Black)
                    }
                    Text(
                        restaurant.name,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onNavigateToCart) {
                        Icon(Icons.Default.ShoppingCart, null, tint = Color.Black)
                    }
                }
                Divider(color = Color.LightGray.copy(alpha = 0.5f))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize().background(Color.White)
        ) {
            item {
                AsyncImage(
                    model = restaurant.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentScale = ContentScale.Crop
                )
                
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(restaurant.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            Text(restaurant.cuisines.joinToString(", "), color = Color.Gray)
                        }
                        Surface(color = Color(0xFF4CAF50), shape = RoundedCornerShape(8.dp)) {
                            Text("${restaurant.rating} ★", color = Color.White, modifier = Modifier.padding(8.dp), fontWeight = FontWeight.Bold)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text("Menu", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }

            when (val state = uiState) {
                is RestaurantDetailUiState.Loading -> {
                    item {
                        Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color.Red)
                        }
                    }
                }
                is RestaurantDetailUiState.Success -> {
                    items(state.menu) { dish ->
                        RestaurantDishItem(
                            dish = dish, 
                            onAddToCart = {
                                viewModel.addToCart(it)
                                onNavigateToCart()
                            },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
                is RestaurantDetailUiState.Error -> {
                    item {
                        Text("Error: ${state.message}", color = Color.Red, modifier = Modifier.padding(16.dp))
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
fun RestaurantDishItem(
    dish: Dish, 
    onAddToCart: (Dish) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val iconColor = if (dish.isVeg) Color(0xFF4CAF50) else Color(0xFFD32F2F)
                    Box(modifier = Modifier.size(12.dp).border(1.dp, iconColor, RoundedCornerShape(2.dp)).padding(2.dp), contentAlignment = Alignment.Center) {
                        Box(modifier = Modifier.size(6.dp).background(iconColor, CircleShape))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(dish.name, fontWeight = FontWeight.Bold, color = Color.Black)
                }
                Text("₹${dish.price}", color = Color.Black, fontWeight = FontWeight.Medium)
                Text(dish.description, fontSize = 12.sp, color = Color.Gray, maxLines = 2)
            }
            Box(contentAlignment = Alignment.BottomCenter) {
                AsyncImage(
                    model = dish.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.size(100.dp).clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Button(
                    onClick = { onAddToCart(dish) },
                    modifier = Modifier.height(32.dp).offset(y = 12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.Red),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("ADD", color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
