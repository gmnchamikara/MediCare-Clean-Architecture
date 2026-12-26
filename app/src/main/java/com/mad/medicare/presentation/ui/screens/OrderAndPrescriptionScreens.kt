package com.mad.medicare.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mad.medicare.core.model.*
import com.mad.medicare.presentation.viewmodel.MediCareViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrescriptionUploadScreen(
    viewModel: MediCareViewModel,
    onNavigateBack: () -> Unit,
    onPrescriptionUploaded: (String) -> Unit
) {
    var uploadedImageUrl by remember { mutableStateOf<String?>(null) }
    var isUploading by remember { mutableStateOf(false) }
    val prescriptions by viewModel.prescriptions.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Prescription Management") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Upload Doctor's Prescription", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Take a photo or upload from gallery for prescription-only medicines", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            isUploading = true
                            // Simulate upload
                            val sampleUrl = "https://images.unsplash.com/photo-1583912267670-6674a71a6e5b?w=500"
                            viewModel.uploadPrescription(sampleUrl) { rx ->
                                isUploading = false
                                uploadedImageUrl = rx.imageUrl
                                onPrescriptionUploaded(rx.id)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isUploading) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                        else Text("Select & Upload Prescription Image")
                    }
                }
            }

            Text("Your Submitted Prescriptions", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(prescriptions) { rx ->
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(60.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Prescription ID: ${rx.id}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = when (rx.status) {
                                        PrescriptionStatus.APPROVED -> Color(0xFFE8F5E9)
                                        PrescriptionStatus.REJECTED -> Color(0xFFFFEBEE)
                                        else -> Color(0xFFFFF8E1)
                                    }
                                ) {
                                    Text(
                                        text = "Status: ${rx.status.name}",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when (rx.status) {
                                            PrescriptionStatus.APPROVED -> Color(0xFF2E7D32)
                                            PrescriptionStatus.REJECTED -> Color(0xFFC62828)
                                            else -> Color(0xFFF57F17)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    viewModel: MediCareViewModel,
    onNavigateBack: () -> Unit,
    onOrderSuccess: (String) -> Unit
) {
    val user by viewModel.currentUser.collectAsState(initial = null)
    val cartItems by viewModel.cartItems.collectAsState(initial = emptyList())
    val subtotal by viewModel.cartSubtotal.collectAsState()
    val deliveryFee by viewModel.deliveryFee.collectAsState()
    val total by viewModel.cartTotal.collectAsState()

    var selectedAddress by remember { mutableStateOf(user?.addresses?.firstOrNull()) }
    var deliveryMethod by remember { mutableStateOf("Home Delivery") }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.CASH_ON_DELIVERY) }
    var selectedPrescriptionId by remember { mutableStateOf<String?>(null) }
    var isCheckingOut by remember { mutableStateOf(false) }

    val requiresRx = cartItems.any { it.product.requiresPrescription }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout & Payment") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Delivery Address
                item {
                    Text("Delivery Address", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    selectedAddress?.let { addr ->
                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(addr.title, fontWeight = FontWeight.Bold)
                                Text("${addr.street}, ${addr.city}, ${addr.district} (${addr.postalCode})", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                // Delivery Option
                item {
                    Text("Fulfillment Option", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FilterChip(
                            selected = deliveryMethod == "Home Delivery",
                            onClick = { deliveryMethod = "Home Delivery" },
                            label = { Text("Home Delivery") }
                        )
                        FilterChip(
                            selected = deliveryMethod == "Pharmacy Pickup",
                            onClick = { deliveryMethod = "Pharmacy Pickup" },
                            label = { Text("Colombo Pickup (Free)") }
                        )
                    }
                }

                // Prescription attachment if required
                if (requiresRx) {
                    item {
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.errorContainer) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Prescription Required", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer)
                                Text("Your cart contains items requiring prescription verification.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onErrorContainer)
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(onClick = { selectedPrescriptionId = "rx_001" }) {
                                    Text(if (selectedPrescriptionId != null) "Prescription Attached (rx_001)" else "Attach Approved Prescription")
                                }
                            }
                        }
                    }
                }

                // Payment Method
                item {
                    Text("Payment Method", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FilterChip(
                            selected = paymentMethod == PaymentMethod.CASH_ON_DELIVERY,
                            onClick = { paymentMethod = PaymentMethod.CASH_ON_DELIVERY },
                            label = { Text("Cash on Delivery") }
                        )
                        FilterChip(
                            selected = paymentMethod == PaymentMethod.ONLINE_PAYMENT,
                            onClick = { paymentMethod = PaymentMethod.ONLINE_PAYMENT },
                            label = { Text("Online Card / LankaPay") }
                        )
                    }
                }

                // Order Summary
                item {
                    Text("Order Summary", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            cartItems.forEach { item ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${item.product.name} (x${item.quantity})", fontSize = 13.sp, modifier = Modifier.weight(1f))
                                    Text("Rs. ${item.totalPrice}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total", fontWeight = FontWeight.Bold)
                                Text("Rs. $total", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    if (selectedAddress == null) return@Button
                    isCheckingOut = true
                    viewModel.placeOrder(selectedAddress!!, paymentMethod, if (requiresRx) selectedPrescriptionId else null) { success, order ->
                        isCheckingOut = false
                        if (success && order != null) {
                            onOrderSuccess(order.id)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = !isCheckingOut && (!requiresRx || selectedPrescriptionId != null)
            ) {
                if (isCheckingOut) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                else Text("Confirm & Place Order (Rs. $total)", fontSize = 16.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderHistoryScreen(
    viewModel: MediCareViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToTracking: (String) -> Unit
) {
    val orders by viewModel.orders.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Orders & Tracking") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        if (orders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No orders placed yet")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(orders) { order ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onNavigateToTracking(order.id) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Order #${order.id}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = when (order.status) {
                                        OrderStatus.DELIVERED -> Color(0xFFE8F5E9)
                                        OrderStatus.CANCELLED -> Color(0xFFFFEBEE)
                                        else -> Color(0xFFFFF8E1)
                                    }
                                ) {
                                    Text(
                                        text = order.status.name.replace("_", " "),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when (order.status) {
                                            OrderStatus.DELIVERED -> Color(0xFF2E7D32)
                                            OrderStatus.CANCELLED -> Color(0xFFC62828)
                                            else -> Color(0xFFF57F17)
                                        }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Total: Rs. ${order.totalAmount}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Items: ${order.items.size} product(s)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Estimated: ${order.estimatedDeliveryDate}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (order.status != OrderStatus.DISPATCHED && order.status != OrderStatus.DELIVERED && order.status != OrderStatus.CANCELLED) {
                                    TextButton(onClick = { viewModel.cancelOrder(order.id) { _, _ -> } }) {
                                        Text("Cancel Order", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderTrackingScreen(
    orderId: String,
    viewModel: MediCareViewModel,
    onNavigateBack: () -> Unit
) {
    val orders by viewModel.orders.collectAsState(initial = emptyList())
    val order = orders.find { id -> id.id == orderId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Order Tracking #$orderId") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        if (order == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Order not found")
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Current Status: ${order.status.name.replace("_", " ")}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Delivery Address: ${order.deliveryAddress.street}, ${order.deliveryAddress.city}", fontSize = 14.sp)
                        Text("Payment: ${order.paymentMethod.name.replace("_", " ")}", fontSize = 14.sp)
                        Text("Estimated Arrival: ${order.estimatedDeliveryDate}", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Text("Purchased Items", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(order.items) { item ->
                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${item.product.name} (x${item.quantity})", fontWeight = FontWeight.Medium)
                                Text("Rs. ${item.totalPrice}", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
