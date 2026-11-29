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
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import com.tom_roush.pdfbox.rendering.PDFRenderer
import java.io.ByteArrayOutputStream
import java.io.OutputStream

/** Offline PDF operations. Raster compression intentionally trades selectable text for smaller files. */
object PdfAdvancedEngine {
    fun addWatermark(context: Context, uri: Uri, label: String, output: OutputStream) {
        require(label.isNotBlank())
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("Cannot read PDF")
        PDDocument.load(bytes).use { doc ->
            doc.pages.forEach { page ->
                PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
                    cs.setNonStrokingColor(175, 175, 175)
                    cs.beginText(); cs.setFont(PDType1Font.HELVETICA_BOLD, 34f)
                    cs.newLineAtOffset(70f, page.mediaBox.height / 2)
                    cs.showText(label.take(80).filter { it.code in 32..126 }); cs.endText()
                }
            }
            doc.save(output)
        }
    }

    fun renderToImages(context: Context, uri: Uri, scale: Float = 1.5f, format: Bitmap.CompressFormat = Bitmap.CompressFormat.JPEG, save: (Int, ByteArray) -> Unit) {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("Cannot read PDF")
        PDDocument.load(bytes).use { doc ->
            val renderer = PDFRenderer(doc)
            for (i in 0 until doc.numberOfPages) {
                val bmp = renderer.renderImage(i, scale)
                val out = ByteArrayOutputStream(); bmp.compress(format, 92, out); bmp.recycle()
                save(i + 1, out.toByteArray())
            }
        }
    }

    fun organize(context: Context, uri: Uri, orderOneBased: List<Int>, rotations: Map<Int, Int>, output: OutputStream) {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("Cannot read PDF")
        PDDocument.load(bytes).use { src ->
            require(orderOneBased.isNotEmpty() && orderOneBased.all { it in 1..src.numberOfPages })
            PDDocument().use { dst ->
                orderOneBased.forEach { pageNo ->
                    val page = dst.importPage(src.getPage(pageNo - 1))
                    val degrees = ((rotations[pageNo] ?: 0) % 360 + 360) % 360
                    page.rotation = (page.rotation + degrees) % 360
                }
                dst.save(output)
            }
        }
    }

    fun rasterCompress(context: Context, uri: Uri, jpegQuality: Int, output: OutputStream) {
        require(jpegQuality in 20..95)
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("Cannot read PDF")
        PDDocument.load(bytes).use { source ->
            val renderer = PDFRenderer(source)
            val result = PdfDocument()
            try {
                for (i in 0 until source.numberOfPages) {
                    val page = source.getPage(i)
                    val scale = 1.35f
                    val rendered = renderer.renderImage(i, scale, com.tom_roush.pdfbox.rendering.ImageType.RGB)
                    // Encode at the requested JPEG quality, then decode for Android PdfDocument.
                    val compressed = ByteArrayOutputStream()
                    rendered.compress(Bitmap.CompressFormat.JPEG, jpegQuality, compressed)
                    rendered.recycle()
                    val bmp = BitmapFactory.decodeByteArray(compressed.toByteArray(), 0, compressed.size())
                        ?: error("Could not encode PDF page $i")
                    val info = PdfDocument.PageInfo.Builder(bmp.width, bmp.height, i + 1).create()
                    val target = result.startPage(info)
                    target.canvas.drawColor(Color.WHITE)
                    target.canvas.drawBitmap(bmp, 0f, 0f, Paint(Paint.FILTER_BITMAP_FLAG))
                    result.finishPage(target)
                    bmp.recycle()
                }
                result.writeTo(output)
            } finally { result.close() }
        }
    }
}
