# Focused inventory report performance change (based on user's v35)

- Report preview, image export, and print now read report images only from the existing in-memory/disk image cache. They no longer wait for remote photo requests during report preparation.
- Images already cached continue to render. Missing/uncached/failed images use the existing report placeholder; no Worker/API or image-upload service was changed.
- Existing report order, report layout/type sizes, PNG preview/export, and print/PDF implementation remain in place.

## Cause found in source

The Kotlin report path had no remote image-conversion service call. It fetched source image URLs directly through `ImageCache.download` (`HttpURLConnection`), then decoded them locally with `BitmapFactory`, and drew local `Bitmap`s with Android `Canvas` (or built the PDF using Android's print adapter). Before preview/print, `preloadReportImages` awaited every distinct remote image with `ImageCache.load`; `saveInventoryImagePages` likewise waited for all report images before drawing. The fast request path used connect/read timeouts, but a read timeout is per read, not a maximum total transfer duration, and source files could be up to 20 MiB. This made slow or unreachable image hosts delay the report.

The original HTML inventory code was available and was compared. Its report creates `<img src="...">` elements from the currently displayed table and rasterizes the local DOM in the browser via `html2canvas`; it does not call a remote image-conversion server. A browser may already have those displayed images in its image cache. The HTML report does use locally executed jsPDF/html2canvas libraries; their script CDN download is not a per-report image-conversion request.

## Verification

To be completed after the Android build. No physical-device test is implied by a successful build.
