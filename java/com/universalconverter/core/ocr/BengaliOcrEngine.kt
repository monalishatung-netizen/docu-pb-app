package com.universalconverter.core.ocr

import android.content.Context
import android.graphics.Bitmap
import com.googlecode.tesseract.android.TessBaseAPI
import java.io.File

/** Fully local OCR using a user-imported Tesseract language pack.
 * The standard Bengali tessdata is primarily a printed-text model, not a handwriting-specialist model.
 */
object BengaliOcrEngine {
    fun installLanguageModel(context: Context, source: File, language: String = "ben") {
        require(source.extension.equals("traineddata", true)) { "Select a .traineddata file" }
        val tess = File(context.filesDir, "tessdata").apply { mkdirs() }
        val target = File(tess, "$language.traineddata")
        source.copyTo(target, overwrite = true)
        require(target.length() > 100_000) { "Language model file appears incomplete" }
    }

    fun isModelInstalled(context: Context, language: String = "ben") =
        File(context.filesDir, "tessdata/$language.traineddata").let { it.exists() && it.length() > 100_000 }

    fun recognize(context: Context, bitmap: Bitmap, language: String = "ben"): OcrResult {
        val dataDir = File(context.filesDir, "tessdata")
        require(File(dataDir, "ben.traineddata").exists()) {
            "বাংলা OCR মডেল ইনস্টল করা নেই। .traineddata ফাইল Import করুন।"
        }
        val api = TessBaseAPI()
        try {
            check(api.init(context.filesDir.absolutePath, language)) { "OCR engine could not load the selected language model" }
            api.setImage(bitmap)
            val text = api.getUTF8Text().orEmpty()
            val confidence = api.meanConfidence().coerceIn(0, 100)
            return OcrResult(text, confidence, "Offline Tesseract Bengali model")
        } finally { api.recycle() }
    }
}

data class OcrResult(val text: String, val confidence: Int, val engine: String)
