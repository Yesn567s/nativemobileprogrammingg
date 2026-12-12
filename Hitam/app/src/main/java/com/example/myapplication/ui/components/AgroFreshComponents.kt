package com.example.myapplication.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.myapplication.ui.theme.AgroAmberDark
import com.example.myapplication.ui.theme.AgroGreenPrimary
import com.example.myapplication.ui.theme.AgroMintIconBg
import com.example.myapplication.ui.theme.AgroMintSurface
import com.example.myapplication.ui.theme.AgroPeachSurface
import com.example.myapplication.ui.theme.AgroRedFlash
import com.example.myapplication.ui.theme.AgroRedTimerBg
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatRupiah(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
    return "Rp ${formatter.format(amount)}"
}

fun formatIndonesianDateTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
    return sdf.format(Date(timestamp))
}

@Composable
fun AgroFreshBrandMark(
    size: Dp = 72.dp,
    showTractorBadge: Boolean = true
) {
    Box(contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(size)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(AgroMintIconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Eco,
                    contentDescription = "Logo AgroFresh",
                    tint = AgroGreenPrimary,
                    modifier = Modifier.size(size * 0.45f)
                )
            }
        }
        if (showTractorBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-2).dp, y = (-2).dp)
                    .size(size * 0.34f)
                    .clip(CircleShape)
                    .background(AgroAmberDark)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Agriculture,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.2f)
                )
            }
        }
    }
}

@Composable
fun ProductPhotoBox(
    imageUrl: String,
    emojiFallback: String,
    isArtisan: Boolean,
    modifier: Modifier = Modifier
) {
    val fallbackBg = if (isArtisan) AgroPeachSurface else AgroMintSurface
    if (imageUrl.isBlank()) {
        Box(
            modifier = modifier.background(fallbackBg),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emojiFallback, fontSize = 42.sp)
        }
    } else {
        SubcomposeAsyncImage(
            model = imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.background(fallbackBg),
            loading = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(fallbackBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emojiFallback, fontSize = 38.sp)
                }
            },
            error = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(fallbackBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emojiFallback, fontSize = 42.sp)
                }
            }
        )
    }
}

@Composable
fun FlashCountdownChip() {
    var remainingSeconds by remember { mutableIntStateOf(2 * 3600 + 44 * 60 + 19) }
    LaunchedEffect(Unit) {
        while (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
    }
    val hrs = remainingSeconds / 3600
    val mins = (remainingSeconds % 3600) / 60
    val secs = remainingSeconds % 60
    val formatted = String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(AgroRedTimerBg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "⏱ $formatted",
            color = AgroRedFlash,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
