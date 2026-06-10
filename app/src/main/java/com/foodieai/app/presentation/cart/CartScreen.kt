package com.foodieai.app.presentation.cart

import androidx.compose.animation.*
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.foodieai.app.domain.model.CartItem
import com.foodieai.app.presentation.theme.*
import kotlinx.coroutines.delay
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    viewModel: CartViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onNavigateToGroupOrder: () -> Unit
) {
    val cart by viewModel.cart.collectAsState()
    var orderPlaced by remember { mutableStateOf(false) }
    var orderCancelled by remember { mutableStateOf(false) }
    var showAiVerification by remember { mutableStateOf(false) }
    var aiStatus by remember { mutableStateOf("Analyzing Intent...") }
    var countdown by remember { mutableIntStateOf(30) }
    var isHighRisk by remember { mutableStateOf(false) }
    var isWaitingForNotification by remember { mutableStateOf(false) }
    var showCancellationPolicy by remember { mutableStateOf(false) }
    var isAnalyzing by remember { mutableStateOf(true) }
    
    // Random discount logic: Max 10%
    val discountFactor = remember(cart.totalAmount) { 
        if (cart.totalAmount > 0) Random.nextDouble(0.05, 0.10) else 0.0 
    }
    val savings = cart.totalAmount * discountFactor
    val finalTotal = cart.totalAmount - savings

    val userPhone = "+918340281583"

    if (orderPlaced) {
        OrderSuccessScreen(
            onBack = { 
                orderPlaced = false
                onNavigateBack()
            },
            onCancel = {
                showCancellationPolicy = true
            }
        )
        
        if (showCancellationPolicy) {
            AlertDialog(
                onDismissRequest = { showCancellationPolicy = false },
                containerColor = Color.White,
                title = { Text("Cancellation Policy", fontWeight = FontWeight.Bold, color = Color.Black) },
                text = {
                    Text(
                        "As you have already confirmed your order and kitchen resources are allocated:\n\n" +
                        "1. You will only receive a 50% REFUND.\n" +
                        "2. For COD, a fine of ₹100 will be added to your next order.",
                        color = Color.Black
                    )
                },
                confirmButton = {
                    Button(onClick = { 
                        showCancellationPolicy = false
                        orderPlaced = false
                        orderCancelled = true
                    }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                        Text("Cancel anyway (Apply Fine)")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCancellationPolicy = false }) {
                        Text("Keep Order")
                    }
                }
            )
        }
        return
    }

    if (orderCancelled) {
        OrderCancelledScreen(onBack = {
            orderCancelled = false
            onNavigateBack()
        })
        return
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
                        "Your Cart",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onNavigateToGroupOrder) {
                        Icon(Icons.Default.Groups, contentDescription = "Group Order", tint = Color.Red)
                    }
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Share, null, tint = Color.Black)
                    }
                }
                Divider(color = Color.LightGray.copy(alpha = 0.5f))
            }
        },
        bottomBar = {
            if (cart.items.isNotEmpty() && !showAiVerification) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 16.dp,
                    color = Color.White
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("FoodieAi Balance: ₹0", fontSize = 12.sp, color = Color.Gray)
                            Text(" • Add Money >", fontSize = 12.sp, color = Color.Red, modifier = Modifier.clickable { })
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { 
                                showAiVerification = true
                                isAnalyzing = true
                            },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4F5F)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("₹${"%.2f".format(finalTotal)}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("Total bill", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Place Order", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(Icons.Default.ChevronRight, null, tint = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (cart.items.isEmpty()) {
                EmptyCartView()
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White)
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFE3F2FD))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🥳 You saved ₹${"%.2f".format(savings)} on this order", color = Color(0xFF1976D2), fontWeight = FontWeight.Bold)
                        }
                    }

                    items(cart.items) { item ->
                        FoodieAiCartItem(
                            item = item, 
                            onIncrease = { viewModel.updateQuantity(item.dishId, 1) },
                            onDecrease = { viewModel.updateQuantity(item.dishId, -1) }
                        )
                    }

                    item {
                        TextButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(Icons.Default.Add, null, tint = Color.Red)
                            Text("Add more items", color = Color.Red, fontWeight = FontWeight.Bold)
                        }
                    }

                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Apps, null, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Complete your meal with", fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(listOf("Mint Buttermilk", "Gulab Jamun", "Masala Chaas")) {
                                    UpsellItemCard(it)
                                }
                            }
                        }
                    }
                    
                    item {
                        // Surprise section
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFBBDEFB))
                        ) {
                            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                Text("We have a surprise for you", color = Color(0xFF1976D2), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    
                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Bill Summary", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    BillRow("Item Total", "₹${"%.2f".format(cart.totalAmount)}")
                                    BillRow("Discount", "-₹${"%.2f".format(savings)}", color = Color(0xFF4CAF50))
                                    BillRow("Delivery Fee", "FREE", color = Color(0xFF4CAF50))
                                    Divider(modifier = Modifier.padding(vertical = 12.dp))
                                    BillRow("Grand Total", "₹${"%.2f".format(finalTotal)}", isBold = true)
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(100.dp)) }
                }
            }

            // AI Intent Verification Agent Overlay
            if (showAiVerification) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Black.copy(alpha = 0.7f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Card(
                            modifier = Modifier.fillMaxWidth(0.9f).padding(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("AI Intent Verification", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.Black)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("For user: $userPhone", color = Color.Gray, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                if (!isWaitingForNotification) {
                                    CircularProgressIndicator(color = Color.Red, modifier = Modifier.size(48.dp))
                                    Spacer(modifier = Modifier.height(16.dp))
                                } else {
                                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Color(0xFF25D366), modifier = Modifier.size(48.dp))
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                                
                                Text(aiStatus, color = Color.DarkGray, textAlign = TextAlign.Center)
                                
                                LaunchedEffect(showAiVerification) {
                                    if (aiStatus == "Analyzing Intent...") {
                                        delay(2000)
                                        aiStatus = "Checking cancellation probability..."
                                        delay(1500)
                                        // Force High Risk for Demo
                                        isHighRisk = true 
                                        isAnalyzing = false
                                        aiStatus = if (isHighRisk) "The order will be on hold until you confirm.\nProbability of cancellation: HIGH (28%)" else "Order marked as HIGH INTENT"
                                        delay(1000)
                                    }
                                }

                                if (isHighRisk && !isWaitingForNotification) {
                                    Divider(modifier = Modifier.padding(vertical = 16.dp))
                                    Text(
                                        "Confirm the order $countdown second or check your WhatsApp to confirm the order",
                                        textAlign = TextAlign.Center,
                                        color = Color.Black,
                                        fontWeight = FontWeight.Medium
                                    )
                                    
                                    LaunchedEffect(Unit) {
                                        while(countdown > 0) {
                                            delay(1000)
                                            countdown--
                                        }
                                        isWaitingForNotification = true
                                        aiStatus = "Verification moved to Notification.\nWhatsApp message sent to $userPhone"
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))
                                    
                                    Button(
                                        onClick = { 
                                            viewModel.placeOrder()
                                            orderPlaced = true 
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                                    ) {
                                        Text("Confirm Order Now")
                                    }
                                    
                                    TextButton(onClick = { 
                                        showAiVerification = false
                                        orderCancelled = true
                                    }) {
                                        Text("Cancel Order", color = Color.Red)
                                    }
                                } else if (isHighRisk && isWaitingForNotification) {
                                    // Simulation of Notification acceptance
                                    Spacer(modifier = Modifier.height(24.dp))
                                    Button(
                                        onClick = { 
                                            // Simulate food starting to prepare after delay
                                            aiStatus = "Confirmed via WhatsApp! Food start preparing now."
                                            viewModel.placeOrder()
                                            orderPlaced = true 
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                                    ) {
                                        Text("Accept via WhatsApp (Simulate)")
                                    }
                                    
                                    TextButton(onClick = { 
                                        showAiVerification = false
                                        orderCancelled = true
                                    }) {
                                        Text("Cancel Order", color = Color.Red)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BillRow(label: String, value: String, color: Color = Color.Black, isBold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = if (isBold) Color.Black else Color.Gray, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal)
        Text(value, color = color, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
fun FoodieAiCartItem(item: CartItem, onIncrease: () -> Unit, onDecrease: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
        color = Color.White
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            val iconColor = Color(0xFF4CAF50)
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .border(BorderStroke(1.dp, iconColor))
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.size(6.dp).background(iconColor, CircleShape))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.dishName, fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 16.sp)
                Text("Edit >", color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("NOT ELIGIBLE FOR COUPONS", fontSize = 10.sp, color = Color.Gray)
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .border(BorderStroke(1.dp, Color.Red), RoundedCornerShape(8.dp))
                        .background(Color(0xFFFFF1F1), RoundedCornerShape(8.dp))
                ) {
                    IconButton(onClick = onDecrease, modifier = Modifier.size(30.dp)) { Icon(Icons.Default.Remove, null, tint = Color.Red, modifier = Modifier.size(16.dp)) }
                    Text("${item.quantity}", fontWeight = FontWeight.Bold, color = Color.Black)
                    IconButton(onClick = onIncrease, modifier = Modifier.size(30.dp)) { Icon(Icons.Default.Add, null, tint = Color.Red, modifier = Modifier.size(16.dp)) }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("₹${item.price * item.quantity}", fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }
    }
}

@Composable
fun UpsellItemCard(name: String) {
    Card(
        modifier = Modifier.width(130.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            Box(contentAlignment = Alignment.TopEnd) {
                AsyncImage(
                    model = "https://images.unsplash.com/photo-1546069901-ba9599a7e63c",
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(90.dp),
                    contentScale = ContentScale.Crop
                )
                Surface(
                    modifier = Modifier.padding(4.dp).size(20.dp),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, Color.Red),
                    color = Color.White
                ) {
                    Icon(Icons.Default.Add, null, tint = Color.Red, modifier = Modifier.padding(2.dp))
                }
            }
            Column(modifier = Modifier.padding(8.dp)) {
                Text(name, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Black, maxLines = 2)
                Text("₹50", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Black)
            }
        }
    }
}

@Composable
fun OrderSuccessScreen(onBack: () -> Unit, onCancel: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🎉", fontSize = 80.sp)
        Text("Order Placed Successfully!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.Black)
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth(0.7f), colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
            Text("Go Back Home")
        }
        Spacer(modifier = Modifier.height(12.dp))
        TextButton(onClick = onCancel) {
            Text("Cancel Order", color = Color.Red)
        }
    }
}

@Composable
fun OrderCancelledScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("❌", fontSize = 80.sp)
        Text("Order Cancelled", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.Black)
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)) {
            Text("Go Back Home")
        }
    }
}

@Composable
fun EmptyCartView() {
    Box(modifier = Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🛒", style = MaterialTheme.typography.displayLarge)
            Text("Your cart is empty", style = MaterialTheme.typography.headlineMedium, color = Color.Black)
        }
    }
}
