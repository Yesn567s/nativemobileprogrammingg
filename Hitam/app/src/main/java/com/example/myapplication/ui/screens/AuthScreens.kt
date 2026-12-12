package com.example.myapplication.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Hive
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.ShoppingBasket
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.local.UserRole
import com.example.myapplication.ui.components.AgroFreshBrandMark
import com.example.myapplication.ui.theme.AgroAmberDark
import com.example.myapplication.ui.theme.AgroBackground
import com.example.myapplication.ui.theme.AgroBlueGuestBg
import com.example.myapplication.ui.theme.AgroBlueSubtle
import com.example.myapplication.ui.theme.AgroBorder
import com.example.myapplication.ui.theme.AgroCardWhite
import com.example.myapplication.ui.theme.AgroGreenDark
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
fun LoginScreen(
    onLoginSubmit: (emailOrPhone: String, password: String, rememberMe: Boolean, onError: (String) -> Unit) -> Unit,
    onGuestClick: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var emailOrPhone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showForgotDialog by remember { mutableStateOf(false) }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            title = { Text("Bantuan Kata Sandi", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Untuk pengujian aplikasi lokal, Anda dapat menggunakan akun bawaan:\n\n" +
                        "• Pembeli: sari@agrofresh.id\n" +
                        "• Petani: petani@agrofresh.id\n" +
                        "• Artisan: artisan@agrofresh.id\n\n" +
                        "Kata sandi semua akun demo: password123"
                )
            },
            confirmButton = {
                TextButton(onClick = { showForgotDialog = false }) {
                    Text("Mengerti", color = AgroGreenPrimary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AgroFreshBrandMark(size = 76.dp, showTractorBadge = true)

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "AgroFresh",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = AgroTextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Panen Kebun Langsung & Produk Artisan",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = AgroGreenPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Menghubungkan dapur sehat langsung dengan\npetani & pengrajin daerah tersertifikasi.",
            fontSize = 13.sp,
            color = AgroTextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Live Harvest Status Pill
        Surface(
            shape = RoundedCornerShape(50),
            color = AgroBlueSubtle
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(AgroGreenPrimary)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Panen pagi dipetik 3 jam lalu di Lembah Subang",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AgroTextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Main Sign-In Card (Tanpa Google / Apple sesuai permintaan)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = AgroCardWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = null,
                        tint = AgroGreenPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Email atau Nomor HP",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AgroTextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = emailOrPhone,
                    onValueChange = {
                        emailOrPhone = it
                        errorMessage = null
                    },
                    placeholder = {
                        Text(
                            "cth. sari@agrofresh.id atau 0812...",
                            color = AgroTextMuted,
                            fontSize = 13.5.sp
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.AlternateEmail,
                            contentDescription = null,
                            tint = AgroTextMuted
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AgroInputFill,
                        unfocusedContainerColor = AgroInputFill,
                        focusedBorderColor = AgroGreenPrimary,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = AgroGreenPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Kata Sandi",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AgroTextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    placeholder = {
                        Text(
                            "Masukkan kata sandi Anda",
                            color = AgroTextMuted,
                            fontSize = 13.5.sp
                        )
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                contentDescription = "Tampilkan Sandi",
                                tint = AgroTextMuted
                            )
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AgroInputFill,
                        unfocusedContainerColor = AgroInputFill,
                        focusedBorderColor = AgroGreenPrimary,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage!!,
                        color = AgroRedFlash,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { rememberMe = !rememberMe }
                    ) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = { rememberMe = it },
                            colors = CheckboxDefaults.colors(checkedColor = AgroGreenPrimary)
                        )
                        Text(
                            text = "Ingat saya",
                            fontSize = 13.sp,
                            color = AgroTextPrimary
                        )
                    }
                    Text(
                        text = "Lupa Kata Sandi?",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgroGreenPrimary,
                        modifier = Modifier.clickable { showForgotDialog = true }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        onLoginSubmit(emailOrPhone, password, rememberMe) { err ->
                            errorMessage = err
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AgroGreenPrimary)
                ) {
                    Text(
                        text = "Masuk ke AgroFresh",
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

                Spacer(modifier = Modifier.height(14.dp))

                // Pintasan Akun Demo Praktis (tanpa tombol Google / Apple)
                Text(
                    text = "Isi Cepat Akun Demo:",
                    fontSize = 11.sp,
                    color = AgroTextMuted,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DemoAccountChip(
                        label = "🛒 Pembeli",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            emailOrPhone = "sari@agrofresh.id"
                            password = "password123"
                            errorMessage = null
                        }
                    )
                    DemoAccountChip(
                        label = "🌱 Petani",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            emailOrPhone = "petani@agrofresh.id"
                            password = "password123"
                            errorMessage = null
                        }
                    )
                    DemoAccountChip(
                        label = "🍯 Artisan",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            emailOrPhone = "artisan@agrofresh.id"
                            password = "password123"
                            errorMessage = null
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Explore as Guest Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AgroBlueGuestBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(AgroMintButton),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ShoppingBasket,
                            contentDescription = null,
                            tint = AgroTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Jelajahi sebagai Tamu",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = AgroTextPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = AgroGreenPrimary,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "Instan",
                                    color = Color.White,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Lihat hasil panen segar dan produk olahan artisan tanpa perlu masuk akun",
                            fontSize = 12.5.sp,
                            color = AgroTextSecondary,
                            lineHeight = 17.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onGuestClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = AgroGreenPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Lihat Pasar Langsung",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Belum punya akun? ",
                fontSize = 14.sp,
                color = AgroTextSecondary
            )
            Text(
                text = "Daftar / Registrasi",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = AgroGreenPrimary,
                modifier = Modifier.clickable { onNavigateToRegister() }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Bottom AgroFresh Promise Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = AgroCardWhite),
            border = BorderStroke(1.dp, AgroBorder)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(AgroPeachIconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Verified,
                        contentDescription = null,
                        tint = AgroAmberDark
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "JANJI AGROFRESH",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AgroAmberDark
                    )
                    Text(
                        text = "100% Margin Adil • Petani & Artisan Terverifikasi",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgroTextPrimary
                    )
                    Text(
                        text = "Setiap hasil panen dapat dilacak dari tanah daerah tersertifikasi.",
                        fontSize = 11.5.sp,
                        color = AgroTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun DemoAccountChip(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        color = AgroInputFill,
        border = BorderStroke(1.dp, AgroBorder)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = AgroTextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)
        )
    }
}

@Composable
fun RegisterScreen(
    onBackToLogin: () -> Unit,
    onRegisterSubmit: (
        name: String,
        emailOrPhone: String,
        password: String,
        role: UserRole,
        farmOrStoreName: String,
        location: String,
        onError: (String) -> Unit
    ) -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var selectedRole by remember { mutableStateOf(UserRole.FARMER) }

    var fullName by remember { mutableStateOf("") }
    var emailOrPhone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var farmOrStoreName by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AgroBackground)
    ) {
        // Top Header Bar matching Screenshot 3
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AgroCardWhite)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        if (step == 2) step = 1 else onBackToLogin()
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = AgroTextPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AgroGreenPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Eco,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AgroFresh",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = AgroGreenDark
                )
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(AgroGreenPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AgroMintButton
                ) {
                    Text(
                        text = if (step == 1) "LANGKAH 1 DARI 2" else "LANGKAH 2 DARI 2",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AgroGreenDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "• Registrasi Akun",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AgroGreenDark
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (step == 1) {
                Text(
                    text = "Pilih peran Anda di\nAgroFresh",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AgroTextPrimary,
                    lineHeight = 30.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Pilih bagaimana Anda ingin berpartisipasi dalam ekosistem pertanian langsung kami",
                    fontSize = 13.5.sp,
                    color = AgroTextSecondary,
                    lineHeight = 19.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Card 1: Konsumen / Pembeli
                RoleOptionCard(
                    title = "Konsumen / Pembeli",
                    badgeText = "⚡ Akses Instan",
                    badgeBg = AgroMintSurface,
                    badgeColor = AgroGreenPrimary,
                    subtitle = null,
                    subtitleColor = AgroGreenPrimary,
                    description = "Beli hasil panen segar petikan hari yang sama dan produk olahan artisan langsung dari produsen terverifikasi.",
                    icon = Icons.Outlined.ShoppingBasket,
                    iconBg = AgroBlueSubtle,
                    iconTint = AgroGreenPrimary,
                    selected = selectedRole == UserRole.BUYER,
                    perks = listOf(
                        Icons.Outlined.LocalShipping to "Pengiriman kurir kilat langsung dari kebun",
                        Icons.Outlined.AcUnit to "Jaminan kesegaran rantai dingin ke pintu rumah"
                    ),
                    onClick = { selectedRole = UserRole.BUYER }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Card 2: Petani Hasil Panen
                RoleOptionCard(
                    title = "Petani Hasil Panen",
                    badgeText = "🚜 Hub Kebun Langsung",
                    badgeBg = AgroMintButton,
                    badgeColor = AgroGreenDark,
                    subtitle = "Petani Kecil atau Kelompok Tani",
                    subtitleColor = AgroGreenPrimary,
                    description = "Jual hasil panen mentah segar, jadwalkan penjemputan panen subuh, dan terhubung langsung dengan konsumen akhir.",
                    icon = Icons.Outlined.Spa,
                    iconBg = AgroMintIconBg,
                    iconTint = AgroGreenPrimary,
                    selected = selectedRole == UserRole.FARMER,
                    perks = listOf(
                        Icons.Outlined.Payments to "Komisi 0% & pencairan dana langsung",
                        Icons.Outlined.Verified to "Lencana lacak hasil panen IndoGAP",
                        Icons.Outlined.Schedule to "Penjadwalan penjemputan kurir panen subuh"
                    ),
                    onClick = { selectedRole = UserRole.FARMER }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Card 3: Pengrajin Olahan Agro
                RoleOptionCard(
                    title = "Pengrajin Olahan Agro",
                    badgeText = "🏅 Artisan Tersertifikasi",
                    badgeBg = AgroPeachIconBg,
                    badgeColor = AgroAmberDark,
                    subtitle = "Produk Olahan & Bernilai Tambah",
                    subtitleColor = AgroAmberDark,
                    description = "Jual pangan pertanian bernilai tambah, madu hutan murni, kopi single-origin, minyak kelapa VCO & camilan sehat.",
                    icon = Icons.Outlined.Hive,
                    iconBg = AgroPeachIconBg,
                    iconTint = AgroAmberDark,
                    selected = selectedRole == UserRole.ARTISAN,
                    perks = listOf(
                        Icons.Outlined.Inventory2 to "Distribusi kurir kemasan ramah lingkungan",
                        Icons.Outlined.EventAvailable to "Pelacakan masa simpan & nomor lot produksi",
                        Icons.Outlined.Storefront to "Halaman etalase toko produsen khusus"
                    ),
                    onClick = { selectedRole = UserRole.ARTISAN }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AgroBlueSubtle,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = AgroGreenPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Sudah terdaftar sebagai pembeli? Anda dapat mendaftar akun petani atau pengrajin kapan saja.",
                            fontSize = 12.sp,
                            color = AgroTextSecondary,
                            lineHeight = 16.sp
                        )
                    }
                }
            } else {
                // Step 2: Account & Farm/Store Form
                Text(
                    text = "Lengkapi Profil ${selectedRole.labelId}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AgroTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Isi data di bawah ini untuk langsung mulai menggunakan AgroFresh.",
                    fontSize = 13.5.sp,
                    color = AgroTextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = AgroCardWhite)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RegistrationField(
                            label = "Nama Lengkap",
                            value = fullName,
                            placeholder = "cth. Budi Santoso",
                            onValueChange = {
                                fullName = it
                                errorMessage = null
                            }
                        )

                        if (selectedRole != UserRole.BUYER) {
                            RegistrationField(
                                label = if (selectedRole == UserRole.FARMER) "Nama Kebun / Kelompok Tani" else "Nama Usaha Artisan",
                                value = farmOrStoreName,
                                placeholder = if (selectedRole == UserRole.FARMER) "cth. Kebun Segar Lembang" else "cth. Kriya Pangan Nusantara",
                                onValueChange = {
                                    farmOrStoreName = it
                                    errorMessage = null
                                }
                            )
                        }

                        RegistrationField(
                            label = "Email atau Nomor HP",
                            value = emailOrPhone,
                            placeholder = "cth. budi@agrofresh.id atau 0813...",
                            onValueChange = {
                                emailOrPhone = it
                                errorMessage = null
                            }
                        )

                        RegistrationField(
                            label = "Lokasi / Kecamatan & Kota",
                            value = location,
                            placeholder = if (selectedRole == UserRole.BUYER) "cth. Kebayoran Baru, Jakarta Selatan" else "cth. Lembang, Bandung",
                            onValueChange = {
                                location = it
                                errorMessage = null
                            }
                        )

                        RegistrationField(
                            label = "Kata Sandi (minimal 6 karakter)",
                            value = password,
                            placeholder = "Minimal 6 karakter",
                            isPassword = true,
                            onValueChange = {
                                password = it
                                errorMessage = null
                            }
                        )

                        if (errorMessage != null) {
                            Text(
                                text = errorMessage!!,
                                color = AgroRedFlash,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Bottom Sticky CTA Bar
        Surface(
            color = AgroCardWhite,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (step == 2) {
                    OutlinedButton(
                        onClick = { step = 1 },
                        modifier = Modifier.height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AgroGreenPrimary)
                    ) {
                        Text("Ubah Peran", color = AgroGreenPrimary, fontWeight = FontWeight.Bold)
                    }
                }
                Button(
                    onClick = {
                        if (step == 1) {
                            step = 2
                        } else {
                            onRegisterSubmit(
                                fullName,
                                emailOrPhone,
                                password,
                                selectedRole,
                                farmOrStoreName,
                                location
                            ) { err ->
                                errorMessage = err
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AgroGreenPrimary),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    Text(
                        text = if (step == 1) "Lanjutkan Registrasi" else "Selesaikan Pendaftaran",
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

@Composable
private fun RoleOptionCard(
    title: String,
    badgeText: String,
    badgeBg: Color,
    badgeColor: Color,
    subtitle: String?,
    subtitleColor: Color,
    description: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    selected: Boolean,
    perks: List<Pair<ImageVector, String>>,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AgroCardWhite),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) AgroGreenPrimary else AgroBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 3.dp else 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgroTextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Terpilih",
                                tint = AgroGreenPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(AgroBlueSubtle)
                                    .border(1.dp, AgroBorder, CircleShape)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeBg
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }

                    if (subtitle != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = subtitle,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = subtitleColor
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = description,
                        fontSize = 12.5.sp,
                        color = AgroTextSecondary,
                        lineHeight = 17.5.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AgroInputFill,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            perks.forEach { (perkIcon, perkLabel) ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = perkIcon,
                                        contentDescription = null,
                                        tint = AgroGreenPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = perkLabel,
                                        fontSize = 11.5.sp,
                                        color = AgroTextPrimary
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

@Composable
private fun RegistrationField(
    label: String,
    value: String,
    placeholder: String,
    isPassword: Boolean = false,
    onValueChange: (String) -> Unit
) {
    Column {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = AgroTextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, fontSize = 13.sp, color = AgroTextMuted) },
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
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
