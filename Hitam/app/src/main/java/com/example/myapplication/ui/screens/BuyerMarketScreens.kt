package com.example.myapplication.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Hive
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Tune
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.local.ProductEntity
import com.example.myapplication.data.local.SessionState
import com.example.myapplication.data.local.UserEntity
import com.example.myapplication.data.local.UserRole
import com.example.myapplication.ui.components.FlashCountdownChip
import com.example.myapplication.ui.components.ProductPhotoBox
import com.example.myapplication.ui.components.formatRupiah
import com.example.myapplication.ui.theme.AgroAmberAccent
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
import com.example.myapplication.ui.theme.AgroPeachButton
import com.example.myapplication.ui.theme.AgroPeachIconBg
import com.example.myapplication.ui.theme.AgroPeachSurface
import com.example.myapplication.ui.theme.AgroRedFlash
import com.example.myapplication.ui.theme.AgroStarYellow
import com.example.myapplication.ui.theme.AgroTextMuted
import com.example.myapplication.ui.theme.AgroTextPrimary
import com.example.myapplication.ui.theme.AgroTextSecondary

@Composable
fun MarketHomeTab(
    products: List<ProductEntity>,
    sellers: List<UserEntity>,
    session: SessionState,
    currentUser: UserEntity?,
    searchQuery: String,
    selectedCategory: String,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    onToggleFavorite: (ProductEntity) -> Unit,
    onSelectProduct: (ProductEntity) -> Unit,
    onVisitSellerHub: (Long?) -> Unit,
    onOpenHubSelector: () -> Unit,
    onOpenProfileDialog: () -> Unit,
    onOpenAiWithPrompt: (String?) -> Unit
) {
    var showPromoInfo by remember { mutableStateOf(false) }

    val filteredProducts = remember(products, searchQuery, selectedCategory) {
        products.filter { product ->
            val matchesCategory = when (selectedCategory) {
                "PANEN_SEGAR" -> product.category == "PANEN_SEGAR"
                "OLAHAN_ARTISAN" -> product.category == "OLAHAN_ARTISAN"
                else -> true
            }
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                product.name.lowercase().contains(q) ||
                product.sellerName.lowercase().contains(q) ||
                product.badgeLabel.lowercase().contains(q)
            matchesCategory && matchesQuery
        }
    }

    val flashDeals = remember(filteredProducts) {
        filteredProducts.filter { it.isFlashDeal }.ifEmpty { filteredProducts.take(4) }
    }
    val pantryProducts = remember(filteredProducts, selectedCategory, searchQuery) {
        if (selectedCategory == "SEMUA" && searchQuery.isBlank()) {
            filteredProducts.filter { it.category == "OLAHAN_ARTISAN" }.ifEmpty { filteredProducts }
        } else {
            filteredProducts
        }
    }
    val featuredFarmer = remember(sellers) {
        sellers.firstOrNull { it.role == UserRole.FARMER.name } ?: sellers.firstOrNull()
    }

    if (showPromoInfo) {
        AlertDialog(
            onDismissRequest = { showPromoInfo = false },
            title = { Text("Promo Hari Ini di AgroFresh 🎉", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Gunakan kode voucher saat Checkout di Keranjang:\n\n" +
                        "• PANENPAGI — Diskon 20% s.d. Rp 25.000\n" +
                        "• HEMATONGKIR — Gratis Kurir Kebun Kilat\n" +
                        "• TANI10 — Potongan langsung Rp 10.000"
                )
            },
            confirmButton = {
                TextButton(onClick = { showPromoInfo = false }) {
                    Text("Siap Belanja!", color = AgroGreenPrimary, fontWeight = FontWeight.Bold)
                }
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
        // 1. Top Header & Delivery Selector
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AgroCardWhite)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(AgroGreenPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Eco,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "AgroFresh",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AgroGreenPrimary
                        )
                        Text(
                            text = "PASAR TANI",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = AgroTextSecondary
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = { showPromoInfo = true }) {
                        Box {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Notifikasi Promo",
                                tint = AgroTextPrimary
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(AgroRedFlash)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(AgroMintIconBg)
                            .border(1.5.dp, AgroGreenPrimary, CircleShape)
                            .clickable { onOpenProfileDialog() },
                        contentAlignment = Alignment.Center
                    ) {
                        val initial = currentUser?.name?.firstOrNull()?.uppercase() ?: "T"
                        Text(
                            text = initial,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = AgroGreenDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        "Cari bayam organik, madu hutan, kopi gayo...",
                        fontSize = 13.sp,
                        color = AgroTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = AgroTextMuted
                    )
                },
                trailingIcon = {
                    Box(
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(AgroBlueSubtle)
                            .clickable {
                                val nextCat = when (selectedCategory) {
                                    "SEMUA" -> "PANEN_SEGAR"
                                    "PANEN_SEGAR" -> "OLAHAN_ARTISAN"
                                    else -> "SEMUA"
                                }
                                onCategoryChange(nextCat)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "Filter Kategori",
                            tint = AgroGreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = AgroInputFill,
                    unfocusedContainerColor = AgroInputFill,
                    focusedBorderColor = AgroGreenPrimary,
                    unfocusedBorderColor = AgroBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Category Filter Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryFilterChip(
                    text = "Semua",
                    selected = selectedCategory == "SEMUA",
                    onClick = { onCategoryChange("SEMUA") }
                )
                CategoryFilterChip(
                    text = "🌾 Panen Segar",
                    selected = selectedCategory == "PANEN_SEGAR",
                    onClick = { onCategoryChange("PANEN_SEGAR") }
                )
                CategoryFilterChip(
                    text = "🍯 Olahan & Artisan",
                    selected = selectedCategory == "OLAHAN_ARTISAN",
                    onClick = { onCategoryChange("OLAHAN_ARTISAN") }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Two Feature Category Shortcut Cards (Hasil Panen Mentah & Olahan Artisan)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onCategoryChange("PANEN_SEGAR") },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = AgroCardWhite),
                border = BorderStroke(1.dp, AgroMintIconBg)
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(AgroMintSurface, AgroCardWhite)
                            )
                        )
                        .padding(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AgroMintButton.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Spa,
                            contentDescription = null,
                            tint = AgroGreenDark
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "LANGSUNG KEBUN",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AgroGreenPrimary
                    )
                    Text(
                        text = "Hasil Panen\nSegar",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AgroTextPrimary,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Krat panen harian & petikan subuh segar.",
                        fontSize = 11.5.sp,
                        color = AgroTextSecondary,
                        lineHeight = 15.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Lihat Kebun →",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgroGreenPrimary
                    )
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onCategoryChange("OLAHAN_ARTISAN") },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = AgroCardWhite),
                border = BorderStroke(1.dp, AgroPeachIconBg)
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(AgroPeachSurface, AgroCardWhite)
                            )
                        )
                        .padding(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AgroPeachIconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Hive,
                            contentDescription = null,
                            tint = AgroAmberDark
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "KRIYA TANI",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AgroAmberDark
                    )
                    Text(
                        text = "Produk Olahan\nArtisan",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AgroTextPrimary,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Madu hutan, kopi sangrai & camilan sehat.",
                        fontSize = 11.5.sp,
                        color = AgroTextSecondary,
                        lineHeight = 15.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Lihat Dapur →",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgroAmberDark
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 4. Flash Harvest Deals Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .height(24.dp)
                        .clip(RoundedCornerShape(50))
                        .background(AgroRedFlash)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Promo Panen Kilat",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AgroTextPrimary
                    )
                    Text(
                        text = "Panen pagi langsung ke keranjang Anda",
                        fontSize = 11.5.sp,
                        color = AgroTextSecondary
                    )
                }
            }
            FlashCountdownChip()
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(flashDeals, key = { it.id }) { product ->
                FlashDealProductCard(
                    product = product,
                    onClick = { onSelectProduct(product) },
                    onAdd = { onAddToCart(product) },
                    onToggleFav = { onToggleFavorite(product) }
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 5. Verified Farmer Spotlight (Sorotan Petani Terverifikasi)
        if (featuredFarmer != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .height(22.dp)
                            .clip(RoundedCornerShape(50))
                            .background(AgroGreenPrimary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sorotan Petani Terverifikasi",
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AgroTextPrimary
                    )
                }
                Text(
                    text = "Lihat Semua Hub",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AgroGreenPrimary,
                    modifier = Modifier.clickable { onVisitSellerHub(null) }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AgroCardWhite),
                border = BorderStroke(1.dp, AgroBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(AgroMintIconBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("👨‍🌾", fontSize = 28.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = featuredFarmer.name,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AgroTextPrimary
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Icon(
                                    imageVector = Icons.Outlined.Verified,
                                    contentDescription = null,
                                    tint = AgroGreenPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "📍 ${featuredFarmer.location}",
                                fontSize = 12.sp,
                                color = AgroTextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = AgroStarYellow,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "${featuredFarmer.rating} (${featuredFarmer.completedOrders} pesanan)",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AgroTextPrimary
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = AgroMintIconBg
                                ) {
                                    Text(
                                        text = featuredFarmer.badgeTitle.ifBlank { "Sertifikasi IndoGAP" },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AgroGreenDark,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AgroInputFill,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "SEDANG PANEN SEKARANG:",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AgroTextSecondary
                                )
                                Text(
                                    text = "2 Komoditas Aktif",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AgroGreenPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("🌽", fontSize = 20.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column {
                                            Text(
                                                "Jagung Manis",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AgroTextPrimary
                                            )
                                            Text(
                                                "Panen krat • Siap",
                                                fontSize = 10.sp,
                                                color = AgroTextMuted
                                            )
                                        }
                                    }
                                }
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("🍓", fontSize = 20.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column {
                                            Text(
                                                "Stroberi",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AgroTextPrimary
                                            )
                                            Text(
                                                "Grade A • Dipetik",
                                                fontSize = 10.sp,
                                                color = AgroTextMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onVisitSellerHub(featuredFarmer.id) },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AgroGreenPrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Agriculture,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Kunjungi Halaman Kebun",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .size(44.dp)
                                .clickable {
                                    onOpenAiWithPrompt(
                                        "Rekomendasikan olahan masakan segar dari hasil panen ${featuredFarmer.farmOrStoreName} seperti tomat ceri, jagung manis, dan stroberi!"
                                    )
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = AgroInputFill,
                            border = BorderStroke(1.dp, AgroBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.ChatBubbleOutline,
                                    contentDescription = "Tanya AI tentang Kebun",
                                    tint = AgroTextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
        }

        // 6. Trending Processed & Pantry / Filtered Catalog Grid
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(24.dp)
                    .clip(RoundedCornerShape(50))
                    .background(AgroAmberDark)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = when (selectedCategory) {
                        "PANEN_SEGAR" -> "Katalog Hasil Panen Segar"
                        "OLAHAN_ARTISAN" -> "Katalog Olahan & Artisan"
                        else -> "Olahan & Dapur Populer"
                    },
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AgroTextPrimary
                )
                Text(
                    text = "Produk bernilai tambah langsung dari mitra petani & pengrajin",
                    fontSize = 11.5.sp,
                    color = AgroTextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (pantryProducts.isEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AgroCardWhite)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🔍", fontSize = 36.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Produk tidak ditemukan",
                        fontWeight = FontWeight.Bold,
                        color = AgroTextPrimary
                    )
                    Text(
                        "Coba kata kunci lain atau ubah kategori di atas.",
                        fontSize = 12.5.sp,
                        color = AgroTextSecondary
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pantryProducts.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { product ->
                            PantryGridCard(
                                product = product,
                                modifier = Modifier.weight(1f),
                                onClick = { onSelectProduct(product) },
                                onAdd = { onAddToCart(product) }
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 7. Bottom 100% Direct Fair Margin Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = AgroBlueSubtle)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(AgroMintButton),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Handshake,
                        contentDescription = null,
                        tint = AgroGreenDark
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "100% Margin Adil Langsung",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AgroTextPrimary
                    )
                    Text(
                        text = "Rp 1,4 Miliar telah dibayarkan langsung ke petani kecil bulan ini.",
                        fontSize = 11.5.sp,
                        color = AgroTextSecondary,
                        lineHeight = 16.sp
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = AgroTextMuted
                )
            }
        }
    }
}

@Composable
private fun CategoryFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(50),
        color = if (selected) AgroGreenPrimary else AgroCardWhite,
        border = BorderStroke(1.dp, if (selected) AgroGreenPrimary else AgroBorder)
    ) {
        Text(
            text = text,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else AgroTextPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun ActiveFilterChip(text: String, onClear: () -> Unit) {
    Surface(
        modifier = Modifier.clickable { onClear() },
        shape = RoundedCornerShape(50),
        color = AgroMintSurface,
        border = BorderStroke(1.dp, AgroGreenPrimary)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = AgroGreenDark
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Hapus filter",
                tint = AgroGreenDark,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun FlashDealProductCard(
    product: ProductEntity,
    onClick: () -> Unit,
    onAdd: () -> Unit,
    onToggleFav: () -> Unit
) {
    val isArtisan = product.category == "OLAHAN_ARTISAN"
    Card(
        modifier = Modifier
            .width(188.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AgroCardWhite),
        border = BorderStroke(1.dp, AgroBorder)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                ProductPhotoBox(
                    imageUrl = product.imageUrl,
                    emojiFallback = product.emojiIcon,
                    isArtisan = isArtisan,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    shape = RoundedCornerShape(50),
                    color = if (isArtisan) AgroPeachIconBg else AgroMintButton
                ) {
                    Text(
                        text = if (isArtisan) "🍯 ${product.badgeLabel}" else "🌱 ${product.badgeLabel}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isArtisan) AgroAmberDark else AgroGreenDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.92f))
                        .clickable { onToggleFav() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (product.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorit",
                        tint = if (product.isFavorite) AgroRedFlash else AgroTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "● ${product.harvestInfo}",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isArtisan) AgroAmberDark else AgroGreenPrimary
            )
            Text(
                text = product.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = AgroTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${product.sellerName} • ${product.unitWeight}",
                fontSize = 11.sp,
                color = AgroTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = formatRupiah(product.price),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isArtisan) AgroRedFlash else AgroGreenPrimary
                )
                if (product.originalPrice != null && product.originalPrice > product.price) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = formatRupiah(product.originalPrice),
                        fontSize = 11.sp,
                        color = AgroTextMuted,
                        textDecoration = TextDecoration.LineThrough
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = product.stock > 0) { onAdd() },
                shape = RoundedCornerShape(50),
                color = if (product.stock <= 0) AgroBorder else if (isArtisan) AgroPeachButton else AgroMintButton
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = AgroTextPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (product.stock > 0) "Tambah" else "Stok Habis",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgroTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun PantryGridCard(
    product: ProductEntity,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onAdd: () -> Unit
) {
    val isArtisan = product.category == "OLAHAN_ARTISAN"
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = AgroCardWhite),
        border = BorderStroke(1.dp, AgroBorder)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(122.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                ProductPhotoBox(
                    imageUrl = product.imageUrl,
                    emojiFallback = product.emojiIcon,
                    isArtisan = isArtisan,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(7.dp),
                    shape = RoundedCornerShape(50),
                    color = AgroPeachIconBg.copy(alpha = 0.95f)
                ) {
                    Text(
                        text = product.badgeLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgroAmberDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.sellerName,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = AgroAmberAccent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = product.name,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = AgroTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${product.unitWeight} • ${product.harvestInfo}",
                fontSize = 11.sp,
                color = AgroTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = formatRupiah(product.price),
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AgroRedFlash
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = product.stock > 0) { onAdd() },
                shape = RoundedCornerShape(10.dp),
                color = AgroBlueSubtle
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 7.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ShoppingCart,
                        contentDescription = null,
                        tint = AgroTextPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (product.stock > 0) "Tambah" else "Habis",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgroTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun FarmFreshTab(
    sellers: List<UserEntity>,
    products: List<ProductEntity>,
    selectedSellerId: Long?,
    onSelectSeller: (Long?) -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    onSelectProduct: (ProductEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var locationFilter by remember { mutableStateOf<String?>(null) }
    var categoryFilter by remember { mutableStateOf("SEMUA") }
    var sortBy by remember { mutableStateOf("RELEVANSI") }
    var showFilterSheet by remember { mutableStateOf(false) }

    val locations = remember(sellers) {
        sellers.map { it.location }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val sellerRating = remember(sellers) { sellers.associate { it.id to it.rating } }

    val displayedProducts = remember(products, sellers, selectedSellerId, query, locationFilter, categoryFilter, sortBy) {
        val base = if (selectedSellerId == null) {
            products.filter { it.category == "PANEN_SEGAR" }
        } else {
            products.filter { it.sellerId == selectedSellerId }
        }
        val q = query.trim().lowercase()
        val sellerById = sellers.associateBy { it.id }
        base
            .filter { p ->
                val matchesQuery = q.isEmpty() ||
                    p.name.lowercase().contains(q) ||
                    p.sellerName.lowercase().contains(q) ||
                    p.sellerLocation.lowercase().contains(q) ||
                    p.badgeLabel.lowercase().contains(q)
                val matchesLocation = locationFilter == null || p.sellerLocation == locationFilter ||
                    sellerById[p.sellerId]?.location == locationFilter
                val matchesCategory = when (categoryFilter) {
                    "PANEN_SEGAR" -> p.category == "PANEN_SEGAR"
                    "OLAHAN_ARTISAN" -> p.category == "OLAHAN_ARTISAN"
                    else -> true
                }
                matchesQuery && matchesLocation && matchesCategory
            }
            .let { list ->
                when (sortBy) {
                    "TERMURAH" -> list.sortedBy { it.price }
                    "TERMAHAL" -> list.sortedByDescending { it.price }
                    "RATING" -> list.sortedByDescending { sellerRating[it.sellerId] ?: 0.0 }
                    else -> list
                }
            }
    }

    val activeFilterCount = listOfNotNull(
        locationFilter,
        categoryFilter.takeIf { it != "SEMUA" },
        sortBy.takeIf { it != "RELEVANSI" }
    ).size

    if (showFilterSheet) {
        AlertDialog(
            onDismissRequest = { showFilterSheet = false },
            title = { Text("Filter & Urutkan", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Lokasi Toko / Kebun", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AgroTextPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryFilterChip(
                            text = "Semua Lokasi",
                            selected = locationFilter == null,
                            onClick = { locationFilter = null }
                        )
                        locations.forEach { loc ->
                            CategoryFilterChip(
                                text = "📍 $loc",
                                selected = locationFilter == loc,
                                onClick = { locationFilter = if (locationFilter == loc) null else loc }
                            )
                        }
                    }

                    Text("Kategori", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AgroTextPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryFilterChip("Semua", categoryFilter == "SEMUA") { categoryFilter = "SEMUA" }
                        CategoryFilterChip("🌾 Panen Segar", categoryFilter == "PANEN_SEGAR") { categoryFilter = "PANEN_SEGAR" }
                        CategoryFilterChip("🍯 Olahan & Artisan", categoryFilter == "OLAHAN_ARTISAN") { categoryFilter = "OLAHAN_ARTISAN" }
                    }

                    Text("Urutkan", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AgroTextPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryFilterChip("Relevan", sortBy == "RELEVANSI") { sortBy = "RELEVANSI" }
                        CategoryFilterChip("Termurah", sortBy == "TERMURAH") { sortBy = "TERMURAH" }
                        CategoryFilterChip("Termahal", sortBy == "TERMAHAL") { sortBy = "TERMAHAL" }
                        CategoryFilterChip("⭐ Rating Tertinggi", sortBy == "RATING") { sortBy = "RATING" }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showFilterSheet = false },
                    colors = ButtonDefaults.buttonColors(containerColor = AgroGreenPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Terapkan (${displayedProducts.size})", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    locationFilter = null
                    categoryFilter = "SEMUA"
                    sortBy = "RELEVANSI"
                }) {
                    Text("Reset", color = AgroTextSecondary)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 76.dp)
    ) {
        Text(
            text = "Kebun Segar & Mitra Tani",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = AgroTextPrimary
        )
        Text(
            text = "Telusuri hasil panen langsung dari kebun petani & koperasi daerah terverifikasi",
            fontSize = 13.sp,
            color = AgroTextSecondary
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Search Bar (produk, toko/kebun, lokasi)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = {
                Text(
                    "Cari produk, toko, atau lokasi...",
                    fontSize = 13.sp,
                    color = AgroTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = AgroTextMuted
                )
            },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Hapus pencarian",
                                tint = AgroTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (activeFilterCount > 0) AgroGreenPrimary else AgroBlueSubtle)
                            .clickable { showFilterSheet = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "Filter",
                            tint = if (activeFilterCount > 0) Color.White else AgroGreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = AgroInputFill,
                unfocusedContainerColor = AgroInputFill,
                focusedBorderColor = AgroGreenPrimary,
                unfocusedBorderColor = AgroBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (activeFilterCount > 0) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                locationFilter?.let { loc ->
                    ActiveFilterChip("📍 $loc") { locationFilter = null }
                }
                if (categoryFilter != "SEMUA") {
                    ActiveFilterChip(
                        if (categoryFilter == "PANEN_SEGAR") "🌾 Panen Segar" else "🍯 Olahan & Artisan"
                    ) { categoryFilter = "SEMUA" }
                }
                if (sortBy != "RELEVANSI") {
                    ActiveFilterChip(
                        when (sortBy) {
                            "TERMURAH" -> "Termurah"
                            "TERMAHAL" -> "Termahal"
                            else -> "⭐ Rating Tertinggi"
                        }
                    ) { sortBy = "RELEVANSI" }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Horizontal Seller Filter Cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CategoryFilterChip(
                text = "Semua Kebun Panen",
                selected = selectedSellerId == null,
                onClick = { onSelectSeller(null) }
            )
            sellers.forEach { seller ->
                val label = seller.farmOrStoreName.ifBlank { seller.name }
                CategoryFilterChip(
                    text = if (seller.role == UserRole.FARMER.name) "🌱 $label" else "🍯 $label",
                    selected = selectedSellerId == seller.id,
                    onClick = { onSelectSeller(seller.id) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Active Seller Spotlight Banner if selected
        val activeSeller = sellers.firstOrNull { it.id == selectedSellerId }
        if (activeSeller != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = AgroMintSurface),
                border = BorderStroke(1.dp, AgroGreenPrimary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = activeSeller.farmOrStoreName.ifBlank { activeSeller.name },
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AgroGreenDark
                    )
                    Text(
                        text = "Pengelola: ${activeSeller.name} • 📍 ${activeSeller.location}",
                        fontSize = 12.5.sp,
                        color = AgroTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "⭐ ${activeSeller.rating} • ${activeSeller.badgeTitle}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AgroGreenPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Text(
            text = "Daftar Komoditas (${displayedProducts.size} produk)",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = AgroTextPrimary
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (displayedProducts.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = AgroCardWhite,
                    border = BorderStroke(1.dp, AgroBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🔍", fontSize = 28.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tidak ada produk yang cocok",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgroTextPrimary
                        )
                        Text(
                            text = "Coba kata kunci lain atau reset filter.",
                            fontSize = 12.sp,
                            color = AgroTextSecondary
                        )
                    }
                }
            }
            displayedProducts.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { product ->
                        PantryGridCard(
                            product = product,
                            modifier = Modifier.weight(1f),
                            onClick = { onSelectProduct(product) },
                            onAdd = { onAddToCart(product) }
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun ProductDetailDialog(
    product: ProductEntity,
    onDismiss: () -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    onAskAiRecipe: (ProductEntity) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(product.emojiIcon, fontSize = 24.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(product.name, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text(
                        "${product.sellerName} • 📍 ${product.sellerLocation}",
                        fontSize = 12.sp,
                        color = AgroTextSecondary
                    )
                }
            }
        },
        text = {
            Column {
                ProductPhotoBox(
                    imageUrl = product.imageUrl,
                    emojiFallback = product.emojiIcon,
                    isArtisan = product.category == "OLAHAN_ARTISAN",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(165.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatRupiah(product.price),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AgroGreenPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AgroMintSurface
                    ) {
                        Text(
                            text = "${product.unitWeight} • Stok ${product.stock}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgroGreenDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = product.description,
                    fontSize = 13.sp,
                    color = AgroTextSecondary,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onAskAiRecipe(product)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AgroGreenPrimary)
                ) {
                    Text(
                        "🤖 Tanya AgroAI Ide Resep & Cara Simpan",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgroGreenPrimary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onAddToCart(product)
                    onDismiss()
                },
                enabled = product.stock > 0,
                colors = ButtonDefaults.buttonColors(containerColor = AgroGreenPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("+ Keranjang", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = AgroTextSecondary)
            }
        }
    )
}

@Composable
fun HubSelectorDialog(
    currentHub: String,
    onSelectHub: (hub: String, courierArea: String) -> Unit,
    onDismiss: () -> Unit
) {
    val hubs = listOf(
        "Jakarta Selatan • Farm Hub 1" to "Kebayoran Baru, Jakarta • Hub Kebun Barat",
        "Jakarta Pusat • Farm Hub Menteng" to "Menteng, Jakarta Pusat • Hub Kebun Puncak",
        "Bandung Utara • Farm Hub Lembang" to "Dago & Setiabudi, Bandung • Hub Kebun Lembang",
        "Tangerang Selatan • Farm Hub BSD" to "BSD & Bintaro • Hub Hidroponik Sukabumi"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pilih Farm Hub Pengiriman", fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Pilih titik distribusi Farm Hub terdekat ala minimarket tani untuk pengiriman 45 menit atau ambil di hub:",
                    fontSize = 12.5.sp,
                    color = AgroTextSecondary
                )
                hubs.forEach { (hub, area) ->
                    val active = hub == currentHub
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelectHub(hub, area)
                                onDismiss()
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) AgroMintSurface else AgroInputFill,
                        border = BorderStroke(1.dp, if (active) AgroGreenPrimary else AgroBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (active) Icons.Outlined.CheckCircle else Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = AgroGreenPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(hub, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(area, fontSize = 11.sp, color = AgroTextSecondary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = AgroGreenPrimary, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
fun ProfileAccountDialog(
    currentUser: UserEntity?,
    isGuest: Boolean,
    isBackendOnline: Boolean = false,
    backendBaseUrl: String = "http://10.0.2.2:3000/",
    onSaveBackendUrl: (String) -> Unit = {},
    onSyncMySql: () -> Unit = {},
    onOpenApiKeySettings: () -> Unit,
    onLogoutOrSignIn: () -> Unit,
    onDismiss: () -> Unit
) {
    var serverUrlInput by remember(backendBaseUrl) { mutableStateOf(backendBaseUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = AgroGreenPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (currentUser != null) currentUser.name else "Mode Tamu",
                    fontWeight = FontWeight.ExtraBold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (currentUser != null) {
                    val roleEnum = UserRole.fromName(currentUser.role)
                    Text("Peran: ${roleEnum.labelId}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    if (currentUser.farmOrStoreName.isNotBlank()) {
                        Text("Unit Usaha: ${currentUser.farmOrStoreName}", fontSize = 13.sp)
                    }
                    Text("Kontak: ${currentUser.emailOrPhone}", fontSize = 12.5.sp, color = AgroTextSecondary)
                    Text("Lokasi: ${currentUser.location}", fontSize = 12.5.sp, color = AgroTextSecondary)
                } else if (isGuest) {
                    Text(
                        "Anda sedang menjelajahi AgroFresh sebagai Tamu. Masuk atau daftar untuk menyimpan akun permanen atau membuka Dashboard Petani/Artisan.",
                        fontSize = 13.sp,
                        color = AgroTextSecondary
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isBackendOnline) AgroMintSurface else AgroPeachSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isBackendOnline) {
                            "🟢 Terhubung ke Server Express + MySQL"
                        } else {
                            "🟡 Offline dari Server MySQL (Mode Room Lokal)"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isBackendOnline) AgroGreenDark else AgroAmberDark,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                OutlinedTextField(
                    value = serverUrlInput,
                    onValueChange = { serverUrlInput = it },
                    label = { Text("URL Server MySQL (10.0.2.2 = Emulator)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = {
                        if (serverUrlInput != backendBaseUrl) {
                            onSaveBackendUrl(serverUrlInput)
                        } else {
                            onSyncMySql()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("🔄 Simpan URL & Sinkronkan MySQL")
                }

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenApiKeySettings()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Outlined.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Atur API Key Cohere AI")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    onLogoutOrSignIn()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (currentUser != null) AgroRedFlash else AgroGreenPrimary
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Outlined.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (currentUser != null) "Keluar Akun" else "Masuk / Daftar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}
