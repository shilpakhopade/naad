package com.example.data.remote

import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

const val GOOGLE_DRIVE_READONLY_SCOPE = "https://www.googleapis.com/auth/drive.readonly"

data class DriveHomeworkFile(
    val id: String,
    val name: String,
    val mimeType: String,
    val modifiedTime: String,
    val sizeBytes: Long,
    val webViewLink: String
) {
    val isAudio: Boolean
        get() = mimeType.startsWith("audio/") ||
            name.endsWith(".m4a", ignoreCase = true) ||
            name.endsWith(".mp3", ignoreCase = true) ||
            name.endsWith(".wav", ignoreCase = true) ||
            name.endsWith(".ogg", ignoreCase = true) ||
            name.endsWith(".opus", ignoreCase = true) ||
            name.endsWith(".aac", ignoreCase = true)

    val isVideo: Boolean
        get() = mimeType.startsWith("video/") ||
            name.endsWith(".mp4", ignoreCase = true) ||
            name.endsWith(".mov", ignoreCase = true)

    val isImage: Boolean
        get() = mimeType.startsWith("image/") ||
            name.endsWith(".jpg", ignoreCase = true) ||
            name.endsWith(".jpeg", ignoreCase = true) ||
            name.endsWith(".png", ignoreCase = true) ||
            name.endsWith(".webp", ignoreCase = true)

    val effectiveWebLink: String
        get() = webViewLink.ifBlank { "https://drive.google.com/file/d/$id/view" }
}

sealed interface DriveAuthOutcome {
    data class Authorized(val accessToken: String) : DriveAuthOutcome
    data class NeedsConsent(val pendingIntent: PendingIntent) : DriveAuthOutcome
    data class Error(val message: String) : DriveAuthOutcome
}

private val FOLDER_URL_REGEX = Regex("""/folders/([a-zA-Z0-9_-]{10,})""")
private val QUERY_ID_REGEX = Regex("""[?&]id=([a-zA-Z0-9_-]{10,})""")
private val RAW_ID_REGEX = Regex("""^[a-zA-Z0-9_-]{10,128}$""")

fun extractGoogleDriveFolderId(rawInput: String): String? {
    val trimmed = rawInput.trim()
    if (trimmed.isBlank()) return null
    FOLDER_URL_REGEX.find(trimmed)?.groupValues?.getOrNull(1)?.let { return it }
    QUERY_ID_REGEX.find(trimmed)?.groupValues?.getOrNull(1)?.let { return it }
    if (RAW_ID_REGEX.matches(trimmed)) return trimmed
    return null
}

fun buildGoogleDriveFolderUrl(folderId: String): String =
    "https://drive.google.com/drive/folders/${folderId.trim()}"

fun formatDriveFileSize(bytes: Long): String = when {
    bytes <= 0L -> ""
    bytes < 1024L -> "$bytes B"
    bytes < 1024L * 1024L -> "${bytes / 1024L} KB"
    else -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
}

fun formatDriveModifiedDate(isoTimestamp: String): String {
    val datePart = isoTimestamp.substringBefore('T').trim()
    return if (datePart.length == 10) datePart else isoTimestamp.trim()
}

fun parseDriveFilesJson(jsonString: String): List<DriveHomeworkFile> {
    if (jsonString.isBlank()) return emptyList()
    val root = JSONObject(jsonString)
    val filesArray = root.optJSONArray("files") ?: return emptyList()
    val result = mutableListOf<DriveHomeworkFile>()
    for (i in 0 until filesArray.length()) {
        val obj = filesArray.optJSONObject(i) ?: continue
        val id = obj.optString("id").trim()
        val name = obj.optString("name").trim()
        val mimeType = obj.optString("mimeType").trim()
        if (id.isBlank() || name.isBlank()) continue
        if (mimeType == "application/vnd.google-apps.folder") continue
        if (obj.optBoolean("trashed", false)) continue
        result.add(
            DriveHomeworkFile(
                id = id,
                name = name,
                mimeType = mimeType,
                modifiedTime = obj.optString("modifiedTime").trim(),
                sizeBytes = obj.optString("size").toLongOrNull() ?: 0L,
                webViewLink = obj.optString("webViewLink").trim()
            )
        )
    }
    return result
}

object GoogleDriveHomeworkService {
    private const val DRIVE_API_BASE = "https://www.googleapis.com/drive/v3/files"
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 30_000
    private const val MAX_DOWNLOAD_BYTES = 40L * 1024L * 1024L // 40 MB safety cap

    suspend fun authorizeReadOnly(context: Context): DriveAuthOutcome {
        return try {
            val request = AuthorizationRequest.builder()
                .setRequestedScopes(listOf(Scope(GOOGLE_DRIVE_READONLY_SCOPE)))
                .build()
            val result = Identity.getAuthorizationClient(context.applicationContext)
                .authorize(request)
                .await()
            val pendingIntent = result.pendingIntent
            val token = result.accessToken
            when {
                result.hasResolution() && pendingIntent != null -> DriveAuthOutcome.NeedsConsent(pendingIntent)
                !token.isNullOrBlank() -> DriveAuthOutcome.Authorized(token)
                else -> DriveAuthOutcome.Error("Google Drive access was not granted.")
            }
        } catch (e: Exception) {
            DriveAuthOutcome.Error(e.message ?: "Unable to connect to Google Drive.")
        }
    }

    fun getAccessTokenFromIntent(context: Context, intent: Intent?): String? {
        if (intent == null) return null
        return try {
            Identity.getAuthorizationClient(context.applicationContext)
                .getAuthorizationResultFromIntent(intent)
                .accessToken
                ?.takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchFolderName(accessToken: String, folderId: String): Result<String> =
        withContext(Dispatchers.IO) {
            val cleanId = folderId.trim()
            if (cleanId.isBlank()) {
                return@withContext Result.failure(IllegalArgumentException("Drive folder ID is empty."))
            }
            val encodedId = URLEncoder.encode(cleanId, "UTF-8")
            val urlStr = "$DRIVE_API_BASE/$encodedId?fields=id,name,mimeType&supportsAllDrives=true"
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Authorization", "Bearer $accessToken")
                setRequestProperty("Accept", "application/json")
            }
            try {
                val code = conn.responseCode
                if (code !in 200..299) {
                    val err = readErrorMessage(conn, code)
                    return@withContext Result.failure(DriveApiException(code, err))
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val name = JSONObject(body).optString("name").trim()
                Result.success(name.ifBlank { cleanId })
            } catch (e: Exception) {
                Result.failure(e)
            } finally {
                conn.disconnect()
            }
        }

    suspend fun listFolderFiles(
        accessToken: String,
        folderId: String,
        pageSize: Int = 30
    ): Result<List<DriveHomeworkFile>> = withContext(Dispatchers.IO) {
        val cleanId = folderId.trim()
        if (cleanId.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Drive folder ID is empty."))
        }
        val query = "'$cleanId' in parents and trashed = false"
        val encodedQuery = URLEncoder.encode(query, "UTF-8")
        val fields = URLEncoder.encode(
            "files(id,name,mimeType,modifiedTime,size,webViewLink,trashed)",
            "UTF-8"
        )
        val urlStr = "$DRIVE_API_BASE?q=$encodedQuery&fields=$fields&orderBy=modifiedTime%20desc" +
            "&pageSize=$pageSize&supportsAllDrives=true&includeItemsFromAllDrives=true"
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Authorization", "Bearer $accessToken")
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = readErrorMessage(conn, code)
                return@withContext Result.failure(DriveApiException(code, err))
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            Result.success(parseDriveFilesJson(body))
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            conn.disconnect()
        }
    }

    suspend fun downloadFileToCache(
        context: Context,
        accessToken: String,
        file: DriveHomeworkFile
    ): Result<File> = withContext(Dispatchers.IO) {
        if (file.sizeBytes > MAX_DOWNLOAD_BYTES) {
            return@withContext Result.failure(
                IllegalStateException("File is too large to download offline (>40 MB). Open it in Drive instead.")
            )
        }
        val dir = File(context.applicationContext.filesDir, "drive_homework").apply {
            if (!exists()) mkdirs()
        }
        val safeName = file.name.replace(Regex("""[^a-zA-Z0-9._-]"""), "_").take(80).ifBlank { "submission" }
        val target = File(dir, "${file.id.take(12)}_$safeName")
        if (target.exists() && target.length() > 0L) {
            return@withContext Result.success(target)
        }
        val encodedId = URLEncoder.encode(file.id, "UTF-8")
        val urlStr = "$DRIVE_API_BASE/$encodedId?alt=media&supportsAllDrives=true"
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Authorization", "Bearer $accessToken")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                val err = readErrorMessage(conn, code)
                return@withContext Result.failure(DriveApiException(code, err))
            }
            val tempFile = File(dir, "${target.name}.tmp")
            conn.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var total = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_DOWNLOAD_BYTES) {
                            tempFile.delete()
                            return@withContext Result.failure(
                                IllegalStateException("File exceeds 40 MB limit. Open it in Drive instead.")
                            )
                        }
                        output.write(buffer, 0, read)
                    }
                }
            }
            if (target.exists()) target.delete()
            if (!tempFile.renameTo(target)) {
                tempFile.copyTo(target, overwrite = true)
                tempFile.delete()
            }
            Result.success(target)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            conn.disconnect()
        }
    }

    fun openExternalUrl(context: Context, url: String): Boolean {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    private fun readErrorMessage(conn: HttpURLConnection, code: Int): String {
        val raw = runCatching {
            conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
        }.getOrDefault("")
        val apiMessage = runCatching {
            if (raw.isNotBlank()) JSONObject(raw).optJSONObject("error")?.optString("message").orEmpty()
            else ""
        }.getOrDefault("")
        return when (code) {
            401 -> "Google Drive authorization expired. Please reconnect."
            403 -> apiMessage.ifBlank { "No permission to read this folder. Share it with your teacher Google account." }
            404 -> "Folder not found. Check the Drive folder link or sharing access."
            else -> apiMessage.ifBlank { "Google Drive error ($code)." }
        }
    }
}

class DriveApiException(val statusCode: Int, message: String) : Exception(message)
