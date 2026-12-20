package com.example.tubes_app.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.tubes_app.BuildConfig
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

data class SelectedImageFile_066(
    val file: File,
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long
)

object FormatUtils_066 {

    private const val MAX_IMAGE_BYTES_066 = 5L * 1024L * 1024L
    private val ALLOWED_MIMES_066 = setOf("image/jpeg", "image/jpg", "image/png")

    fun formatRupiah_066(amount: Int): String {
        val formatter = NumberFormat.getNumberInstance(Locale("in", "ID"))
        return "Rp ${formatter.format(amount)}"
    }

    fun formatTanggal_066(rawDate: String?): String {
        if (rawDate.isNullOrBlank()) return "-"
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd"
        )
        val outFormat = SimpleDateFormat("dd MMM yyyy", Locale("in", "ID"))
        for (pattern in patterns) {
            val parsed = runCatching {
                val parser = SimpleDateFormat(pattern, Locale.US)
                if (pattern.endsWith("'Z'")) {
                    parser.timeZone = TimeZone.getTimeZone("UTC")
                }
                parser.parse(rawDate)
            }.getOrNull()
            if (parsed != null) {
                return outFormat.format(parsed)
            }
        }
        return rawDate.take(10)
    }

    fun buildImageUrl_066(relativePath: String?): String? {
        if (relativePath.isNullOrBlank()) return null
        if (relativePath.startsWith("http://") || relativePath.startsWith("https://")) {
            return relativePath
        }
        val origin = BuildConfig.BASE_URL
            .trimEnd('/')
            .removeSuffix("/api")
        val cleanPath = if (relativePath.startsWith("/")) relativePath else "/$relativePath"
        return "$origin$cleanPath"
    }

    fun formatFileSize_066(bytes: Long): String {
        return if (bytes >= 1024L * 1024L) {
            String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
        } else {
            val kb = (bytes / 1024L).coerceAtLeast(1L)
            "$kb KB"
        }
    }

    fun prepareImageFromUri_066(context: Context, uri: Uri): Result<SelectedImageFile_066> {
        val contentResolver = context.contentResolver
        val rawMime = contentResolver.getType(uri)?.lowercase(Locale.US) ?: ""
        var displayName = "lampiran_${System.currentTimeMillis()}.jpg"
        var reportedSize = -1L

        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIdx >= 0) {
                    cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { displayName = it }
                }
                if (sizeIdx >= 0) {
                    reportedSize = cursor.getLong(sizeIdx)
                }
            }
        }

        val lowerName = displayName.lowercase(Locale.US)
        val resolvedMime = when {
            rawMime in ALLOWED_MIMES_066 -> rawMime
            lowerName.endsWith(".png") -> "image/png"
            lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") -> "image/jpeg"
            else -> return Result.failure(
                IllegalArgumentException("Format file tidak didukung. Pilih gambar JPG atau PNG.")
            )
        }

        if (reportedSize > MAX_IMAGE_BYTES_066) {
            return Result.failure(
                IllegalArgumentException("Ukuran gambar melebihi batas maksimal 5 MB.")
            )
        }

        val ext = if (resolvedMime == "image/png") ".png" else ".jpg"
        val safeBase = displayName.substringBeforeLast('.').replace(Regex("[^a-zA-Z0-9_-]"), "_")
            .take(32).ifBlank { "lampiran" }
        val tempFile = File(context.cacheDir, "${safeBase}_${System.currentTimeMillis()}$ext")

        return try {
            val inputStream = contentResolver.openInputStream(uri)
                ?: return Result.failure(IllegalStateException("Tidak dapat membaca berkas gambar."))

            var totalWritten = 0L
            inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        totalWritten += read
                        if (totalWritten > MAX_IMAGE_BYTES_066) {
                            tempFile.delete()
                            return Result.failure(
                                IllegalArgumentException("Ukuran gambar melebihi batas maksimal 5 MB.")
                            )
                        }
                        output.write(buffer, 0, read)
                    }
                }
            }

            Result.success(
                SelectedImageFile_066(
                    file = tempFile,
                    displayName = displayName,
                    mimeType = resolvedMime,
                    sizeBytes = totalWritten
                )
            )
        } catch (e: Exception) {
            tempFile.delete()
            Result.failure(e)
        }
    }
}
