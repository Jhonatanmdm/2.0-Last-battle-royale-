package com.example.ui

import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import android.util.Base64
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.util.concurrent.Executors

/**
 * In-memory cache of real offscreen 3D WebGL thumbnails captured directly from the live
 * Three.js engine so Shop and Vault cards always display the exact 3D model, skin, or weapon.
 */
object ShopThumbCache {
    private val map = mutableStateMapOf<String, ImageBitmap>()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val decodeExec = Executors.newSingleThreadExecutor()

    operator fun get(key: String?): ImageBitmap? {
        if (key.isNullOrBlank()) return null
        return map[key]
    }

    fun putDataUrl(key: String, dataUrl: String) {
        if (key.isBlank() || dataUrl.isBlank()) return
        decodeExec.execute {
            try {
                val comma = dataUrl.indexOf(',')
                val base64 = if (comma >= 0) dataUrl.substring(comma + 1) else dataUrl
                if (base64.isBlank()) return@execute
                val bytes = Base64.decode(base64, Base64.DEFAULT)
                val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@execute
                val img = bmp.asImageBitmap()
                mainHandler.post {
                    map[key] = img
                }
            } catch (_: Throwable) {
                // Ignore malformed thumbnail frames safely
            }
        }
    }
}
