package com.universalconverter.core.document

import android.content.Context
import android.net.Uri
import java.io.OutputStream

/**
 * Pluggable interfaces keep the hub independent from the OCR / DOCX engine.
 * Concrete engines must be offline-capable unless explicitly marked as an optional free pipeline.
 */
interface PdfToWordEngine {
    suspend fun convert(context: Context, pdf: Uri, output: OutputStream,
                        preservePageSize: Boolean = true): ConversionReport
}
interface HandwritingOcrEngine {
    suspend fun recognize(context: Context, imageOrPdf: Uri, language: OcrLanguage): RecognitionResult
}
interface EditableDocumentExporter {
    suspend fun exportDocx(context: Context, pages: List<DocumentPage>, output: OutputStream)
    suspend fun exportSearchablePdf(context: Context, pages: List<DocumentPage>, output: OutputStream)
}
enum class OcrLanguage { BENGALI, ENGLISH, HINDI, AUTO }
data class ConversionReport(
    val pagesProcessed: Int,
    val warnings: List<String>,
    val layoutFidelity: LayoutFidelity
)
enum class LayoutFidelity { TEXT_ONLY, APPROXIMATE_LAYOUT, RECONSTRUCTED_LAYOUT, ORIGINAL_PDF_EMBEDDED }
