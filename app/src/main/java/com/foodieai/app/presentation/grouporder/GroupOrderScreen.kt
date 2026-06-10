package com.foodieai.app.presentation.grouporder

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.foodieai.app.domain.model.GroupOrder
import com.foodieai.app.domain.model.GroupOrderItem
import com.foodieai.app.domain.model.Participant
import com.foodieai.app.presentation.cart.OrderCancelledScreen
import com.foodieai.app.presentation.cart.OrderSuccessScreen
import com.foodieai.app.presentation.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupOrderScreen(
    viewModel: GroupOrderViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showInviteDialog by remember { mutableStateOf(false) }
    var showAllocateDialog by remember { mutableStateOf<GroupOrderItem?>(null) }
    var friendName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    
    // AI Verification State
    var orderPlaced by remember { mutableStateOf(false) }
    var orderCancelled by remember { mutableStateOf(false) }
    var showAiVerification by remember { mutableStateOf(false) }
    var aiStatus by remember { mutableStateOf("Analyzing Intent...") }
    var countdown by remember { mutableIntStateOf(30) }
    var isHighRisk by remember { mutableStateOf(false) }
    var isWaitingForNotification by remember { mutableStateOf(false) }
    var showCancellationPolicy by remember { mutableStateOf(false) }
    var isAnalyzing by remember { mutableStateOf(true) }
    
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
                        viewModel.clearCart()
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
                        "Group Order",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
                Divider(color = Color.LightGray.copy(alpha = 0.5f))
            }
        },
        bottomBar = {
            if (uiState is GroupOrderUiState.Success && !showAiVerification) {
                val groupOrder = (uiState as GroupOrderUiState.Success).groupOrder
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 16.dp,
                    color = Color.White
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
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
                                    Text("₹${"%.2f".format(groupOrder.totalAmount)}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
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
        },
        floatingActionButton = {
            if (uiState is GroupOrderUiState.Initial) {
                ExtendedFloatingActionButton(
                    onClick = { viewModel.createGroupOrder("rest_1", "user_123") },
                    containerColor = Color.Red,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.GroupAdd, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Start Group Order")
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize().background(Color.White)) {
            when (uiState) {
                is GroupOrderUiState.Initial -> InitialGroupOrderView()
                is GroupOrderUiState.Loading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.Red)
                }
                is GroupOrderUiState.Success -> {
                    val groupOrder = (uiState as GroupOrderUiState.Success).groupOrder
                    GroupOrderDetailView(
                        groupOrder = groupOrder,
                        onInvite = { showInviteDialog = true },
                        onItemClick = { showAllocateDialog = it }
                    )
                }
                is GroupOrderUiState.Error -> ErrorView(
                    message = (uiState as GroupOrderUiState.Error).message
                )
            }

            // AI Intent Verification Agent Overlay (Same as Cart)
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
                                            viewModel.placeOrder() // Update calories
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
                                    Spacer(modifier = Modifier.height(24.dp))
                                    Button(
                                        onClick = { 
                                            aiStatus = "Confirmed via WhatsApp! Food start preparing now."
                                            viewModel.placeOrder() // Update calories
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

    if (showInviteDialog) {
        AlertDialog(
            onDismissRequest = {
                showInviteDialog = false
                friendName = ""
                phoneNumber = ""
            },
            containerColor = Color.White,
            title = {
                Text("Add Friend", fontWeight = FontWeight.Bold, color = Color.Red)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = friendName,
                        onValueChange = { friendName = it },
                        label = { Text("Name", color = Color.Black) },
                        placeholder = { Text("Enter friend's name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = Color.Red,
                            unfocusedBorderColor = Color.LightGray,
                            focusedLabelColor = Color.Black,
                            unfocusedLabelColor = Color.Black
                        )
                    )
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        label = { Text("Phone Number", color = Color.Black) },
                        placeholder = { Text("+91 XXXXXXXXXX") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = Color.Red,
                            unfocusedBorderColor = Color.LightGray,
                            focusedLabelColor = Color.Black,
                            unfocusedLabelColor = Color.Black
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (friendName.isNotBlank() && phoneNumber.isNotBlank()) {
                            viewModel.simulateAddParticipant(friendName.trim(), phoneNumber.trim())
                            showInviteDialog = false
                            friendName = ""
                            phoneNumber = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Add Friend")
                }
            }
        )
    }

    if (showAllocateDialog != null) {
        val order = (uiState as? GroupOrderUiState.Success)?.groupOrder
        if (order != null) {
            AllocateQuantityDialog(
                item = showAllocateDialog!!,
                participants = order.participants,
                onDismiss = { showAllocateDialog = null },
                onConfirm = { allocation ->
                    viewModel.allocateQuantityToParticipants(showAllocateDialog!!.dishId, allocation)
                    showAllocateDialog = null
                }
            )
        }
    }
}

@Composable
fun AllocateQuantityDialog(
    item: GroupOrderItem,
    participants: List<Participant>,
    onDismiss: () -> Unit,
    onConfirm: (Map<String, Double>) -> Unit
) {
    val allocation = remember { 
        mutableStateMapOf<String, Double>().apply {
            putAll(item.quantityAllocation)
        }
    }
    
    val totalAllocated = allocation.values.sum()
    val remaining = item.quantity.toDouble() - totalAllocated

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { 
            Column {
                Text("Allocate: ${item.dishName}", color = Color.Black, fontWeight = FontWeight.Bold)
                Text("Total quantity: ${item.quantity} (Remaining: $remaining)", fontSize = 12.sp, color = Color.Gray)
            }
        },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                items(participants) { participant ->
                    val qty = allocation[participant.id] ?: 0.0
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(participant.name, color = Color.Black, modifier = Modifier.weight(1f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (qty >= 0.5) allocation[participant.id] = qty - 0.5 },
                                modifier = Modifier.size(24.dp)
                            ) { Icon(Icons.Default.RemoveCircleOutline, null, tint = Color.Red) }
                            
                            Text(if (qty % 1.0 == 0.0) qty.toInt().toString() else "%.1f".format(qty), modifier = Modifier.padding(horizontal = 8.dp), fontWeight = FontWeight.Bold, color = Color.Black)
                            
                            IconButton(
                                onClick = { if (remaining >= 0.5) allocation[participant.id] = qty + 0.5 },
                                modifier = Modifier.size(24.dp)
                            ) { Icon(Icons.Default.AddCircleOutline, null, tint = Color.Red) }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(allocation.toMap()) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                enabled = totalAllocated <= item.quantity.toDouble()
            ) {
                Text("Update Allocation")
            }
        }
    )
}

@Composable
fun GroupOrderDetailView(
    groupOrder: GroupOrder,
    onInvite: () -> Unit,
    onItemClick: (GroupOrderItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        groupOrder.restaurantName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Group order active • ${groupOrder.participants.size} members",
                        color = Color(0xFF4CAF50),
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Participants",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                OutlinedButton(
                    onClick = onInvite,
                    border = BorderStroke(1.dp, Color.Red),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Friend")
                }
            }
        }

        items(groupOrder.participants) { participant ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(40.dp).background(Color.Red.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(participant.name.first().toString(), color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(participant.name, color = Color.Black, fontWeight = FontWeight.Bold)
                        Text("Owes: ₹${"%.2f".format(participant.amountOwed)}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }
            }
        }

        item {
            Text(
                "Shared Cart",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
            Text(
                "Tap item to choose who gets how much",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Red,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
            )
        }

        items(groupOrder.items) { item ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clickable { onItemClick(item) },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${item.dishName} Qnt:${item.quantity}", fontWeight = FontWeight.Bold, color = Color.Black)
                        Text("₹${"%.2f".format(item.price * item.quantity)}", fontWeight = FontWeight.Bold, color = Color.Red)
                    }
                    
                    if (item.quantityAllocation.isNotEmpty()) {
                        val allocatedNames = item.quantityAllocation.filter { it.value > 0 }.map { (uid, qty) ->
                            val pName = groupOrder.participants.find { it.id == uid }?.name ?: "Unknown"
                            val qtyStr = if (qty % 1.0 == 0.0) qty.toInt().toString() else "%.1f".format(qty)
                            "$pName ($qtyStr)"
                        }
                        if (allocatedNames.isNotEmpty()) {
                            Text("Allocated: ${allocatedNames.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        } else {
                            Text("Not allocated yet", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                    }
                }
            }
        }
        
        item { Spacer(modifier = Modifier.height(100.dp)) }
    }
}

@Composable
fun InitialGroupOrderView() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Group, null, modifier = Modifier.size(72.dp), tint = Color.Red)
        Spacer(modifier = Modifier.height(24.dp))
        Text("Group Order", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = Color.Black)
        Text("Order together with friends and split the bill easily.", color = Color.Gray, textAlign = TextAlign.Center)
    }
}

@Composable
fun ErrorView(message: String) {
    Box(modifier = Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
        Text(message, color = Color.Red)
    }
}
