package com.example.smartkit.feature.qr

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.util.EnumMap

enum class QrInputType {
    TEXT, URL, WIFI
}

enum class WifiSecurityType {
    WPA, WEP, nopass
}

object QrCodeEngine {

    fun generateQrCode(content: String, width: Int = 512, height: Int = 512): Bitmap? {
        if (content.isBlank()) return null
        try {
            val hints = EnumMap<EncodeHintType, Any>(EncodeHintType::class.java).apply {
                put(EncodeHintType.CHARACTER_SET, "UTF-8")
                put(EncodeHintType.MARGIN, 1)
            }
            val writer = QRCodeWriter()
            val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, width, height, hints)
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
            for (x in 0 until width) {
                for (y in 0 until height) {
                    bmp.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }
            return bmp
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun formatWifiString(ssid: String, password: String, security: WifiSecurityType): String {
        val sec = if (security == WifiSecurityType.nopass) "nopass" else security.name
        val pass = if (security == WifiSecurityType.nopass) "" else password
        return "WIFI:S:$ssid;T:$sec;P:$pass;;"
    }
}
