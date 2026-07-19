package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ApnaMartViewModel

sealed class AppScreen {
    object Onboarding : AppScreen()
    object Main : AppScreen()
    object ProductDetail : AppScreen()
    object Checkout : AppScreen()
    object OrderTracking : AppScreen()
}

class MainActivity : ComponentActivity() {
    private val viewModel: ApnaMartViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDark by viewModel.isDarkMode.collectAsState()
            
            MyApplicationTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(viewModel)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(viewModel: ApnaMartViewModel) {
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Onboarding) }
    var customerTab by remember { mutableStateOf(0) }
    var riderTab by remember { mutableStateOf(0) }
    var adminTab by remember { mutableStateOf(0) }

    val currentRole by viewModel.currentUserRole.collectAsState()

    Crossfade(targetState = currentScreen, label = "screen_transition") { screen ->
        when (screen) {
            AppScreen.Onboarding -> {
                OnboardingSplashView(
                    onOnboardingFinished = {
                        currentScreen = AppScreen.Main
                    }
                )
            }
            AppScreen.Main -> {
                MainLayout(
                    viewModel = viewModel,
                    customerTab = customerTab,
                    onCustomerTabSelected = { customerTab = it },
                    riderTab = riderTab,
                    onRiderTabSelected = { riderTab = it },
                    adminTab = adminTab,
                    onAdminTabSelected = { adminTab = it },
                    onNavigateToDetail = {
                        currentScreen = AppScreen.ProductDetail
                    },
                    onNavigateToCheckout = {
                        currentScreen = AppScreen.Checkout
                    }
                )
            }
            AppScreen.ProductDetail -> {
                ProductDetailScreen(
                    viewModel = viewModel,
                    onNavigateBack = {
                        currentScreen = AppScreen.Main
                    }
                )
            }
            AppScreen.Checkout -> {
                CheckoutScreen(
                    viewModel = viewModel,
                    onNavigateBack = {
                        currentScreen = AppScreen.Main
                    },
                    onOrderPlaced = {
                        currentScreen = AppScreen.OrderTracking
                    }
                )
            }
            AppScreen.OrderTracking -> {
                OrderTrackingScreen(
                    viewModel = viewModel,
                    onNavigateHome = {
                        currentScreen = AppScreen.Main
                        customerTab = 0 // Reset to home catalog
                    }
                )
            }
        }
    }
}

@Composable
fun MainLayout(
    viewModel: ApnaMartViewModel,
    customerTab: Int,
    onCustomerTabSelected: (Int) -> Unit,
    riderTab: Int,
    onRiderTabSelected: (Int) -> Unit,
    adminTab: Int,
    onAdminTabSelected: (Int) -> Unit,
    onNavigateToDetail: () -> Unit,
    onNavigateToCheckout: () -> Unit
) {
    val currentRole by viewModel.currentUserRole.collectAsState()

    Scaffold(
        bottomBar = {
            CustomBottomNavigationBar(
                viewModel = viewModel,
                currentRole = currentRole,
                customerTab = customerTab,
                onCustomerTabSelected = onCustomerTabSelected,
                riderTab = riderTab,
                onRiderTabSelected = onRiderTabSelected,
                adminTab = adminTab,
                onAdminTabSelected = onAdminTabSelected
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentRole) {
                "Rider" -> {
                    when (riderTab) {
                        0 -> RiderDashboardScreen(viewModel = viewModel)
                        1 -> ProfileScreen(viewModel = viewModel)
                    }
                }
                "Admin" -> {
                    when (adminTab) {
                        0 -> AdminDashboardScreen(viewModel = viewModel)
                        1 -> ProfileScreen(viewModel = viewModel)
                    }
                }
                else -> {
                    // Customer Role
                    when (customerTab) {
                        0 -> HomeScreen(
                            viewModel = viewModel,
                            onNavigateToDetail = onNavigateToDetail,
                            onVoiceSearchTriggered = {}
                        )
                        1 -> AiBotScreen(viewModel = viewModel)
                        2 -> CartScreen(
                            viewModel = viewModel,
                            onNavigateToCheckout = onNavigateToCheckout,
                            onExploreProducts = { onCustomerTabSelected(0) }
                        )
                        3 -> ProfileScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun CustomBottomNavigationBar(
    viewModel: ApnaMartViewModel,
    currentRole: String,
    customerTab: Int,
    onCustomerTabSelected: (Int) -> Unit,
    riderTab: Int,
    onRiderTabSelected: (Int) -> Unit,
    adminTab: Int,
    onAdminTabSelected: (Int) -> Unit
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val totalCartCount = cartItems.sumOf { it.quantity }

    val tabs = when (currentRole) {
        "Rider" -> listOf(
            TabItem("Rider Panel", "🛵", "earn_dashboard", 0),
            TabItem("Profile", "👤", "profile", 1)
        )
        "Admin" -> listOf(
            TabItem("Admin Panel", "⚙️", "admin_panel", 0),
            TabItem("Profile", "👤", "profile", 1)
        )
        else -> listOf(
            TabItem("Home", "🏠", "home", 0),
            TabItem("AI Bot", "🤖", "ai_assistant", 1),
            TabItem("Cart", "🛒", "cart", 2),
            TabItem("Profile", "👤", "profile", 3)
        )
    }

    val activeTab = when (currentRole) {
        "Rider" -> riderTab
        "Admin" -> adminTab
        else -> customerTab
    }

    val onTabSelected: (Int) -> Unit = { index ->
        when (currentRole) {
            "Rider" -> onRiderTabSelected(index)
            "Admin" -> onAdminTabSelected(index)
            else -> onCustomerTabSelected(index)
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Slate100)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val isSelected = activeTab == tab.index
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onTabSelected(tab.index) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 54.dp, height = 32.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) BrandGreenLight else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Box {
                            Text(
                                text = tab.icon,
                                fontSize = 18.sp
                            )
                            if (currentRole == "Customer" && tab.index == 2 && totalCartCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 8.dp, y = (-6).dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(BrandOrange),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = totalCartCount.toString(),
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = viewModel.getLabel(tab.labelKey),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) BrandGreen else Slate400,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

data class TabItem(val title: String, val icon: String, val labelKey: String, val index: Int)
