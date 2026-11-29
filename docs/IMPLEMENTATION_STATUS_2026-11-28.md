# Implementation status — 2026-11-28

## Implemented in source
- PDF merge using PDFBox `PDFMergerUtility` (fixes cross-document page ownership from the starter implementation).
- PDF split by page ranges, with one output per entered group.
- PDF selectable-text extraction and text-first DOCX packaging (OOXML), including page breaks.
- Batch PDF-to-DOCX processing, sequential background execution, outputs saved in Downloads.
- Batch image conversion to PNG/JPEG/WEBP.
- Offline Bengali Tesseract OCR after user imports `ben.traineddata`.
- QR code generation to PNG.
- Percentage, GST-inclusive, discount and marks-grade calculations.
- Bengali/English toggle for hub and key tool labels.
- PDFBox Android resource initialization and Gradle setup in GitHub Actions.

## Not complete / not to be represented as complete
- High-fidelity PDF-to-Word reconstruction of arbitrary tables, images, borders, coordinates, embedded fonts and columns.
- Dedicated Bengali handwriting recognition model integrated with ONNX Runtime. The current Tesseract integration is a generic Bengali OCR route and should not be described as handwriting-specialist AI.
- Background segmentation and erase/restore brush.
- PDF watermark, annotation, password encryption/decryption, advanced organizer, scan edge detection.
- Passport photo, ID card designer, table-to-Excel, secure vault, file history and remaining utility tools.

## Technical note
PDF-to-DOCX currently produces a valid minimal OOXML package with extracted text and page breaks. Scanned PDFs without a text layer return an empty-text warning; OCR must be run separately. The next engineering milestone is an ONNX Runtime Android port of a licensed Bengali handwriting model, followed by page-layout extraction and DOCX reconstruction with visual regression tests.
