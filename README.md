# PB Docucraft

A free, offline-first Kotlin + Jetpack Compose + Material 3 Android starter intended to be converted into an embeddable Android library module.

## Project tree
```text

├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── app/build.gradle.kts
├── app/src/main/AndroidManifest.xml
├── app/src/main/java/com/universalconverter/
│   ├── MainActivity.kt
│   ├── core/model/{Tool.kt,ToolCatalog.kt}
│   ├── core/files/Downloads.kt
│   ├── core/image/ImageEngine.kt
│   ├── core/pdf/PdfEngine.kt
│   ├── core/date/DateMath.kt
│   └── ui/{ConverterHubScreen.kt,theme/Theme.kt}
└── .github/workflows/android-build.yml
```

## Tool catalogue status (merged build)
The main PB Docucraft hub contains 48 catalogue entries, including the PB Docucraft suite launcher. A further 27 imported entries are available inside that suite. Some tools overlap between hubs, and some roadmap items remain marked Planned rather than being represented as complete. See `docs/IMPLEMENTATION_STATUS_2026-11-29.md` for the merged status.

## Offline vs open-source pipeline
- **Offline/local processing:** PDF/image operations, calculators, archive operations, QR generation, duplicate hashing and other on-device workflows process user files locally.
- **Free open-source / on-device AI:** OCR language packs, background-removal/upscaling models and some ML Kit language models may need a one-time download. The app requests INTERNET for these downloads; this does not mean user documents are uploaded.
- **No paid API or mandatory account:** the imported workflows use open-source engines and free on-device ML libraries. Some scanner features require Google Play services.

## Build
Open in Android Studio with JDK 17 and Android SDK 36, sync Gradle, then run `gradle :app:assembleDebug`. Minimum Android version is API 29 (Android 10). GitHub Actions builds a debug APK. For reproducible wrapper-based builds, generate and commit the Gradle wrapper from Android Studio/Gradle.

## Embed later
`ConverterHubScreen(modifier: Modifier)` is the single public UI entry. To embed, migrate app code into a `com.android.library` module, move theme ownership to the host or expose a theme wrapper, and replace the launcher Activity with the host Activity.

## Important QA
This is a starter foundation, not a production-certified "world best" app. Test large/encrypted PDFs, memory use, Android 14–16 picker behavior, output cleanup, accessibility, localization, and all device sizes. PDFBox Android license and all transitive dependency licenses must be reviewed before publishing.


## High-fidelity document conversion work
This revision adds conversion interfaces and specifications:
- `core/document/ConversionModels.kt`: normalized layout model for text, tables, images and lines.
- `core/document/ConversionPipeline.kt`: pluggable PDF→Word and handwriting OCR contracts.
- `docs/PDF_TO_WORD_LAYOUT_PRESERVATION.md`: table/border/page fidelity architecture and QA UX.
- `docs/HANDWRITING_TO_TYPED_LAYOUT.md`: handwriting OCR and layout reconstruction flow.
- `docs/FEATURE_ROADMAP.md` and `docs/QA_CHECKLIST.md`: combined scope and verification plan.

These are architecture contracts and implementation specifications, not a claim that full OCR / Word reconstruction is already shipped. Exact 1:1 PDF→Word conversion cannot be guaranteed for arbitrary PDFs. Handwriting recognition requires a tested Bengali handwriting model and human review for uncertain words.


## Functional implementation update (2026-11-28)
This revision adds working offline code paths for: PDF merge (using PDFMergerUtility), PDF page-range split, selectable-text PDF to DOCX export, batch PDF-to-DOCX, batch image format conversion (PNG/JPEG/WEBP), Bengali Tesseract OCR with user-imported `ben.traineddata`, QR image generation, and percentage/GST/discount/grade calculation. The hub now includes a Bengali/English toggle and the build workflow installs Gradle explicitly. PDFBox is initialized in `MainActivity`.

### Important limitations in the 2026-11-28 starter (superseded where later merged modules provide a tool)
- PDF-to-Word in the original core is a text-first DOCX export. It preserves extracted text order and page breaks, but does **not** yet reconstruct complex tables, exact text coordinates, embedded images, original fonts, borders or full page geometry.
- Bengali Tesseract OCR is fully local after a language model is imported. The standard `ben.traineddata` model is primarily print-oriented; it is **not** a dedicated Bengali handwriting neural model. Handwritten results may be poor and must be reviewed. A dedicated handwriting ONNX pipeline (for example, Orus OCR) needs a separate Android inference port and license review before bundling.
- At that earlier revision, background removal, PDF editing, ID photo creation, table extraction and several utilities were not implemented. The 2026-11-29 PB Docucraft import adds source implementations for many of these; advanced password protection, vault/history, full file manager and some roadmap tools remain incomplete.
- Batch jobs currently process sequentially and save each output in Downloads. Large documents still need device-specific memory/performance testing.

### OCR model setup
The original Bengali OCR engine supports importing a compatible `ben.traineddata` file into app-private storage. The imported PB Docucraft OCR screens can also download supported language packs on first use. After a model is installed, OCR runs on-device; user document images are not uploaded by these OCR engines. Model redistribution rights must be checked by the app publisher.

### Build validation
The pure Kotlin archive and calculator core files were checked with `kotlinc`. A full Android Gradle build was not run in this environment because a Gradle installation/wrapper is not available here. The GitHub Actions workflow now provisions Gradle 8.13 and can perform the Android build in CI.

## Expanded offline PDF tools (2026-11-29)

This revision adds a basic offline PDF utility screen:
- PDF pages to JPG (batch export, one file per page)
- Text watermark (base PDF font; basic Latin only)
- Page reorder and page omission using a comma-separated page list
- Raster PDF compression (page images at fixed render scale; searchable/selectable text is lost)

These functions use PDFBox-Android and Android PdfDocument. They are not a replacement for a full desktop-grade PDF editor. Page rotation UI, visual drag-and-drop page thumbnails, PDF password encryption/decryption, annotation/highlighting, vector-preserving optimization, and logo/Bengali font watermarking are not included yet.

## Build and verification status

The project ZIP is source code only. A local Android Gradle build was not run in this environment because a Gradle executable/wrapper is not available. Run `gradle :app:assembleDebug` in Android Studio or GitHub Actions to discover any SDK/dependency/compiler issues before installing. Do not treat source inclusion as proof of APK compilation.

### Additional working tools in the 2026-11-29 expanded source
- Utility hub: common unit conversions, EMI, arithmetic/power, Indian-system number words, text case, word/character/line count, and time-duration addition.
- ZIP / UNZIP: create archives from user-selected files and extract ZIP entries to Downloads. Extraction rejects path traversal.
- Advanced PDF: add basic Latin watermark, render pages to JPG, reorder/delete/rotate pages, and rasterize with configurable JPEG quality (lossy; text becomes non-selectable).

These are offline/local operations. Some catalog entries remain roadmap placeholders; see `docs/IMPLEMENTATION_STATUS_2026-11-29.md`. This source has not been verified by a full Android Gradle build in this environment.

### Extra offline tools
The hub also includes a QR image reader (ZXing) and a duplicate-file report tool (SHA-256). The duplicate finder reports byte-identical files only and never deletes user files. See `docs/IMPLEMENTATION_STATUS_2026-11-29.md` for the current implementation boundary and outstanding work.


## Merged PB Docucraft feature suite (2026-11-29)

The supplied `PBDocucraft(1).zip` source was inspected and its Kotlin/Compose feature modules,
resource assets, FileProvider configuration, and required open-source/ML Kit dependencies were
merged into this PB Docucraft project under `com.universalconverter.pbd`. The main
PB Docucraft launcher now contains a **PB Docucraft Advanced Suite** entry that opens
the imported feature hub. The original PB Docucraft tool catalog and its existing tools
remain present.

Imported suite entries include PDF text editing, PDF translation, searchable OCR PDF, PDF
summary/Markdown, auto-edge document scan, PDF-to-image, A4 sheets, PDF compression, PDF/Word
conversion, handwriting-to-typed PDF, digital ink recognition, image resizing, background
erasing, signature cleanup, ID photo creation, Aadhaar/PAN masking, photo enhancement, table
photo-to-Excel, translation, QR/barcode, voice typing, face blur, AI upscaling, and age/date
calculation.

**Important limitations:** these are source integrations, not a claim that every model is bundled
or every workflow is production-validated. Some models/language packs download on first use;
ML Kit document scanning requires Google Play services. OCR quality depends on the model and
input image. PDF-to-Word and translation cannot guarantee exact layout fidelity for every PDF.
The imported PaddleOCR model options in this source are Latin and Devanagari; Bengali OCR is
provided through the Tesseract/ML Kit paths and should be validated on real Bengali samples.
Some earlier PB Docucraft catalog items remain roadmap-only or partial, as indicated by
their status labels.

## Build verification

The project source and dependencies have been merged, but no Android Gradle build has been run
in this environment. Open the project in Android Studio with JDK 17 and allow Gradle sync before
relying on it for an APK.


## GitHub Actions build (corrected)
The repository ZIP is packaged with the Android project files directly at its root (including `.github/`, `app/`, `settings.gradle.kts`, and `build.gradle.kts`). The workflow runs Gradle from the repository root and uploads the APK from `app/build/outputs/apk/debug/app-debug.apk`. Push the extracted repository contents to the `main` or `master` branch, or run the workflow manually from the Actions tab. The generated artifact is named `PB-Docucraft-debug-apk`.

## App identity
The launcher display name is **PB Docucraft**. The existing Android `applicationId` and Kotlin namespace (`com.universalconverter`) are intentionally retained to avoid changing app identity and breaking update compatibility.

## PDF & Image Toolkit additions (2026-11-29)
The main tool hub now exposes separate entries for Rotate PDF, Organize / Remove PDF Pages, Add Page Numbers, PDF Watermark, Crop PDF, Protect PDF, Unlock PDF, Sign PDF (visible image signature), Compare PDF, Repair PDF, Image Crop, Image Rotate, Image Watermark, and Image to PDF.

Implementation boundaries:
- PDF crop applies a uniform crop-box inset to all pages; it does not visually drag crop handles per page.
- PDF compare is a line-by-line comparison of selectable text and does not detect visual differences in scanned/image-only pages.
- PDF repair attempts a PDFBox load-and-rewrite of recoverable files; it cannot guarantee recovery of severely corrupted files.
- Sign PDF places a visible signature image on pages. It is **not** a cryptographic certificate-based digital signature and does not provide identity verification or tamper-evidence.
- Image crop uses a percentage inset from each edge; it is not a freehand selection crop. Image rotate supports 90/180/270 degrees.
- Password protection uses PDF standard password encryption. Unlock requires the correct password; it does not bypass unknown passwords.
- PDF watermark currently uses PDFBox's basic Latin font path; Bengali watermark text is not guaranteed.
- Image-to-PDF creates one A4-sized page per selected image and fits the image proportionally.

These tools are local/offline. The complete Android Gradle build must still be run in GitHub Actions or Android Studio; source edits and ZIP validation alone do not prove APK compilation on every dependency/SDK combination.
