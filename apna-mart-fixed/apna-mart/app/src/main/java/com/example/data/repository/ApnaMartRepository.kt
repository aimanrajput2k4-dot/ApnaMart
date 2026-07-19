package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.db.*
import com.example.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ApnaMartRepository(private val db: AppDatabase) {

    private val categoryDao = db.categoryDao()
    private val productDao = db.productDao()
    private val cartDao = db.cartDao()
    private val orderDao = db.orderDao()
    private val addressDao = db.addressDao()
    private val couponDao = db.couponDao()
    private val notificationDao = db.notificationDao()
    private val riderDao = db.riderDao()

    // Flow getters
    val categories: Flow<List<CategoryEntity>> = categoryDao.getAllCategories()
    val products: Flow<List<ProductEntity>> = productDao.getAllProducts()
    val cartItems: Flow<List<CartItemEntity>> = cartDao.getCartItems()
    val orders: Flow<List<OrderEntity>> = orderDao.getAllOrders()
    val addresses: Flow<List<AddressEntity>> = addressDao.getAllAddresses()
    val coupons: Flow<List<CouponEntity>> = couponDao.getAllCoupons()
    val notifications: Flow<List<NotificationEntity>> = notificationDao.getAllNotifications()
    val riders: Flow<List<RiderEntity>> = riderDao.getAllRiders()

    init {
        // Trigger seeding in a background coroutine
        CoroutineScope(Dispatchers.IO).launch {
            seedDatabase()
        }
    }

    // Seeding engine
    private suspend fun seedDatabase() = withContext(Dispatchers.IO) {
        try {
            val existingCats = categories.first()
            if (existingCats.isEmpty()) {
                Log.d("ApnaMartRepository", "Database is empty. Seeding database...")
                
                // 1. Seed Categories
                val sampleCategories = listOf(
                    CategoryEntity("veg", "Vegetables", "eco", "#E8F5E9"),
                    CategoryEntity("fruits", "Fruits", "apple", "#FFF3E0"),
                    CategoryEntity("meat", "Fresh Meat", "restaurant", "#FFEBEE"),
                    CategoryEntity("chicken", "Chicken", "kebab_dining", "#FFFDE7"),
                    CategoryEntity("fish", "Fish", "water", "#E0F7FA"),
                    CategoryEntity("dairy", "Dairy & Eggs", "local_cafe", "#F3E5F5"),
                    CategoryEntity("bakery", "Bakery", "cake", "#EFEBE9"),
                    CategoryEntity("grocery", "Grocery & Staples", "shopping_bag", "#E8EAF6"),
                    CategoryEntity("household", "Household", "home", "#E0F2F1"),
                    CategoryEntity("beverages", "Beverages", "local_drink", "#F1F8E9"),
                    CategoryEntity("snacks", "Snacks", "fastfood", "#FFFDE7"),
                    CategoryEntity("frozen", "Frozen Food", "ac_unit", "#E1F5FE")
                )
                categoryDao.insertCategories(sampleCategories)

                // 2. Seed Products
                val sampleProducts = listOf(
                    // Vegetables
                    ProductEntity("v1", "Organic Potatoes", "Farm-fresh premium quality organic brown potatoes. Ideal for baking, frying, or boiling.", "veg", 1.99, 1.49, 0, 80, 4.5, "1 kg", isFeatured = true, isPopular = true),
                    ProductEntity("v2", "Fresh Red Tomatoes", "Plump, red, and juicy vine-ripened tomatoes. Perfect for salads, sauces, and local curries.", "veg", 2.49, 1.99, 0, 45, 4.7, "500 g", isFeatured = true, isPopular = false),
                    ProductEntity("v3", "Green Bell Peppers", "Crisp, crunchy, and freshly harvested green capsicum bell peppers. High in Vitamin C.", "veg", 2.99, 2.29, 0, 30, 4.3, "3 Pcs", isFeatured = false, isPopular = true),
                    ProductEntity("v4", "Fresh Farm Spinach", "Tender, green, iron-rich fresh spinach leaves. Pre-washed and ready to cook.", "veg", 1.50, 1.10, 0, 25, 4.6, "250 g Bunch", isFeatured = false, isPopular = false),
                    
                    // Fruits
                    ProductEntity("f1", "Royal Gala Apples", "Sweet, crisp, and beautifully red gala apples directly from organic orchards.", "fruits", 4.99, 3.99, 0, 50, 4.8, "1 kg", isFeatured = true, isPopular = true),
                    ProductEntity("f2", "Fresh Yellow Bananas", "Rich in potassium, sweet, and perfectly yellow dessert bananas. Energy packed.", "fruits", 2.99, 2.49, 0, 60, 4.5, "1 Dozen", isFeatured = false, isPopular = true),
                    ProductEntity("f3", "Sweet Strawberries", "Premium, selected fresh red sweet strawberries. High aroma and flavor.", "fruits", 3.99, 2.99, 0, 15, 4.9, "250 g Box", isFeatured = true, isPopular = true),
                    
                    // Meat, Chicken & Fish
                    ProductEntity("m1", "Premium Beef Steak", "Thick cut lean beef steak, pasture-raised, tenderized and vacuum packed.", "meat", 12.99, 10.99, 0, 12, 4.6, "500 g", isFeatured = true, isPopular = false),
                    ProductEntity("c1", "Fresh Chicken Breast", "Boneless, skinless, premium chicken breast fillets. Clean cut, hygienic, rich in lean protein.", "chicken", 7.99, 6.49, 0, 20, 4.7, "1 kg", isFeatured = true, isPopular = true),
                    ProductEntity("fi1", "Fresh Salmon Fillet", "Rich in Omega-3 fatty acids, skin-on fresh Norwegian salmon fillets.", "fish", 14.99, 12.99, 0, 10, 4.9, "300 g Piece", isFeatured = true, isPopular = true),

                    // Dairy
                    ProductEntity("d1", "Organic Farm Milk", "Pure, pasteurized, high-fat dairy milk. Sourced from local grass-fed cows.", "dairy", 1.89, 1.59, 0, 90, 4.8, "1 Liter", isFeatured = true, isPopular = true),
                    ProductEntity("d2", "Greek Style Yogurt", "Thick, creamy, and high-protein Greek yogurt. No added preservatives.", "dairy", 3.49, 2.89, 0, 30, 4.5, "450 g Cup", isFeatured = false, isPopular = true),
                    ProductEntity("d3", "Organic Cheddar Cheese", "Gently aged, rich and sharp organic yellow cheddar cheese block.", "dairy", 4.99, 3.99, 0, 25, 4.6, "200 g Block", isFeatured = false, isPopular = false),

                    // Bakery
                    ProductEntity("b1", "Fresh Sourdough Bread", "Artisanal, freshly baked crusty sourdough loaf with a soft, airy interior.", "bakery", 3.99, 3.19, 0, 15, 4.7, "1 Loaf", isFeatured = true, isPopular = false),
                    ProductEntity("b2", "Chocolate Chip Cookies", "Soft-baked gourmet chocolate chip cookies loaded with rich cocoa chunks.", "bakery", 2.99, 2.29, 0, 18, 4.8, "6 Pcs Pack", isFeatured = false, isPopular = true),

                    // Grocery
                    ProductEntity("g1", "Basmati Rice Premium", "Extra-long grain aromatic basmati rice. Aged to perfection for fluffy texture.", "grocery", 6.99, 5.49, 0, 40, 4.7, "2 kg Bag", isFeatured = true, isPopular = true),
                    ProductEntity("g2", "Extra Virgin Olive Oil", "Cold-pressed extra virgin olive oil from Spain. Rich flavor, healthy cooking.", "grocery", 8.99, 7.49, 0, 20, 4.8, "500 ml Bottle", isFeatured = false, isPopular = true),

                    // Household
                    ProductEntity("h1", "Eco Dishwashing Liquid", "Natural, lemon-scented biodegradable dishwashing soap. Gentle on hands.", "household", 3.49, 2.99, 0, 35, 4.2, "500 ml Bottle", isFeatured = false, isPopular = false),

                    // Beverages
                    ProductEntity("bev1", "Cold Pressed Orange Juice", "100% natural, freshly squeezed orange juice, no added sugars or flavors.", "beverages", 4.49, 3.79, 0, 30, 4.6, "1 Liter Bottle", isFeatured = false, isPopular = true),

                    // Snacks
                    ProductEntity("s1", "Organic Sea Salt Potato Chips", "Kettle-cooked organic potato chips sprinkled with mineral-rich sea salt.", "snacks", 2.49, 1.99, 0, 40, 4.4, "150 g Bag", isFeatured = false, isPopular = true),

                    // Frozen
                    ProductEntity("fr1", "Frozen Tender Green Peas", "Sweet green garden peas, frozen immediately after harvest to preserve freshness.", "frozen", 2.29, 1.79, 0, 40, 4.5, "500 g Bag", isFeatured = false, isPopular = false)
                )
                productDao.insertProducts(sampleProducts)

                // 3. Seed Coupons
                val sampleCoupons = listOf(
                    CouponEntity("APNA50", 50, "Get a flat 50% discount on your entire order!", 10.00),
                    CouponEntity("FRESH20", 20, "Enjoy 20% savings on farm-fresh organic grocery items.", 5.00),
                    CouponEntity("WELCOME10", 10, "Get 10% off your first grocery haul.", 0.00)
                )
                couponDao.insertCoupons(sampleCoupons)

                // 4. Seed Riders
                val sampleRiders = listOf(
                    RiderEntity("r_ali", "Ali Raza", "+92-301-1234567", "Active/Available", 15.50),
                    RiderEntity("r_usman", "Usman Ahmed", "+92-321-7654321", "Active/Available", 28.00),
                    RiderEntity("r_zain", "Zain Malik", "+92-333-9876543", "Delivering", 45.00)
                )
                for (r in sampleRiders) {
                    riderDao.insertRider(r)
                }

                // 5. Seed Default Address
                val sampleAddress = AddressEntity(
                    id = "addr_1",
                    label = "Home",
                    details = "Apartment 4B, Sector F-11/1, Islamabad, Pakistan",
                    receiverName = "Umair Ahmed",
                    receiverPhone = "+92-300-1122334",
                    isDefault = true
                )
                addressDao.insertAddress(sampleAddress)

                // 6. Seed Welcome Notification
                val sampleNotification = NotificationEntity(
                    title = "Welcome to Apna Mart! 🛒",
                    body = "Assalam-o-Alaikum! Get up to 50% flat discount today using promo code APNA50. Happy shopping!"
                )
                notificationDao.insertNotification(sampleNotification)

                Log.d("ApnaMartRepository", "Database seeding completed successfully.")
            } else {
                Log.d("ApnaMartRepository", "Database already seeded. Skipping...")
            }
        } catch (e: Exception) {
            Log.e("ApnaMartRepository", "Error seeding database: ", e)
        }
    }

    // Product search and filter methods
    fun searchProducts(query: String): Flow<List<ProductEntity>> {
        return productDao.searchProducts(query)
    }

    fun getProductsByCategory(category: String): Flow<List<ProductEntity>> {
        return productDao.getProductsByCategory(category)
    }

    suspend fun getProductById(id: String): ProductEntity? {
        return productDao.getProductById(id)
    }

    // Cart methods
    suspend fun addToCart(product: ProductEntity, quantity: Int = 1) {
        val cartItem = CartItemEntity(
            productId = product.id,
            name = product.name,
            price = product.price,
            discountPrice = product.discountPrice,
            imageResId = product.imageResId,
            unit = product.unit,
            quantity = quantity
        )
        cartDao.insertCartItem(cartItem)
    }

    suspend fun removeFromCart(productId: String) {
        cartDao.deleteCartItem(productId)
    }

    suspend fun updateCartQuantity(productId: String, quantity: Int) {
        if (quantity <= 0) {
            cartDao.deleteCartItem(productId)
        } else {
            cartDao.updateCartQuantity(productId, quantity)
        }
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }

    // Order methods
    suspend fun placeOrder(
        customerName: String,
        items: List<CartItemEntity>,
        totalAmount: Double,
        deliveryAddress: String,
        paymentMethod: String,
        deliveryTimeSlot: String,
        itemsJson: String
    ): OrderEntity {
        val orderId = "ORD-" + System.currentTimeMillis().toString().takeLast(6)
        
        // Pick an available rider randomly or assign ALI
        val availableRiders = riders.first().filter { it.status == "Active/Available" }
        val assignedRider = availableRiders.firstOrNull() ?: RiderEntity("r_ali", "Ali Raza", "+92-301-1234567", "Active/Available", 15.5)

        val newOrder = OrderEntity(
            id = orderId,
            customerName = customerName,
            itemsJson = itemsJson,
            totalAmount = totalAmount,
            deliveryAddress = deliveryAddress,
            paymentMethod = paymentMethod,
            status = "Confirmed", // pending -> confirmed
            deliveryTimeSlot = deliveryTimeSlot,
            riderId = assignedRider.id
        )

        orderDao.insertOrder(newOrder)

        // Reduce stock for products in background
        for (item in items) {
            val prod = productDao.getProductById(item.productId)
            if (prod != null) {
                val newStock = (prod.stock - item.quantity).coerceAtLeast(0)
                productDao.updateProductStock(item.productId, newStock)
            }
        }

        // Add a notification
        val notification = NotificationEntity(
            title = "Order Placed! 📍",
            body = "Your order $orderId has been placed. Rider ${assignedRider.name} will deliver it during the $deliveryTimeSlot slot."
        )
        notificationDao.insertNotification(notification)

        // Clear cart
        cartDao.clearCart()

        return newOrder
    }

    suspend fun updateOrderStatus(orderId: String, status: String) {
        orderDao.updateOrderStatus(orderId, status)
        
        // Add status notification
        val notificationTitle = when (status) {
            "Confirmed" -> "Order Confirmed! ✅"
            "Preparing" -> "Order is being packed! 📦"
            "Out for Delivery" -> "Order is out for delivery! 🛵"
            "Delivered" -> "Order Delivered! 📍"
            "Cancelled" -> "Order Cancelled ❌"
            else -> "Order Update"
        }
        val notificationBody = "Your order $orderId status is now: $status."
        notificationDao.insertNotification(
            NotificationEntity(title = notificationTitle, body = notificationBody)
        )
    }

    // Address methods
    suspend fun addAddress(address: AddressEntity) {
        addressDao.insertAddress(address)
    }

    suspend fun deleteAddress(id: String) {
        addressDao.deleteAddress(id)
    }

    suspend fun selectDefaultAddress(addressId: String) {
        addressDao.setDefaultAddress(addressId)
    }

    // Coupon methods
    suspend fun checkCoupon(code: String): CouponEntity? {
        return couponDao.getCouponByCode(code.uppercase().trim())
    }

    // Notification methods
    suspend fun addNotification(title: String, body: String) {
        notificationDao.insertNotification(NotificationEntity(title = title, body = body))
    }

    suspend fun markNotificationsRead() {
        notificationDao.markAllAsRead()
    }

    // Rider Methods
    suspend fun addRider(rider: RiderEntity) {
        riderDao.insertRider(rider)
    }

    suspend fun updateRiderStatus(riderId: String, status: String) {
        riderDao.updateRiderStatus(riderId, status)
    }

    suspend fun addRiderEarnings(riderId: String, amount: Double) {
        riderDao.addRiderEarnings(riderId, amount)
    }
}
