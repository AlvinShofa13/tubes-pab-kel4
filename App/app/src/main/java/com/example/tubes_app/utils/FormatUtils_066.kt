package com.example.tubes_app.utils

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import com.example.tubes_app.BuildConfig
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.zip.ZipFile

data class SelectedImageFile_066(
    val file: File,
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long
)

data class SelectedDocumentFile_066(
    val file: File,
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val pageCount: Int? = null
)

object FormatUtils_066 {

    private const val MAX_IMAGE_BYTES_066 = 5L * 1024L * 1024L
    private const val MAX_DOC_BYTES_066 = 10L * 1024L * 1024L
    private val ALLOWED_IMAGE_MIMES_066 = setOf("image/jpeg", "image/jpg", "image/png")
    private val ALLOWED_DOC_EXTS_066 = setOf(".pdf", ".doc", ".docx", ".jpg", ".jpeg", ".png")
    private val DOC_MARKER_REGEX_066 = Regex("\\n?\\[File Dokumen:\\s*/uploads/dokumen/[^\\]]+\\]", RegexOption.IGNORE_CASE)
    private val ID_LOCALE_066: Locale = Locale.forLanguageTag("id-ID")

    fun formatRupiah_066(amount: Int): String {
        val formatter = NumberFormat.getNumberInstance(ID_LOCALE_066)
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
        val outFormat = SimpleDateFormat("dd MMM yyyy", ID_LOCALE_066)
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

    fun cleanPrintServiceName_066(rawName: String): String {
        return rawName
            .replace(Regex("\\b(A3|A4|A5|F4|Folio)\\b", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s{2,}"), " ")
            .trim()
            .ifBlank { rawName }
    }

    fun stripDocMarkerFromCatatan_066(catatan: String?): String {
        if (catatan.isNullOrBlank()) return ""
        return catatan.replace(DOC_MARKER_REGEX_066, "").trim()
    }

    fun extractFileNameFromPath_066(path: String?): String {
        if (path.isNullOrBlank()) return "-"
        return path.substringAfterLast('/')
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
        val (displayName, reportedSize) = queryUriMeta_066(context, uri, "lampiran_${System.currentTimeMillis()}.jpg")

        val lowerName = displayName.lowercase(Locale.US)
        val resolvedMime = when {
            rawMime in ALLOWED_IMAGE_MIMES_066 -> rawMime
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
        return copyStreamToCache_066(context, uri, displayName, ext, MAX_IMAGE_BYTES_066).map { (file, size) ->
            SelectedImageFile_066(
                file = file,
                displayName = displayName,
                mimeType = resolvedMime,
                sizeBytes = size
            )
        }
    }

    fun prepareDocumentFromUri_066(context: Context, uri: Uri): Result<SelectedDocumentFile_066> {
        val contentResolver = context.contentResolver
        val rawMime = contentResolver.getType(uri)?.lowercase(Locale.US) ?: ""
        val (displayName, reportedSize) = queryUriMeta_066(context, uri, "dokumen_${System.currentTimeMillis()}.pdf")

        val lowerName = displayName.lowercase(Locale.US)
        val ext = when {
            lowerName.endsWith(".pdf") || rawMime == "application/pdf" -> ".pdf"
            lowerName.endsWith(".docx") || rawMime.contains("wordprocessingml") -> ".docx"
            lowerName.endsWith(".doc") || rawMime == "application/msword" -> ".doc"
            lowerName.endsWith(".png") || rawMime == "image/png" -> ".png"
            lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || rawMime == "image/jpeg" -> ".jpg"
            else -> ""
        }

        if (ext !in ALLOWED_DOC_EXTS_066) {
            return Result.failure(
                IllegalArgumentException("Format dokumen tidak didukung. Pilih PDF, DOC, DOCX, JPG, atau PNG.")
            )
        }

        if (reportedSize > MAX_DOC_BYTES_066) {
            return Result.failure(
                IllegalArgumentException("Ukuran file dokumen melebihi batas maksimal 10 MB.")
            )
        }

        val resolvedMime = when (ext) {
            ".pdf" -> "application/pdf"
            ".docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            ".doc" -> "application/msword"
            ".png" -> "image/png"
            else -> "image/jpeg"
        }

        return copyStreamToCache_066(context, uri, displayName, ext, MAX_DOC_BYTES_066).map { (file, size) ->
            val detectedPages = detectDocumentPageCount_066(file, ext)
            SelectedDocumentFile_066(
                file = file,
                displayName = displayName,
                mimeType = resolvedMime,
                sizeBytes = size,
                pageCount = detectedPages
            )
        }
    }

    fun detectDocumentPageCount_066(file: File, ext: String): Int? {
        return when (ext.lowercase(Locale.US)) {
            ".pdf" -> runCatching {
                ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        renderer.pageCount.takeIf { it > 0 }
                    }
                }
            }.getOrNull()

            ".jpg", ".jpeg", ".png" -> 1

            ".docx" -> runCatching {
                ZipFile(file).use { zip ->
                    val entry = zip.getEntry("docProps/app.xml") ?: return@use null
                    val xml = zip.getInputStream(entry).bufferedReader().use { it.readText() }
                    val match = Regex("<Pages>(\\d+)</Pages>", RegexOption.IGNORE_CASE).find(xml)
                    match?.groupValues?.getOrNull(1)?.toIntOrNull()?.takeIf { it > 0 }
                }
            }.getOrNull()

            else -> null
        }
    }

    private fun queryUriMeta_066(context: Context, uri: Uri, fallbackName: String): Pair<String, Long> {
        var displayName = fallbackName
        var reportedSize = -1L
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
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
        return displayName to reportedSize
    }

    private fun copyStreamToCache_066(
        context: Context,
        uri: Uri,
        displayName: String,
        ext: String,
        maxBytes: Long
    ): Result<Pair<File, Long>> {
        val safeBase = displayName.substringBeforeLast('.').replace(Regex("[^a-zA-Z0-9_-]"), "_")
            .take(32).ifBlank { "file" }
        val tempFile = File(context.cacheDir, "${safeBase}_${System.currentTimeMillis()}$ext")

        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return Result.failure(IllegalStateException("Tidak dapat membaca berkas."))

            var totalWritten = 0L
            inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        totalWritten += read
                        if (totalWritten > maxBytes) {
                            tempFile.delete()
                            val maxMb = maxBytes / (1024L * 1024L)
                            return Result.failure(
                                IllegalArgumentException("Ukuran berkas melebihi batas maksimal $maxMb MB.")
                            )
                        }
                        output.write(buffer, 0, read)
                    }
                }
            }
            Result.success(tempFile to totalWritten)
        } catch (e: Exception) {
            tempFile.delete()
            Result.failure(e)
        }
    }
}
