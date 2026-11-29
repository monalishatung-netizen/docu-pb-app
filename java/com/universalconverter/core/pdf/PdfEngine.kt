package com.universalconverter.core.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.tom_roush.pdfbox.multipdf.PDFMergerUtility
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.rendering.PDFRenderer
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.ByteArrayOutputStream
import java.io.OutputStream

object PdfEngine {
    fun imagesToA4(images: List<Bitmap>, output: OutputStream, twoPerPage: Boolean = true) {
        require(images.isNotEmpty()) { "Select at least one image" }
        val pdf = PdfDocument()
        try {
            val count = if (twoPerPage) 2 else 1
            images.chunked(count).forEachIndexed { idx, group ->
                val page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, idx + 1).create())
                page.canvas.drawColor(Color.WHITE)
                group.forEachIndexed { i, bitmap ->
                    val slot = 842f / group.size
                    val box = RectF(24f, i * slot + 24f, 571f, (i + 1) * slot - 24f)
                    val scale = minOf(box.width() / bitmap.width, box.height() / bitmap.height)
                    val w = bitmap.width * scale; val h = bitmap.height * scale
                    val dst = RectF(box.centerX()-w/2, box.centerY()-h/2, box.centerX()+w/2, box.centerY()+h/2)
                    page.canvas.drawBitmap(bitmap, null, dst, Paint(Paint.ANTI_ALIAS_FLAG))
                }
                pdf.finishPage(page)
            }
            pdf.writeTo(output)
        } finally { pdf.close() }
    }

    fun merge(context: Context, uris: List<Uri>, output: OutputStream) {
        require(uris.size >= 2) { "Select at least two PDFs" }
        val merger = PDFMergerUtility()
        val inputs = mutableListOf<java.io.InputStream>()
        try {
            uris.forEach { uri ->
                val stream = context.contentResolver.openInputStream(uri) ?: error("Cannot read selected PDF")
                inputs += stream
                merger.addSource(stream)
            }
            merger.destinationStream = output
            merger.mergeDocuments(MemoryUsageSetting.setupMainMemoryOnly())
        } finally { inputs.forEach { runCatching { it.close() } } }
    }

    fun split(context: Context, uri: Uri, pageRanges: List<IntRange>, output: (index: Int, bytes: ByteArray) -> Unit) {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("Cannot read PDF")
        PDDocument.load(bytes).use { source ->
            pageRanges.forEachIndexed { index, range ->
                val target = PDDocument()
                try {
                    range.filter { it in 0 until source.numberOfPages }.forEach { pageIndex ->
                        target.importPage(source.getPage(pageIndex))
                    }
                    if (target.numberOfPages > 0) {
                        val out = ByteArrayOutputStream(); target.save(out); output(index + 1, out.toByteArray())
                    }
                } finally { target.close() }
            }
        }
    }

    fun extractText(context: Context, uri: Uri): String {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("Cannot read PDF")
        return PDDocument.load(bytes).use { PDFTextStripper().getText(it) }
    }

    fun renderPages(context: Context, uri: Uri, scale: Float = 1.5f): List<Bitmap> {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("Cannot read PDF")
        return PDDocument.load(bytes).use { doc ->
            val renderer = PDFRenderer(doc)
            (0 until doc.numberOfPages).map { renderer.renderImage(it, scale) }
        }
    }

    fun pageCount(context: Context, uri: Uri): Int {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("Cannot read PDF")
        return PDDocument.load(bytes).use { it.numberOfPages }
    }

    fun imagesToPdf(images: List<Bitmap>, output: OutputStream) = imagesToA4(images, output, false)
}
