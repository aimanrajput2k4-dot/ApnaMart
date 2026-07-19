package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val iconName: String, // Name of Material Icon or system icon
    val colorHex: String  // Card color background hex (Material 3 style)
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val category: String,
    val price: Double,
    val discountPrice: Double,
    val imageResId: Int, // Local image reference (0 for default icon load)
    val stock: Int,
    val rating: Double,
    val unit: String, // e.g., "1 kg", "500 g", "1 Liter", "1 Pack"
    val isFeatured: Boolean,
    val isPopular: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: String,
    val name: String,
    val price: Double,
    val discountPrice: Double,
    val imageResId: Int,
    val unit: String,
    val quantity: Int
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val customerName: String,
    val itemsJson: String, // JSON serialization of cart items list
    val totalAmount: Double,
    val deliveryAddress: String,
    val paymentMethod: String, // "Cash on Delivery", "Online Card Payment"
    val status: String, // Pending, Confirmed, Preparing, Out for Delivery, Delivered, Cancelled
    val createdAt: Long = System.currentTimeMillis(),
    val deliveryTimeSlot: String,
    val riderId: String? = null
)

@Entity(tableName = "addresses")
data class AddressEntity(
    @PrimaryKey val id: String,
    val label: String, // "Home", "Office", "Other"
    val details: String,
    val receiverName: String,
    val receiverPhone: String,
    val isDefault: Boolean = false
)

@Entity(tableName = "coupons")
data class CouponEntity(
    @PrimaryKey val code: String,
    val discountPercent: Int,
    val description: String,
    val minOrderAmount: Double
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val body: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "riders")
data class RiderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val status: String, // "Active/Available", "Delivering"
    val earnings: Double = 0.0
)
