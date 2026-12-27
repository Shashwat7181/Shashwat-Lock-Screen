// Developed & Coded by Shashwat Mishra
package com.shashwatmishra.lockscreen.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.ColorUtils
import com.shashwatmishra.lockscreen.R
import com.shashwatmishra.lockscreen.model.SlideshowState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Singleton RAM cache & multi-photo slideshow manager (up to 10 photos).
 * Stores downsampled 720p RGB_565 JPEGs in filesDir/wallpapers and keeps only the
 * active wallpaper decoded in RAM (<2MB) for zero-flash wake performance.
 * Also extracts a harmonious luminous accent color from the active wallpaper.
 */
object WallpaperCache {
    private const val WALLPAPERS_DIR = "wallpapers"
    private const val LEGACY_SINGLE_FILE = "lock_wallpaper.jpg"
    private const val TARGET_MAX_WIDTH = 720
    private const val TARGET_MAX_HEIGHT = 1280
    private const val JPEG_QUALITY = 88
    const val MAX_WALLPAPERS = 10
    const val DEFAULT_ACCENT_ARGB = 0xFF7CD4FDL

    @Volatile
    private var cachedBitmap: Bitmap? = null

    @Volatile
    private var defaultAccentArgb: Long = DEFAULT_ACCENT_ARGB

    private val _imageBitmap = MutableStateFlow<ImageBitmap?>(null)
    val imageBitmap: StateFlow<ImageBitmap?> = _imageBitmap.asStateFlow()

    private val _slideshowState = MutableStateFlow(SlideshowState())
    val slideshowState: StateFlow<SlideshowState> = _slideshowState.asStateFlow()

    fun getWallpapersDir(context: Context): File =
        File(context.applicationContext.filesDir, WALLPAPERS_DIR).apply {
            if (!exists()) mkdirs()
        }

    fun getWallpaperFile(context: Context, fileName: String): File =
        File(getWallpapersDir(context), fileName)

    fun warmUp(context: Context) {
        val appContext = context.applicationContext
        migrateLegacyWallpaperIfNeeded(appContext)
        val validFiles = pruneMissingFiles(appContext)

        if (validFiles.isEmpty()) {
            if (defaultAccentArgb == DEFAULT_ACCENT_ARGB) {
                runCatching {
                    val opts = BitmapFactory.Options().apply {
                        inSampleSize = 8
                        inPreferredConfig = Bitmap.Config.RGB_565
                    }
                    BitmapFactory.decodeResource(
                        appContext.resources,
                        R.drawable.img_default_wallpaper,
                        opts
                    )?.let { bmp ->
                        defaultAccentArgb = extractVibrantAccentArgb(bmp)
                        bmp.recycle()
                    }
                }
            }
            cachedBitmap = null
            _imageBitmap.value = null
            _slideshowState.value = SlideshowState(
                fileNames = emptyList(),
                activeIndex = 0,
                extractedAccentArgb = defaultAccentArgb
            )
            return
        }

        val currentIdx = LockPreferences.getCurrent(appContext).activeWallpaperIndex
            .coerceIn(0, validFiles.lastIndex)
        if (cachedBitmap != null &&
            cachedBitmap?.isRecycled == false &&
            _slideshowState.value.fileNames == validFiles &&
            _slideshowState.value.activeIndex == currentIdx
        ) {
            return
        }
        loadActiveIntoMemory(appContext, validFiles, currentIdx)
    }

    /**
     * Rotates to the next photo in the slideshow (safe to call on ACTION_SCREEN_OFF).
     */
    fun advanceToNext(context: Context) {
        val appContext = context.applicationContext
        val files = pruneMissingFiles(appContext)
        if (files.size <= 1) return
        val currentIdx = LockPreferences.getCurrent(appContext).activeWallpaperIndex
            .coerceIn(0, files.lastIndex)
        val nextIdx = (currentIdx + 1) % files.size
        LockPreferences.setActiveWallpaperIndex(appContext, nextIdx)
        loadActiveIntoMemory(appContext, files, nextIdx)
    }

    fun selectIndex(context: Context, index: Int) {
        val appContext = context.applicationContext
        val files = pruneMissingFiles(appContext)
        if (files.isEmpty()) return
        val target = index.coerceIn(0, files.lastIndex)
        LockPreferences.setActiveWallpaperIndex(appContext, target)
        loadActiveIntoMemory(appContext, files, target)
    }

    /**
     * Imports one or more gallery Uris from Android's Zero-Permission Photo Picker,
     * downsampling each to 720p RGB_565 inside filesDir/wallpapers/.
     */
    suspend fun addFromUris(context: Context, uris: List<Uri>): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                val appContext = context.applicationContext
                val existing = pruneMissingFiles(appContext).toMutableList()
                val availableSlots = (MAX_WALLPAPERS - existing.size).coerceAtLeast(0)
                if (availableSlots == 0) {
                    return@runCatching 0
                }

                val toProcess = uris.take(availableSlots)
                val dir = getWallpapersDir(appContext)
                var addedCount = 0

                toProcess.forEachIndexed { idx, uri ->
                    val decoded = decodeDownsampledRgb565(appContext, uri) ?: return@forEachIndexed
                    val fileName = "wp_${System.currentTimeMillis()}_$idx.jpg"
                    val targetFile = File(dir, fileName)
                    val tempFile = File(dir, "$fileName.tmp")
                    FileOutputStream(tempFile).use { fos ->
                        decoded.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, fos)
                        fos.flush()
                    }
                    if (!tempFile.renameTo(targetFile)) {
                        tempFile.copyTo(targetFile, overwrite = true)
                        tempFile.delete()
                    }
                    existing.add(fileName)
                    addedCount++

                    // Immediately show the newest added photo as active cache
                    if (addedCount == 1) {
                        val accent = extractVibrantAccentArgb(decoded)
                        cachedBitmap = decoded
                        _imageBitmap.value = decoded.asImageBitmap()
                        _slideshowState.value = SlideshowState(
                            fileNames = existing.toList(),
                            activeIndex = existing.lastIndex,
                            widthPx = decoded.width,
                            heightPx = decoded.height,
                            memoryKb = decoded.allocationByteCount / 1024,
                            extractedAccentArgb = accent
                        )
                    } else {
                        decoded.recycle()
                    }
                }

                if (addedCount > 0) {
                    val activeIdx = (existing.size - addedCount).coerceIn(0, existing.lastIndex)
                    LockPreferences.saveWallpaperFiles(appContext, existing, activeIdx)
                    loadActiveIntoMemory(appContext, existing, activeIdx)
                }
                addedCount
            }
        }

    fun removeWallpaper(context: Context, fileName: String) {
        val appContext = context.applicationContext
        val files = pruneMissingFiles(appContext).toMutableList()
        val removedIdx = files.indexOf(fileName)
        if (removedIdx == -1) return
        files.removeAt(removedIdx)
        getWallpaperFile(appContext, fileName).delete()

        if (files.isEmpty()) {
            LockPreferences.saveWallpaperFiles(appContext, emptyList(), 0)
            cachedBitmap = null
            _imageBitmap.value = null
            _slideshowState.value = SlideshowState(
                fileNames = emptyList(),
                activeIndex = 0,
                extractedAccentArgb = defaultAccentArgb
            )
            return
        }

        val currentIdx = LockPreferences.getCurrent(appContext).activeWallpaperIndex
        val nextIdx = when {
            currentIdx >= files.size -> files.lastIndex
            removedIdx < currentIdx -> (currentIdx - 1).coerceAtLeast(0)
            else -> currentIdx
        }
        LockPreferences.saveWallpaperFiles(appContext, files, nextIdx)
        loadActiveIntoMemory(appContext, files, nextIdx)
    }

    fun clearAll(context: Context) {
        val appContext = context.applicationContext
        getWallpapersDir(appContext).listFiles()?.forEach { it.delete() }
        File(appContext.filesDir, LEGACY_SINGLE_FILE).delete()
        LockPreferences.saveWallpaperFiles(appContext, emptyList(), 0)
        cachedBitmap = null
        _imageBitmap.value = null
        _slideshowState.value = SlideshowState(
            fileNames = emptyList(),
            activeIndex = 0,
            extractedAccentArgb = defaultAccentArgb
        )
    }

    private fun migrateLegacyWallpaperIfNeeded(context: Context) {
        val legacy = File(context.filesDir, LEGACY_SINGLE_FILE)
        val existing = LockPreferences.getWallpaperFileNames(context)
        if (legacy.exists() && existing.isEmpty()) {
            val newName = "wp_migrated_${System.currentTimeMillis()}.jpg"
            val dest = getWallpaperFile(context, newName)
            runCatching {
                legacy.copyTo(dest, overwrite = true)
                legacy.delete()
                LockPreferences.saveWallpaperFiles(context, listOf(newName), 0)
            }
        }
    }

    private fun pruneMissingFiles(context: Context): List<String> {
        val saved = LockPreferences.getWallpaperFileNames(context)
        val valid = saved.filter { getWallpaperFile(context, it).exists() }
        if (valid.size != saved.size) {
            val cur = LockPreferences.getCurrent(context).activeWallpaperIndex
            LockPreferences.saveWallpaperFiles(
                context,
                valid,
                if (valid.isEmpty()) 0 else cur.coerceIn(0, valid.lastIndex)
            )
        }
        return valid
    }

    private fun loadActiveIntoMemory(context: Context, files: List<String>, index: Int) {
        val safeIdx = index.coerceIn(0, files.lastIndex)
        val file = getWallpaperFile(context, files[safeIdx])
        val options = BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.RGB_565
            inDither = true
        }
        val decoded = runCatching { BitmapFactory.decodeFile(file.absolutePath, options) }.getOrNull()
        if (decoded != null) {
            val accent = extractVibrantAccentArgb(decoded)
            cachedBitmap = decoded
            _imageBitmap.value = decoded.asImageBitmap()
            _slideshowState.value = SlideshowState(
                fileNames = files,
                activeIndex = safeIdx,
                widthPx = decoded.width,
                heightPx = decoded.height,
                memoryKb = decoded.allocationByteCount / 1024,
                extractedAccentArgb = accent
            )
        } else {
            cachedBitmap = null
            _imageBitmap.value = null
            _slideshowState.value = SlideshowState(
                fileNames = files,
                activeIndex = safeIdx,
                extractedAccentArgb = defaultAccentArgb
            )
        }
    }

    private fun decodeDownsampledRgb565(context: Context, uri: Uri): Bitmap? {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        } ?: return null

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val rotationDegrees = resolver.openInputStream(uri)?.use { stream ->
            runCatching {
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            }.getOrDefault(0f)
        } ?: 0f

        val rawW = if (rotationDegrees == 90f || rotationDegrees == 270f) bounds.outHeight else bounds.outWidth
        val rawH = if (rotationDegrees == 90f || rotationDegrees == 270f) bounds.outWidth else bounds.outHeight

        val sampleSize = calculateInSampleSize(rawW, rawH, TARGET_MAX_WIDTH, TARGET_MAX_HEIGHT)
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
            inDither = true
        }
        val sampled = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null

        val oriented = if (rotationDegrees != 0f) {
            val matrix = Matrix().apply { postRotate(rotationDegrees) }
            Bitmap.createBitmap(sampled, 0, 0, sampled.width, sampled.height, matrix, true).also {
                if (it !== sampled) sampled.recycle()
            }
        } else {
            sampled
        }

        val scaled = scaleToMaxBounds(oriented, TARGET_MAX_WIDTH, TARGET_MAX_HEIGHT).also {
            if (it !== oriented) oriented.recycle()
        }

        return if (scaled.config != Bitmap.Config.RGB_565) {
            scaled.copy(Bitmap.Config.RGB_565, false).also {
                if (it !== scaled) scaled.recycle()
            }
        } else {
            scaled
        }
    }

    /**
     * Zero-dependency fast HSL accent color extractor. Picks the dominant vivid hue
     * bucket from the wallpaper and elevates lightness so text/rings pop over dark glass.
     */
    private fun extractVibrantAccentArgb(bitmap: Bitmap): Long {
        return runCatching {
            val cols = 20
            val rows = 28
            val stepX = (bitmap.width / cols).coerceAtLeast(1)
            val stepY = (bitmap.height / rows).coerceAtLeast(1)
            val hueWeights = FloatArray(12)
            val hueSumSat = FloatArray(12)
            val hsl = FloatArray(3)

            var y = stepY / 2
            while (y < bitmap.height) {
                var x = stepX / 2
                while (x < bitmap.width) {
                    val pixel = bitmap.getPixel(x, y)
                    ColorUtils.colorToHSL(pixel, hsl)
                    val sat = hsl[1]
                    val light = hsl[2]
                    if (sat >= 0.22f && light in 0.16f..0.85f) {
                        val bucket = ((hsl[0] / 30f).toInt()).coerceIn(0, 11)
                        val weight = sat * (1f - kotlin.math.abs(light - 0.52f))
                        hueWeights[bucket] += weight
                        hueSumSat[bucket] += sat * weight
                    }
                    x += stepX
                }
                y += stepY
            }

            var bestBucket = -1
            var bestWeight = 0f
            for (i in hueWeights.indices) {
                if (hueWeights[i] > bestWeight) {
                    bestWeight = hueWeights[i]
                    bestBucket = i
                }
            }
            if (bestBucket == -1 || bestWeight < 0.8f) {
                return DEFAULT_ACCENT_ARGB
            }

            val avgHue = bestBucket * 30f + 15f
            val avgSat = (hueSumSat[bestBucket] / bestWeight).coerceIn(0.62f, 0.90f)
            val luminousLight = 0.74f
            val argb = ColorUtils.HSLToColor(floatArrayOf(avgHue, avgSat, luminousLight))
            (argb.toLong() and 0x00FFFFFFL) or 0xFF000000L
        }.getOrDefault(DEFAULT_ACCENT_ARGB)
    }

    private fun calculateInSampleSize(width: Int, height: Int, reqWidth: Int, reqHeight: Int): Int {
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while ((halfHeight / inSampleSize) >= reqHeight &&
                (halfWidth / inSampleSize) >= reqWidth
            ) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun scaleToMaxBounds(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        val scale = max(1f, max(bitmap.width.toFloat() / maxWidth, bitmap.height.toFloat() / maxHeight))
        if (scale <= 1.01f) return bitmap
        val targetW = (bitmap.width / scale).roundToInt().coerceAtLeast(1)
        val targetH = (bitmap.height / scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }
}
