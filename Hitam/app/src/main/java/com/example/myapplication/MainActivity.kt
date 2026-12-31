package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.local.ProductEntity
import com.example.myapplication.data.local.UserRole
import com.example.myapplication.ui.AgroFreshViewModel
import com.example.myapplication.ui.screens.AgroAiBottomSheet
import com.example.myapplication.ui.screens.BuyerTransactionsTab
import com.example.myapplication.ui.screens.CartCheckoutTab
import com.example.myapplication.ui.screens.CohereApiKeyDialog
import com.example.myapplication.ui.screens.FarmFreshTab
import com.example.myapplication.ui.screens.HubSelectorDialog
import com.example.myapplication.ui.screens.LoginScreen
import com.example.myapplication.ui.screens.MarketHomeTab
import com.example.myapplication.ui.screens.ProductDetailDialog
import com.example.myapplication.ui.screens.ProfileAccountDialog
import com.example.myapplication.ui.screens.RegisterScreen
import com.example.myapplication.ui.screens.SellerDashboardScreen
import com.example.myapplication.ui.theme.AgroBorder
import com.example.myapplication.ui.theme.AgroCardWhite
import com.example.myapplication.ui.theme.AgroGreenDark
import com.example.myapplication.ui.theme.AgroGreenPrimary
import com.example.myapplication.ui.theme.AgroMintSurface
import com.example.myapplication.ui.theme.AgroTextSecondary
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                AgroFreshAppRoot()
            }
        }
    }
}

@Composable
fun AgroFreshAppRoot(vm: AgroFreshViewModel = viewModel()) {
    val session by vm.session.collectAsState()
    val isBackendOnline by vm.isBackendOnline.collectAsState()
    val currentUser by vm.currentUser.collectAsState()
    val products by vm.allProducts.collectAsState()
    val sellers by vm.allSellers.collectAsState()
    val cartItems by vm.cartItems.collectAsState()
    val buyerOrders by vm.buyerOrders.collectAsState()
    val sellerProducts by vm.sellerProducts.collectAsState()
    val sellerOrders by vm.sellerOrders.collectAsState()

    val searchQuery by vm.searchQuery.collectAsState()
    val selectedCategory by vm.selectedCategory.collectAsState()
    val selectedSellerFilter by vm.selectedSellerFilter.collectAsState()
    val snackbarMessage by vm.snackbarMessage.collectAsState()
    val chatMessages by vm.chatMessages.collectAsState()
    val isAiLoading by vm.isAiLoading.collectAsState()

    var authScreenMode by rememberSaveable { mutableStateOf("LOGIN") } // "LOGIN" or "REGISTER"
    var buyerNavIndex by rememberSaveable { mutableIntStateOf(0) } // 0=Pasar, 1=Kebun Segar, 2=Keranjang, 3=Transaksi
    var sellerPreviewingMarket by rememberSaveable { mutableStateOf(false) }

    var selectedProductDetail by remember { mutableStateOf<ProductEntity?>(null) }
    var showHubSelector by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showAiSheet by remember { mutableStateOf(false) }
    var showApiKeyDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    val isSellerAccount = currentUser?.let {
        val r = UserRole.fromName(it.role)
        r == UserRole.FARMER || r == UserRole.ARTISAN
    } == true

    // Reset preview toggle when logging out or changing users
    LaunchedEffect(currentUser?.id) {
        sellerPreviewingMarket = false
        buyerNavIndex = 0
    }

    if (!session.isAuthenticatedOrGuest) {
        if (authScreenMode == "REGISTER") {
            RegisterScreen(
                onBackToLogin = { authScreenMode = "LOGIN" },
                onRegisterSubmit = { name, emailOrPhone, password, role, farmOrStoreName, location, onError ->
                    vm.register(
                        name = name,
                        emailOrPhone = emailOrPhone,
                        password = password,
                        role = role,
                        farmOrStoreName = farmOrStoreName,
                        location = location
                    ) { result ->
                        result.onSuccess {
                            authScreenMode = "LOGIN"
                        }.onFailure { err ->
                            onError(err.message ?: "Gagal mendaftar akun.")
                        }
                    }
                }
            )
        } else {
            LoginScreen(
                onLoginSubmit = { emailOrPhone, password, rememberMe, onError ->
                    vm.login(emailOrPhone, password, rememberMe) { result ->
                        result.onFailure { err ->
                            onError(err.message ?: "Gagal masuk ke AgroFresh.")
                        }
                    }
                },
                onGuestClick = { vm.enterGuestMode() },
                onNavigateToRegister = { authScreenMode = "REGISTER" }
            )
        }
        return
    }

    // Dialogs & Modals
    if (selectedProductDetail != null) {
        ProductDetailDialog(
            product = selectedProductDetail!!,
            onDismiss = { selectedProductDetail = null },
            onAddToCart = { prod -> vm.addToCart(prod) },
            onAskAiRecipe = { prod ->
                showAiSheet = true
                vm.sendAiPrompt("Berikan ide resep masakan Indonesia praktis dan cara menyimpan ${prod.name} agar tetap segar!")
            }
        )
    }

    if (showHubSelector) {
        HubSelectorDialog(
            currentHub = session.selectedHub,
            onSelectHub = { hub, area -> vm.updateDeliveryHub(hub, area) },
            onDismiss = { showHubSelector = false }
        )
    }

    if (showProfileDialog) {
        ProfileAccountDialog(
            currentUser = currentUser,
            isGuest = session.isGuest,
            isBackendOnline = isBackendOnline,
            backendBaseUrl = session.backendBaseUrl,
            onSaveBackendUrl = { vm.saveBackendBaseUrl(it) },
            onSyncMySql = { vm.syncWithMySqlServer(showFeedback = true) },
            onOpenApiKeySettings = { showApiKeyDialog = true },
            onLogoutOrSignIn = {
                vm.logout()
                authScreenMode = "LOGIN"
            },
            onDismiss = { showProfileDialog = false }
        )
    }

    if (showApiKeyDialog) {
        CohereApiKeyDialog(
            currentCustomKey = session.customCohereApiKey,
            hasBuildConfigKey = BuildConfig.COHERE_API_KEY.isNotBlank(),
            onSaveKey = { vm.saveCohereApiKey(it) },
            onDismiss = { showApiKeyDialog = false }
        )
    }

    if (showAiSheet) {
        AgroAiBottomSheet(
            messages = chatMessages,
            isLoading = isAiLoading,
            currentUser = currentUser,
            hasConfiguredApiKey = session.activeCohereApiKey.isNotBlank(),
            onSendPrompt = { vm.sendAiPrompt(it) },
            onResetChat = { vm.resetAiChat() },
            onOpenApiKeyDialog = { showApiKeyDialog = true },
            onDismiss = { showAiSheet = false }
        )
    }

    val totalCartQty = cartItems.sumOf { it.quantity }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAiSheet = true },
                containerColor = AgroGreenPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(50)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = "Tanya AgroAI",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "AgroAI",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp
                )
            }
        },
        bottomBar = {
            if (isSellerAccount && !sellerPreviewingMarket) {
                // Seller mode doesn't need buyer bottom bar; has its own internal tabs
            } else {
                NavigationBar(
                    containerColor = AgroCardWhite,
                    tonalElevation = 8.dp
                ) {
                    if (isSellerAccount && sellerPreviewingMarket) {
                        NavigationBarItem(
                            selected = false,
                            onClick = { sellerPreviewingMarket = false },
                            icon = { Icon(Icons.Outlined.Dashboard, contentDescription = null) },
                            label = { Text("Dashboard", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = NavigationBarItemDefaults.colors(
                                unselectedIconColor = AgroGreenPrimary,
                                unselectedTextColor = AgroGreenPrimary
                            )
                        )
                    }

                    NavigationBarItem(
                        selected = buyerNavIndex == 0,
                        onClick = { buyerNavIndex = 0 },
                        icon = { Icon(Icons.Outlined.Storefront, contentDescription = "Pasar") },
                        label = { Text("Pasar", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AgroGreenDark,
                            selectedTextColor = AgroGreenPrimary,
                            indicatorColor = AgroMintSurface,
                            unselectedIconColor = AgroTextSecondary,
                            unselectedTextColor = AgroTextSecondary
                        )
                    )
                    NavigationBarItem(
                        selected = buyerNavIndex == 1,
                        onClick = { buyerNavIndex = 1 },
                        icon = { Icon(Icons.Outlined.Spa, contentDescription = "Kebun Segar") },
                        label = { Text("Kebun Segar", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AgroGreenDark,
                            selectedTextColor = AgroGreenPrimary,
                            indicatorColor = AgroMintSurface,
                            unselectedIconColor = AgroTextSecondary,
                            unselectedTextColor = AgroTextSecondary
                        )
                    )
                    NavigationBarItem(
                        selected = buyerNavIndex == 2,
                        onClick = { buyerNavIndex = 2 },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (totalCartQty > 0) {
                                        Badge(
                                            containerColor = AgroGreenPrimary,
                                            contentColor = Color.White
                                        ) {
                                            Text("$totalCartQty")
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Outlined.ShoppingCart, contentDescription = "Keranjang")
                            }
                        },
                        label = { Text("Keranjang", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AgroGreenDark,
                            selectedTextColor = AgroGreenPrimary,
                            indicatorColor = AgroMintSurface,
                            unselectedIconColor = AgroTextSecondary,
                            unselectedTextColor = AgroTextSecondary
                        )
                    )
                    NavigationBarItem(
                        selected = buyerNavIndex == 3,
                        onClick = { buyerNavIndex = 3 },
                        icon = { Icon(Icons.Outlined.ReceiptLong, contentDescription = "Transaksi") },
                        label = { Text("Transaksi", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AgroGreenDark,
                            selectedTextColor = AgroGreenPrimary,
                            indicatorColor = AgroMintSurface,
                            unselectedIconColor = AgroTextSecondary,
                            unselectedTextColor = AgroTextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val sellerEntity = currentUser
            if (isSellerAccount && sellerEntity != null && !sellerPreviewingMarket) {
                SellerDashboardScreen(
                    seller = sellerEntity,
                    sellerProducts = sellerProducts,
                    sellerOrders = sellerOrders,
                    isBackendOnline = isBackendOnline,
                    onSyncMySql = { vm.syncWithMySqlServer(showFeedback = true) },
                    onSaveProduct = { vm.saveSellerProduct(it) },
                    onDeleteProduct = { vm.deleteSellerProduct(it) },
                    onUpdateOrderStatus = { id, status -> vm.updateOrderStatus(id, status) },
                    onSwitchToMarketPreview = { sellerPreviewingMarket = true },
                    onOpenProfileDialog = { showProfileDialog = true }
                )
            } else {
                when (buyerNavIndex) {
                    0 -> MarketHomeTab(
                        products = products,
                        sellers = sellers,
                        session = session,
                        currentUser = currentUser,
                        searchQuery = searchQuery,
                        selectedCategory = selectedCategory,
                        onSearchChange = { vm.updateSearchQuery(it) },
                        onCategoryChange = { vm.selectCategory(it) },
                        onAddToCart = { vm.addToCart(it) },
                        onToggleFavorite = { vm.toggleFavorite(it) },
                        onSelectProduct = { selectedProductDetail = it },
                        onVisitSellerHub = { sellerId ->
                            vm.filterBySeller(sellerId)
                            buyerNavIndex = 1
                        },
                        onOpenHubSelector = { showHubSelector = true },
                        onOpenProfileDialog = { showProfileDialog = true },
                        onOpenAiWithPrompt = { prompt ->
                            showAiSheet = true
                            if (!prompt.isNullOrBlank()) {
                                vm.sendAiPrompt(prompt)
                            }
                        }
                    )
                    1 -> FarmFreshTab(
                        sellers = sellers,
                        products = products,
                        selectedSellerId = selectedSellerFilter,
                        onSelectSeller = { vm.filterBySeller(it) },
                        onAddToCart = { vm.addToCart(it) },
                        onSelectProduct = { selectedProductDetail = it }
                    )
                    2 -> CartCheckoutTab(
                        cartItems = cartItems,
                        session = session,
                        currentUser = currentUser,
                        onUpdateQty = { productId, delta -> vm.updateCartQty(productId, delta) },
                        onRemoveItem = { cartId -> vm.removeCartItem(cartId) },
                        onBrowseMarket = { buyerNavIndex = 0 },
                        onPlaceOrder = { method, address, payment, voucher ->
                            vm.checkout(method, address, payment, voucher) {
                                buyerNavIndex = 3
                            }
                        }
                    )
                    3 -> BuyerTransactionsTab(
                        orders = buyerOrders,
                        onMarkCompleted = { orderId -> vm.updateOrderStatus(orderId, "SELESAI") },
                        onBrowseMarket = { buyerNavIndex = 0 }
                    )
                }
            }
        }
    }
}
