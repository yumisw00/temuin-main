package id.temuin.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

object ImageCompressor {

    private const val TAG = "ImageCompressor"
    private const val MAX_DIMENSION = 1600
    private const val JPEG_QUALITY = 80

    suspend fun compressFromUri(
        context: Context,
        uri: Uri,
        maxDimension: Int = MAX_DIMENSION,
        quality: Int = JPEG_QUALITY
    ): ByteArray? = compressImage(context, uri, maxDimension, quality)

    suspend fun compressImage(
        context: Context,
        uri: Uri,
        maxDimension: Int = MAX_DIMENSION,
        quality: Int = JPEG_QUALITY
    ): ByteArray? = withContext(Dispatchers.IO) {
        var bitmap: Bitmap? = null

        // Jalur 1: BitmapFactory (JPEG, PNG, WEBP)
        try {
            bitmap = decodeWithBitmapFactory(context, uri, maxDimension)
        } catch (e: Exception) {
            Log.e(TAG, "BitmapFactory gagal (${uri.scheme}/${uri.authority})", e)
        } catch (e: OutOfMemoryError) {
            Log.e(TAG, "BitmapFactory kehabisan memori", e)
        }

        // Jalur 2: ImageDecoder (HEIC/HEIF dan format lain, Android 9+)
        if (bitmap == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                bitmap = decodeWithImageDecoder(context, uri, maxDimension)
            } catch (e: Exception) {
                Log.e(TAG, "ImageDecoder gagal (${uri.scheme}/${uri.authority})", e)
            } catch (e: OutOfMemoryError) {
                Log.e(TAG, "ImageDecoder kehabisan memori", e)
            }
        }

        if (bitmap == null) {
            Log.e(TAG, "Semua jalur decode gagal (${uri.scheme}/${uri.authority})")
            return@withContext null
        }

        try {
            val out = ByteArrayOutputStream()
            val ok = bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
            if (!ok) Log.e(TAG, "Bitmap.compress mengembalikan false")
            bitmap.recycle()
            if (ok) out.toByteArray() else null
        } catch (e: Exception) {
            Log.e(TAG, "Kompres JPEG gagal", e)
            null
        }
    }

    private fun decodeWithBitmapFactory(
        context: Context,
        uri: Uri,
        maxDimension: Int
    ): Bitmap? {
        val resolver = context.contentResolver

        // 1. Baca dimensi tanpa memuat gambar ke memori
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val stream = resolver.openInputStream(uri)
        if (stream == null) {
            Log.e(TAG, "openInputStream null (${uri.scheme}/${uri.authority})")
            return null
        }
        stream.use { BitmapFactory.decodeStream(it, null, bounds) }

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            Log.e(TAG, "BitmapFactory tidak mengenali format: ${bounds.outMimeType}")
            return null
        }

        // 2. Hitung inSampleSize
        var sampleSize = 1
        val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
        while (maxSide / (sampleSize * 2) >= maxDimension) sampleSize *= 2

        // 3. Dekode dengan ukuran sampel
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val sampled = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opts)
        } ?: return null

        // 4. Orientasi EXIF
        val orientation = try {
            resolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (e: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
        }

        // 5. Skalakan ke sisi terpanjang maksimal maxDimension
        val scale = minOf(1f, maxDimension.toFloat() / maxOf(sampled.width, sampled.height))
        if (scale < 1f) matrix.postScale(scale, scale)

        if (matrix.isIdentity) return sampled

        val transformed = Bitmap.createBitmap(
            sampled, 0, 0, sampled.width, sampled.height, matrix, true
        )
        if (transformed != sampled) sampled.recycle()
        return transformed
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun decodeWithImageDecoder(
        context: Context,
        uri: Uri,
        maxDimension: Int
    ): Bitmap {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val w = info.size.width
            val h = info.size.height
            val longest = maxOf(w, h)
            if (longest > maxDimension) {
                val s = maxDimension.toFloat() / longest
                decoder.setTargetSize(
                    (w * s).toInt().coerceAtLeast(1),
                    (h * s).toInt().coerceAtLeast(1)
                )
            }
        }
    }
}