package com.foodieai.app.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.foodieai.app.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val totalCalories by viewModel.totalCalories.collectAsState()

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
                        "Profile",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Settings, null, tint = Color.Black)
                    }
                }
                Divider(color = Color.LightGray.copy(alpha = 0.5f))
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF4F4F4))
        ) {
            // Header Section
            item {
                Surface(color = Color.White) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            modifier = Modifier.size(100.dp),
                            shape = CircleShape,
                            color = Color(0xFFEEEEEE)
                        ) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.padding(20.dp).fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Ayush", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.Black)
                        Text("+91 8340281583", color = Color.Gray)
                        Text("ayush@foodieai.com", color = Color.Gray, fontSize = 14.sp)
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Badge(containerColor = Color(0xFFE3F2FD)) { Text("Gold Member", color = Color(0xFF1976D2), modifier = Modifier.padding(4.dp)) }
                            Badge(containerColor = Color(0xFFF3E5F5)) { Text("Foodie Level 5", color = Color(0xFF7B1FA2), modifier = Modifier.padding(4.dp)) }
                        }
                    }
                }
            }

            item { SectionHeader("FOOD ORDERS") }
            item {
                ProfileCard {
                    ProfileMenuItem(Icons.Outlined.History, "Your orders")
                    ProfileMenuItem(Icons.Outlined.FavoriteBorder, "Favorite orders")
                    ProfileMenuItem(Icons.Outlined.Book, "Address book")
                    ProfileMenuItem(Icons.Outlined.Feedback, "Online ordering help")
                }
            }

            item { SectionHeader("AI HEALTH & NUTRITION") }
            item {
                ProfileCard {
                    ProfileMenuItem(Icons.Outlined.MonitorHeart, "Health Goals (Weight Loss)")
                    
                    // Daily Calorie Counter with dynamic value
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Scale, null, tint = Color.DarkGray, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("AI Calorie Counter", color = Color.Black, fontSize = 15.sp)
                            Text("Calculated by Groq based on your orders", color = Color.Gray, fontSize = 11.sp)
                        }
                        Text("$totalCalories kcal", color = FoodiePrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    ProfileMenuItem(Icons.Outlined.Egg, "Dietary Preferences (Veg)")
                }
            }

            item { SectionHeader("MONEY") }
            item {
                ProfileCard {
                    ProfileMenuItem(Icons.Outlined.AccountBalanceWallet, "FoodieAi Balance", "₹0")
                    ProfileMenuItem(Icons.Outlined.CreditCard, "Payment methods")
                    ProfileMenuItem(Icons.Outlined.LocalOffer, "Offers & Coupons")
                }
            }

            item { SectionHeader("MORE") }
            item {
                ProfileCard {
                    ProfileMenuItem(Icons.Outlined.Info, "About")
                    ProfileMenuItem(Icons.Outlined.Language, "Language")
                    ProfileMenuItem(Icons.Outlined.Logout, "Log out", tint = Color.Red)
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color.Gray,
        letterSpacing = 0.5.sp
    )
}

@Composable
fun ProfileCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(content = content)
    }
}

@Composable
fun ProfileMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    trailingText: String? = null,
    tint: Color = Color.Black
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (tint == Color.Red) Color.Red else Color.DarkGray, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, modifier = Modifier.weight(1f), color = tint, fontSize = 15.sp)
        if (trailingText != null) {
            Text(trailingText, color = Color.Gray, fontSize = 14.sp)
        }
        Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray, modifier = Modifier.size(20.dp))
    }
}
