package com.example.myapplication

import com.example.myapplication.data.local.SessionPreferences
import com.example.myapplication.data.local.UserRole
import com.example.myapplication.data.remote.CohereChatRequest
import com.example.myapplication.data.remote.CohereMessageDto
import com.example.myapplication.ui.components.formatRupiah
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun rupiahFormatting_formatsIndonesianThousands() {
        assertEquals("Rp 14.500", formatRupiah(14500))
        assertEquals("Rp 68.000", formatRupiah(68000))
    }

    @Test
    fun userRole_resolvesIndonesianLabelsCorrectly() {
        assertEquals(UserRole.FARMER, UserRole.fromName("FARMER"))
        assertEquals("Petani Hasil Panen", UserRole.fromName("farmer").labelId)
        assertEquals(UserRole.BUYER, UserRole.fromName("unknown_role"))
    }

    @Test
    fun cohereChatRequest_defaultsToCommandAModel() {
        val req = CohereChatRequest(
            messages = listOf(CohereMessageDto(role = "user", content = "Halo AgroAI"))
        )
        assertEquals("command-a-03-2025", req.model)
        assertTrue(req.messages.isNotEmpty())
    }

    @Test
    fun backendBaseUrl_normalizesSchemeAndTrailingSlash() {
        assertEquals("http://10.0.2.2:3000/", SessionPreferences.normalizeBaseUrl(""))
        assertEquals("http://192.168.1.5:3000/", SessionPreferences.normalizeBaseUrl("192.168.1.5:3000"))
        assertEquals("http://10.0.2.2:3000/", SessionPreferences.normalizeBaseUrl("http://10.0.2.2:3000"))
    }
}
