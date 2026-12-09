
/** Render the same editable document to a full-resolution export bitmap. */
fun renderDocumentBitmap(document: EditorDocument, backgroundBitmap: Bitmap?): Bitmap {
    val width = document.width.coerceIn(64, 8192)
    val height = document.height.coerceIn(64, 8192)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = NativeCanvas(bitmap)
    drawChecker(canvas, width.toFloat(), height.toFloat(), 18f)
    if (document.backgroundColor != NativeColor.TRANSPARENT) canvas.drawColor(document.backgroundColor)
    if (document.gradientEnabled) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = makeGradient(document.gradientStart, document.gradientEnd, document.gradientAngle, width, height)
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    }
    backgroundBitmap?.let { image ->
        canvas.drawBitmap(image, null, fitRect(image.width, image.height, width, height), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
    }
    document.layers.forEach { drawLayer(canvas, it) }
    return bitmap
}
