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
import com.example.myapplication.data.remote.ApiErrorDto
import com.example.myapplication.data.remote.BackendApiService
import com.example.myapplication.data.remote.CartAdjustRequestDto
import com.example.myapplication.data.remote.CohereApiService
import com.example.myapplication.data.remote.CohereChatRequest
import com.example.myapplication.data.remote.CohereMessageDto
import com.example.myapplication.data.remote.CreateOrderItemDto
import com.example.myapplication.data.remote.CreateOrderRequestDto
import com.example.myapplication.data.remote.FavoriteUpdateDto
import com.example.myapplication.data.remote.LoginRequestDto
import com.example.myapplication.data.remote.RegisterRequestDto
import com.example.myapplication.data.remote.StatusUpdateDto
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    private val cohereApi: CohereApiService,
    private val backendApi: BackendApiService
) {
    private val userDao = db.userDao()
    private val productDao = db.productDao()
    private val cartDao = db.cartDao()
    private val orderDao = db.orderDao()
    private val gson = Gson()

    val session: StateFlow<SessionState> = sessionPrefs.session

    private val _isBackendOnline = MutableStateFlow(false)
    val isBackendOnline: StateFlow<Boolean> = _isBackendOnline.asStateFlow()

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

    private fun extractApiError(errorBody: String?, fallback: String): String {
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            gson.fromJson(errorBody, ApiErrorDto::class.java)?.message?.takeIf { it.isNotBlank() }
                ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }

    /**
     * Pulls latest Users, Products, Cart, and Orders from the Express + Sequelize + MySQL server
     * and mirrors them into local Room SQLite cache.
     */
    suspend fun syncFromBackend(userId: Long = session.value.effectiveCartUserId): Boolean {
        return try {
            val response = backendApi.bootstrap(userId)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                if (body.users.isNotEmpty()) {
                    userDao.upsertUsers(body.users)
                }
                if (body.products.isNotEmpty()) {
                    productDao.replaceAllProducts(body.products)
                }
                cartDao.replaceCartForUser(userId, body.cartItems)

                val orderEntities = body.orders.map { it.toOrderEntity() }
                val allOrderItems = body.orders.flatMap { remoteOrder ->
                    remoteOrder.items.map { item -> item.copy(orderId = remoteOrder.id) }
                }
                orderDao.replaceAllOrders(orderEntities, allOrderItems)

                _isBackendOnline.value = true
                true
            } else {
                _isBackendOnline.value = false
                false
            }
        } catch (_: Exception) {
            _isBackendOnline.value = false
            false
        }
    }

    private suspend fun refreshCartFromBackend(userId: Long) {
        try {
            val res = backendApi.getCart(userId)
            val items = res.body()
            if (res.isSuccessful && items != null) {
                cartDao.replaceCartForUser(userId, items)
                _isBackendOnline.value = true
            }
        } catch (_: Exception) {
            _isBackendOnline.value = false
        }
    }

    suspend fun login(emailOrPhone: String, password: String, rememberMe: Boolean): Result<UserEntity> {
        val cleanInput = emailOrPhone.trim()
        if (cleanInput.isEmpty() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Email/No. HP dan kata sandi wajib diisi."))
        }

        // 1. Try Express + MySQL API first
        try {
            val remoteRes = backendApi.login(LoginRequestDto(cleanInput, password))
            if (remoteRes.isSuccessful && remoteRes.body() != null) {
                val remoteUser = remoteRes.body()!!
                _isBackendOnline.value = true
                userDao.upsertUser(remoteUser)
                sessionPrefs.setLoggedInUser(remoteUser.id, rememberMe)
                syncFromBackend(remoteUser.id)
                return Result.success(remoteUser)
            } else if (remoteRes.code() in 400..499) {
                _isBackendOnline.value = true
                val msg = extractApiError(
                    remoteRes.errorBody()?.string(),
                    "Email/No. HP atau kata sandi tidak ditemukan."
                )
                return Result.failure(IllegalArgumentException(msg))
            }
        } catch (_: Exception) {
            _isBackendOnline.value = false
        }

        // 2. Offline Fallback to local Room SQLite
        val user = userDao.login(cleanInput, password)
            ?: return Result.failure(IllegalArgumentException("Email/No. HP atau kata sandi tidak ditemukan."))

        mergeGuestCartIntoUserLocal(user.id)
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

        // 1. Try Express + MySQL API first
        try {
            val remoteRes = backendApi.register(
                RegisterRequestDto(
                    name = name.trim(),
                    emailOrPhone = cleanEmail,
                    password = password,
                    role = role.name,
                    farmOrStoreName = farmOrStoreName.trim(),
                    location = location.trim()
                )
            )
            if (remoteRes.isSuccessful && remoteRes.body() != null) {
                val savedUser = remoteRes.body()!!
                _isBackendOnline.value = true
                userDao.upsertUser(savedUser)
                sessionPrefs.setLoggedInUser(savedUser.id, rememberMe = true)
                syncFromBackend(savedUser.id)
                return Result.success(savedUser)
            } else if (remoteRes.code() in 400..499) {
                _isBackendOnline.value = true
                val msg = extractApiError(
                    remoteRes.errorBody()?.string(),
                    "Gagal mendaftarkan akun di server MySQL."
                )
                return Result.failure(IllegalArgumentException(msg))
            }
        } catch (_: Exception) {
            _isBackendOnline.value = false
        }

        // 2. Offline Fallback to local Room SQLite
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
        mergeGuestCartIntoUserLocal(newId)
        sessionPrefs.setLoggedInUser(newId, rememberMe = true)
        return Result.success(saved)
    }

    private suspend fun mergeGuestCartIntoUserLocal(targetUserId: Long) {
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

    fun updateBackendBaseUrl(url: String) {
        sessionPrefs.updateBackendBaseUrl(url)
    }

    suspend fun addToCart(userId: Long, productId: Long, deltaQty: Int = 1) {
        try {
            val res = backendApi.adjustCart(CartAdjustRequestDto(userId, productId, deltaQty))
            if (res.isSuccessful) {
                _isBackendOnline.value = true
                refreshCartFromBackend(userId)
                return
            }
        } catch (_: Exception) {
            _isBackendOnline.value = false
        }

        // Local Room fallback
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
        try {
            val res = backendApi.removeCartItem(cartId)
            if (res.isSuccessful) {
                _isBackendOnline.value = true
                cartDao.deleteCartItemById(cartId)
                return
            }
        } catch (_: Exception) {
            _isBackendOnline.value = false
        }
        cartDao.deleteCartItemById(cartId)
    }

    suspend fun toggleFavorite(productId: Long, isFavorite: Boolean) {
        try {
            val res = backendApi.toggleFavorite(productId, FavoriteUpdateDto(isFavorite))
            if (res.isSuccessful && res.body() != null) {
                _isBackendOnline.value = true
                productDao.insertProduct(res.body()!!)
                return
            }
        } catch (_: Exception) {
            _isBackendOnline.value = false
        }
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

        // 1. Try Express + MySQL Checkout transaction first
        try {
            val remoteRes = backendApi.placeOrder(
                CreateOrderRequestDto(
                    buyerId = buyerId,
                    buyerName = buyerName.ifBlank { "Pelanggan Tamu" },
                    deliveryMethod = deliveryMethod,
                    deliveryAddress = deliveryAddress,
                    paymentMethod = paymentMethod,
                    voucherCode = voucherCode,
                    items = cartItems.map {
                        CreateOrderItemDto(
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
                )
            )
            if (remoteRes.isSuccessful && remoteRes.body() != null) {
                val remoteOrder = remoteRes.body()!!
                _isBackendOnline.value = true
                val orderEntity = remoteOrder.toOrderEntity()
                val orderItems = remoteOrder.items.map { it.copy(orderId = remoteOrder.id) }
                orderDao.upsertSingleOrder(orderEntity, orderItems)
                cartDao.clearCartForUser(buyerId)
                // Sync updated product stock from MySQL
                val prodRes = backendApi.getAllProducts()
                if (prodRes.isSuccessful && prodRes.body() != null) {
                    productDao.replaceAllProducts(prodRes.body()!!)
                }
                return Result.success(orderEntity)
            }
        } catch (_: Exception) {
            _isBackendOnline.value = false
        }

        // 2. Offline Fallback to local Room SQLite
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
        try {
            val res = backendApi.updateOrderStatus(orderId, StatusUpdateDto(newStatus))
            if (res.isSuccessful && res.body() != null) {
                _isBackendOnline.value = true
                val remoteOrder = res.body()!!
                orderDao.upsertSingleOrder(
                    remoteOrder.toOrderEntity(),
                    remoteOrder.items.map { it.copy(orderId = remoteOrder.id) }
                )
                return
            }
        } catch (_: Exception) {
            _isBackendOnline.value = false
        }
        orderDao.updateOrderStatus(orderId, newStatus)
    }

    /**
     * Seller CRUD (Orang 4): Writes directly to Express + Sequelize + MySQL first,
     * then mirrors the saved record into Room SQLite.
     */
    suspend fun saveSellerProduct(product: ProductEntity) {
        try {
            val res = if (product.id == 0L) {
                backendApi.createProduct(product)
            } else {
                backendApi.updateProduct(product.id, product)
            }
            if (res.isSuccessful && res.body() != null) {
                _isBackendOnline.value = true
                productDao.insertProduct(res.body()!!)
                return
            }
        } catch (_: Exception) {
            _isBackendOnline.value = false
        }

        // Offline Room fallback
        if (product.id == 0L) {
            productDao.insertProduct(product)
        } else {
            productDao.updateProduct(product)
        }
    }

    suspend fun deleteSellerProduct(product: ProductEntity) {
        try {
            val res = backendApi.deleteProduct(product.id)
            if (res.isSuccessful) {
                _isBackendOnline.value = true
                productDao.deleteProductById(product.id)
                return
            }
        } catch (_: Exception) {
            _isBackendOnline.value = false
        }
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

        val rupiahFmt = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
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
