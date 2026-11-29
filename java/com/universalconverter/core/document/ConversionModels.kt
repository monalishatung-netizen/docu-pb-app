package com.universalconverter.core.document

/**
 * Intermediate representation used by PDF-to-DOCX and handwriting-to-document workflows.
 * Coordinates are normalized to page dimensions so content can be re-laid out on another page.
 */
data class DocumentPage(
    val widthPoints: Float,
    val heightPoints: Float,
    val blocks: List<DocumentBlock>
)

sealed interface DocumentBlock {
    val bounds: NormalizedBounds
    data class Text(
        override val bounds: NormalizedBounds,
        val text: String,
        val fontFamily: String? = null,
        val fontSizePoints: Float? = null,
        val bold: Boolean = false,
        val italic: Boolean = false,
        val alignment: TextAlignment = TextAlignment.LEFT
    ) : DocumentBlock
    data class Table(
        override val bounds: NormalizedBounds,
        val rows: List<List<TableCell>>,
        val borderWidthPoints: Float = 0.5f
    ) : DocumentBlock
    data class Image(
        override val bounds: NormalizedBounds,
        val imageBytes: ByteArray,
        val mimeType: String
    ) : DocumentBlock
    data class Line(
        override val bounds: NormalizedBounds,
        val strokeWidthPoints: Float = 0.5f
    ) : DocumentBlock
}

data class NormalizedBounds(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    init {
        require(left in 0f..1f && top in 0f..1f && right in 0f..1f && bottom in 0f..1f)
        require(right >= left && bottom >= top)
    }
}
data class TableCell(val text: String, val rowSpan: Int = 1, val columnSpan: Int = 1)
enum class TextAlignment { LEFT, CENTER, RIGHT, JUSTIFY }

data class RecognitionResult(
    val recognizedText: String,
    val confidence: Float?,
    val language: String,
    val blocks: List<RecognizedBlock>,
    val warnings: List<String> = emptyList()
)
data class RecognizedBlock(
    val text: String,
    val bounds: NormalizedBounds,
    val confidence: Float?,
    val isHandwritten: Boolean
)
