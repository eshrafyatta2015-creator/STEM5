package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class BookPdfEngine(private val context: Context) {

    private var fileDescriptor: ParcelFileDescriptor? = null
    private var renderer: PdfRenderer? = null
    private val renderMutex = Mutex()
    private val initMutex = Mutex()

    private val bitmapCache = object : LruCache<String, Bitmap>(16) {
        override fun sizeOf(key: String, value: Bitmap): Int = 1
    }

    var pageCount: Int = 167
        private set

    suspend fun ensureInitialized(): Int = initMutex.withLock {
        if (renderer != null) return pageCount
        withContext(Dispatchers.IO) {
            val pdfFile = File(context.cacheDir, PDF_ASSET_NAME)
            if (!pdfFile.exists() || pdfFile.length() == 0L) {
                context.assets.open(PDF_ASSET_NAME).use { input ->
                    FileOutputStream(pdfFile).use { output ->
                        input.copyTo(output)
                    }
                }
            }
            val pfd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
            val pdfRenderer = PdfRenderer(pfd)
            fileDescriptor = pfd
            renderer = pdfRenderer
            pageCount = pdfRenderer.pageCount
        }
        pageCount
    }

    suspend fun renderPage(pageIndex: Int, targetWidthPx: Int = 1200): Bitmap? {
        val safeWidth = targetWidthPx.coerceIn(320, 1800)
        val cacheKey = "${pageIndex}_$safeWidth"
        bitmapCache.get(cacheKey)?.let { cached ->
            if (!cached.isRecycled) return cached
        }

        ensureInitialized()

        return renderMutex.withLock {
            bitmapCache.get(cacheKey)?.let { cached ->
                if (!cached.isRecycled) return@withLock cached
            }
            withContext(Dispatchers.IO) {
                val pdfRenderer = renderer ?: return@withContext null
                if (pageIndex < 0 || pageIndex >= pdfRenderer.pageCount) return@withContext null
                pdfRenderer.openPage(pageIndex).use { page ->
                    val aspect = page.height.toFloat() / page.width.toFloat().coerceAtLeast(1f)
                    val bmpWidth = safeWidth
                    val bmpHeight = (safeWidth * aspect).toInt().coerceAtLeast(1)
                    val bitmap = Bitmap.createBitmap(bmpWidth, bmpHeight, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bitmap)
                    canvas.drawColor(Color.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bitmapCache.put(cacheKey, bitmap)
                    bitmap
                }
            }
        }
    }

    fun close() {
        try {
            renderer?.close()
            fileDescriptor?.close()
        } catch (_: Exception) {
        } finally {
            renderer = null
            fileDescriptor = null
        }
    }

    companion object {
        private const val PDF_ASSET_NAME = "stem_fifth_grade.pdf"
    }
}
