# Release QA checklist

- [ ] Build debug APK on clean JDK 17 / Android SDK 36 runner.
- [ ] Test picker with image, multi-image and PDF selections on Android 10–16.
- [ ] Test PDF merge order, page count, rotation, encrypted and malformed PDFs.
- [ ] Test A4 output dimensions and print margins.
- [ ] Test target-size JPEG: document that KB target is approximate and impossible targets may not be met.
- [ ] Test image memory pressure and downsampling on low-RAM devices.
- [ ] PDF-to-Word: compare pages with visual diff; check table borders, merged cells, fonts, images and page breaks.
- [ ] Handwriting: test Bengali, English, mixed language, ruled paper, forms, low-light photos and skewed scans.
- [ ] Verify all OCR uncertainty is surfaced for manual correction.
- [ ] Verify no network request occurs in Offline mode.
- [ ] Review all dependency and model licenses before publishing.
