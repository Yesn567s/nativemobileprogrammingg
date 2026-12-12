package com.example.myapplication.data.repository

import com.example.myapplication.data.local.AgroFreshDatabase
import com.example.myapplication.data.local.CartItemEntity
import com.example.myapplication.data.local.CartItemWithProduct
import com.example.myapplication.data.local.OrderEntity
import com.example.myapplication.data.local.OrderItemEntity
import com.example.myapplication.data.local.OrderWithItems
import com.example.myapplication.data.local.ProductEntity
import com.example.myapplication.data.local.SessionPreferences
import com.example.myapplication.data.local.SessionState
import com.example.myapplication.data.local.UserEntity
import com.example.myapplication.data.local.UserRole
import com.example.myapplication.data.remote.CohereApiService
import com.example.myapplication.data.remote.CohereChatRequest
import com.example.myapplication.data.remote.CohereMessageDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ChatBubble(
    val id: Long = System.nanoTime(),
    val isUser: Boolean,
    val text: String,
    val isError: Boolean = false
)

class AgroFreshRepository(
    private val db: AgroFreshDatabase,
    private val sessionPrefs: SessionPreferences,
    private val cohereApi: CohereApiService
) {
    private val userDao = db.userDao()
    private val productDao = db.productDao()
    private val cartDao = db.cartDao()
    private val orderDao = db.orderDao()

    val session: StateFlow<SessionState> = sessionPrefs.session

    fun observeUser(userId: Long): Flow<UserEntity?> = userDao.observeUserById(userId)

    fun observeAllSellers(): Flow<List<UserEntity>> = userDao.observeAllSellers()

    fun observeAllProducts(): Flow<List<ProductEntity>> = productDao.observeAllProducts()

    fun observeSellerProducts(sellerId: Long): Flow<List<ProductEntity>> =
        productDao.observeProductsBySeller(sellerId)

    fun observeCart(userId: Long): Flow<List<CartItemWithProduct>> =
        cartDao.observeCartItems(userId)

    fun observeBuyerOrders(buyerId: Long): Flow<List<OrderWithItems>> =
        orderDao.observeOrdersForBuyer(buyerId)

    fun observeSellerOrders(sellerId: Long): Flow<List<OrderWithItems>> =
        orderDao.observeOrdersForSeller(sellerId)

    suspend fun login(emailOrPhone: String, password: String, rememberMe: Boolean): Result<UserEntity> {
        val cleanInput = emailOrPhone.trim()
        if (cleanInput.isEmpty() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Email/No. HP dan kata sandi wajib diisi."))
        }
        val user = userDao.login(cleanInput, password)
            ?: return Result.failure(IllegalArgumentException("Email/No. HP atau kata sandi tidak ditemukan."))

        // Merge guest cart items into logged-in buyer cart if any
        mergeGuestCartIntoUser(user.id)
        sessionPrefs.setLoggedInUser(user.id, rememberMe)
        return Result.success(user)
    }

    suspend fun registerUser(
        name: String,
        emailOrPhone: String,
        password: String,
        role: UserRole,
        farmOrStoreName: String,
        location: String
    ): Result<UserEntity> {
        val cleanEmail = emailOrPhone.trim()
        if (name.isBlank() || cleanEmail.isBlank() || password.length < 6) {
            return Result.failure(
                IllegalArgumentException("Lengkapi semua kolom dan gunakan kata sandi minimal 6 karakter.")
            )
        }
        if (userDao.findByEmailOrPhone(cleanEmail) != null) {
            return Result.failure(
                IllegalArgumentException("Email atau nomor HP tersebut sudah terdaftar di AgroFresh.")
            )
        }

        val defaultStore = when (role) {
            UserRole.BUYER -> ""
            UserRole.FARMER -> farmOrStoreName.ifBlank { "Kebun ${name.trim()}" }
            UserRole.ARTISAN -> farmOrStoreName.ifBlank { "Kriya ${name.trim()}" }
        }
        val badge = when (role) {
            UserRole.BUYER -> "Pelanggan Terdaftar"
            UserRole.FARMER -> "Sertifikasi IndoGAP"
            UserRole.ARTISAN -> "Artisan Tersertifikasi"
        }

        val entity = UserEntity(
            name = name.trim(),
            emailOrPhone = cleanEmail,
            password = password,
            role = role.name,
            farmOrStoreName = defaultStore,
            location = location.trim().ifBlank { "Jakarta Selatan" },
            hubName = if (role == UserRole.BUYER) "Jakarta Selatan • Farm Hub 1" else "Hub Mitra • ${location.trim().ifBlank { "Jawa Barat" }}",
            isVerified = true,
            badgeTitle = badge,
            rating = 5.0,
            completedOrders = 0
        )

        val newId = userDao.insertUser(entity)
        val saved = entity.copy(id = newId)
        mergeGuestCartIntoUser(newId)
        sessionPrefs.setLoggedInUser(newId, rememberMe = true)
        return Result.success(saved)
    }

    private suspend fun mergeGuestCartIntoUser(targetUserId: Long) {
        val guestItems = cartDao.getGuestCartItems()
        if (guestItems.isEmpty()) return
        for (guestItem in guestItems) {
            val existing = cartDao.getCartItem(targetUserId, guestItem.productId)
            if (existing != null) {
                cartDao.updateCartItem(existing.copy(quantity = existing.quantity + guestItem.quantity))
            } else {
                cartDao.insertCartItem(
                    CartItemEntity(
                        userId = targetUserId,
                        productId = guestItem.productId,
                        quantity = guestItem.quantity
                    )
                )
            }
        }
        cartDao.clearCartForUser(0L)
    }

    fun continueAsGuest() {
        sessionPrefs.enterGuestMode()
    }

    fun logout() {
        sessionPrefs.logout()
    }

    fun updateDeliveryHub(hub: String, courierArea: String) {
        sessionPrefs.updateDeliveryHub(hub, courierArea)
    }

    fun updateCustomCohereKey(apiKey: String) {
        sessionPrefs.updateCustomCohereKey(apiKey)
    }

    suspend fun addToCart(userId: Long, productId: Long, deltaQty: Int = 1) {
        val product = productDao.getProductById(productId) ?: return
        val existing = cartDao.getCartItem(userId, productId)
        if (existing == null) {
            if (deltaQty > 0 && product.stock > 0) {
                cartDao.insertCartItem(
                    CartItemEntity(
                        userId = userId,
                        productId = productId,
                        quantity = deltaQty.coerceAtMost(product.stock)
                    )
                )
            }
        } else {
            val updatedQty = existing.quantity + deltaQty
            if (updatedQty <= 0) {
                cartDao.deleteCartItemById(existing.id)
            } else {
                cartDao.updateCartItem(
                    existing.copy(quantity = updatedQty.coerceAtMost(product.stock.coerceAtLeast(1)))
                )
            }
        }
    }

    suspend fun removeCartItem(cartId: Long) {
        cartDao.deleteCartItemById(cartId)
    }

    suspend fun toggleFavorite(productId: Long, isFavorite: Boolean) {
        productDao.setFavorite(productId, isFavorite)
    }

    suspend fun placeOrder(
        buyerId: Long,
        buyerName: String,
        cartItems: List<CartItemWithProduct>,
        deliveryMethod: String,
        deliveryAddress: String,
        paymentMethod: String,
        voucherCode: String?
    ): Result<OrderEntity> {
        if (cartItems.isEmpty()) {
            return Result.failure(IllegalArgumentException("Keranjang belanja Anda masih kosong."))
        }

        val subtotal = cartItems.sumOf { it.price * it.quantity }
        val deliveryFee = if (deliveryMethod == "AMBIL_HUB") 0 else 8000
        val cleanVoucher = voucherCode?.trim()?.uppercase(Locale.ROOT)
        val discount = when (cleanVoucher) {
            "PANENPAGI" -> (subtotal * 0.20).toInt().coerceAtMost(25000)
            "HEMATONGKIR" -> deliveryFee
            "TANI10" -> 10000.coerceAtMost(subtotal / 2)
            else -> 0
        }
        val total = (subtotal + deliveryFee - discount).coerceAtLeast(0)
        val datePart = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        val invoice = "INV/AF/$datePart/${(100..999).random()}"

        val order = OrderEntity(
            invoiceNumber = invoice,
            buyerId = buyerId,
            buyerName = buyerName.ifBlank { "Pelanggan Tamu" },
            deliveryMethod = deliveryMethod,
            deliveryAddress = deliveryAddress,
            paymentMethod = paymentMethod,
            voucherCode = cleanVoucher?.takeIf { discount > 0 },
            subtotal = subtotal,
            deliveryFee = deliveryFee,
            discountAmount = discount,
            totalAmount = total,
            status = "DIPROSES"
        )
        val orderId = orderDao.insertOrder(order)
        val orderItems = cartItems.map {
            OrderItemEntity(
                orderId = orderId,
                productId = it.productId,
                sellerId = it.sellerId,
                sellerName = it.sellerName,
                productName = it.name,
                unitWeight = it.unitWeight,
                price = it.price,
                quantity = it.quantity,
                emojiIcon = it.emojiIcon
            )
        }
        orderDao.insertOrderItems(orderItems)
        cartItems.forEach { item ->
            productDao.decrementStock(item.productId, item.quantity)
        }
        cartDao.clearCartForUser(buyerId)

        return Result.success(order.copy(id = orderId))
    }

    suspend fun updateOrderStatus(orderId: Long, newStatus: String) {
        orderDao.updateOrderStatus(orderId, newStatus)
    }

    suspend fun saveSellerProduct(product: ProductEntity) {
        if (product.id == 0L) {
            productDao.insertProduct(product)
        } else {
            productDao.updateProduct(product)
        }
    }

    suspend fun deleteSellerProduct(product: ProductEntity) {
        productDao.deleteProduct(product)
    }

    suspend fun askCohereAgroAi(
        history: List<ChatBubble>,
        userPrompt: String,
        currentProducts: List<ProductEntity>,
        currentCart: List<CartItemWithProduct>,
        currentUser: UserEntity?
    ): Result<String> {
        val apiKey = session.value.activeCohereApiKey
        if (apiKey.isBlank()) {
            return Result.failure(
                IllegalStateException(
                    "API Key Cohere belum diatur. Silakan ketuk ikon Kunci (🔑) di pojok kanan atas chat ini untuk menempelkan Trial API Key Cohere Anda, atau isi COHERE_API_KEY di file local.properties."
                )
            )
        }

        val rupiahFmt = NumberFormat.getNumberInstance(Locale("id", "ID"))
        val catalogSummary = currentProducts.take(15).joinToString("\n") { p ->
            val promoTag = if (p.isFlashDeal) " [PROMO PANEN KILAT]" else ""
            "- ${p.emojiIcon} ${p.name} (${p.unitWeight}) dari ${p.sellerName}: Rp ${rupiahFmt.format(p.price)} | Stok: ${p.stock} | Info: ${p.harvestInfo}$promoTag"
        }
        val cartSummary = if (currentCart.isEmpty()) {
            "Keranjang saat ini kosong."
        } else {
            currentCart.joinToString(", ") { "${it.name} x${it.quantity}" }
        }
        val roleContext = when (currentUser?.role) {
            UserRole.FARMER.name -> "Pengguna saat ini adalah PETANI (${currentUser.name} - ${currentUser.farmOrStoreName}). Bantu dengan tips budidaya, pascapanen, penentuan harga, atau deskripsi produk."
            UserRole.ARTISAN.name -> "Pengguna saat ini adalah PENGRAJIN OLAHAN AGRO (${currentUser.name} - ${currentUser.farmOrStoreName}). Bantu dengan ide produk olahan, pengemasan ramah lingkungan, izin edar, dan pemasaran."
            else -> "Pengguna saat ini adalah PEMBELI (${currentUser?.name ?: "Mode Tamu"}). Bantu rekomendasikan sayur/produk segar dari katalog AgroFresh, ide resep masakan Indonesia praktis, tips menyimpan hasil panen agar awet, dan info promo voucher (kode: PANENPAGI diskon 20%, HEMATONGKIR gratis ongkir)."
        }

        val systemInstruction = """
            Anda adalah "Asisten AgroAI", asisten pintar resmi aplikasi AgroFresh Pasar Tani (aplikasi belanja panen segar & produk artisan langsung dari petani ala minimarket modern di Indonesia).
            Selalu jawab dalam Bahasa Indonesia yang ramah, ringkas, jelas, dan membantu.
            $roleContext

            Katalog Produk AgroFresh Saat Ini:
            $catalogSummary

            Isi Keranjang Pengguna:
            $cartSummary
        """.trimIndent()

        val messages = buildList {
            add(CohereMessageDto(role = "system", content = systemInstruction))
            history.takeLast(8).filter { !it.isError }.forEach { bubble ->
                add(
                    CohereMessageDto(
                        role = if (bubble.isUser) "user" else "assistant",
                        content = bubble.text
                    )
                )
            }
            add(CohereMessageDto(role = "user", content = userPrompt))
        }

        return try {
            var response = cohereApi.chat(
                bearerToken = "Bearer $apiKey",
                request = CohereChatRequest(
                    model = "command-a-03-2025",
                    messages = messages
                )
            )
            // Fallback ke command-r7b-12-2024 bila akun trial membatasi model tertentu
            if (!response.isSuccessful && response.code() in listOf(400, 404)) {
                response = cohereApi.chat(
                    bearerToken = "Bearer $apiKey",
                    request = CohereChatRequest(
                        model = "command-r7b-12-2024",
                        messages = messages
                    )
                )
            }

            if (response.isSuccessful) {
                val replyText = response.body()
                    ?.message
                    ?.content
                    ?.mapNotNull { it.text }
                    ?.joinToString("\n")
                    ?.trim()

                if (!replyText.isNullOrEmpty()) {
                    Result.success(replyText)
                } else {
                    Result.failure(IllegalStateException("Respons Cohere AI kosong. Coba kirim ulang pertanyaan Anda."))
                }
            } else {
                val errBody = response.errorBody()?.string()?.take(200) ?: "HTTP ${response.code()}"
                val friendlyMsg = when (response.code()) {
                    401 -> "API Key Cohere tidak valid (401 Unauthorized). Periksa kembali kunci API Anda melalui tombol 🔑."
                    429 -> "Batas kuota panggilan Cohere Trial tercapai (429 Rate Limit). Tunggu beberapa detik lalu coba lagi."
                    else -> "Gagal menghubungi Cohere AI (${response.code()}): $errBody"
                }
                Result.failure(IllegalStateException(friendlyMsg))
            }
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    "Tidak dapat terhubung ke server Cohere AI. Pastikan koneksi internet emulator/HP aktif. (${e.localizedMessage ?: "Network error"})"
                )
            )
        }
    }
}
