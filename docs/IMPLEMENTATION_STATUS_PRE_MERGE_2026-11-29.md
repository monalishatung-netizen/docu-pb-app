# Implementation status — 2026-11-29

## Added in this revision
- Offline PDF-to-JPG batch page rendering.
- Basic text watermark for Latin text using PDFBox built-in Helvetica Bold.
- PDF page reorder and omission through explicit page-number order (e.g. `3,1,2`).
- Raster PDF compression using rendered page images. This is lossy and removes selectable text.
- Hub routes for the above PDF actions.

## Previously present functional foundations
- PDF merge and page-range split.
- Text-first PDF to DOCX for selectable text, preserving page breaks and extracted line sequence; not exact geometry/tables/images.
- Imported Tesseract `ben.traineddata` offline OCR. Standard traineddata is not a dedicated Bengali handwriting model; handwriting accuracy is not promised.
- Image resize, image batch format conversion, A4 image-to-PDF, centered signature crop, QR generation, age/date math, basic percentage/GST/discount/grade calculator.
- ZIP engine core (safe extraction path check), calculator/date/image/PDF helpers.

## Not complete / not represented as ready
- Dedicated Bengali handwriting AI (ONNX/Paddle model), handwriting confidence calibration, layout-preserving handwritten-to-typed PDF.
- True layout-faithful PDF-to-Word (tables, borders, embedded images/fonts, exact positioning and page geometry).
- Automatic document edge detection/perspective correction, background segmentation AI and manual erase/restore brush.
- Passport photo presets, background changer, ID card designer, collage editor.
- Table extraction to XLSX, image-to-text OCR UX, QR reader.
- PDF visual drag/drop organizer, rotate UI, duplicate/extract UI, annotations, password lock/unlock, vector-preserving compression, page numbering/logo watermark.
- Complete file manager, duplicate finder, SAF-based ZIP/UNZIP UI, secure vault, history, favorites, presets, undo/redo, share UI.
- Full calculator suite (scientific, EMI, unit conversion, time, number-to-words, advanced text tools).

## Verification
- Source ZIP integrity should be checked after packaging.
- Android Gradle compilation was not run in this environment. A successful APK build is not claimed.
- Test on real devices with large PDFs, malformed PDFs, Bengali fonts and real handwriting samples before production use.

## Additional work in this revision
- Added usable offline utility screens for common unit conversions (distance, mass, length, temperature, volume), text case conversion, word/character/line counts, Indian numbering-system English number words, time-duration addition, basic arithmetic/powers, and EMI estimation.
- Connected those utility screens to the tool hub and made the existing advanced PDF entries reachable from the hub.
- Added page rotation input to the PDF organizer (`page:degrees`) in addition to reorder/delete by page sequence.
- Raster PDF compression now actually JPEG-encodes each rendered page at the requested quality before embedding it in the output PDF. It remains lossy and removes selectable text.

## Still not implemented / not verified
- No full Gradle/Android build was possible in this environment; build success must be verified in Android Studio or GitHub Actions.
- Dedicated Bengali handwriting recognition, high-fidelity PDF-to-Word layout reconstruction, automatic edge detection, background segmentation/erase brush, passport photo and ID card layouts, PDF encryption/editor, SAF-based ZIP UI, file manager, vault, history, favorites, presets, and sharing remain incomplete or planned.

## Additional tools added in the follow-up pass
- Offline QR reader: decodes QR codes from a user-selected image using ZXing.
- Duplicate file finder: streams selected files through SHA-256 and reports byte-identical groups; it never deletes files.
- Both tools are connected to the main hub and catalog.

## Remaining limitations
- The full requested feature list is not complete. In particular, dedicated Bengali handwriting AI, faithful PDF-to-Word layout, image background removal/brush, passport-photo and ID-card editors, PDF password protection/annotation, full file manager/vault/history/presets/undo-redo and Hindi translations remain unfinished.
- No Gradle executable or wrapper is present in this environment, so source compilation and device testing remain unverified.
