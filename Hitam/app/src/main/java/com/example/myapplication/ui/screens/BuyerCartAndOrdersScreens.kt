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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.local.CartItemWithProduct
import com.example.myapplication.data.local.OrderWithItems
import com.example.myapplication.data.local.SessionState
import com.example.myapplication.data.local.UserEntity
import com.example.myapplication.ui.components.ProductPhotoBox
import com.example.myapplication.ui.components.formatIndonesianDateTime
import com.example.myapplication.ui.components.formatRupiah
import com.example.myapplication.ui.theme.AgroAmberDark
import com.example.myapplication.ui.theme.AgroBackground
import com.example.myapplication.ui.theme.AgroBlueSubtle
import com.example.myapplication.ui.theme.AgroBorder
import com.example.myapplication.ui.theme.AgroCardWhite
import com.example.myapplication.ui.theme.AgroGreenDark
import com.example.myapplication.ui.theme.AgroGreenPrimary
import com.example.myapplication.ui.theme.AgroInputFill
import com.example.myapplication.ui.theme.AgroMintIconBg
import com.example.myapplication.ui.theme.AgroMintSurface
import com.example.myapplication.ui.theme.AgroPeachIconBg
import com.example.myapplication.ui.theme.AgroRedFlash
import com.example.myapplication.ui.theme.AgroRedTimerBg
import com.example.myapplication.ui.theme.AgroTextMuted
import com.example.myapplication.ui.theme.AgroTextPrimary
import com.example.myapplication.ui.theme.AgroTextSecondary
import java.util.Locale

@Composable
fun CartCheckoutTab(
    cartItems: List<CartItemWithProduct>,
    session: SessionState,
    currentUser: UserEntity?,
    onUpdateQty: (productId: Long, delta: Int) -> Unit,
    onRemoveItem: (cartId: Long) -> Unit,
    onBrowseMarket: () -> Unit,
    onPlaceOrder: (
        deliveryMethod: String,
        deliveryAddress: String,
        paymentMethod: String,
        voucherCode: String?
    ) -> Unit
) {
    var deliveryMethod by remember { mutableStateOf("KURIR_KILAT") } // "KURIR_KILAT" or "AMBIL_HUB"
    var deliveryAddress by remember(currentUser, session) {
        mutableStateOf(
            currentUser?.location?.ifBlank { session.selectedCourierArea }
                ?: session.selectedCourierArea
        )
    }
    var voucherInput by remember { mutableStateOf("PANENPAGI") }
    var paymentMethod by remember { mutableStateOf("QRIS Instan") }

    val subtotal = cartItems.sumOf { it.price * it.quantity }
    val deliveryFee = if (deliveryMethod == "AMBIL_HUB" || cartItems.isEmpty()) 0 else 8000
    val cleanVoucher = voucherInput.trim().uppercase(Locale.ROOT)
    val discount = if (cartItems.isEmpty()) 0 else when (cleanVoucher) {
        "PANENPAGI" -> (subtotal * 0.20).toInt().coerceAtMost(25000)
        "HEMATONGKIR" -> deliveryFee
        "TANI10" -> 10000.coerceAtMost(subtotal / 2)
        else -> 0
    }
    val grandTotal = (subtotal + deliveryFee - discount).coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 80.dp)
    ) {
        Text(
            text = "Keranjang Belanja",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = AgroTextPrimary
        )
        Text(
            text = "Pengiriman cepat ala minimarket langsung dari hub petani daerah",
            fontSize = 12.5.sp,
            color = AgroTextSecondary
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (cartItems.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AgroCardWhite)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🧺", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Keranjang Anda Masih Kosong",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgroTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Yuk pilih sayur panen pagi, buah segar, atau madu artisan langsung dari petani!",
                        fontSize = 13.sp,
                        color = AgroTextSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onBrowseMarket,
                        colors = ButtonDefaults.buttonColors(containerColor = AgroGreenPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Mulai Belanja di Pasar Tani", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // 1. Metode Pengiriman (Kurir Kebun Kilat vs Ambil di Farm Hub ala Ambil di Toko Indomaret)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = AgroCardWhite),
                border = BorderStroke(1.dp, AgroBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Metode Pengiriman",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgroTextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DeliveryModeOption(
                            title = "Kurir Kebun Kilat",
                            subtitle = "Est. 45 mnt • Rp 8.000",
                            selected = deliveryMethod == "KURIR_KILAT",
                            icon = Icons.Outlined.LocalShipping,
                            modifier = Modifier.weight(1f),
                            onClick = { deliveryMethod = "KURIR_KILAT" }
                        )
                        DeliveryModeOption(
                            title = "Ambil di Farm Hub",
                            subtitle = "Siap 20 mnt • Gratis",
                            selected = deliveryMethod == "AMBIL_HUB",
                            icon = Icons.Outlined.Storefront,
                            modifier = Modifier.weight(1f),
                            onClick = { deliveryMethod = "AMBIL_HUB" }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = if (deliveryMethod == "AMBIL_HUB") session.selectedHub else deliveryAddress,
                        onValueChange = {
                            if (deliveryMethod != "AMBIL_HUB") deliveryAddress = it
                        },
                        readOnly = deliveryMethod == "AMBIL_HUB",
                        label = {
                            Text(
                                if (deliveryMethod == "AMBIL_HUB") "Titik Pengambilan Farm Hub"
                                else "Alamat Pengiriman Rumah"
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = AgroInputFill,
                            unfocusedContainerColor = AgroInputFill,
                            focusedBorderColor = AgroGreenPrimary,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Daftar Produk di Keranjang
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = AgroCardWhite),
                border = BorderStroke(1.dp, AgroBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Daftar Belanjaan (${cartItems.sumOf { it.quantity }} item)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgroTextPrimary
                    )

                    cartItems.forEachIndexed { idx, item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProductPhotoBox(
                                imageUrl = item.imageUrl,
                                emojiFallback = item.emojiIcon,
                                isArtisan = item.category == "OLAHAN_ARTISAN",
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AgroTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.sellerName} • ${item.unitWeight}",
                                    fontSize = 11.5.sp,
                                    color = AgroTextSecondary
                                )
                                Text(
                                    text = formatRupiah(item.price),
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AgroGreenPrimary
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clickable { onUpdateQty(item.productId, -1) },
                                    shape = CircleShape,
                                    color = AgroInputFill
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Remove,
                                            contentDescription = "Kurangi",
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${item.quantity}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp)
                                )
                                Surface(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clickable { onUpdateQty(item.productId, 1) },
                                    shape = CircleShape,
                                    color = AgroMintIconBg
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = "Tambah",
                                            tint = AgroGreenDark,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                IconButton(onClick = { onRemoveItem(item.cartId) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Hapus",
                                        tint = AgroRedFlash,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        if (idx < cartItems.lastIndex) {
                            HorizontalDivider(color = AgroBorder)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Voucher Promo & Metode Pembayaran
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = AgroCardWhite),
                border = BorderStroke(1.dp, AgroBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.ConfirmationNumber,
                            contentDescription = null,
                            tint = AgroGreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Voucher Promo AgroFresh",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgroTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = voucherInput,
                        onValueChange = { voucherInput = it },
                        placeholder = { Text("Masukkan kode voucher (cth. PANENPAGI)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = AgroInputFill,
                            unfocusedContainerColor = AgroInputFill,
                            focusedBorderColor = AgroGreenPrimary,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "PANENPAGI" to "Diskon 20%",
                            "HEMATONGKIR" to "Gratis Ongkir",
                            "TANI10" to "Hemat Rp10rb"
                        ).forEach { (code, desc) ->
                            Surface(
                                modifier = Modifier.clickable { voucherInput = code },
                                shape = RoundedCornerShape(50),
                                color = if (cleanVoucher == code) AgroMintSurface else AgroInputFill,
                                border = BorderStroke(
                                    1.dp,
                                    if (cleanVoucher == code) AgroGreenPrimary else AgroBorder
                                )
                            ) {
                                Text(
                                    text = "🎟 $code ($desc)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (cleanVoucher == code) AgroGreenDark else AgroTextSecondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = AgroBorder)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Payments,
                            contentDescription = null,
                            tint = AgroGreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Metode Pembayaran",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgroTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "QRIS Instan",
                            "Virtual Account BCA",
                            "COD (Bayar di Tempat)"
                        ).forEach { method ->
                            val selected = paymentMethod == method
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { paymentMethod = method },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) AgroMintSurface else AgroInputFill,
                                border = BorderStroke(1.dp, if (selected) AgroGreenPrimary else AgroBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = method,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AgroTextPrimary
                                    )
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = null,
                                            tint = AgroGreenPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Ringkasan Pembayaran & Tombol Buat Pesanan
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = AgroCardWhite),
                border = BorderStroke(1.dp, AgroBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Ringkasan Pembayaran",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgroTextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SummaryRow("Subtotal Produk", formatRupiah(subtotal))
                    SummaryRow(
                        "Ongkos Kirim",
                        if (deliveryFee == 0) "GRATIS" else formatRupiah(deliveryFee)
                    )
                    if (discount > 0) {
                        SummaryRow(
                            "Diskon Voucher ($cleanVoucher)",
                            "- ${formatRupiah(discount)}",
                            valueColor = AgroGreenPrimary
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = AgroBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Tagihan",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AgroTextPrimary
                        )
                        Text(
                            text = formatRupiah(grandTotal),
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AgroGreenPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            val finalAddress = if (deliveryMethod == "AMBIL_HUB") {
                                "Ambil di ${session.selectedHub}"
                            } else {
                                deliveryAddress
                            }
                            onPlaceOrder(deliveryMethod, finalAddress, paymentMethod, cleanVoucher)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AgroGreenPrimary)
                    ) {
                        Text(
                            text = "Bayar & Buat Pesanan",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeliveryModeOption(
    title: String,
    subtitle: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = if (selected) AgroMintSurface else AgroInputFill,
        border = BorderStroke(1.5.dp, if (selected) AgroGreenPrimary else AgroBorder)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) AgroGreenPrimary else AgroTextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = AgroTextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = if (selected) AgroGreenDark else AgroTextMuted
            )
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: Color = AgroTextPrimary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = AgroTextSecondary)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

@Composable
fun BuyerTransactionsTab(
    orders: List<OrderWithItems>,
    onMarkCompleted: (orderId: Long) -> Unit,
    onBrowseMarket: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 80.dp)
    ) {
        Text(
            text = "Riwayat Transaksi",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = AgroTextPrimary
        )
        Text(
            text = "Pantau status pengiriman hasil panen & struk belanja Anda",
            fontSize = 12.5.sp,
            color = AgroTextSecondary
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (orders.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AgroCardWhite)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ReceiptLong,
                        contentDescription = null,
                        tint = AgroGreenPrimary,
                        modifier = Modifier.size(46.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Belum Ada Transaksi",
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgroTextPrimary
                    )
                    Text(
                        text = "Semua pesanan panen segar dan produk artisan Anda akan tercatat di sini.",
                        fontSize = 12.5.sp,
                        color = AgroTextSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onBrowseMarket,
                        colors = ButtonDefaults.buttonColors(containerColor = AgroGreenPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Outlined.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Belanja Sekarang")
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                orders.forEach { entry ->
                    val order = entry.order
                    val (statusLabel, badgeBg, badgeTextCol) = when (order.status) {
                        "DIPROSES" -> Triple("🌱 Disiapkan Kebun", AgroPeachIconBg, AgroAmberDark)
                        "DIKIRIM" -> Triple(
                            if (order.deliveryMethod == "AMBIL_HUB") "🏪 Siap Diambil di Hub" else "🛵 Sedang Dikirim Kurir",
                            AgroBlueSubtle,
                            AgroGreenPrimary
                        )
                        "SELESAI" -> Triple("✅ Pesanan Selesai", AgroMintIconBg, AgroGreenDark)
                        else -> Triple("❌ Dibatalkan", AgroRedTimerBg, AgroRedFlash)
                    }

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
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = AgroTextPrimary
                                    )
                                    Text(
                                        text = formatIndonesianDateTime(order.createdAt),
                                        fontSize = 11.sp,
                                        color = AgroTextMuted
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = badgeBg
                                ) {
                                    Text(
                                        text = statusLabel,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeTextCol,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = AgroBorder)

                            entry.items.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${item.emojiIcon} ${item.productName} (${item.unitWeight}) x${item.quantity}",
                                        fontSize = 12.5.sp,
                                        color = AgroTextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = formatRupiah(item.price * item.quantity),
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AgroTextPrimary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = AgroInputFill,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "Metode: ${if (order.deliveryMethod == "AMBIL_HUB") "Ambil di Farm Hub" else "Kurir Kebun Kilat"} • ${order.paymentMethod}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AgroTextPrimary
                                    )
                                    Text(
                                        text = "Tujuan: ${order.deliveryAddress}",
                                        fontSize = 11.sp,
                                        color = AgroTextSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Total Bayar", fontSize = 11.sp, color = AgroTextMuted)
                                    Text(
                                        text = formatRupiah(order.totalAmount),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = AgroGreenPrimary
                                    )
                                }
                                if (order.status == "DIKIRIM") {
                                    OutlinedButton(
                                        onClick = { onMarkCompleted(order.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, AgroGreenPrimary)
                                    ) {
                                        Text(
                                            "Konfirmasi Diterima",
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
