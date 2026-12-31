package com.example.ui.teacher

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.data.local.AudioRecordingEntity
import com.example.data.local.HomeworkEntity
import com.example.data.local.RiyaazRoutineEntity
import com.example.data.local.StudentProfileEntity
import com.example.ui.components.StatusBadge
import com.example.ui.components.localizedCompositionType
import com.example.ui.student.BandishComposition
import com.example.ui.theme.NaadTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Copies a user-picked image/media URI into app-internal storage so it remains readable
 * across app restarts without requiring any broad storage permissions.
 */
internal suspend fun copyUriToInternalFile(
    context: Context,
    sourceUri: Uri,
    subfolder: String = "content_photos",
    defaultExt: String = "jpg"
): String? = withContext(Dispatchers.IO) {
    runCatching {
        val dir = File(context.filesDir, subfolder).apply { mkdirs() }
        val mime = context.contentResolver.getType(sourceUri)
        val ext = mime?.let { MimeTypeMap.getSingleton().getExtensionFromMimeType(it) }
            ?.takeIf { it.isNotBlank() }
            ?: defaultExt
        val destFile = File(dir, "naad_${System.currentTimeMillis()}.$ext")
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            FileOutputStream(destFile).use { output ->
                input.copyTo(output)
            }
        } ?: return@withContext null
        destFile.absolutePath
    }.getOrNull()
}

@Composable
internal fun rememberLocalPhotoBitmap(
    pathOrUri: String?,
    maxDimensionPx: Int = 1024
): State<ImageBitmap?> {
    val context = LocalContext.current
    return produceState<ImageBitmap?>(initialValue = null, pathOrUri, maxDimensionPx) {
        value = if (pathOrUri.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                decodeSampledBitmap(context, pathOrUri, maxDimensionPx)?.asImageBitmap()
            }
        }
    }
}

private fun decodeSampledBitmap(
    context: Context,
    pathOrUri: String,
    maxDimensionPx: Int
): android.graphics.Bitmap? = runCatching {
    val trimmed = pathOrUri.trim()
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    if (trimmed.startsWith("content://") || trimmed.startsWith("file://")) {
        val uri = Uri.parse(trimmed)
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    } else {
        val file = File(trimmed)
        if (!file.exists()) return@runCatching null
        BitmapFactory.decodeFile(file.absolutePath, bounds)
    }

    var sampleSize = 1
    val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
    if (maxSide > maxDimensionPx && maxDimensionPx > 0) {
        while (maxSide / sampleSize > maxDimensionPx) {
            sampleSize *= 2
        }
    }

    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    if (trimmed.startsWith("content://") || trimmed.startsWith("file://")) {
        val uri = Uri.parse(trimmed)
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
    } else {
        BitmapFactory.decodeFile(File(trimmed).absolutePath, decodeOpts)
    }
}.getOrNull()

@Composable
internal fun ContentPhotoThumbnail(
    photoUri: String,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val bitmap by rememberLocalPhotoBitmap(photoUri, maxDimensionPx = 256)
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ext.tint,
        border = BorderStroke(1.dp, ext.hairline),
        modifier = modifier.size(size)
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = "Attached notation or reference photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Image,
                    contentDescription = null,
                    tint = ext.secondaryInk,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
internal fun ContentPhotoPreviewBanner(
    photoUri: String,
    isMr: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val bitmap by rememberLocalPhotoBitmap(photoUri, maxDimensionPx = 1280)
    val bmp = bitmap ?: return
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ext.tint,
        border = BorderStroke(1.dp, ext.hairline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Image(
                bitmap = bmp,
                contentDescription = if (isMr) "जोडलेला फोटो" else "Reference photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
            )
        }
    }
}

@Composable
internal fun ContentPhotoPickerCard(
    photoUri: String,
    isMr: Boolean,
    onPhotoSelected: (String) -> Unit,
    onRemovePhoto: () -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "content_photo"
) {
    val ext = NaadTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bitmap by rememberLocalPhotoBitmap(photoUri, maxDimensionPx = 720)

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val savedPath = copyUriToInternalFile(context, uri)
                if (!savedPath.isNullOrBlank()) {
                    onPhotoSelected(savedPath)
                }
            }
        }
    }

    val launchPicker = {
        photoPicker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ext.tint,
        border = BorderStroke(
            width = 1.dp,
            color = if (photoUri.isNotBlank()) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else ext.hairline
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        if (photoUri.isBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = launchPicker)
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("${testTagPrefix}_pick_btn"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AddPhotoAlternate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isMr) "फोटो जोडा (ऐच्छिक)" else "Add Photo (Optional)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = ext.ink
                    )
                    Text(
                        text = if (isMr) "हस्तलिखित स्वरलिपी, नोट्स किंवा चित्र निवडा" else "Attach handwritten notation, sheet, or reference image",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.secondaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val bmp = bitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = if (isMr) "निवडलेला फोटो" else "Selected photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = launchPicker,
                        border = BorderStroke(1.dp, ext.hairline),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("${testTagPrefix}_change_btn")
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isMr) "फोटो बदला" else "Change Photo")
                    }
                    IconButton(
                        onClick = onRemovePhoto,
                        modifier = Modifier.testTag("${testTagPrefix}_remove_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = if (isMr) "फोटो काढा" else "Remove photo",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

internal fun buildWhatsAppNotationMessage(
    title: String,
    raagName: String,
    formLabel: String,
    taal: String,
    laya: String,
    lyrics: String,
    composition: BandishComposition?,
    studentName: String?,
    isMr: Boolean
): String = buildString {
    if (isMr) {
        append("*नाद संगीत — $formLabel*\n")
        if (!studentName.isNullOrBlank()) append("नमस्ते $studentName,\n")
        append("\n*$title*\n")
        if (raagName.isNotBlank()) append("राग: $raagName\n")
        if (taal.isNotBlank() || laya.isNotBlank()) {
            append(
                listOfNotNull(
                    taal.takeIf { it.isNotBlank() }?.let { "ताल: $it" },
                    laya.takeIf { it.isNotBlank() }?.let { "लय: $it" }
                ).joinToString(" · ")
            )
            append("\n")
        }
    } else {
        append("*Naad Music — $formLabel*\n")
        if (!studentName.isNullOrBlank()) append("Namaste $studentName,\n")
        append("\n*$title*\n")
        if (raagName.isNotBlank()) append("Raag: $raagName\n")
        if (taal.isNotBlank() || laya.isNotBlank()) {
            append(
                listOfNotNull(
                    taal.takeIf { it.isNotBlank() }?.let { "Taal: $it" },
                    laya.takeIf { it.isNotBlank() }?.let { "Laya: $it" }
                ).joinToString(" · ")
            )
            append("\n")
        }
    }

    if (lyrics.isNotBlank()) {
        append(if (isMr) "\n*बोल:*\n${lyrics.trim()}\n" else "\n*Lyrics:*\n${lyrics.trim()}\n")
    }

    val sections = composition?.sections.orEmpty()
    if (sections.isNotEmpty()) {
        append(if (isMr) "\n*स्वरलिपी:*\n" else "\n*Notation:*\n")
        sections.forEach { sec ->
            val secTitle = if (isMr) sec.labelMr.ifBlank { sec.labelEn } else sec.labelEn
            append("[$secTitle]\n")
            sec.avartans.forEach { av ->
                val vibStr = av.vibhags.joinToString(" | ") { vib ->
                    vib.joinToString(" ") { cell ->
                        cell.notes.joinToString("") { sw ->
                            if (isMr) sw.glyphMr else sw.glyphEn
                        }
                    }
                }
                if (vibStr.isNotBlank()) append("$vibStr\n")
            }
        }
    }
    append(if (isMr) "\nसराव करून कळवा." else "\nPlease practice this and share your update.")
}.trim()

internal fun buildWhatsAppRecordingMessage(
    recording: AudioRecordingEntity,
    studentName: String?,
    isMr: Boolean
): String = buildString {
    val compLabel = recording.compositionType.takeIf { it.isNotBlank() }
        ?.let { localizedCompositionType(it, isMr) }
    if (isMr) {
        append("*नाद संगीत — सराव ऑडिओ*\n")
        if (!studentName.isNullOrBlank()) append("नमस्ते $studentName,\n")
        append("\n*शीर्षक:* ${recording.title}\n")
        if (recording.raagTag.isNotBlank()) append("राग: ${recording.raagTag}\n")
        if (!compLabel.isNullOrBlank()) append("प्रकार: $compLabel\n")
        append("\nकृपया हा नमुना ऐकून सराव करा.")
    } else {
        append("*Naad Music — Practice Composition*\n")
        if (!studentName.isNullOrBlank()) append("Namaste $studentName,\n")
        append("\n*Title:* ${recording.title}\n")
        if (recording.raagTag.isNotBlank()) append("Raag: ${recording.raagTag}\n")
        if (!compLabel.isNullOrBlank()) append("Form: $compLabel\n")
        append("\nPlease listen and practice along.")
    }
}.trim()

internal data class ShareMediaAttachment(
    val id: String,
    val label: String,
    val path: String,
    val mimeType: String
)

@Composable
internal fun WhatsAppShareIconButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    IconButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = ext.sageContainer,
            border = BorderStroke(1.dp, ext.sageLogged.copy(alpha = 0.28f)),
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = contentDescription,
                    tint = ext.sageLogged,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

internal fun inferShareMimeType(
    pathOrUri: String,
    fallbackMimeType: String = "*/*",
    resolverMimeType: String? = null
): String {
    if (!resolverMimeType.isNullOrBlank() && resolverMimeType != "application/octet-stream") {
        return resolverMimeType
    }
    val clean = pathOrUri.substringBefore('?').substringBefore('#').lowercase()
    val ext = clean.substringAfterLast('.', missingDelimiterValue = "")
    return when (ext) {
        "m4a", "mp4" -> "audio/mp4"
        "mp3" -> "audio/mpeg"
        "wav" -> "audio/wav"
        "aac" -> "audio/aac"
        "ogg", "opus" -> "audio/ogg"
        "3gp", "3gpp" -> "audio/3gpp"
        "flac" -> "audio/flac"
        "jpg", "jpeg" -> "image/jpeg"
        "png" -> "image/png"
        "webp" -> "image/webp"
        else -> {
            val mapped = if (ext.isNotBlank()) MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) else null
            mapped ?: fallbackMimeType
        }
    }
}

private fun defaultExtensionForMime(mimeType: String): String = when {
    mimeType.contains("mp4") || mimeType.contains("m4a") -> "m4a"
    mimeType.contains("mpeg") -> "mp3"
    mimeType.contains("wav") -> "wav"
    mimeType.contains("aac") -> "aac"
    mimeType.contains("ogg") || mimeType.contains("opus") -> "ogg"
    mimeType.contains("3gpp") -> "3gp"
    mimeType.contains("png") -> "png"
    mimeType.contains("webp") -> "webp"
    mimeType.startsWith("image/") -> "jpg"
    mimeType.startsWith("audio/") -> "m4a"
    else -> "bin"
}

private fun copyExternalUriToShareCache(
    context: Context,
    sourceUri: Uri,
    fallbackMimeType: String
): Pair<File, String>? = runCatching {
    val resolverMime = runCatching { context.contentResolver.getType(sourceUri) }.getOrNull()
    val resolvedMime = inferShareMimeType(sourceUri.toString(), fallbackMimeType, resolverMime)
    val ext = resolverMime?.let { MimeTypeMap.getSingleton().getExtensionFromMimeType(it) }
        ?.takeIf { it.isNotBlank() }
        ?: defaultExtensionForMime(resolvedMime)
    val shareDir = File(context.cacheDir, "whatsapp_share").apply { mkdirs() }
    // Keep cache bounded by clearing stale temporary share files older than 24 hours.
    val cutoffMs = System.currentTimeMillis() - 24L * 60L * 60L * 1000L
    shareDir.listFiles()?.forEach { old ->
        if (old.isFile && old.lastModified() < cutoffMs) runCatching { old.delete() }
    }
    val dest = File(shareDir, "naad_share_${System.currentTimeMillis()}.$ext")
    context.contentResolver.openInputStream(sourceUri)?.use { input ->
        FileOutputStream(dest).use { output -> input.copyTo(output) }
    } ?: return@runCatching null
    if (dest.length() <= 0L) {
        runCatching { dest.delete() }
        return@runCatching null
    }
    dest to resolvedMime
}.getOrNull()

private fun resolveShareableMedia(
    context: Context,
    mediaPath: String,
    fallbackMimeType: String,
    allowExternalCopy: Boolean
): Pair<Uri, String>? {
    val trimmed = mediaPath.trim()
    if (trimmed.isBlank()) return null
    val authority = "${context.packageName}.fileprovider"

    if (trimmed.startsWith("content://")) {
        val parsed = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return null
        if (parsed.authority == authority) {
            val resolverMime = runCatching { context.contentResolver.getType(parsed) }.getOrNull()
            return parsed to inferShareMimeType(trimmed, fallbackMimeType, resolverMime)
        }
        if (allowExternalCopy) {
            val copied = copyExternalUriToShareCache(context, parsed, fallbackMimeType)
            if (copied != null) {
                val (file, mime) = copied
                val uri = runCatching { FileProvider.getUriForFile(context, authority, file) }.getOrNull()
                if (uri != null) return uri to mime
            }
        }
        val resolverMime = runCatching { context.contentResolver.getType(parsed) }.getOrNull()
        return parsed to inferShareMimeType(trimmed, fallbackMimeType, resolverMime)
    }

    val rawPath = if (trimmed.startsWith("file://")) {
        runCatching { Uri.parse(trimmed).path }.getOrNull().orEmpty()
    } else {
        trimmed
    }
    if (rawPath.isBlank()) return null
    val file = File(rawPath)
    if (!file.exists() || !file.canRead()) return null
    val mime = inferShareMimeType(file.name, fallbackMimeType)
    val fpUri = runCatching { FileProvider.getUriForFile(context, authority, file) }.getOrNull()
    if (fpUri != null) return fpUri to mime

    // If the file resides outside FileProvider's configured roots, copy into share cache.
    if (allowExternalCopy) {
        val copied = runCatching {
            val shareDir = File(context.cacheDir, "whatsapp_share").apply { mkdirs() }
            val ext = file.extension.ifBlank { defaultExtensionForMime(mime) }
            val dest = File(shareDir, "naad_share_${System.currentTimeMillis()}.$ext")
            file.inputStream().use { input -> FileOutputStream(dest).use { out -> input.copyTo(out) } }
            FileProvider.getUriForFile(context, authority, dest) to mime
        }.getOrNull()
        if (copied != null) return copied
    }
    return null
}

internal fun buildWhatsAppPracticePlanMessage(
    scopeLabel: String,
    dayName: String,
    routine: RiyaazRoutineEntity,
    studentName: String?,
    isMr: Boolean
): String = buildString {
    if (isMr) {
        append("*नाद संगीत — सराव योजना*\n")
        if (!studentName.isNullOrBlank()) append("नमस्ते $studentName,\n")
        append("\n*$scopeLabel · $dayName*\n")
        append("*${routine.title}*\n")
        append("लक्ष्य वेळ: ${routine.targetMinutes} मिनिटे\n")
        if (routine.focusSummary.isNotBlank()) append("\n*सराव:*\n${routine.focusSummary.trim()}\n")
        if (routine.teacherNote.isNotBlank()) append("\n*गुरु मार्गदर्शन:* ${routine.teacherNote.trim()}\n")
        append("\nसराव करून नाद अ‍ॅपमध्ये नोंदवा.")
    } else {
        append("*Naad Music — Practice Plan*\n")
        if (!studentName.isNullOrBlank()) append("Namaste $studentName,\n")
        append("\n*$scopeLabel · $dayName*\n")
        append("*${routine.title}*\n")
        append("Target: ${routine.targetMinutes} mins\n")
        if (routine.focusSummary.isNotBlank()) append("\n*Focus:*\n${routine.focusSummary.trim()}\n")
        if (routine.teacherNote.isNotBlank()) append("\n*Guru Note:* ${routine.teacherNote.trim()}\n")
        append("\nPlease log your practice in the Naad app.")
    }
}.trim()

internal fun buildWhatsAppWeeklyPlanMessage(
    scopeLabel: String,
    weeklyPlan: List<Pair<Int, RiyaazRoutineEntity?>>,
    studentName: String?,
    isMr: Boolean
): String = buildString {
    val dayNames = if (isMr) {
        listOf("सोम", "मंगळ", "बुध", "गुरु", "शुक्र", "शनि", "रवि")
    } else {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }
    if (isMr) {
        append("*नाद संगीत — साप्ताहिक सराव योजना*\n")
        if (!studentName.isNullOrBlank()) append("नमस्ते $studentName,\n")
        append("*$scopeLabel*\n\n")
    } else {
        append("*Naad Music — Weekly Practice Plan*\n")
        if (!studentName.isNullOrBlank()) append("Namaste $studentName,\n")
        append("*$scopeLabel*\n\n")
    }
    weeklyPlan.forEach { (dayNum, routine) ->
        val day = dayNames.getOrElse(dayNum - 1) { "D$dayNum" }
        if (routine != null) {
            append("*$day (${routine.targetMinutes}m):* ${routine.title}\n")
            if (routine.focusSummary.isNotBlank()) append("  ${routine.focusSummary.trim()}\n")
        } else {
            append(if (isMr) "*$day:* मूळ योजना\n" else "*$day:* Default plan\n")
        }
    }
    append(if (isMr) "\nनियमित सराव करून नाद अ‍ॅपमध्ये नोंदवा." else "\nPlease practice daily and log in the Naad app.")
}.trim()

internal suspend fun launchWhatsAppMediaShareAsync(
    context: Context,
    rawPhone: String,
    message: String,
    mediaPath: String?,
    mediaMimeType: String = "image/*"
): WhatsAppLaunchOutcome {
    val trimmedMedia = mediaPath?.trim().orEmpty()
    val resolved = if (trimmedMedia.isNotBlank()) {
        withContext(Dispatchers.IO) {
            resolveShareableMedia(context, trimmedMedia, mediaMimeType, allowExternalCopy = true)
        }
    } else {
        null
    }
    return dispatchWhatsAppResolvedMediaOrText(context, rawPhone, message, resolved)
}

internal fun launchWhatsAppMediaShare(
    context: Context,
    rawPhone: String,
    message: String,
    mediaPath: String?,
    mediaMimeType: String = "image/*"
): WhatsAppLaunchOutcome {
    val trimmedMedia = mediaPath?.trim().orEmpty()
    val resolved = if (trimmedMedia.isNotBlank()) {
        resolveShareableMedia(context, trimmedMedia, mediaMimeType, allowExternalCopy = false)
    } else {
        null
    }
    return dispatchWhatsAppResolvedMediaOrText(context, rawPhone, message, resolved)
}

private fun dispatchWhatsAppResolvedMediaOrText(
    context: Context,
    rawPhone: String,
    message: String,
    resolved: Pair<Uri, String>?
): WhatsAppLaunchOutcome {
    if (resolved != null) {
        val (shareUri, resolvedMime) = resolved
        val whatsAppPkg = when {
            isPackageInstalled(context, "com.whatsapp") -> "com.whatsapp"
            isPackageInstalled(context, "com.whatsapp.w4b") -> "com.whatsapp.w4b"
            else -> null
        }
        if (whatsAppPkg != null) {
            runCatching {
                context.grantUriPermission(whatsAppPkg, shareUri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val targeted = Intent(Intent.ACTION_SEND).apply {
                type = resolvedMime
                putExtra(Intent.EXTRA_STREAM, shareUri)
                putExtra(Intent.EXTRA_TEXT, message)
                clipData = ClipData.newRawUri("Naad Content", shareUri)
                setPackage(whatsAppPkg)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(targeted) }.isSuccess) {
                return WhatsAppLaunchOutcome.OPENED_WHATSAPP
            }
        }
        val chooser = Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = resolvedMime
                putExtra(Intent.EXTRA_STREAM, shareUri)
                putExtra(Intent.EXTRA_TEXT, message)
                clipData = ClipData.newRawUri("Naad Content", shareUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            },
            "Share Content via WhatsApp"
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(chooser) }.isSuccess) {
            return WhatsAppLaunchOutcome.OPENED_CHOOSER
        }
    }

    return launchWhatsAppShare(context, rawPhone, message)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WhatsAppContentShareDialog(
    contentTitle: String,
    subtitle: String,
    students: List<StudentProfileEntity>,
    mediaPath: String? = null,
    mediaMimeType: String = "image/*",
    mediaLabel: String = "",
    attachments: List<ShareMediaAttachment> = emptyList(),
    isMr: Boolean,
    buildInitialMessage: (studentName: String?) -> String,
    onDismiss: () -> Unit,
    onSharedResult: (String) -> Unit = {}
) {
    val ext = NaadTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    val effectiveAttachments = remember(attachments, mediaPath, mediaMimeType, mediaLabel, isMr) {
        if (attachments.isNotEmpty()) {
            attachments.filter { it.path.isNotBlank() }
        } else if (!mediaPath.isNullOrBlank()) {
            listOf(
                ShareMediaAttachment(
                    id = "primary",
                    label = mediaLabel.ifBlank {
                        if (isMr) "फोटो / ऑडिओ जोडा" else "Attach File"
                    },
                    path = mediaPath,
                    mimeType = mediaMimeType
                )
            )
        } else {
            emptyList()
        }
    }

    var selectedStudentId by remember { mutableStateOf<String?>(students.firstOrNull()?.id) }
    var studentMenuExpanded by remember { mutableStateOf(false) }
    var phoneInput by remember(selectedStudentId) {
        mutableStateOf(selectedStudentId?.let { loadSavedWhatsAppPhone(context, it) }.orEmpty())
    }
    var selectedAttachmentId by remember(effectiveAttachments) {
        mutableStateOf<String?>(effectiveAttachments.firstOrNull()?.id)
    }
    val selectedAttachment = effectiveAttachments.firstOrNull { it.id == selectedAttachmentId }
    val selectedStudent = remember(selectedStudentId, students) {
        students.firstOrNull { it.id == selectedStudentId }
    }
    var editableMessage by remember(selectedStudentId, contentTitle, isMr) {
        mutableStateOf(buildInitialMessage(selectedStudent?.name))
    }
    var copiedFeedback by remember { mutableStateOf(false) }
    var isSending by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.card,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ext.sageContainer,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = null,
                            tint = ext.sageLogged,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = if (isMr) "WhatsApp वर साहित्य पाठवा" else "Share via WhatsApp",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ext.ink
                    )
                    Text(
                        text = subtitle.ifBlank { contentTitle },
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (students.isNotEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ext.tint,
                            border = BorderStroke(1.dp, ext.hairline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { studentMenuExpanded = true }
                                .testTag("wa_content_student_dropdown")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedStudent?.name ?: if (isMr) "सामान्य संदेश (WhatsApp मध्ये निवडा)" else "General Share (Pick in WhatsApp)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ext.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = ext.secondaryInk)
                            }
                        }
                        DropdownMenu(
                            expanded = studentMenuExpanded,
                            onDismissRequest = { studentMenuExpanded = false },
                            modifier = Modifier
                                .background(ext.card)
                                .widthIn(min = 240.dp)
                        ) {
                            students.forEach { stu ->
                                DropdownMenuItem(
                                    text = { Text("${stu.name} (${stu.email})") },
                                    onClick = {
                                        selectedStudentId = stu.id
                                        studentMenuExpanded = false
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text(if (isMr) "सामान्य गट / सर्व" else "General Group / Pick in WhatsApp") },
                                onClick = {
                                    selectedStudentId = null
                                    studentMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                if (effectiveAttachments.size == 1) {
                    val att = effectiveAttachments.first()
                    val isAttached = selectedAttachmentId == att.id
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.sageContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, ext.sageLogged.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                selectedAttachmentId = if (isAttached) null else att.id
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.AttachFile, contentDescription = null, tint = ext.sageLogged, modifier = Modifier.size(18.dp))
                                Text(
                                    text = att.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ext.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Switch(
                                checked = isAttached,
                                onCheckedChange = { checked ->
                                    selectedAttachmentId = if (checked) att.id else null
                                }
                            )
                        }
                    }
                } else if (effectiveAttachments.size > 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isMr) "फाइल जोडा" else "Attachment",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.secondaryInk
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            effectiveAttachments.forEach { att ->
                                FilterChip(
                                    selected = selectedAttachmentId == att.id,
                                    onClick = { selectedAttachmentId = att.id },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.AttachFile,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = { Text(att.label) },
                                    modifier = Modifier.testTag("wa_attach_${att.id}")
                                )
                            }
                            FilterChip(
                                selected = selectedAttachmentId == null,
                                onClick = { selectedAttachmentId = null },
                                label = { Text(if (isMr) "फक्त मजकूर" else "Text only") },
                                modifier = Modifier.testTag("wa_attach_none")
                            )
                        }
                    }
                }

                if (selectedAttachment == null) {
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it.take(20) },
                        label = {
                            Text(if (isMr) "विद्यार्थी WhatsApp नंबर (ऐच्छिक)" else "Student WhatsApp No. (optional)")
                        },
                        placeholder = { Text("+91 98765 43210") },
                        leadingIcon = {
                            Icon(Icons.Filled.Phone, contentDescription = null, tint = ext.secondaryInk, modifier = Modifier.size(18.dp))
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wa_content_phone_input")
                    )
                } else {
                    Text(
                        text = if (isMr) {
                            "फाइलसोबत WhatsApp उघडल्यावर विद्यार्थ्याची चॅट निवडा."
                        } else {
                            "Pick the student chat in WhatsApp when sending media."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.secondaryInk
                    )
                }

                OutlinedTextField(
                    value = editableMessage,
                    onValueChange = { editableMessage = it },
                    label = { Text(if (isMr) "संदेश पूर्वदृश्य" else "Message Preview") },
                    minLines = 5,
                    maxLines = 9,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wa_content_message_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (copiedFeedback) {
                        StatusBadge(
                            label = if (isMr) "कॉपी केले!" else "Copied!",
                            containerColor = ext.sageContainer,
                            contentColor = ext.sageLogged
                        )
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(editableMessage))
                            copiedFeedback = true
                        },
                        border = BorderStroke(1.dp, ext.hairline),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(if (copiedFeedback) Icons.Filled.Check else Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isMr) "मजकूर कॉपी करा" else "Copy Text")
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(if (isMr) "बंद करा" else "Close")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isSending) return@Button
                    isSending = true
                    val stuId = selectedStudentId
                    if (stuId != null && phoneInput.isNotBlank()) {
                        saveWhatsAppPhone(context, stuId, phoneInput)
                    }
                    scope.launch {
                        val outcome = launchWhatsAppMediaShareAsync(
                            context = context,
                            rawPhone = phoneInput,
                            message = editableMessage,
                            mediaPath = selectedAttachment?.path,
                            mediaMimeType = selectedAttachment?.mimeType ?: "text/plain"
                        )
                        val msg = when (outcome) {
                            WhatsAppLaunchOutcome.OPENED_WHATSAPP ->
                                if (isMr) "WhatsApp मध्ये उघडले." else "Opened content in WhatsApp."
                            WhatsAppLaunchOutcome.OPENED_CHOOSER ->
                                if (isMr) "शेअर पर्याय उघडले." else "Opened share options."
                            WhatsAppLaunchOutcome.COPIED_FALLBACK -> {
                                clipboard.setText(AnnotatedString(editableMessage))
                                if (isMr) "WhatsApp आढळले नाही — संदेश कॉपी केला." else "WhatsApp not found — message copied to clipboard."
                            }
                        }
                        isSending = false
                        onSharedResult(msg)
                        onDismiss()
                    }
                },
                enabled = editableMessage.isNotBlank() && !isSending,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("wa_content_send_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isMr) "WhatsApp पाठवा" else "Send via WhatsApp")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MarkSubmittedExternalDialog(
    homework: HomeworkEntity,
    studentName: String,
    isMr: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (channel: String, note: String) -> Unit
) {
    val ext = NaadTheme.colors
    val channels = if (isMr) {
        listOf("WhatsApp", "Email", "प्रत्यक्ष वर्गात", "फोन / ऑडिओ")
    } else {
        listOf("WhatsApp", "Email", "In Person", "Voice Call")
    }
    var selectedChannel by remember { mutableStateOf(channels.first()) }
    var noteDraft by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.card,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ext.sageLogged)
                Column {
                    Text(
                        text = if (isMr) "सादर म्हणून चिन्हांकित करा" else "Mark Homework Submitted",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ext.ink
                    )
                    Text(
                        text = "$studentName · ${homework.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isMr) "विद्यार्थ्याने गृहपाठ कशाद्वारे पाठवला?" else "How did the student submit?",
                    style = MaterialTheme.typography.labelLarge,
                    color = ext.ink
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    channels.forEach { ch ->
                        FilterChip(
                            selected = selectedChannel == ch,
                            onClick = { selectedChannel = ch },
                            label = { Text(ch) },
                            modifier = Modifier.testTag("mark_sub_channel_${ch.lowercase().replace(" ", "_")}")
                        )
                    }
                }
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    label = { Text(if (isMr) "नोंद (ऐच्छिक)" else "Teacher Note (optional)") },
                    placeholder = {
                        Text(if (isMr) "उदा. WhatsApp वर व्हिडिओ/ऑडिओ आला" else "e.g. Received audio clip on WhatsApp")
                    },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mark_sub_note_input")
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(if (isMr) "रद्द करा" else "Cancel")
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedChannel, noteDraft.trim()) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("mark_sub_confirm_btn")
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isMr) "सादर नोंदवा" else "Mark Submitted")
            }
        }
    )
}
