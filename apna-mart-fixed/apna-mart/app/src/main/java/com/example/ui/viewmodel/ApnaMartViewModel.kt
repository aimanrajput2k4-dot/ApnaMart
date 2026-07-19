package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiClient
import com.example.data.api.GeminiContent
import com.example.data.api.GeminiPart
import com.example.data.db.AppDatabase
import com.example.data.model.*
import com.example.data.repository.ApnaMartRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ChatMessage(
    val sender: String, // "user" or "ai"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class ApnaMartViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = ApnaMartRepository(db)

    // Lang & Theme Preferences (State-backed)
    val language = MutableStateFlow("en") // "en" for English, "ur" for Urdu
    val isDarkMode = MutableStateFlow(false)

    // Active User Role Switcher
    val currentUserRole = MutableStateFlow("Customer") // "Customer", "Rider", "Admin"
    val isOwnerUnlocked = MutableStateFlow(false) // Safe-guard gate for Rider & Admin access

    // Flows from Room DB Repository
    val categories: StateFlow<List<CategoryEntity>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val products: StateFlow<List<ProductEntity>> = repository.products
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItems: StateFlow<List<CartItemEntity>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderEntity>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val addresses: StateFlow<List<AddressEntity>> = repository.addresses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val coupons: StateFlow<List<CouponEntity>> = repository.coupons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val riders: StateFlow<List<RiderEntity>> = repository.riders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Selection State
    val selectedProduct = MutableStateFlow<ProductEntity?>(null)
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow<String?>(null) // null means all
    val appliedCoupon = MutableStateFlow<CouponEntity?>(null)
    val activeOrder = MutableStateFlow<OrderEntity?>(null) // used for tracking screen

    // Default Address computation
    val defaultAddress: StateFlow<AddressEntity?> = repository.addresses
        .map { list -> list.find { it.isDefault } ?: list.firstOrNull() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Search and category-filtered products flow
    val filteredProducts: StateFlow<List<ProductEntity>> = combine(
        products, searchQuery, selectedCategory
    ) { prods, query, cat ->
        var list = prods
        if (!cat.isNullOrEmpty()) {
            list = list.filter { it.category == cat }
        }
        if (query.isNotEmpty()) {
            list = list.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true)
            }
        }
        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI Chat Bot state
    val chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage("ai", "Hello! I am Apna Mart AI. I can recommend fresh recipes, suggest ingredients, count calories, and search our catalog. What are you looking to cook today? 🥦")
        )
    )
    val isChatLoading = MutableStateFlow(false)

    // Checkout Calculations
    val cartSubtotal: StateFlow<Double> = cartItems.map { items ->
        items.sumOf { it.discountPrice * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val deliveryFee = MutableStateFlow(1.99)
    val taxRate = 0.05 // 5% tax

    val cartTotal: StateFlow<Double> = combine(
        cartSubtotal, appliedCoupon, deliveryFee
    ) { subtotal, coupon, delivery ->
        if (subtotal == 0.0) return@combine 0.0
        val discount = if (coupon != null) (subtotal * coupon.discountPercent / 100.0) else 0.0
        val taxableAmount = subtotal - discount
        val tax = taxableAmount * taxRate
        (taxableAmount + tax + delivery).coerceAtLeast(0.0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Language switcher label helper
    fun getLabel(key: String): String {
        val urduMap = mapOf(
            "delivery_address" to "ڈیلیوری کا پتہ",
            "search_hint" to "پروڈکٹس تلاش کریں...",
            "categories" to "اقسام",
            "popular_products" to "مقبول پروڈکٹس",
            "featured_deals" to "خاص ڈیلز",
            "add_to_cart" to "کارٹ میں شامل کریں",
            "cart" to "کارٹ",
            "checkout" to "چیک آؤٹ",
            "total" to "کل رقم",
            "place_order" to "آرڈر دیں",
            "order_tracking" to "آرڈر ٹریکنگ",
            "profile" to "پروفائل",
            "admin_panel" to "ایڈمن پینل",
            "rider_app" to "رائڈر پینل",
            "ai_assistant" to "اے آئی اسسٹنٹ",
            "empty_cart" to "آپ کا کارٹ خالی ہے!",
            "apply_coupon" to "کوپن لگائیں",
            "cash_on_delivery" to "کیش آن ڈیلیوری",
            "online_payment" to "آن لائن کارڈ پیمنٹ",
            "order_status" to "آرڈر کی حالت",
            "earn_dashboard" to "آمدنی کا ڈیش بورڈ"
        )
        val englishMap = mapOf(
            "delivery_address" to "Delivery Address",
            "search_hint" to "Search fresh products...",
            "categories" to "Categories",
            "popular_products" to "Popular Products",
            "featured_deals" to "Featured Deals",
            "add_to_cart" to "Add to Cart",
            "cart" to "Cart",
            "checkout" to "Checkout",
            "total" to "Total Amount",
            "place_order" to "Place Order",
            "order_tracking" to "Order Tracking",
            "profile" to "Profile",
            "admin_panel" to "Admin Panel",
            "rider_app" to "Rider Panel",
            "ai_assistant" to "AI Assistant",
            "empty_cart" to "Your cart is empty!",
            "apply_coupon" to "Apply Coupon",
            "cash_on_delivery" to "Cash on Delivery",
            "online_payment" to "Online Card Payment",
            "order_status" to "Order Status",
            "earn_dashboard" to "Earnings Dashboard"
        )
        return if (language.value == "ur") {
            urduMap[key] ?: (englishMap[key] ?: key)
        } else {
            englishMap[key] ?: key
        }
    }

    // Customer Operations
    fun addToCart(product: ProductEntity) {
        viewModelScope.launch {
            repository.addToCart(product)
        }
    }

    fun updateCartQuantity(productId: String, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(productId, quantity)
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    fun applyCoupon(code: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val coupon = repository.checkCoupon(code)
            if (coupon != null) {
                if (cartSubtotal.value >= coupon.minOrderAmount) {
                    appliedCoupon.value = coupon
                    onSuccess()
                } else {
                    onError("Min order of $${coupon.minOrderAmount} required.")
                }
            } else {
                onError("Invalid coupon code.")
            }
        }
    }

    fun placeOrder(
        paymentMethod: String,
        timeSlot: String,
        onOrderPlaced: (OrderEntity) -> Unit
    ) {
        val items = cartItems.value
        val sub = cartSubtotal.value
        if (items.isEmpty()) return

        viewModelScope.launch {
            val address = defaultAddress.value?.details ?: "Default Location Islamabad"
            val total = cartTotal.value

            // Serialize items to clean readable string
            val itemsString = items.joinToString("\n") { "${it.quantity}x ${it.name} (${it.unit})" }

            val order = repository.placeOrder(
                customerName = "Umair Ahmed",
                items = items,
                totalAmount = total,
                deliveryAddress = address,
                paymentMethod = paymentMethod,
                deliveryTimeSlot = timeSlot,
                itemsJson = itemsString
            )
            appliedCoupon.value = null
            activeOrder.value = order
            onOrderPlaced(order)
        }
    }

    fun addAddress(label: String, details: String, name: String, phone: String) {
        viewModelScope.launch {
            val id = "addr_" + System.currentTimeMillis()
            repository.addAddress(AddressEntity(id, label, details, name, phone))
        }
    }

    fun deleteAddress(id: String) {
        viewModelScope.launch {
            repository.deleteAddress(id)
        }
    }

    fun setDefaultAddress(id: String) {
        viewModelScope.launch {
            repository.selectDefaultAddress(id)
        }
    }

    // AI Chat Assistant Integration with Gemini API
    fun sendChatMessage(text: String) {
        if (text.trim().isEmpty()) return
        
        val userMsg = ChatMessage("user", text)
        chatMessages.value = chatMessages.value + userMsg
        isChatLoading.value = true

        viewModelScope.launch {
            // Build simple context instruction
            val systemInstruction = """
                You are Apna Mart AI, a brilliant virtual grocery assistant for Apna Mart mobile app in Pakistan.
                We sell fresh organic vegetables, juicy fruits, meat, chicken, dairy, bakery, beverages, snacks, etc.
                Be polite, friendly, and brief (2-3 sentences max). Suggest ingredients or recipes if they ask.
                If they want to cook something (e.g. Biryani, Omelette), list the ingredients we have in store and suggest adding them.
                Our available products include: Potatoes, Tomatoes, Bell Peppers, Spinach, Apples, Bananas, Strawberries, Steak, Chicken Breast, Salmon, Milk, Yogurt, Cheese, Sourdough, Cookies, Basmati Rice, Olive Oil.
                Always encourage them to browse categories or ask to add items directly!
            """.trimIndent()

            // Prepare history structure for direct REST API
            val historyContent = chatMessages.value.takeLast(10).map { msg ->
                GeminiContent(
                    parts = listOf(GeminiPart(msg.text)),
                    role = if (msg.sender == "user") "user" else "model"
                )
            }

            val response = GeminiClient.getChatResponse(
                prompt = text,
                systemInstruction = systemInstruction,
                history = historyContent.dropLast(1) // exclude current message which getChatResponse appends
            )

            chatMessages.value = chatMessages.value + ChatMessage("ai", response)
            isChatLoading.value = false
        }
    }

    // Voice search simulation helper
    fun simulateVoiceSearch(onTextDetected: (String) -> Unit) {
        val voiceQueries = listOf(
            "Show me fresh red tomatoes",
            "Do you have organic cheddar cheese?",
            "How much is the Salmon fillet?",
            "Show vegetables category",
            "Suggest recipe for easy chicken stir fry"
        )
        val detected = voiceQueries.random()
        onTextDetected(detected)
    }

    // Rider Operations
    fun updateOrderStatus(orderId: String, status: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status)
            // If delivered, update rider earnings and refresh order tracker
            if (status == "Delivered") {
                val assignedRider = activeOrder.value?.riderId ?: "r_ali"
                repository.addRiderEarnings(assignedRider, 5.00) // 5 dollars/rupees flat delivery tip/fee
            }
            // Refresh active tracking order if its state updated
            val currentTracking = activeOrder.value
            if (currentTracking?.id == orderId) {
                activeOrder.value = currentTracking.copy(status = status)
            }
        }
    }

    // Admin Operations
    fun addNewProduct(
        name: String,
        description: String,
        category: String,
        price: Double,
        discountPrice: Double,
        stock: Int,
        unit: String
    ) {
        viewModelScope.launch {
            val newProd = ProductEntity(
                id = "p_admin_" + System.currentTimeMillis().toString().takeLast(4),
                name = name,
                description = description,
                category = category,
                price = price,
                discountPrice = discountPrice,
                imageResId = 0, // default placeholder
                stock = stock,
                rating = 4.0 + (Math.random() * 1.0),
                unit = unit,
                isFeatured = true,
                isPopular = false
            )
            val updatedList = products.value.toMutableList().apply { add(0, newProd) }
            db.productDao().insertProducts(listOf(newProd))
            repository.addNotification("New Arrival! 🎉", "$name is now available in our $category catalog at just $${discountPrice}!")
        }
    }

    fun updateProductStockDirectly(productId: String, stock: Int) {
        viewModelScope.launch {
            db.productDao().updateProductStock(productId, stock)
        }
    }

    fun deleteProductDirectly(productId: String) {
        viewModelScope.launch {
            db.productDao().deleteProductById(productId)
        }
    }

    fun updateProductDetails(
        productId: String,
        name: String,
        description: String,
        category: String,
        price: Double,
        discountPrice: Double,
        stock: Int,
        unit: String
    ) {
        viewModelScope.launch {
            val existing = db.productDao().getProductById(productId)
            if (existing != null) {
                val updated = existing.copy(
                    name = name,
                    description = description,
                    category = category,
                    price = price,
                    discountPrice = discountPrice,
                    stock = stock,
                    unit = unit
                )
                db.productDao().updateProduct(updated)
            }
        }
    }

    fun addCategoryDirectly(id: String, name: String, iconName: String, colorHex: String) {
        viewModelScope.launch {
            val newCat = CategoryEntity(id, name, iconName, colorHex)
            db.categoryDao().insertCategory(newCat)
        }
    }

    fun deleteCategoryDirectly(categoryId: String) {
        viewModelScope.launch {
            db.categoryDao().deleteCategoryById(categoryId)
        }
    }

    fun pushCustomNotification(title: String, body: String) {
        viewModelScope.launch {
            repository.addNotification(title, body)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markNotificationsRead()
        }
    }
}
