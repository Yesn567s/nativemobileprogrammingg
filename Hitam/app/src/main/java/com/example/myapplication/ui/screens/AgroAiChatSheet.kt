package com.example.myapplication.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.local.UserEntity
import com.example.myapplication.data.local.UserRole
import com.example.myapplication.data.repository.ChatBubble
import com.example.myapplication.ui.theme.AgroBackground
import com.example.myapplication.ui.theme.AgroBorder
import com.example.myapplication.ui.theme.AgroCardWhite
import com.example.myapplication.ui.theme.AgroGreenDark
import com.example.myapplication.ui.theme.AgroGreenPrimary
import com.example.myapplication.ui.theme.AgroInputFill
import com.example.myapplication.ui.theme.AgroMintIconBg
import com.example.myapplication.ui.theme.AgroMintSurface
import com.example.myapplication.ui.theme.AgroRedFlash
import com.example.myapplication.ui.theme.AgroRedTimerBg
import com.example.myapplication.ui.theme.AgroTextMuted
import com.example.myapplication.ui.theme.AgroTextPrimary
import com.example.myapplication.ui.theme.AgroTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgroAiBottomSheet(
    messages: List<ChatBubble>,
    isLoading: Boolean,
    currentUser: UserEntity?,
    hasConfiguredApiKey: Boolean,
    onSendPrompt: (String) -> Unit,
    onResetChat: () -> Unit,
    onOpenApiKeyDialog: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickPrompts = remember(currentUser) {
        val role = currentUser?.role
        if (role == UserRole.FARMER.name || role == UserRole.ARTISAN.name) {
            listOf(
                "Tips menjaga kesegaran panen saat dikirim kurir",
                "Buatkan deskripsi menarik untuk komoditasku",
                "Strategi harga promo panen pagi"
            )
        } else {
            listOf(
                "Ide masak praktis dari isi keranjangku",
                "Rekomendasi sayur panen pagi paling hemat",
                "Cara simpan sayur hidroponik agar tahan seminggu",
                "Info kode voucher promo hari ini"
            )
        }
    }

    LaunchedEffect(messages.size, isLoading) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AgroBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .imePadding()
        ) {
            // Top Chat Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AgroCardWhite)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AgroMintIconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = AgroGreenPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Asisten AgroAI",
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AgroTextPrimary
                        )
                        Text(
                            text = if (hasConfiguredApiKey) {
                                "● Terhubung ke Cohere AI • Paham Katalog"
                            } else {
                                "⚠ Ketuk 🔑 untuk isi API Key Cohere"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (hasConfiguredApiKey) AgroGreenPrimary else AgroRedFlash
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onOpenApiKeyDialog) {
                        Icon(
                            imageVector = Icons.Outlined.Key,
                            contentDescription = "Atur API Key Cohere",
                            tint = if (hasConfiguredApiKey) AgroGreenPrimary else AgroRedFlash
                        )
                    }
                    IconButton(onClick = onResetChat) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Reset Chat",
                            tint = AgroTextSecondary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Tutup",
                            tint = AgroTextSecondary
                        )
                    }
                }
            }

            HorizontalDivider(color = AgroBorder)

            // Quick Prompt Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AgroCardWhite)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickPrompts.forEach { suggestion ->
                    Surface(
                        modifier = Modifier.clickable(enabled = !isLoading) {
                            onSendPrompt(suggestion)
                        },
                        shape = RoundedCornerShape(50),
                        color = AgroMintSurface,
                        border = BorderStroke(1.dp, AgroGreenPrimary.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "✨ $suggestion",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AgroGreenDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            modifier = Modifier.widthIn(max = 305.dp),
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (msg.isUser) 16.dp else 4.dp,
                                bottomEnd = if (msg.isUser) 4.dp else 16.dp
                            ),
                            color = when {
                                msg.isUser -> AgroGreenPrimary
                                msg.isError -> AgroRedTimerBg
                                else -> AgroCardWhite
                            },
                            border = if (msg.isUser) null else BorderStroke(
                                1.dp,
                                if (msg.isError) AgroRedFlash else AgroBorder
                            )
                        ) {
                            Text(
                                text = msg.text,
                                fontSize = 13.5.sp,
                                lineHeight = 19.sp,
                                color = when {
                                    msg.isUser -> Color.White
                                    msg.isError -> AgroRedFlash
                                    else -> AgroTextPrimary
                                },
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                if (isLoading) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(4.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = AgroGreenPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Asisten AgroAI sedang mengetik...",
                                fontSize = 12.sp,
                                color = AgroTextMuted
                            )
                        }
                    }
                }
            }

            // Input Row
            Surface(
                color = AgroCardWhite,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                "Tanya resep, produk segar, atau tips tani...",
                                fontSize = 13.sp,
                                color = AgroTextMuted
                            )
                        },
                        maxLines = 3,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = AgroInputFill,
                            unfocusedContainerColor = AgroInputFill,
                            focusedBorderColor = AgroGreenPrimary,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            val toSend = inputText.trim()
                            if (toSend.isNotEmpty() && !isLoading) {
                                inputText = ""
                                onSendPrompt(toSend)
                            }
                        },
                        enabled = inputText.isNotBlank() && !isLoading,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                if (inputText.isNotBlank() && !isLoading) AgroGreenPrimary else AgroBorder
                            )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Kirim",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CohereApiKeyDialog(
    currentCustomKey: String,
    hasBuildConfigKey: Boolean,
    onSaveKey: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var keyInput by remember { mutableStateOf(currentCustomKey) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Konfigurasi API Key Cohere AI", fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (hasBuildConfigKey) {
                        "✅ Kunci COHERE_API_KEY dari local.properties sudah terdeteksi. Anda juga dapat menggantinya sementara di bawah ini:"
                    } else {
                        "Tempelkan Trial API Key dari dashboard.cohere.com di bawah ini (atau isi COHERE_API_KEY=... pada file local.properties):"
                    },
                    fontSize = 12.5.sp,
                    color = AgroTextSecondary,
                    lineHeight = 18.sp
                )
                OutlinedTextField(
                    value = keyInput,
                    onValueChange = { keyInput = it },
                    label = { Text("Cohere API Key") },
                    placeholder = { Text("cth. xYz123CohereTrialKey...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveKey(keyInput)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = AgroGreenPrimary)
            ) {
                Text("Simpan Kunci", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
