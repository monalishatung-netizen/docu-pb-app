package com.universalconverter.core.document

import android.content.Context
import android.net.Uri
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Creates a standards-compliant editable DOCX from extractable PDF text.
 * It preserves page breaks and line order; arbitrary vector/table geometry and embedded fonts
 * require a full layout reconstruction engine and are not promised by this text-first converter.
 */
object PdfToDocxEngine {
    fun convert(context: Context, pdfUri: Uri, output: OutputStream): PdfDocxReport {
        val bytes = context.contentResolver.openInputStream(pdfUri)?.use { it.readBytes() }
            ?: error("Cannot read selected PDF")
        val pages = PDDocument.load(bytes).use { document ->
            (0 until document.numberOfPages).map { pageIndex ->
                val stripper = PDFTextStripper().apply { startPage = pageIndex + 1; endPage = pageIndex + 1 }
                stripper.getText(document).trimEnd()
            }
        }
        val docXml = buildDocumentXml(pages)
        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ZipEntry("[Content_Types].xml")); zip.write(CONTENT_TYPES.toByteArray(Charsets.UTF_8)); zip.closeEntry()
            zip.putNextEntry(ZipEntry("_rels/.rels")); zip.write(ROOT_RELS.toByteArray(Charsets.UTF_8)); zip.closeEntry()
            zip.putNextEntry(ZipEntry("word/document.xml")); zip.write(docXml.toByteArray(Charsets.UTF_8)); zip.closeEntry()
            zip.putNextEntry(ZipEntry("word/_rels/document.xml.rels")); zip.write(DOC_RELS.toByteArray(Charsets.UTF_8)); zip.closeEntry()
            zip.putNextEntry(ZipEntry("word/styles.xml")); zip.write(STYLES.toByteArray(Charsets.UTF_8)); zip.closeEntry()
        }
        val extracted = pages.sumOf { it.length }
        return PdfDocxReport(pages.size, extracted, if (extracted == 0) "No selectable text was found. This PDF may be scanned; use OCR." else "Editable text exported. Complex tables, exact positioning, images and fonts may need manual adjustment.")
    }

    private fun buildDocumentXml(pages: List<String>): String {
        val body = buildString {
            pages.forEachIndexed { pageIndex, page ->
                page.split('\n').forEach { line ->
                    append("<w:p><w:pPr><w:spacing w:after=\"0\"/></w:pPr><w:r><w:t xml:space=\"preserve\">${xml(line)}</w:t></w:r></w:p>")
                }
                if (pageIndex != pages.lastIndex) append("<w:p><w:r><w:br w:type=\"page\"/></w:r></w:p>")
            }
        }
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body>$body<w:sectPr><w:pgSz w:w="11906" w:h="16838"/><w:pgMar w:top="720" w:right="720" w:bottom="720" w:left="720"/></w:sectPr></w:body></w:document>"""
    }
    private fun xml(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&apos;")
    private val CONTENT_TYPES = """<?xml version="1.0" encoding="UTF-8"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/><Override PartName="/word/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"/></Types>"""
    private val ROOT_RELS = """<?xml version="1.0" encoding="UTF-8"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/></Relationships>"""
    private val DOC_RELS = """<?xml version="1.0" encoding="UTF-8"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"/>"""
    private val STYLES = """<?xml version="1.0" encoding="UTF-8"?><w:styles xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:docDefaults><w:rPrDefault><w:rPr><w:rFonts w:ascii="Arial" w:hAnsi="Arial" w:eastAsia="Arial" w:cs="Noto Sans Bengali"/><w:sz w:val="22"/></w:rPr></w:rPrDefault></w:docDefaults></w:styles>"""
}

data class PdfDocxReport(val pages: Int, val extractedCharacters: Int, val note: String)
