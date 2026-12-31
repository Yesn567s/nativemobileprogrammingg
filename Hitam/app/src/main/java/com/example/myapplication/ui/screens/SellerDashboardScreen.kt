package com.example.myapplication.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.local.OrderWithItems
import com.example.myapplication.data.local.ProductEntity
import com.example.myapplication.data.local.UserEntity
import com.example.myapplication.data.local.UserRole
import com.example.myapplication.ui.components.ProductPhotoBox
import com.example.myapplication.ui.components.formatIndonesianDateTime
import com.example.myapplication.ui.components.formatRupiah
import com.example.myapplication.ui.theme.AgroAmberDark
import com.example.myapplication.ui.theme.AgroBackground
import com.example.myapplication.ui.theme.AgroBlueSubtle
import com.example.myapplication.ui.theme.AgroBorder
import com.example.myapplication.ui.theme.AgroCardWhite
import com.example.myapplication.ui.theme.AgroGreenDark
import com.example.myapplication.ui.theme.AgroGreenDeepBanner
import com.example.myapplication.ui.theme.AgroGreenPrimary
import com.example.myapplication.ui.theme.AgroInputFill
import com.example.myapplication.ui.theme.AgroMintButton
import com.example.myapplication.ui.theme.AgroMintIconBg
import com.example.myapplication.ui.theme.AgroMintSurface
import com.example.myapplication.ui.theme.AgroPeachIconBg
import com.example.myapplication.ui.theme.AgroRedFlash
import com.example.myapplication.ui.theme.AgroTextMuted
import com.example.myapplication.ui.theme.AgroTextPrimary
import com.example.myapplication.ui.theme.AgroTextSecondary

@Composable
fun SellerDashboardScreen(
    seller: UserEntity,
    sellerProducts: List<ProductEntity>,
    sellerOrders: List<OrderWithItems>,
    isBackendOnline: Boolean = false,
    onSyncMySql: () -> Unit = {},
    onSaveProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    onUpdateOrderStatus: (orderId: Long, newStatus: String) -> Unit,
    onSwitchToMarketPreview: () -> Unit,
    onOpenProfileDialog: () -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Produk & Stok, 1 = Pesanan Masuk
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showProductForm by remember { mutableStateOf(false) }

    val roleEnum = UserRole.fromName(seller.role)
    val totalRevenue = remember(sellerOrders, seller.id) {
        sellerOrders
            .filter { it.order.status != "DIBATALKAN" }
            .sumOf { orderWithItems ->
                orderWithItems.items
                    .filter { it.sellerId == seller.id }
                    .sumOf { it.price * it.quantity }
            }
    }
    val pendingOrderCount = remember(sellerOrders) {
        sellerOrders.count { it.order.status == "DIPROSES" || it.order.status == "DIKIRIM" }
    }

    if (showProductForm) {
        SellerProductFormDialog(
            seller = seller,
            initialProduct = editingProduct,
            onDismiss = {
                showProductForm = false
                editingProduct = null
            },
            onSave = { prod ->
                onSaveProduct(prod)
                showProductForm = false
                editingProduct = null
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroBackground)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 88.dp)
    ) {
        // Seller Hero Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        if (roleEnum == UserRole.FARMER) {
                            listOf(AgroGreenDeepBanner, AgroGreenPrimary)
                        } else {
                            listOf(AgroAmberDark, Color(0xFFA65A22))
                        }
                    )
                )
                .padding(horizontal = 18.dp, vertical = 20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Verified,
                                contentDescription = null,
                                tint = AgroMintButton,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "DASHBOARD ${roleEnum.labelId.uppercase()}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            modifier = Modifier.clickable { onSwitchToMarketPreview() },
                            shape = RoundedCornerShape(50),
                            color = Color.White
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Storefront,
                                    contentDescription = null,
                                    tint = AgroGreenDark,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Lihat Pasar",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AgroGreenDark
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f))
                                .clickable { onOpenProfileDialog() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = "Profil",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = seller.farmOrStoreName.ifBlank { seller.name },
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = "Pengelola: ${seller.name} • 📍 ${seller.location}",
                    fontSize = 12.5.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    modifier = Modifier.clickable { onSyncMySql() },
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = if (isBackendOnline) {
                            "🟢 Database MySQL Terhubung (Ketuk untuk Sinkron)"
                        } else {
                            "🟡 Mode Lokal Room — Ketuk untuk Cek Server MySQL"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3 Summary Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SellerMetricTile(
                        label = "Pendapatan (0% Komisi)",
                        value = formatRupiah(totalRevenue),
                        modifier = Modifier.weight(1.3f)
                    )
                    SellerMetricTile(
                        label = "Komoditas",
                        value = "${sellerProducts.size} Aktif",
                        modifier = Modifier.weight(0.85f)
                    )
                    SellerMetricTile(
                        label = "Perlu Proses",
                        value = "$pendingOrderCount Pesanan",
                        modifier = Modifier.weight(0.95f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Tab Switcher: Kelola Produk vs Pesanan Masuk
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SellerTabPill(
                title = "📦 Produk & Stok (${sellerProducts.size})",
                selected = activeTab == 0,
                modifier = Modifier.weight(1f),
                onClick = { activeTab = 0 }
            )
            SellerTabPill(
                title = "🧾 Pesanan Masuk (${sellerOrders.size})",
                selected = activeTab == 1,
                modifier = Modifier.weight(1f),
                onClick = { activeTab = 1 }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (activeTab == 0) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        editingProduct = null
                        showProductForm = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AgroGreenPrimary)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (roleEnum == UserRole.FARMER) "Tambah Hasil Panen Baru" else "Tambah Produk Olahan Baru",
                        fontWeight = FontWeight.Bold
                    )
                }

                if (sellerProducts.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = AgroCardWhite)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Inventory2,
                                contentDescription = null,
                                tint = AgroGreenPrimary,
                                modifier = Modifier.size(42.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Belum Ada Produk di Etalase",
                                fontWeight = FontWeight.Bold,
                                color = AgroTextPrimary
                            )
                            Text(
                                text = "Ketuk tombol di atas untuk mengunggah panen segar atau produk olahan Anda ke Pasar Tani.",
                                fontSize = 12.5.sp,
                                color = AgroTextSecondary
                            )
                        }
                    }
                } else {
                    sellerProducts.forEach { product ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = AgroCardWhite),
                            border = BorderStroke(1.dp, AgroBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ProductPhotoBox(
                                        imageUrl = product.imageUrl,
                                        emojiFallback = product.emojiIcon,
                                        isArtisan = product.category == "OLAHAN_ARTISAN",
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = product.name,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AgroTextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "${product.unitWeight} • ${product.harvestInfo}",
                                            fontSize = 12.sp,
                                            color = AgroTextSecondary
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = formatRupiah(product.price),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = AgroGreenPrimary
                                            )
                                            if (product.isFlashDeal) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = AgroPeachIconBg
                                                ) {
                                                    Text(
                                                        text = "⚡ Promo Kilat",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = AgroAmberDark,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    color = AgroBorder
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Stok: ${product.stock}",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (product.stock > 5) AgroTextPrimary else AgroRedFlash
                                        )
                                        Surface(
                                            modifier = Modifier.clickable {
                                                onSaveProduct(product.copy(stock = product.stock + 10))
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            color = AgroMintSurface
                                        ) {
                                            Text(
                                                text = "+10 Stok",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AgroGreenDark,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        IconButton(
                                            onClick = {
                                                editingProduct = product
                                                showProductForm = true
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Edit,
                                                contentDescription = "Ubah Produk",
                                                tint = AgroGreenPrimary
                                            )
                                        }
                                        IconButton(onClick = { onDeleteProduct(product) }) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = "Hapus Produk",
                                                tint = AgroRedFlash
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Tab 1: Pesanan Masuk ke Kebun / Toko Artisan
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (sellerOrders.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = AgroCardWhite)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ReceiptLong,
                                contentDescription = null,
                                tint = AgroGreenPrimary,
                                modifier = Modifier.size(42.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Belum Ada Pesanan Masuk",
                                fontWeight = FontWeight.Bold,
                                color = AgroTextPrimary
                            )
                            Text(
                                text = "Pesanan dari pembeli untuk komoditas kebun/toko Anda akan tampil di sini.",
                                fontSize = 12.5.sp,
                                color = AgroTextSecondary
                            )
                        }
                    }
                } else {
                    sellerOrders.forEach { entry ->
                        val order = entry.order
                        val myItems = entry.items.filter { it.sellerId == seller.id }
                        val mySubtotal = myItems.sumOf { it.price * it.quantity }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = AgroCardWhite),
                            border = BorderStroke(1.dp, AgroBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = order.invoiceNumber,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.5.sp
                                        )
                                        Text(
                                            text = "Pembeli: ${order.buyerName} • ${formatIndonesianDateTime(order.createdAt)}",
                                            fontSize = 11.5.sp,
                                            color = AgroTextSecondary
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = when (order.status) {
                                            "DIPROSES" -> AgroPeachIconBg
                                            "DIKIRIM" -> AgroBlueSubtle
                                            else -> AgroMintIconBg
                                        }
                                    ) {
                                        Text(
                                            text = order.status,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AgroTextPrimary,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = AgroBorder)

                                myItems.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${item.emojiIcon} ${item.productName} x${item.quantity}",
                                            fontSize = 13.sp,
                                            color = AgroTextPrimary
                                        )
                                        Text(
                                            text = formatRupiah(item.price * item.quantity),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "📍 Tujuan: ${order.deliveryAddress}",
                                    fontSize = 11.5.sp,
                                    color = AgroTextSecondary
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Nilai Komoditas Anda", fontSize = 11.sp, color = AgroTextMuted)
                                        Text(
                                            text = formatRupiah(mySubtotal),
                                            fontSize = 15.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = AgroGreenPrimary
                                        )
                                    }

                                    when (order.status) {
                                        "DIPROSES" -> {
                                            Button(
                                                onClick = { onUpdateOrderStatus(order.id, "DIKIRIM") },
                                                colors = ButtonDefaults.buttonColors(containerColor = AgroGreenPrimary),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Icon(
                                                    Icons.Outlined.LocalShipping,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Text("Kirim Panen", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        "DIKIRIM" -> {
                                            OutlinedButton(
                                                onClick = { onUpdateOrderStatus(order.id, "SELESAI") },
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, AgroGreenPrimary)
                                            ) {
                                                Text(
                                                    "Tandai Selesai",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = AgroGreenPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SellerMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.16f)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SellerTabPill(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = if (selected) AgroGreenPrimary else AgroCardWhite,
        border = BorderStroke(1.dp, if (selected) AgroGreenPrimary else AgroBorder)
    ) {
        Text(
            text = title,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else AgroTextPrimary,
            modifier = Modifier.padding(vertical = 11.dp, horizontal = 10.dp)
        )
    }
}

@Composable
private fun SellerProductFormDialog(
    seller: UserEntity,
    initialProduct: ProductEntity?,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
    val defaultCategory = if (seller.role == UserRole.ARTISAN.name) "OLAHAN_ARTISAN" else "PANEN_SEGAR"
    var name by remember { mutableStateOf(initialProduct?.name ?: "") }
    var category by remember { mutableStateOf(initialProduct?.category ?: defaultCategory) }
    var unitWeight by remember { mutableStateOf(initialProduct?.unitWeight ?: "500g") }
    var priceText by remember { mutableStateOf(initialProduct?.price?.toString() ?: "15000") }
    var stockText by remember { mutableStateOf(initialProduct?.stock?.toString() ?: "30") }
    var harvestInfo by remember {
        mutableStateOf(
            initialProduct?.harvestInfo
                ?: if (defaultCategory == "PANEN_SEGAR") "Dipetik Pagi 05:30" else "Produksi Segar"
        )
    }
    var description by remember {
        mutableStateOf(
            initialProduct?.description
                ?: "Hasil panen/olahan berkualitas langsung dari mitra petani & pengrajin daerah."
        )
    }
    var selectedEmoji by remember {
        mutableStateOf(
            initialProduct?.emojiIcon ?: if (defaultCategory == "PANEN_SEGAR") "🥬" else "🍯"
        )
    }
    var isFlashDeal by remember { mutableStateOf(initialProduct?.isFlashDeal ?: false) }
    var formError by remember { mutableStateOf<String?>(null) }

    val emojiChoices = listOf("🥬", "🍅", "🌽", "🍓", "🥕", "🌶️", "🍯", "☕", "🥥", "🍌", "🍵")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialProduct == null) "Tambah Produk Baru" else "Ubah Produk",
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Pilih Ikon Komoditas:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    emojiChoices.forEach { emoji ->
                        Surface(
                            modifier = Modifier
                                .size(38.dp)
                                .clickable { selectedEmoji = emoji },
                            shape = CircleShape,
                            color = if (selectedEmoji == emoji) AgroMintButton else AgroInputFill,
                            border = BorderStroke(
                                1.dp,
                                if (selectedEmoji == emoji) AgroGreenPrimary else AgroBorder
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(emoji, fontSize = 18.sp)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; formError = null },
                    label = { Text("Nama Produk (cth. Cabai Merah Keriting)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { category = "PANEN_SEGAR" },
                        shape = RoundedCornerShape(10.dp),
                        color = if (category == "PANEN_SEGAR") AgroMintSurface else AgroInputFill,
                        border = BorderStroke(1.dp, if (category == "PANEN_SEGAR") AgroGreenPrimary else AgroBorder)
                    ) {
                        Text(
                            "🌾 Panen Segar",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { category = "OLAHAN_ARTISAN" },
                        shape = RoundedCornerShape(10.dp),
                        color = if (category == "OLAHAN_ARTISAN") AgroPeachIconBg else AgroInputFill,
                        border = BorderStroke(1.dp, if (category == "OLAHAN_ARTISAN") AgroAmberDark else AgroBorder)
                    ) {
                        Text(
                            "🍯 Olahan Artisan",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Harga (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Stok") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.7f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = unitWeight,
                        onValueChange = { unitWeight = it },
                        label = { Text("Satuan (cth. 500g)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = harvestInfo,
                        onValueChange = { harvestInfo = it },
                        label = { Text("Info Panen/Proses") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi Produk") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tampilkan di Promo Panen Kilat", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    Switch(
                        checked = isFlashDeal,
                        onCheckedChange = { isFlashDeal = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = AgroGreenPrimary)
                    )
                }

                if (formError != null) {
                    Text(formError!!, color = AgroRedFlash, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val priceVal = priceText.toIntOrNull() ?: 0
                    val stockVal = stockText.toIntOrNull() ?: 0
                    if (name.isBlank() || priceVal <= 0) {
                        formError = "Nama produk dan harga wajib diisi dengan benar."
                        return@Button
                    }
                    val badge = if (category == "OLAHAN_ARTISAN") "Artisan" else "Langsung Kebun"
                    val origPrice = if (isFlashDeal) (priceVal * 1.2).toInt() else initialProduct?.originalPrice
                    onSave(
                        ProductEntity(
                            id = initialProduct?.id ?: 0L,
                            sellerId = seller.id,
                            sellerName = seller.farmOrStoreName.ifBlank { seller.name },
                            sellerLocation = seller.location,
                            name = name.trim(),
                            category = category,
                            badgeLabel = badge,
                            harvestInfo = harvestInfo.ifBlank { "Segar Hari Ini" },
                            unitWeight = unitWeight.ifBlank { "500g" },
                            price = priceVal,
                            originalPrice = origPrice,
                            stock = stockVal.coerceAtLeast(0),
                            isFlashDeal = isFlashDeal,
                            isFavorite = initialProduct?.isFavorite ?: false,
                            description = description.trim(),
                            imageUrl = initialProduct?.imageUrl ?: "",
                            emojiIcon = selectedEmoji
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = AgroGreenPrimary)
            ) {
                Text("Simpan Produk", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
