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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CartItemEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.ProductEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.ApnaMartViewModel

// Fallback resolver for Category Color
fun getCategoryColor(colorHex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(colorHex))
    } catch (e: Exception) {
        Color(0xFFE8F5E9)
    }
}

// Fallback resolver for Category Icon
fun getCategoryIcon(iconName: String): ImageVector {
    return when (iconName) {
        "eco" -> Icons.Default.Eco
        "apple" -> Icons.Default.Eco
        "restaurant" -> Icons.Default.Restaurant
        "kebab_dining" -> Icons.Default.Flatware
        "water" -> Icons.Default.WaterDrop
        "local_cafe" -> Icons.Default.LocalCafe
        "cake" -> Icons.Default.Cake
        "shopping_bag" -> Icons.Default.ShoppingBag
        "home" -> Icons.Default.Home
        "local_drink" -> Icons.Default.LocalDrink
        "fastfood" -> Icons.Default.Fastfood
        "ac_unit" -> Icons.Default.AcUnit
        else -> Icons.Default.ShoppingBasket
    }
}

@Composable
fun OnboardingSplashView(
    onOnboardingFinished: () -> Unit
) {
    var step by remember { mutableStateOf(1) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFE8F5E9), Color.White)
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Logo / Icon
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.White)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                // Load our generated icon
                Image(
                    painter = painterResource(id = R.drawable.apna_mart_logo_1784152627230),
                    contentDescription = "Apna Mart Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Apna Mart",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = BrandGreen,
                letterSpacing = 1.sp
            )
            Text(
                text = "Freshness Delivered in Minutes!",
                fontSize = 16.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Onboarding Slides contents
            Crossfade(targetState = step, label = "onboarding_slide") { currentStep ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                ) {
                    when (currentStep) {
                        1 -> {
                            Icon(
                                imageVector = Icons.Default.LocalShipping,
                                contentDescription = null,
                                tint = BrandOrange,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Lightning Fast Delivery",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray
                            )
                            Text(
                                text = "We deliver grocery and household items to your doorstep in 10 to 15 minutes.",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp)
                            )
                        }
                        2 -> {
                            Icon(
                                imageVector = Icons.Default.Eco,
                                contentDescription = null,
                                tint = BrandGreen,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "100% Fresh & Organic",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray
                            )
                            Text(
                                text = "Directly sourced from farms. Vegetables, fruits, meat, and premium dairy products.",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp)
                            )
                        }
                        3 -> {
                            Icon(
                                imageVector = Icons.Default.SmartToy,
                                contentDescription = null,
                                tint = BrandGreen,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Smart Gemini AI Companion",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray
                            )
                            Text(
                                text = "Chat with our smart bot for recipes, ingredient recommendations, and quick cart fills.",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Step dots
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { index ->
                    Box(
                        modifier = Modifier
                            .size(if (step == index + 1) 24.dp else 8.dp, 8.dp)
                            .clip(CircleShape)
                            .background(if (step == index + 1) BrandGreen else Color.LightGray)
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = {
                    if (step < 3) {
                        step++
                    } else {
                        onOnboardingFinished()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(56.dp)
                    .testTag("onboarding_next_button")
            ) {
                Text(
                    text = if (step == 3) "Get Started" else "Next",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    viewModel: ApnaMartViewModel,
    onNavigateToDetail: () -> Unit,
    onVoiceSearchTriggered: () -> Unit
) {
    val categories by viewModel.categories.collectAsState()
    val products by viewModel.filteredProducts.collectAsState()
    val defaultAddr by viewModel.defaultAddress.collectAsState()
    val selectedCat by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    var showVoiceDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(bottom = 80.dp)
    ) {
        // 1. Header (Delivery Address)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1.0f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = viewModel.getLabel("delivery_address").uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandGreen,
                            letterSpacing = 0.5.sp
                        )
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(BrandOrange)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {}
                    ) {
                        Text(
                            text = defaultAddr?.details ?: "Sector F-11/1, Islamabad",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = Slate900,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "▼",
                            fontSize = 11.sp,
                            color = BrandGreen
                        )
                    }
                }
                
                // Profile Avatar on the right ("UA" for Umair Ahmed)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Slate100)
                        .border(1.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "UA",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                }
            }
        }

        // 2. Search Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.searchQuery.value = it },
                    placeholder = { Text(viewModel.getLabel("search_hint"), fontSize = 14.sp, color = Slate500) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = Slate400
                        )
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear search",
                                        tint = Slate400
                                    )
                                }
                            }
                            IconButton(onClick = {
                                showVoiceDialog = true
                                viewModel.simulateVoiceSearch { text ->
                                    viewModel.searchQuery.value = text
                                    showVoiceDialog = false
                                }
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Voice Search",
                                    tint = BrandGreen
                                )
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandGreen,
                        unfocusedBorderColor = Slate200,
                        focusedContainerColor = Slate100,
                        unfocusedContainerColor = Slate100,
                        focusedTextColor = Slate900,
                        unfocusedTextColor = Slate900
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_search_input")
                )
            }
        }

        // 3. Hero Banner Slider
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(160.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(BrandGreen)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.grocery_banner_1784152642567),
                    contentDescription = "Promotion banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alpha = 0.45f
                )
                
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawCircle(
                        color = Color(0xFF388E3C),
                        radius = h * 0.5f,
                        center = androidx.compose.ui.geometry.Offset(w + 20f, h + 20f),
                        alpha = 0.5f
                    )
                    drawCircle(
                        color = Color(0xFF81C784),
                        radius = h * 0.2f,
                        center = androidx.compose.ui.geometry.Offset(w - 60f, 30f),
                        alpha = 0.2f,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 8f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(20.dp)
                        .fillMaxWidth(0.7f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(BrandOrange)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "FLASH SALE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = 1.5.sp
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    Text(
                        text = "Flat 50% OFF",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        lineHeight = 28.sp
                    )
                    Text(
                        text = "On all Fresh Vegetables today.",
                        fontSize = 13.sp,
                        color = Color(0xFFC8E6C9),
                        modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                    )
                    
                    Button(
                        onClick = {},
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text(
                            text = "Order Now",
                            color = BrandGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 4. Categories Section
        item {
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Text(
                    text = viewModel.getLabel("categories"),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                    color = Slate900
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // "All" item
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { viewModel.selectedCategory.value = null }
                                .width(72.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (selectedCat == null) BrandGreen else Slate100
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selectedCat == null) Color.Transparent else Slate200.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(16.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Apps,
                                    contentDescription = "All",
                                    tint = if (selectedCat == null) Color.White else Slate500,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "ALL",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedCat == null) BrandGreen else Slate500
                            )
                        }
                    }

                    // Seeded Categories list
                    items(categories) { cat ->
                        val isSelected = selectedCat == cat.id
                        val emoji = when (cat.id) {
                            "veg" -> "🥕"
                            "fruits" -> "🍎"
                            "dairy" -> "🥛"
                            "bakery" -> "🥐"
                            "meat" -> "🥩"
                            "chicken" -> "🍗"
                            "beverages" -> "🥤"
                            "snacks" -> "🍿"
                            else -> "📦"
                        }
                        
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { viewModel.selectedCategory.value = cat.id }
                                .width(72.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSelected) BrandGreen else getCategoryColor(cat.colorHex)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) Color.Transparent else Slate200.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(16.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 28.sp)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = cat.name.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) BrandGreen else Slate500,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 5. Featured Deals Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = viewModel.getLabel("featured_deals"),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
                Text(
                    text = "See All",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandGreen,
                    modifier = Modifier.clickable { }
                )
            }
        }

        // 6. Products Grid
        if (products.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = null,
                            tint = Slate400,
                            modifier = Modifier.size(54.dp)
                        )
                        Text(
                            text = "No fresh products found in this category.",
                            color = Slate500,
                            modifier = Modifier.padding(top = 8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            val chunks = products.chunked(2)
            items(chunks) { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (prod in rowItems) {
                        ProductCard(
                            product = prod,
                            onProductClick = {
                                viewModel.selectedProduct.value = prod
                                onNavigateToDetail()
                            },
                            onAddToCart = { viewModel.addToCart(prod) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // Voice search simulation dialog
    if (showVoiceDialog) {
        AlertDialog(
            onDismissRequest = { showVoiceDialog = false },
            confirmButton = {},
            title = {
                Text(
                    text = "Listening to Your Voice... 🎙️",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandGreen,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    CircularProgressIndicator(color = BrandOrange, strokeWidth = 4.dp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Say things like 'Show fresh red tomatoes' or 'How much is the beef steak?'",
                        color = Slate500,
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp
                    )
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
fun ProductCard(
    product: ProductEntity,
    onProductClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag("product_item_card_${product.id}")
            .clickable { onProductClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate100),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                // Product Graphic fallback
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Slate50),
                    contentAlignment = Alignment.Center
                ) {
                    val tintColor = when (product.category) {
                        "veg" -> Color(0xFF4CAF50)
                        "fruits" -> Color(0xFFFF9800)
                        "meat", "chicken" -> Color(0xFFE53935)
                        else -> BrandGreen
                    }
                    val icon = when (product.category) {
                        "veg" -> Icons.Default.Eco
                        "fruits" -> Icons.Default.Grass
                        "meat" -> Icons.Default.Restaurant
                        "dairy" -> Icons.Default.LocalCafe
                        "bakery" -> Icons.Default.Cake
                        "beverages" -> Icons.Default.LocalDrink
                        "snacks" -> Icons.Default.Fastfood
                        else -> Icons.Default.ShoppingBasket
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = icon,
                            contentDescription = product.name,
                            tint = tintColor,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = product.unit,
                            fontSize = 11.sp,
                            color = Slate500,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Stock status
                if (product.stock <= 5) {
                    Text(
                        text = "Only ${product.stock} left!",
                        fontSize = 11.sp,
                        color = Color.Red,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = "In Stock",
                        fontSize = 11.sp,
                        color = BrandGreen,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Sub-label category reference
                val subLabel = when (product.category) {
                    "veg" -> "Organic"
                    "fruits" -> "Fresh Picked"
                    "dairy" -> "Dairy Fresh"
                    "bakery" -> "Oven Fresh"
                    "beverages" -> "Cold Brew"
                    "snacks" -> "Crispy Eat"
                    else -> "Premium"
                }

                Text(
                    text = subLabel,
                    fontSize = 11.sp,
                    color = Slate400,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Text(
                    text = product.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Price display with discount line and small plus button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        if (product.price > product.discountPrice) {
                            Text(
                                text = "$${product.price}",
                                fontSize = 11.sp,
                                color = Slate400,
                                textDecoration = TextDecoration.LineThrough
                            )
                        } else {
                            Text(
                                text = " ",
                                fontSize = 11.sp
                            )
                        }
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$${product.discountPrice}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Slate900
                            )
                            Text(
                                text = "/${product.unit}",
                                fontSize = 10.sp,
                                color = Slate500,
                                modifier = Modifier.padding(start = 1.dp, bottom = 1.dp)
                            )
                        }
                    }
                    
                    // Small elegant plus button
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(BrandGreen)
                            .clickable { onAddToCart() }
                            .testTag("add_to_cart_btn_${product.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Discount percent label tag
            if (product.price > product.discountPrice) {
                val discPercent = (((product.price - product.discountPrice) / product.price) * 100).toInt()
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(topStart = 24.dp, bottomEnd = 12.dp))
                        .background(BrandOrange)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$discPercent% OFF",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun ProductDetailScreen(
    viewModel: ApnaMartViewModel,
    onNavigateBack: () -> Unit
) {
    val product by viewModel.selectedProduct.collectAsState()
    val cart by viewModel.cartItems.collectAsState()

    val details = product ?: return

    val cartQty = cart.find { it.productId == details.id }?.quantity ?: 0

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text(details.name, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = { onNavigateBack() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .background(MaterialTheme.colorScheme.surface)
        ) {
            // Big Hero Graphic Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(Color(0xFFF1F8E9)),
                contentAlignment = Alignment.Center
            ) {
                val tintColor = when (details.category) {
                    "veg" -> Color(0xFF4CAF50)
                    "fruits" -> Color(0xFFFF9800)
                    "meat", "chicken" -> Color(0xFFE53935)
                    else -> BrandGreen
                }
                val icon = when (details.category) {
                    "veg" -> Icons.Default.Eco
                    "fruits" -> Icons.Default.Grass
                    "meat" -> Icons.Default.Restaurant
                    "dairy" -> Icons.Default.LocalCafe
                    "bakery" -> Icons.Default.Cake
                    "beverages" -> Icons.Default.LocalDrink
                    "snacks" -> Icons.Default.Fastfood
                    else -> Icons.Default.ShoppingBasket
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = icon,
                        contentDescription = details.name,
                        tint = tintColor,
                        modifier = Modifier.size(100.dp)
                    )
                }

                // Promo discount badge
                if (details.price > details.discountPrice) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(BrandOrange)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Save " + String.format("$%.2f", details.price - details.discountPrice),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(20.dp)) {
                // Name & Unit
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = details.name,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Weight/Unit: ${details.unit}",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFFF3E0))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Rating",
                                tint = BrandOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = " ${details.rating}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }

                // Price Row
                Row(
                    modifier = Modifier.padding(top = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$${details.discountPrice}",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandGreen
                    )
                    if (details.price > details.discountPrice) {
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "$${details.price}",
                            fontSize = 18.sp,
                            color = Color.Gray,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 20.dp), color = Color.LightGray.copy(alpha = 0.5f))

                // Description
                Text(
                    text = "Product Details",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = details.description,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 8.dp),
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(40.dp))

                // Buy Now/Cart action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (cartQty > 0) {
                        // Incrementor / Decrementor
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.5.dp, BrandGreen, RoundedCornerShape(16.dp))
                                .padding(horizontal = 8.dp)
                        ) {
                            IconButton(onClick = { viewModel.updateCartQuantity(details.id, cartQty - 1) }) {
                                Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease", tint = BrandGreen)
                            }
                            Text(
                                text = cartQty.toString(),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandGreen
                            )
                            IconButton(onClick = { viewModel.updateCartQuantity(details.id, cartQty + 1) }) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = "Increase", tint = BrandGreen)
                            }
                        }
                    } else {
                        Button(
                            onClick = { viewModel.addToCart(details) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                        ) {
                            Text(viewModel.getLabel("add_to_cart"), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CartScreen(
    viewModel: ApnaMartViewModel,
    onNavigateToCheckout: () -> Unit,
    onExploreProducts: () -> Unit
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val subtotal by viewModel.cartSubtotal.collectAsState()
    val total by viewModel.cartTotal.collectAsState()
    val coupon by viewModel.appliedCoupon.collectAsState()

    var couponInput by remember { mutableStateOf("") }
    var couponError by remember { mutableStateOf("") }
    var couponSuccess by remember { mutableStateOf("") }

    if (cartItems.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE8F5E9)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingBasket,
                        contentDescription = null,
                        tint = BrandGreen,
                        modifier = Modifier.size(54.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = viewModel.getLabel("empty_cart"),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray
                )
                Text(
                    text = "Add farm-fresh goods to checkout our 10-minute lightning delivery.",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp)
                )
                Spacer(modifier = Modifier.height(30.dp))
                Button(
                    onClick = { onExploreProducts() },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Shop Now", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    } else {
        Scaffold(
            topBar = {
                @OptIn(ExperimentalMaterial3Api::class)
                TopAppBar(
                    title = { Text(viewModel.getLabel("cart"), fontWeight = FontWeight.Bold) },
                    actions = {
                        IconButton(onClick = { viewModel.clearCart() }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Clear all", tint = Color.Red)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
            },
            bottomBar = {
                // Checkout sticky bar
                Card(
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Total Bill", fontSize = 12.sp, color = Color.Gray)
                                Text(
                                    text = String.format("$%.2f", total),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandGreen
                                )
                            }
                            Button(
                                onClick = { onNavigateToCheckout() },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .width(180.dp)
                                    .height(50.dp)
                                    .testTag("cart_checkout_button")
                            ) {
                                Text(
                                    viewModel.getLabel("checkout"),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Cart items list
                items(cartItems) { item ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF1F8E9)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Eco,
                                    contentDescription = item.name,
                                    tint = BrandGreen,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Unit: ${item.unit}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = String.format("$%.2f", item.discountPrice),
                                    fontWeight = FontWeight.Bold,
                                    color = BrandGreen,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            // Inc / dec buttons
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFE8F5E9))
                                    .padding(horizontal = 4.dp)
                            ) {
                                IconButton(onClick = { viewModel.updateCartQuantity(item.productId, item.quantity - 1) }) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Decrease",
                                        tint = BrandGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = item.quantity.toString(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = BrandGreen
                                )
                                IconButton(onClick = { viewModel.updateCartQuantity(item.productId, item.quantity + 1) }) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Increase",
                                        tint = BrandGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Coupon application section
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Promo Codes & Coupons",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = couponInput,
                                    onValueChange = { couponInput = it },
                                    placeholder = { Text("Enter APNA50, FRESH20...", fontSize = 12.sp) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BrandGreen,
                                        unfocusedBorderColor = Color.LightGray
                                    ),
                                    modifier = Modifier.weight(1f).height(50.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        couponError = ""
                                        couponSuccess = ""
                                        viewModel.applyCoupon(
                                            code = couponInput,
                                            onSuccess = {
                                                couponSuccess = "Coupon applied successfully! 🎉"
                                            },
                                            onError = { err ->
                                                couponError = err
                                            }
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(50.dp)
                                ) {
                                    Text("Apply", color = Color.White)
                                }
                            }

                            if (couponError.isNotEmpty()) {
                                Text(
                                    text = couponError,
                                    color = Color.Red,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            if (couponSuccess.isNotEmpty()) {
                                Text(
                                    text = couponSuccess,
                                    color = BrandGreen,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            if (coupon != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp)
                                        .background(Color(0xFFFFF3E0))
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Active: ${coupon?.code} (${coupon?.discountPercent}% OFF)",
                                        color = BrandOrange,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    IconButton(
                                        onClick = { viewModel.appliedCoupon.value = null },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove coupon",
                                            tint = Color.Gray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Billing breakdown
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Bill Summary",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            BillSummaryRow("Subtotal", String.format("$%.2f", subtotal))
                            if (coupon != null) {
                                val savings = subtotal * (coupon?.discountPercent ?: 0) / 100.0
                                BillSummaryRow(
                                    "Promo Code Savings",
                                    String.format("-$%.2f", savings),
                                    isGreen = true
                                )
                            }
                            BillSummaryRow("Delivery Fee", "$1.99")
                            BillSummaryRow("GST/Tax (5%)", String.format("$%.2f", (subtotal - (if (coupon != null) subtotal * (coupon?.discountPercent ?: 0) / 100.0 else 0.0)) * viewModel.taxRate))
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            BillSummaryRow(
                                "Total",
                                String.format("$%.2f", total),
                                isBold = true
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BillSummaryRow(
    label: String,
    value: String,
    isGreen: Boolean = false,
    isBold: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = if (isBold) Color.DarkGray else Color.Gray,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            fontSize = if (isBold) 16.sp else 14.sp,
            color = if (isGreen) BrandGreen else if (isBold) BrandGreen else Color.DarkGray,
            fontWeight = if (isBold || isGreen) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun CheckoutScreen(
    viewModel: ApnaMartViewModel,
    onNavigateBack: () -> Unit,
    onOrderPlaced: () -> Unit
) {
    val total by viewModel.cartTotal.collectAsState()
    val defaultAddr by viewModel.defaultAddress.collectAsState()

    var paymentMethod by remember { mutableStateOf("Cash on Delivery") }
    var selectedSlot by remember { mutableStateOf("Instant (10-15 mins)") }

    val timeSlots = listOf(
        "Instant (10-15 mins)",
        "Today (5 PM - 7 PM)",
        "Today (7 PM - 9 PM)",
        "Tomorrow (10 AM - 12 PM)"
    )

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Checkout Order", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { onNavigateBack() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Address details
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Delivery Address",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = BrandOrange
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = defaultAddr?.details ?: "Address Sector F-11/1, Islamabad",
                            fontSize = 14.sp,
                            color = Color.DarkGray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Time Slots
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Delivery Time Slot",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    timeSlots.forEach { slot ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedSlot = slot }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = selectedSlot == slot,
                                onClick = { selectedSlot = slot },
                                colors = RadioButtonDefaults.colors(selectedColor = BrandGreen)
                            )
                            Text(
                                text = slot,
                                fontSize = 14.sp,
                                color = Color.DarkGray,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Payment Methods
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Select Payment Method",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { paymentMethod = "Cash on Delivery" }
                    ) {
                        RadioButton(
                            selected = paymentMethod == "Cash on Delivery",
                            onClick = { paymentMethod = "Cash on Delivery" },
                            colors = RadioButtonDefaults.colors(selectedColor = BrandGreen)
                        )
                        Icon(
                            imageVector = Icons.Default.Payments,
                            contentDescription = null,
                            tint = BrandGreen,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                        Text(
                            text = viewModel.getLabel("cash_on_delivery"),
                            fontSize = 14.sp,
                            color = Color.DarkGray,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { paymentMethod = "Online Card Payment" }
                    ) {
                        RadioButton(
                            selected = paymentMethod == "Online Card Payment",
                            onClick = { paymentMethod = "Online Card Payment" },
                            colors = RadioButtonDefaults.colors(selectedColor = BrandGreen)
                        )
                        Icon(
                            imageVector = Icons.Default.CreditCard,
                            contentDescription = null,
                            tint = BrandOrange,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                        Text(
                            text = viewModel.getLabel("online_payment"),
                            fontSize = 14.sp,
                            color = Color.Gray, // Mocking online card payment
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = {
                    viewModel.placeOrder(paymentMethod, selectedSlot) {
                        onOrderPlaced()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("checkout_place_order_button")
            ) {
                Text(
                    text = viewModel.getLabel("place_order") + " (" + String.format("$%.2f", total) + ")",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun OrderTrackingScreen(
    viewModel: ApnaMartViewModel,
    onNavigateHome: () -> Unit
) {
    val order by viewModel.activeOrder.collectAsState()

    val currentOrder = order ?: return

    val steps = listOf("Confirmed", "Preparing", "Out for Delivery", "Delivered")
    val currentIndex = steps.indexOf(currentOrder.status).coerceAtLeast(0)

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Track Order #${currentOrder.id}", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { onNavigateHome() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Home")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Success Header
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE8F5E9)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = BrandGreen,
                    modifier = Modifier.size(44.dp)
                )
            }
            Text(
                text = "Order Successfully Placed!",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = BrandGreen,
                modifier = Modifier.padding(top = 16.dp)
            )
            Text(
                text = "Estimated delivery: ${currentOrder.deliveryTimeSlot}",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Progress tracking timeline
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "Delivery Progress",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    steps.forEachIndexed { index, step ->
                        val isCompleted = index <= currentIndex
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (isCompleted) BrandGreen else Color.LightGray),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isCompleted) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = step,
                                fontSize = 14.sp,
                                fontWeight = if (index == currentIndex) FontWeight.Bold else FontWeight.Medium,
                                color = if (index == currentIndex) BrandGreen else if (isCompleted) Color.DarkGray else Color.Gray
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Rider Card Mockup
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFE0B2)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PedalBike,
                            contentDescription = null,
                            tint = BrandOrange,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ali Raza (Rider)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Apna Mart Fleet Officer",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                    IconButton(
                        onClick = {},
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFE8F5E9))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "Call rider",
                            tint = BrandGreen
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = { onNavigateHome() },
                colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Continue Shopping", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
