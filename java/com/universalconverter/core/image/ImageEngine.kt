package com.universalconverter.core.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream
import kotlin.math.max

object ImageEngine {
    fun decode(context: Context, uri: Uri, maxDimension: Int = 5000): Bitmap {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("Could not read selected image")
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        var sample = 1
        while (max(bounds.outWidth / sample, bounds.outHeight / sample) > maxDimension) sample *= 2
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size,
            BitmapFactory.Options().apply { inSampleSize = sample; inPreferredConfig = Bitmap.Config.ARGB_8888 })
            ?: error("Unsupported image")
    }
    fun resize(src: Bitmap, width: Int, height: Int): Bitmap {
        require(width in 1..12000 && height in 1..12000) { "Dimensions must be 1–12000 px" }
        return Bitmap.createScaledBitmap(src, width, height, true)
    }
    fun jpegTarget(src: Bitmap, targetBytes: Long): ByteArray {
        require(targetBytes > 0)
        var lo = 5; var hi = 100; var best = ByteArray(0)
        repeat(10) {
            val q = (lo + hi) / 2
            val out = ByteArrayOutputStream()
            src.compress(Bitmap.CompressFormat.JPEG, q, out)
            val b = out.toByteArray()
            if (b.size <= targetBytes) { best = b; lo = q + 1 } else hi = q - 1
        }
        if (best.isEmpty()) {
            val out = ByteArrayOutputStream()
            src.compress(Bitmap.CompressFormat.JPEG, 5, out); best = out.toByteArray()
        }
        return best
    }
    fun crop(src: Bitmap, l: Float, t: Float, r: Float, b: Float): Bitmap {
        val x = (l * src.width).toInt().coerceIn(0, src.width - 1)
        val y = (t * src.height).toInt().coerceIn(0, src.height - 1)
        val right = (r * src.width).toInt().coerceIn(x + 1, src.width)
        val bottom = (b * src.height).toInt().coerceIn(y + 1, src.height)
        return Bitmap.createBitmap(src, x, y, right - x, bottom - y)
    }
}
