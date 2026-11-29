package com.universalconverter.core.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import com.tom_roush.pdfbox.pdmodel.graphics.image.LosslessFactory
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject
import com.tom_roush.pdfbox.pdmodel.encryption.AccessPermission
import com.tom_roush.pdfbox.pdmodel.encryption.StandardProtectionPolicy
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.ByteArrayOutputStream
import java.io.OutputStream

object PdfImageToolkitEngine {
    private fun bytes(context: Context, uri: Uri) = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("Cannot read selected file")

    fun rotate(context: Context, uri: Uri, degrees: Int, out: OutputStream) = PDDocument.load(bytes(context, uri)).use { doc ->
        require(degrees in listOf(90, 180, 270, -90, -180, -270))
        for (p in doc.pages) p.rotation = ((p.rotation + degrees) % 360 + 360) % 360
        doc.save(out)
    }

    fun pageNumbers(context: Context, uri: Uri, out: OutputStream) = PDDocument.load(bytes(context, uri)).use { doc ->
        doc.pages.forEachIndexed { i, page ->
            PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
                cs.beginText(); cs.setFont(PDType1Font.HELVETICA, 10f); cs.setNonStrokingColor(70,70,70)
                cs.newLineAtOffset(page.mediaBox.width / 2f - 12f, 18f); cs.showText("${i + 1} / ${doc.numberOfPages}"); cs.endText()
            }
        }; doc.save(out)
    }

    fun crop(context: Context, uri: Uri, insetPercent: Int, out: OutputStream) = PDDocument.load(bytes(context, uri)).use { doc ->
        require(insetPercent in 0..40)
        doc.pages.forEach { page ->
            val box = page.cropBox
            val dx = box.width * insetPercent / 100f; val dy = box.height * insetPercent / 100f
            page.cropBox = PDRectangle(box.lowerLeftX + dx, box.lowerLeftY + dy, box.width - 2*dx, box.height - 2*dy)
        }; doc.save(out)
    }

    fun protect(context: Context, uri: Uri, userPassword: String, ownerPassword: String, out: OutputStream) = PDDocument.load(bytes(context, uri)).use { doc ->
        require(userPassword.isNotBlank() && ownerPassword.isNotBlank()) { "Enter both user and owner passwords" }
        val permissions = AccessPermission().apply { setCanPrint(true); setCanModify(false); setCanExtractContent(false); setCanModifyAnnotations(false) }
        doc.protect(StandardProtectionPolicy(ownerPassword, userPassword, permissions).apply { setEncryptionKeyLength(128) })
        doc.save(out)
    }

    fun unlock(context: Context, uri: Uri, password: String, out: OutputStream) {
        val data = bytes(context, uri)
        PDDocument.load(data, password).use { doc -> doc.setAllSecurityToBeRemoved(true); doc.save(out) }
    }

    fun compare(context: Context, first: Uri, second: Uri): String {
        val a = PDDocument.load(bytes(context, first)).use { PDFTextStripper().getText(it) }
        val b = PDDocument.load(bytes(context, second)).use { PDFTextStripper().getText(it) }
        val aa = a.lines(); val bb = b.lines(); val max = maxOf(aa.size, bb.size)
        val changes = (0 until max).mapNotNull { i ->
            val x = aa.getOrNull(i).orEmpty(); val y = bb.getOrNull(i).orEmpty()
            if (x != y) "Line ${i+1}:\n- $x\n+ $y" else null
        }
        return "Text comparison (selectable text only)\nPDF A: ${aa.size} lines • PDF B: ${bb.size} lines\n" + if (changes.isEmpty()) "No text differences found." else changes.take(500).joinToString("\n\n") + if (changes.size > 500) "\n\n… ${changes.size-500} more differences" else ""
    }

    fun repair(context: Context, uri: Uri, out: OutputStream) {
        // PDFBox parses and rewrites recoverable PDFs; structurally destroyed/encrypted files may still fail.
        PDDocument.load(bytes(context, uri)).use { it.save(out) }
    }

    fun visualSign(context: Context, uri: Uri, signature: Bitmap, out: OutputStream) = PDDocument.load(bytes(context, uri)).use { doc ->
        val image = LosslessFactory.createFromImage(doc, signature)
        doc.pages.forEach { page ->
            val w = minOf(150f, page.mediaBox.width * .28f); val h = w * signature.height / signature.width
            PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true).use { cs -> cs.drawImage(image, page.mediaBox.width - w - 24f, 24f, w, h) }
        }; doc.save(out)
    }

    fun imageToPdf(context: Context, uris: List<Uri>, out: OutputStream) {
        require(uris.isNotEmpty())
        val pdf = PdfDocument()
        try {
            uris.forEachIndexed { i, uri ->
                val data = bytes(context, uri)
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(data, 0, data.size, bounds)
                var sample = 1
                while (maxOf(bounds.outWidth / sample, bounds.outHeight / sample) > 3000) sample *= 2
                val bmp = BitmapFactory.decodeByteArray(data, 0, data.size, BitmapFactory.Options().apply { inSampleSize = sample }) ?: error("Unsupported image")
                try {
                    val scale = minOf(1f, 595f / bmp.width, 842f / bmp.height)
                    val w = (bmp.width * scale).toInt().coerceAtLeast(1); val h = (bmp.height * scale).toInt().coerceAtLeast(1)
                    val page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, i+1).create())
                    val left = (595-w)/2f; val top = (842-h)/2f
                    val scaled = Bitmap.createScaledBitmap(bmp,w,h,true)
                    page.canvas.drawColor(Color.WHITE); page.canvas.drawBitmap(scaled, left, top, Paint(Paint.FILTER_BITMAP_FLAG))
                    if (scaled !== bmp) scaled.recycle()
                    pdf.finishPage(page)
                } finally { bmp.recycle() }
            }; pdf.writeTo(out)
        } finally { pdf.close() }
    }
}
