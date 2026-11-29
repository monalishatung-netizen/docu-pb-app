# Handwriting scan → typed document while preserving layout

## Required pipeline
1. Import camera image, gallery image or PDF using Android Photo Picker / Storage Access Framework.
2. Detect page edges and perspective; deskew and denoise.
3. Detect document regions: paragraphs, headings, checkboxes, tables, signatures, stamps and lines.
4. Run a handwriting-capable recognition model for the selected language (Bengali / English / Hindi).
5. Keep every recognized text block linked to its original normalized page coordinates.
6. Reconstruct tables and borders from line detection plus cell-region analysis.
7. Present editable text over the scanned page with confidence highlights.
8. Export typed DOCX or searchable PDF while preserving geometry and borders as far as the source permits.

## Essential accuracy safeguards
- Never silently replace uncertain handwriting. Mark low-confidence words for user review.
- Keep original line breaks and paragraph grouping by default.
- Distinguish printed text from handwriting.
- Preserve empty cells, checkboxes, underlines, ruled lines and table borders.
- Provide manual correction for Bengali যুক্তাক্ষর, কার, ফলা, সংখ্যা, punctuation and mixed Bengali-English writing.
- Save the original scan separately so the user can compare.

## Model and licensing policy
No paid OCR API is required. A suitable on-device model must be selected, bundled and tested for Bengali handwriting specifically. Tesseract can help with supported printed-text cases, but should not be represented as a reliable Bengali handwriting recognizer. Evaluate open-source model licenses, model size, RAM use and offline inference speed before bundling.
