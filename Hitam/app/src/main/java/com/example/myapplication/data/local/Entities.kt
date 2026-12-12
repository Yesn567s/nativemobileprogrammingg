package com.example.myapplication.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class UserRole(val labelId: String, val badgeText: String) {
    BUYER("Konsumen / Pembeli", "Akses Instan"),
    FARMER("Petani Hasil Panen", "Hub Kebun Langsung"),
    ARTISAN("Pengrajin Olahan Agro", "Artisan Tersertifikasi");

    companion object {
        fun fromName(value: String): UserRole =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: BUYER
    }
}

@Entity(
    tableName = "users",
    indices = [Index(value = ["emailOrPhone"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val emailOrPhone: String,
    val password: String,
    val role: String, // UserRole.name
    val farmOrStoreName: String = "",
    val location: String = "Jakarta Selatan",
    val hubName: String = "Farm Hub 1 • Jakarta Selatan",
    val isVerified: Boolean = false,
    val badgeTitle: String = "",
    val rating: Double = 4.9,
    val completedOrders: Int = 0
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sellerId: Long,
    val sellerName: String,
    val sellerLocation: String,
    val name: String,
    val category: String, // "PANEN_SEGAR" or "OLAHAN_ARTISAN"
    val badgeLabel: String, // e.g., "Langsung Kebun", "Artisan", "Olahan", "Camilan", "Herbal"
    val harvestInfo: String, // e.g., "Hari ini 05:30", "Ekstraksi Dingin"
    val unitWeight: String, // e.g., "500g", "350ml"
    val price: Int,
    val originalPrice: Int? = null,
    val stock: Int = 25,
    val isFlashDeal: Boolean = false,
    val isFavorite: Boolean = false,
    val description: String,
    val imageUrl: String,
    val emojiIcon: String
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long, // 0L for Mode Tamu (Guest)
    val productId: Long,
    val quantity: Int
)

data class CartItemWithProduct(
    val cartId: Long,
    val userId: Long,
    val quantity: Int,
    val productId: Long,
    val sellerId: Long,
    val sellerName: String,
    val name: String,
    val unitWeight: String,
    val harvestInfo: String,
    val price: Int,
    val originalPrice: Int?,
    val stock: Int,
    val imageUrl: String,
    val emojiIcon: String,
    val category: String
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,
    val buyerId: Long,
    val buyerName: String,
    val deliveryMethod: String, // "KURIR_KILAT" or "AMBIL_HUB"
    val deliveryAddress: String,
    val paymentMethod: String, // "QRIS", "Virtual Account BCA", "COD (Bayar di Tempat)"
    val voucherCode: String? = null,
    val subtotal: Int,
    val deliveryFee: Int,
    val discountAmount: Int,
    val totalAmount: Int,
    val status: String, // "DIPROSES", "DIKIRIM", "SELESAI", "DIBATALKAN"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "order_items")
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val productId: Long,
    val sellerId: Long,
    val sellerName: String,
    val productName: String,
    val unitWeight: String,
    val price: Int,
    val quantity: Int,
    val emojiIcon: String
)
