package com.example.myapplication.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.AgroFreshDatabase
import com.example.myapplication.data.local.CartItemWithProduct
import com.example.myapplication.data.local.OrderWithItems
import com.example.myapplication.data.local.ProductEntity
import com.example.myapplication.data.local.SessionPreferences
import com.example.myapplication.data.local.SessionState
import com.example.myapplication.data.local.UserEntity
import com.example.myapplication.data.local.UserRole
import com.example.myapplication.data.remote.BackendApiService
import com.example.myapplication.data.remote.CohereApiService
import com.example.myapplication.data.repository.AgroFreshRepository
import com.example.myapplication.data.repository.ChatBubble
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AgroFreshViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: AgroFreshRepository

    init {
        val db = AgroFreshDatabase.getInstance(application)
        val prefs = SessionPreferences(application)
        val cohere = CohereApiService.create()
        val backend = BackendApiService.create { prefs.session.value.backendBaseUrl }
        repository = AgroFreshRepository(db, prefs, cohere, backend)

        viewModelScope.launch {
            repository.syncFromBackend(prefs.session.value.effectiveCartUserId)
        }
    }

    val session: StateFlow<SessionState> = repository.session
    val isBackendOnline: StateFlow<Boolean> = repository.isBackendOnline

    val currentUser: StateFlow<UserEntity?> = session
        .flatMapLatest { state ->
            val uid = state.userId
            if (uid != null) repository.observeUser(uid) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allProducts: StateFlow<List<ProductEntity>> = repository
        .observeAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSellers: StateFlow<List<UserEntity>> = repository
        .observeAllSellers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItems: StateFlow<List<CartItemWithProduct>> = session
        .flatMapLatest { state ->
            repository.observeCart(state.effectiveCartUserId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val buyerOrders: StateFlow<List<OrderWithItems>> = session
        .flatMapLatest { state ->
            repository.observeBuyerOrders(state.effectiveCartUserId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sellerProducts: StateFlow<List<ProductEntity>> = session
        .flatMapLatest { state ->
            val uid = state.userId
            if (uid != null) repository.observeSellerProducts(uid) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sellerOrders: StateFlow<List<OrderWithItems>> = session
        .flatMapLatest { state ->
            val uid = state.userId
            if (uid != null) repository.observeSellerOrders(uid) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Filters & Notifications
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("SEMUA") // "SEMUA", "PANEN_SEGAR", "OLAHAN_ARTISAN"
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedSellerFilter = MutableStateFlow<Long?>(null)
    val selectedSellerFilter: StateFlow<Long?> = _selectedSellerFilter.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    // Cohere AI Chat State
    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatBubble(
                isUser = false,
                text = "Halo! Saya **Asisten AgroAI** 🌱. Mau cari sayur panen pagi, ide resep masakan dari stok kebun hari ini, tips simpan bahan segar, atau konsultasi budidaya tani? Tanyakan saja!"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatBubble>> = _chatMessages.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    fun syncWithMySqlServer(showFeedback: Boolean = true) {
        viewModelScope.launch {
            val ok = repository.syncFromBackend(session.value.effectiveCartUserId)
            if (showFeedback) {
                _snackbarMessage.value = if (ok) {
                    "✅ Berhasil sinkron dengan database MySQL!"
                } else {
                    "⚠ Server MySQL belum aktif — menggunakan database lokal Room."
                }
            }
        }
    }

    fun saveBackendBaseUrl(url: String) {
        repository.updateBackendBaseUrl(url)
        syncWithMySqlServer(showFeedback = true)
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun filterBySeller(sellerId: Long?) {
        _selectedSellerFilter.value = sellerId
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun login(
        emailOrPhone: String,
        password: String,
        rememberMe: Boolean,
        onResult: (Result<UserEntity>) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.login(emailOrPhone, password, rememberMe)
            onResult(res)
        }
    }

    fun register(
        name: String,
        emailOrPhone: String,
        password: String,
        role: UserRole,
        farmOrStoreName: String,
        location: String,
        onResult: (Result<UserEntity>) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.registerUser(
                name = name,
                emailOrPhone = emailOrPhone,
                password = password,
                role = role,
                farmOrStoreName = farmOrStoreName,
                location = location
            )
            onResult(res)
        }
    }

    fun enterGuestMode() {
        repository.continueAsGuest()
        syncWithMySqlServer(showFeedback = false)
    }

    fun logout() {
        repository.logout()
        _selectedSellerFilter.value = null
    }

    fun updateDeliveryHub(hub: String, courierArea: String) {
        repository.updateDeliveryHub(hub, courierArea)
        _snackbarMessage.value = "Lokasi pengiriman diubah ke $hub"
    }

    fun addToCart(product: ProductEntity, delta: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(session.value.effectiveCartUserId, product.id, delta)
            if (delta > 0) {
                _snackbarMessage.value = "${product.emojiIcon} ${product.name} ditambahkan ke keranjang"
            }
        }
    }

    fun updateCartQty(productId: Long, delta: Int) {
        viewModelScope.launch {
            repository.addToCart(session.value.effectiveCartUserId, productId, delta)
        }
    }

    fun removeCartItem(cartId: Long) {
        viewModelScope.launch {
            repository.removeCartItem(cartId)
        }
    }

    fun toggleFavorite(product: ProductEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(product.id, !product.isFavorite)
        }
    }

    fun checkout(
        deliveryMethod: String,
        deliveryAddress: String,
        paymentMethod: String,
        voucherCode: String?,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            val buyerName = currentUser.value?.name ?: "Pelanggan Tamu"
            val result = repository.placeOrder(
                buyerId = session.value.effectiveCartUserId,
                buyerName = buyerName,
                cartItems = cartItems.value,
                deliveryMethod = deliveryMethod,
                deliveryAddress = deliveryAddress,
                paymentMethod = paymentMethod,
                voucherCode = voucherCode
            )
            result.onSuccess { order ->
                _snackbarMessage.value = "Pesanan ${order.invoiceNumber} berhasil dibuat!"
                onSuccess(order.invoiceNumber)
            }.onFailure { err ->
                _snackbarMessage.value = err.message ?: "Gagal membuat pesanan"
            }
        }
    }

    fun updateOrderStatus(orderId: Long, newStatus: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus)
            _snackbarMessage.value = "Status pesanan diperbarui menjadi $newStatus"
        }
    }

    fun saveSellerProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.saveSellerProduct(product)
            val dest = if (isBackendOnline.value) "MySQL & Aplikasi" else "Database Lokal"
            _snackbarMessage.value = "Produk \"${product.name}\" tersimpan di $dest!"
        }
    }

    fun deleteSellerProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteSellerProduct(product)
            _snackbarMessage.value = "Produk \"${product.name}\" telah dihapus"
        }
    }

    fun saveCohereApiKey(apiKey: String) {
        repository.updateCustomCohereKey(apiKey)
        _snackbarMessage.value = if (apiKey.isBlank()) {
            "Menggunakan kunci default dari build.gradle / local.properties"
        } else {
            "API Key Cohere berhasil disimpan!"
        }
    }

    fun sendAiPrompt(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty() || _isAiLoading.value) return

        val previousHistory = _chatMessages.value
        _chatMessages.value = previousHistory + ChatBubble(isUser = true, text = clean)
        _isAiLoading.value = true

        viewModelScope.launch {
            val reply = repository.askCohereAgroAi(
                history = previousHistory,
                userPrompt = clean,
                currentProducts = allProducts.value,
                currentCart = cartItems.value,
                currentUser = currentUser.value
            )
            _isAiLoading.value = false
            reply.fold(
                onSuccess = { text ->
                    _chatMessages.value = _chatMessages.value + ChatBubble(isUser = false, text = text)
                },
                onFailure = { err ->
                    _chatMessages.value = _chatMessages.value + ChatBubble(
                        isUser = false,
                        text = err.message ?: "Terjadi kesalahan saat menghubungi Cohere AI.",
                        isError = true
                    )
                }
            )
        }
    }

    fun resetAiChat() {
        _chatMessages.value = listOf(
            ChatBubble(
                isUser = false,
                text = "Percakapan direset. Silakan tanyakan rekomendasi belanja segar, resep, atau tips bertani kepada Asisten AgroAI!"
            )
        )
    }
}
