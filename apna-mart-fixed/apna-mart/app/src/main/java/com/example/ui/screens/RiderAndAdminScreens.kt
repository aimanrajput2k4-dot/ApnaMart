package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.OrderEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.ApnaMartViewModel

@Composable
fun RiderDashboardScreen(
    viewModel: ApnaMartViewModel
) {
    val orders by viewModel.orders.collectAsState()
    val riders by viewModel.riders.collectAsState()

    val currentRider = riders.find { it.id == "r_ali" } // Logged in as Ali Raza
    val activeOrders = orders.filter { it.status != "Delivered" && it.status != "Cancelled" }
    val deliveredOrders = orders.filter { it.status == "Delivered" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .padding(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Earnings Stats Header
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BrandGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "Rider: ${currentRider?.name ?: "Ali Raza"}",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        text = viewModel.getLabel("earn_dashboard"),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Earnings", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                            Text(
                                text = String.format("$%.2f", currentRider?.earnings ?: 15.50),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandOrange
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Deliveries Completed", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                            Text(
                                text = "${deliveredOrders.size} Orders",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Active Deliveries Title
        item {
            Text(
                text = "Active Shipments (${activeOrders.size})",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Active Deliveries List
        if (activeOrders.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.DoneAll,
                                contentDescription = null,
                                tint = BrandGreen,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No pending deliveries. Great work! 🛵",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        } else {
            items(activeOrders) { order ->
                RiderOrderCard(order = order, onStatusUpdate = { status ->
                    viewModel.updateOrderStatus(order.id, status)
                })
            }
        }

        // Delivery History Section
        item {
            Text(
                text = "Past Deliveries History",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (deliveredOrders.isEmpty()) {
            item {
                Text(
                    text = "No past completed orders recorded.",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        } else {
            items(deliveredOrders) { order ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Order ID: #${order.id}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = order.deliveryAddress,
                                color = Color.Gray,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = String.format("$%.2f", order.totalAmount),
                            fontWeight = FontWeight.Bold,
                            color = BrandGreen,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RiderOrderCard(
    order: OrderEntity,
    onStatusUpdate: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ID: #${order.id}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (order.status == "Out for Delivery") BrandOrange.copy(0.2f) else BrandGreen.copy(0.2f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = order.status,
                        color = if (order.status == "Out for Delivery") BrandOrange else BrandGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Address Details
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = BrandOrange,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = order.deliveryAddress,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            // Order items
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Items:\n${order.itemsJson}",
                fontSize = 13.sp,
                color = Color.DarkGray,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.LightGray.copy(alpha = 0.2f))
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Mock Navigation Map
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE0F2F1)),
                contentAlignment = Alignment.Center
            ) {
                // Drawing clean stylized maps representation using Canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Draw a couple of grid lines representing roads
                    val w = size.width
                    val h = size.height
                    // Road 1
                    drawLine(Color.White, start = androidx.compose.ui.geometry.Offset(0f, h/2), end = androidx.compose.ui.geometry.Offset(w, h/2), strokeWidth = 30f)
                    // Road 2
                    drawLine(Color.White, start = androidx.compose.ui.geometry.Offset(w/3, 0f), end = androidx.compose.ui.geometry.Offset(w/3, h), strokeWidth = 30f)
                }
                // Overlaid icons for Rider and Customer Home
                Row(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsBike,
                        contentDescription = "Rider location",
                        tint = BrandGreen,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "Google Maps Navigation Active",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Customer location",
                        tint = BrandOrange,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress status button
            when (order.status) {
                "Confirmed" -> {
                    Button(
                        onClick = { onStatusUpdate("Preparing") },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Accept & Start Packing Order", color = Color.White)
                    }
                }
                "Preparing" -> {
                    Button(
                        onClick = { onStatusUpdate("Out for Delivery") },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Dispatch (Out for Delivery)", color = Color.White)
                    }
                }
                "Out for Delivery" -> {
                    Button(
                        onClick = { onStatusUpdate("Delivered") },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Mark as Successfully Delivered", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminDashboardScreen(
    viewModel: ApnaMartViewModel
) {
    val products by viewModel.products.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val categories by viewModel.categories.collectAsState()

    var showAddForm by remember { mutableStateOf(false) }
    var showCategoryMgmt by remember { mutableStateOf(false) }

    // Add Product Form states
    var prodName by remember { mutableStateOf("") }
    var prodDesc by remember { mutableStateOf("") }
    var prodPrice by remember { mutableStateOf("") }
    var prodDiscPrice by remember { mutableStateOf("") }
    var prodStock by remember { mutableStateOf("") }
    var prodUnit by remember { mutableStateOf("") }
    var prodCategory by remember { mutableStateOf("veg") }

    // Add Category Form states
    var catId by remember { mutableStateOf("") }
    var catName by remember { mutableStateOf("") }
    var catIcon by remember { mutableStateOf("📦") }
    var catColorHex by remember { mutableStateOf("#F1F5F9") }

    // Edit Product states
    var editingProduct by remember { mutableStateOf<com.example.data.model.ProductEntity?>(null) }
    var editName by remember { mutableStateOf("") }
    var editDesc by remember { mutableStateOf("") }
    var editPrice by remember { mutableStateOf("") }
    var editDiscPrice by remember { mutableStateOf("") }
    var editStock by remember { mutableStateOf("") }
    var editUnit by remember { mutableStateOf("") }
    var editCategory by remember { mutableStateOf("veg") }

    // Edit Category states
    var editingCategory by remember { mutableStateOf<com.example.data.model.CategoryEntity?>(null) }
    var editCatName by remember { mutableStateOf("") }
    var editCatIcon by remember { mutableStateOf("📦") }
    var editCatColorHex by remember { mutableStateOf("#F1F5F9") }

    // Push notification form
    var pushTitle by remember { mutableStateOf("") }
    var pushBody by remember { mutableStateOf("") }
    var pushSuccess by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .padding(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Quick statistics row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Total Catalog",
                    value = "${products.size} Items",
                    icon = Icons.Default.ShoppingBasket,
                    color = BrandGreen,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Total Sales",
                    value = "${orders.size} Orders",
                    icon = Icons.Default.ReceiptLong,
                    color = BrandOrange,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Toggle Category Management
        item {
            Button(
                onClick = { showCategoryMgmt = !showCategoryMgmt },
                colors = ButtonDefaults.buttonColors(containerColor = if (showCategoryMgmt) Slate500 else BrandOrange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (showCategoryMgmt) Icons.Default.Close else Icons.Default.Settings,
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (showCategoryMgmt) "Close Category Manager" else "Manage Store Categories",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Expandable Category Manager Form & List
        if (showCategoryMgmt) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Slate50),
                    border = BorderStroke(1.dp, Slate200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Category Setup Panel", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Slate900)

                        // Inline Add Category Form
                        OutlinedTextField(
                            value = catId,
                            onValueChange = { catId = it },
                            label = { Text("Category ID / slug (e.g., drinks)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandGreen, unfocusedBorderColor = Slate200)
                        )

                        OutlinedTextField(
                            value = catName,
                            onValueChange = { catName = it },
                            label = { Text("Display Name (e.g., Beverages)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandGreen, unfocusedBorderColor = Slate200)
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = catIcon,
                                onValueChange = { catIcon = it },
                                label = { Text("Icon / Emoji") },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandGreen, unfocusedBorderColor = Slate200)
                            )
                            OutlinedTextField(
                                value = catColorHex,
                                onValueChange = { catColorHex = it },
                                label = { Text("Bg Hex Color") },
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandGreen, unfocusedBorderColor = Slate200)
                            )
                        }

                        Button(
                            onClick = {
                                if (catId.isNotEmpty() && catName.isNotEmpty()) {
                                    viewModel.addCategoryDirectly(
                                        id = catId.trim().lowercase(),
                                        name = catName.trim(),
                                        iconName = "eco", // standard fallback
                                        colorHex = if (catColorHex.startsWith("#")) catColorHex else "#F1F5F9"
                                    )
                                    catId = ""
                                    catName = ""
                                    catIcon = "📦"
                                    catColorHex = "#F1F5F9"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Create Category", color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        Divider(color = Slate200, modifier = Modifier.padding(vertical = 4.dp))

                        Text("Current Database Categories:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Slate900)
                        
                        // Categories List with Edit & Delete options
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            categories.forEach { cat ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.White, RoundedCornerShape(8.dp))
                                        .border(1.dp, Slate100, RoundedCornerShape(8.dp))
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .background(getCategoryColor(cat.colorHex), RoundedCornerShape(6.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            val emoji = when (cat.id) {
                                                "veg" -> "🥕"
                                                "fruits" -> "🍎"
                                                "dairy" -> "🥛"
                                                "bakery" -> "🥐"
                                                "meat" -> "🥩"
                                                "chicken" -> "🍗"
                                                "beverages" -> "🥤"
                                                "snacks" -> "🍿"
                                                else -> if (cat.iconName.isNotEmpty() && cat.iconName != "eco") cat.iconName else "📦"
                                            }
                                            Text(emoji, fontSize = 16.sp)
                                        }
                                        Column {
                                            Text(cat.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Slate900)
                                            Text("ID: ${cat.id}", fontSize = 11.sp, color = Slate500)
                                        }
                                    }
                                    
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        // Edit Category Button
                                        IconButton(
                                            onClick = {
                                                editingCategory = cat
                                                editCatName = cat.name
                                                editCatIcon = if (cat.iconName.isNotEmpty() && cat.iconName != "eco") cat.iconName else "📦"
                                                editCatColorHex = cat.colorHex
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit Category",
                                                tint = BrandGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        // Delete Category Button
                                        IconButton(
                                            onClick = { viewModel.deleteCategoryDirectly(cat.id) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete Category",
                                                tint = Color.Red,
                                                modifier = Modifier.size(18.dp)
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

        // Add Product Button
        item {
            Button(
                onClick = { showAddForm = !showAddForm },
                colors = ButtonDefaults.buttonColors(containerColor = if (showAddForm) Color.Gray else BrandGreen),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("admin_add_product_toggle")
            ) {
                Icon(
                    imageVector = if (showAddForm) Icons.Default.Close else Icons.Default.Add,
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (showAddForm) "Close Form" else "Add New Store Product",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Product Form Expandable
        if (showAddForm) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("New Product Setup", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                        OutlinedTextField(
                            value = prodName,
                            onValueChange = { prodName = it },
                            label = { Text("Product Title") },
                            modifier = Modifier.fillMaxWidth().testTag("admin_prod_name_input")
                        )

                        OutlinedTextField(
                            value = prodDesc,
                            onValueChange = { prodDesc = it },
                            label = { Text("Product Description") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = prodPrice,
                                onValueChange = { prodPrice = it },
                                label = { Text("Price ($)") },
                                modifier = Modifier.weight(1f).testTag("admin_prod_price_input")
                            )
                            OutlinedTextField(
                                value = prodDiscPrice,
                                onValueChange = { prodDiscPrice = it },
                                label = { Text("Discount ($)") },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = prodStock,
                                onValueChange = { prodStock = it },
                                label = { Text("Initial Stock") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = prodUnit,
                                onValueChange = { prodUnit = it },
                                label = { Text("Unit (e.g. 1 kg)") },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Category Selector
                        Column {
                            Text("Category Selector", fontSize = 12.sp, color = Color.Gray)
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(top = 4.dp)
                            ) {
                                items(categories) { cat ->
                                    val isSel = prodCategory == cat.id
                                    FilterChip(
                                        selected = isSel,
                                        onClick = { prodCategory = cat.id },
                                        label = { Text(cat.name) }
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (prodName.isNotEmpty() && prodPrice.isNotEmpty() && prodStock.isNotEmpty()) {
                                    viewModel.addNewProduct(
                                        name = prodName,
                                        description = prodDesc,
                                        category = prodCategory,
                                        price = prodPrice.toDoubleOrNull() ?: 1.0,
                                        discountPrice = prodDiscPrice.toDoubleOrNull() ?: prodPrice.toDoubleOrNull() ?: 1.0,
                                        stock = prodStock.toIntOrNull() ?: 10,
                                        unit = if (prodUnit.isNotEmpty()) prodUnit else "1 Pack"
                                    )
                                    // Reset states
                                    prodName = ""
                                    prodDesc = ""
                                    prodPrice = ""
                                    prodDiscPrice = ""
                                    prodStock = ""
                                    prodUnit = ""
                                    showAddForm = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                            modifier = Modifier.fillMaxWidth().testTag("admin_submit_product_button")
                        ) {
                            Text("Save Product to Database", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // PUSH Notifications Broadcasting Console
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Promo Dispatch & Push Notifications", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                    OutlinedTextField(
                        value = pushTitle,
                        onValueChange = { pushTitle = it },
                        placeholder = { Text("Promo Title (e.g. Free Mangoes Today! 🥭)") },
                        modifier = Modifier.fillMaxWidth().testTag("admin_push_title")
                    )

                    OutlinedTextField(
                        value = pushBody,
                        onValueChange = { pushBody = it },
                        placeholder = { Text("Message Body detail description...") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (pushTitle.isNotEmpty() && pushBody.isNotEmpty()) {
                                viewModel.pushCustomNotification(pushTitle, pushBody)
                                pushTitle = ""
                                pushBody = ""
                                pushSuccess = "Campaign dispatched successfully! 🚀"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        modifier = Modifier.fillMaxWidth().testTag("admin_push_button")
                    ) {
                        Text("Broadcast Notification", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    if (pushSuccess.isNotEmpty()) {
                        Text(pushSuccess, color = BrandGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Quick inventory stocks list header
        item {
            Text(
                text = "Live Store Inventory Stock",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
        }

        items(products) { prod ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Slate100),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Slate900)
                            Text("Category: ${prod.category.uppercase()} | Unit: ${prod.unit}", fontSize = 11.sp, color = Slate500, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Slate100)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("List: $${prod.price}", fontSize = 11.sp, color = Slate500, fontWeight = FontWeight.Bold)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(BrandGreenLight)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("Sale: $${prod.discountPrice}", fontSize = 11.sp, color = BrandGreen, fontWeight = FontWeight.Bold)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (prod.stock <= 5) Color(0xFFFFEBEE) else Slate100)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("Stock: ${prod.stock}", fontSize = 11.sp, color = if (prod.stock <= 5) Color.Red else Slate900, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Stock adjust buttons
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { viewModel.updateProductStockDirectly(prod.id, (prod.stock - 1).coerceAtLeast(0)) }) {
                                Icon(imageVector = Icons.Default.Remove, contentDescription = "Reduce stock", tint = Slate500)
                            }
                            Text(prod.stock.toString(), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900, modifier = Modifier.padding(horizontal = 4.dp))
                            IconButton(onClick = { viewModel.updateProductStockDirectly(prod.id, prod.stock + 1) }) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = "Add stock", tint = BrandGreen)
                            }
                        }
                    }

                    Divider(color = Slate100, modifier = Modifier.padding(vertical = 8.dp))

                    // Edit details / Delete action row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                editingProduct = prod
                                editName = prod.name
                                editDesc = prod.description
                                editPrice = prod.price.toString()
                                editDiscPrice = prod.discountPrice.toString()
                                editStock = prod.stock.toString()
                                editUnit = prod.unit
                                editCategory = prod.category
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = BrandGreen)
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit Details", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        TextButton(
                            onClick = { viewModel.deleteProductDirectly(prod.id) },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Delete", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Custom Edit Product Modal/Dialog
    editingProduct?.let { prod ->
        AlertDialog(
            onDismissRequest = { editingProduct = null },
            title = { Text("Edit Store Product Details", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Slate900) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Product Title") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editDesc,
                        onValueChange = { editDesc = it },
                        label = { Text("Product Description") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editPrice,
                            onValueChange = { editPrice = it },
                            label = { Text("Price ($)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = editDiscPrice,
                            onValueChange = { editDiscPrice = it },
                            label = { Text("Discount Price ($)") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editStock,
                            onValueChange = { editStock = it },
                            label = { Text("Inventory Stock") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = editUnit,
                            onValueChange = { editUnit = it },
                            label = { Text("Selling Unit") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Column {
                        Text("Category", fontSize = 12.sp, color = Slate500, fontWeight = FontWeight.Bold)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(top = 4.dp)
                        ) {
                            categories.forEach { cat ->
                                val isSelected = editCategory == cat.id
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { editCategory = cat.id },
                                    label = { Text(cat.name, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pDouble = editPrice.toDoubleOrNull() ?: prod.price
                        val dpDouble = editDiscPrice.toDoubleOrNull() ?: pDouble
                        val sInt = editStock.toIntOrNull() ?: prod.stock
                        viewModel.updateProductDetails(
                            productId = prod.id,
                            name = editName,
                            description = editDesc,
                            category = editCategory,
                            price = pDouble,
                            discountPrice = dpDouble,
                            stock = sInt,
                            unit = editUnit
                        )
                        editingProduct = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                ) {
                    Text("Save Changes", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { editingProduct = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = Slate500)
                ) {
                    Text("Cancel", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Custom Edit Category Modal/Dialog
    editingCategory?.let { cat ->
        AlertDialog(
            onDismissRequest = { editingCategory = null },
            title = { Text("Edit Store Category Details", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Slate900) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("Category Slug ID: ${cat.id}", fontWeight = FontWeight.Bold, color = Slate500, fontSize = 13.sp)

                    OutlinedTextField(
                        value = editCatName,
                        onValueChange = { editCatName = it },
                        label = { Text("Category Display Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editCatIcon,
                        onValueChange = { editCatIcon = it },
                        label = { Text("Icon / Emoji") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editCatColorHex,
                        onValueChange = { editCatColorHex = it },
                        label = { Text("Background Hex Color") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editCatName.isNotEmpty()) {
                            viewModel.addCategoryDirectly(
                                id = cat.id,
                                name = editCatName.trim(),
                                iconName = editCatIcon.trim(),
                                colorHex = if (editCatColorHex.startsWith("#")) editCatColorHex else "#F1F5F9"
                            )
                            editingCategory = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                ) {
                    Text("Save Category", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { editingCategory = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = Slate500)
                ) {
                    Text("Cancel", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, fontSize = 12.sp, color = Color.Gray)
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
        }
    }
}
