# PDF → Word: layout preservation specification

## Product behavior
The converter must never claim guaranteed 1:1 conversion for every PDF. It should classify the source before conversion:

1. **Digitally generated PDF with selectable text:** extract text runs, font metrics, positions, images, vector lines and page dimensions. Rebuild DOCX using positioned text boxes / tables where possible.
2. **Scanned PDF:** render each page, detect text regions, run OCR, detect table cells and rules, then reconstruct editable paragraphs/tables. Keep the original page image as a comparison layer, never as the only DOCX content when the user requested editable output.
3. **Hybrid PDF:** combine native text extraction with OCR for image-only regions.

## Preserve these properties
- Page size, orientation, margins and page breaks.
- Text block position, font size, bold/italic, alignment and paragraph spacing.
- Table row/column geometry, merged cells, cell padding and all four border edges.
- Horizontal/vertical rules, images, logos, stamps and signatures.
- Reading order and headers/footers.

## DOCX generation strategy
Use an open-source DOCX writer and a normalized intermediate representation (`DocumentPage`, `DocumentBlock`, `TableCell`). Map table boundaries into explicit Word table grid widths. Apply each border edge explicitly; never infer that a missing line means a border should be omitted. Preserve page geometry in section properties.

## Quality-control UX
- Show original PDF and reconstructed Word preview side-by-side.
- Highlight low-confidence text and uncertain table boundaries.
- Let the user correct OCR text, merge/split cells, adjust borders and move blocks.
- Offer **Editable Word (best effort)** and **Visual-faithful copy**. The latter can place a page image behind editable OCR text, but must be labelled as a visual-reference mode, not fully editable original layout.
- Report a per-page fidelity summary and warnings before export.

## Hard truth
Exact reproduction is not guaranteed because PDFs do not contain Word's original paragraph, table and style semantics. Fonts may be unavailable, text may be outlined, scanned images may be skewed, and complex forms may use arbitrary vector drawing. A true product needs regression fixtures for real PDFs and visual-diff testing.
