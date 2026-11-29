# UniversalConverterApp + PB Docucraft merge (2026-11-29)

## Integration summary

- Kept the existing `com.universalconverter` application, main launcher, tool catalog, offline engines, and utility screens.
- Imported 57 Kotlin source files from the user-provided PB Docucraft project into `com.universalconverter.pbd`.
- Imported the supplied app's resources, including its document-scanner FileProvider paths and icon resources.
- Added the imported suite's ML Kit, Tesseract4Android, ONNX Runtime, PDFBox, ZXing and related dependencies.
- Added `PB Docucraft Advanced Suite` to the existing Workspace category. Opening it launches the imported suite hub.
- The imported hub contains 27 tool entries and has a route for each `ToolId`.
- Combined project has 48 entries in the original Universal Converter catalog (47 previous entries plus the suite entry) and 27 entries in the imported sub-hub. This is 75 catalog entries across the two hubs; some functions overlap, so it is not 75 unique capabilities.

## Imported PB Docucraft tools

1. Merge PDF
2. Split PDF
3. Edit PDF Text
4. Auto Edge Scan to PDF
5. PDF to Image
6. A4 ID Card / Dual Page Sheet
7. Compress / Resize PDF
8. PDF ↔ Word
9. Handwritten → Typed PDF
10. Write → Typed Text (Digital Ink)
11. Image Resize & Target Size
12. Background Erase & Clean
13. Signature Crop & Clean
14. Image Format Converter
15. ID / Passport Photo Maker
16. AI Upscale
17. Blur Faces
18. Mask Aadhaar / PAN
19. Photo Enhance & Shadow Cleaner
20. Table Photo → Excel
21. Translate (Bangla / English / Hindi)
22. QR & Barcode
23. Voice Typing
24. Translate PDF
25. OCR PDF (searchable)
26. PDF Summary & Markdown
27. Age & Date Difference

## Retained Universal Converter tools

Merge/Split/organize/watermark/compress/PDF-to-image/PDF-to-Word, Bengali OCR, image resize, signature crop, image format conversion, A4 sheet, QR create/read, age/date, percentage, marks/grade, GST, unit, calculator, EMI, discount, time, number-to-words, text case, word/character counter, ZIP/UNZIP, duplicate finder, and the existing planned roadmap entries remain in the main catalog.

## Important technical notes

- The merged project uses minSdk 29 because the imported save pipeline uses `MediaStore.Downloads` APIs introduced in Android 10.
- The app's Tesseract runtime is Tesseract4Android. The older `tess-two` dependency was removed to avoid duplicate `com.googlecode.tesseract.android` classes; the older Bengali OCR engine now releases the API using `recycle()`.
- The imported PaddleOCR model enum in the supplied source covers Latin and Devanagari models, not Bengali. Bengali OCR relies on the Tesseract Bengali language pack path; validate on real Bengali printed/handwritten samples.
- Some ML models and OCR language packs are downloaded on first use and then can run on-device. First download requires internet. Google ML Kit document scanning requires Google Play services.
- OCR and handwriting recognition are probabilistic; users should review extracted text before using it.
- PDF-to-Word, PDF text replacement, and translated PDF output cannot promise pixel-perfect layout for every source PDF. Complex tables, unusual fonts, scans, and multi-column pages require manual review.
- The older Universal Converter catalog intentionally labels unfinished items as Planned/partial. A catalog listing does not mean the tool is fully implemented.
- No Gradle/Android Studio build was run in this environment; source integration and static checks were performed only.
