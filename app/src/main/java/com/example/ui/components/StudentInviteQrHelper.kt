package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.teacher.WhatsAppLaunchOutcome
import com.example.ui.teacher.launchWhatsAppMediaShare
import com.example.ui.theme.NaadTheme
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.GlobalHistogramBinarizer
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

data class StudentInviteData(
    val teacherEmail: String,
    val teacherName: String = "",
    val defaultLevel: Int = 1
)

private val SIMPLE_EMAIL_REGEX = Regex("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$")

fun buildStudentInvitePayload(
    teacherEmail: String,
    teacherName: String = "",
    defaultLevel: Int = 1
): String {
    val cleanEmail = teacherEmail.trim().lowercase()
    val cleanName = teacherName.trim().take(60)
    val safeLevel = defaultLevel.coerceIn(1, 7)
    val utf8 = StandardCharsets.UTF_8.name()
    val encEmail = URLEncoder.encode(cleanEmail, utf8)
    val encName = URLEncoder.encode(cleanName, utf8)
    return "naad://join?teacher=$encEmail&name=$encName&level=$safeLevel"
}

fun parseStudentInvitePayload(rawInput: String): StudentInviteData? {
    val trimmed = rawInput.trim()
    if (trimmed.isBlank()) return null

    // 1. Plain email fallback
    if (SIMPLE_EMAIL_REGEX.matches(trimmed)) {
        return StudentInviteData(
            teacherEmail = trimmed.lowercase(),
            teacherName = "",
            defaultLevel = 1
        )
    }

    // 2. JSON payload fallback
    if (trimmed.startsWith("{")) {
        runCatching {
            val obj = JSONObject(trimmed)
            val email = obj.optString("teacherEmail").ifBlank { obj.optString("teacher") }.trim()
            if (SIMPLE_EMAIL_REGEX.matches(email)) {
                return StudentInviteData(
                    teacherEmail = email.lowercase(),
                    teacherName = obj.optString("teacherName").ifBlank { obj.optString("name") }.trim(),
                    defaultLevel = obj.optInt("level", 1).coerceIn(1, 7)
                )
            }
        }
    }

    // 3. URI (naad://join?... or https://.../join?...) or query-bearing line inside pasted WhatsApp text
    val uriCandidate = Regex("(?:naad://|https?://)\\S+").find(trimmed)?.value ?: trimmed
    runCatching {
        val uri = URI(uriCandidate)
        val query = uri.rawQuery ?: return@runCatching null
        val utf8 = StandardCharsets.UTF_8.name()
        val params = query.split("&")
            .mapNotNull { part ->
                val eq = part.indexOf('=')
                if (eq <= 0) null else {
                    val key = URLDecoder.decode(part.substring(0, eq), utf8)
                    val value = URLDecoder.decode(part.substring(eq + 1), utf8)
                    key to value
                }
            }.toMap()
        val teacherEmail = params["teacher"]?.trim().orEmpty()
        if (SIMPLE_EMAIL_REGEX.matches(teacherEmail)) {
            val name = params["name"]?.trim().orEmpty()
            val level = params["level"]?.toIntOrNull()?.coerceIn(1, 7) ?: 1
            return StudentInviteData(
                teacherEmail = teacherEmail.lowercase(),
                teacherName = name,
                defaultLevel = level
            )
        }
    }

    // 4. Email embedded inside pasted multi-line WhatsApp message
    val embeddedEmail = Regex("[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}").find(trimmed)?.value
    if (embeddedEmail != null && SIMPLE_EMAIL_REGEX.matches(embeddedEmail)) {
        return StudentInviteData(teacherEmail = embeddedEmail.lowercase(), defaultLevel = 1)
    }

    return null
}

fun buildStudentInviteWhatsAppMessage(
    teacherName: String,
    teacherEmail: String,
    levelOrder: Int,
    inviteLink: String,
    isMr: Boolean
): String {
    val guruDisplay = teacherName.ifBlank { teacherEmail }
    return if (isMr) {
        """
        *नाद संगीत — वर्गात सामील होण्याचे आमंत्रण*
        गुरु: $guruDisplay ($teacherEmail)
        सुरुवातीचा स्तर: स्तर $levelOrder

        सामील होण्यासाठी:
        १. सोबतचा QR कोड नाद अॅपमध्ये स्कॅन किंवा अपलोड करा (Profile → Join via Guru QR Code)
        २. किंवा ही लिंक / कोड वापरा:
        $inviteLink
        """.trimIndent()
    } else {
        """
        *Naad Music — Class Invitation*
        Guru: $guruDisplay ($teacherEmail)
        Starting Level: Level $levelOrder

        To join:
        1. Scan or upload the attached QR code in the Naad app (Profile → Join via Guru QR Code)
        2. Or paste this invite link in the app:
        $inviteLink
        """.trimIndent()
    }
}

fun generateQrBitmap(payload: String, sizePx: Int = 640): Bitmap? = runCatching {
    val hints = mapOf(
        EncodeHintType.CHARACTER_SET to "UTF-8",
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
        EncodeHintType.MARGIN to 2
    )
    val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
    val width = matrix.width
    val height = matrix.height
    val pixels = IntArray(width * height)
    val fgColor = Color.rgb(30, 19, 43)
    val bgColor = Color.WHITE
    for (y in 0 until height) {
        val rowOffset = y * width
        for (x in 0 until width) {
            pixels[rowOffset + x] = if (matrix[x, y]) fgColor else bgColor
        }
    }
    Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
        setPixels(pixels, 0, width, 0, 0, width, height)
    }
}.getOrNull()

suspend fun saveInviteQrCardPng(
    context: Context,
    payload: String,
    teacherName: String,
    teacherEmail: String,
    levelOrder: Int,
    isMr: Boolean
): String? = withContext(Dispatchers.IO) {
    runCatching {
        val qrBmp = generateQrBitmap(payload, 560) ?: return@withContext null
        val cardWidth = 840
        val cardHeight = 1040
        val card = Bitmap.createBitmap(cardWidth, cardHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(card)
        canvas.drawColor(Color.rgb(255, 251, 245))

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = Color.rgb(212, 175, 55)
        }
        canvas.drawRoundRect(RectF(20f, 20f, cardWidth - 20f, cardHeight - 20f), 36f, 36f, borderPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(45, 24, 66)
            textSize = 42f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(92, 74, 112)
            textSize = 30f
            textAlign = Paint.Align.CENTER
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(110, 96, 126)
            textSize = 25f
            textAlign = Paint.Align.CENTER
        }

        val cx = cardWidth / 2f
        canvas.drawText(
            if (isMr) "नाद संगीत — वर्गात सामील व्हा" else "Naad Music — Join Class",
            cx,
            105f,
            titlePaint
        )
        val guruDisplay = teacherName.ifBlank { "Naad Guru" }
        canvas.drawText(guruDisplay, cx, 162f, subtitlePaint)
        canvas.drawText(
            if (isMr) "$teacherEmail · स्तर $levelOrder" else "$teacherEmail · Level $levelOrder",
            cx,
            208f,
            footerPaint
        )

        val qrBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.WHITE
        }
        val qrLeft = (cardWidth - qrBmp.width) / 2f
        val qrTop = 256f
        canvas.drawRoundRect(
            RectF(qrLeft - 24f, qrTop - 24f, qrLeft + qrBmp.width + 24f, qrTop + qrBmp.height + 24f),
            24f,
            24f,
            qrBoxPaint
        )
        canvas.drawBitmap(qrBmp, qrLeft, qrTop, null)

        canvas.drawText(
            if (isMr) "नाद अॅपमध्ये हा QR कोड स्कॅन किंवा अपलोड करा" else "Scan or upload this QR code inside the Naad app",
            cx,
            920f,
            subtitlePaint
        )
        canvas.drawText(
            if (isMr) "Profile → Join via Guru QR Code" else "Profile → Join via Guru QR Code",
            cx,
            966f,
            footerPaint
        )

        val dir = File(context.cacheDir, "share_qr").apply { mkdirs() }
        val outFile = File(dir, "naad_join_qr.png")
        FileOutputStream(outFile).use { out ->
            card.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        qrBmp.recycle()
        card.recycle()
        outFile.absolutePath
    }.getOrNull()
}

fun decodeQrFromBitmap(rawBitmap: Bitmap): String? {
    val prepared = prepareDecodeBitmap(rawBitmap)
    return try {
        decodePixelsWithZxing(prepared)
    } finally {
        if (prepared !== rawBitmap) prepared.recycle()
    }
}

private fun prepareDecodeBitmap(source: Bitmap): Bitmap {
    var bmp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && source.config == Bitmap.Config.HARDWARE) {
        source.copy(Bitmap.Config.ARGB_8888, false)
    } else if (source.config != Bitmap.Config.ARGB_8888) {
        source.copy(Bitmap.Config.ARGB_8888, false)
    } else {
        source
    }
    val maxSide = maxOf(bmp.width, bmp.height)
    if (maxSide > 1200) {
        val scale = 1200f / maxSide.toFloat()
        val scaled = Bitmap.createScaledBitmap(
            bmp,
            (bmp.width * scale).toInt().coerceAtLeast(1),
            (bmp.height * scale).toInt().coerceAtLeast(1),
            true
        )
        if (bmp !== source) bmp.recycle()
        bmp = scaled
    }
    return bmp
}

private fun decodePixelsWithZxing(bitmap: Bitmap): String? {
    val width = bitmap.width
    val height = bitmap.height
    val pixels = IntArray(width * height)
    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
    val source = RGBLuminanceSource(width, height, pixels)
    val hints = mapOf(
        DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
        DecodeHintType.TRY_HARDER to true
    )
    val reader = MultiFormatReader().apply { setHints(hints) }
    val candidates = listOf(
        BinaryBitmap(HybridBinarizer(source)),
        BinaryBitmap(GlobalHistogramBinarizer(source)),
        BinaryBitmap(HybridBinarizer(source.invert()))
    )
    for (candidate in candidates) {
        val text = runCatching { reader.decodeWithState(candidate).text }.getOrNull()
        reader.reset()
        if (!text.isNullOrBlank()) return text
    }
    return null
}

private fun decodeQrFromImageProxy(imageProxy: ImageProxy): String? = runCatching {
    val plane = imageProxy.planes.firstOrNull() ?: return@runCatching null
    val width = imageProxy.width
    val height = imageProxy.height
    val rowStride = plane.rowStride
    val pixelStride = plane.pixelStride
    val buffer = plane.buffer
    buffer.rewind()
    val data = if (rowStride == width && pixelStride == 1) {
        ByteArray(buffer.remaining()).also { buffer.get(it) }
    } else {
        val rowBuffer = ByteArray(rowStride)
        ByteArray(width * height).also { out ->
            for (y in 0 until height) {
                val toRead = minOf(rowStride, buffer.remaining())
                if (toRead <= 0) break
                buffer.get(rowBuffer, 0, toRead)
                val outRowOffset = y * width
                for (x in 0 until width) {
                    val idx = x * pixelStride
                    if (idx < toRead) {
                        out[outRowOffset + x] = rowBuffer[idx]
                    }
                }
            }
        }
    }
    val source = PlanarYUVLuminanceSource(data, width, height, 0, 0, width, height, false)
    val reader = MultiFormatReader().apply {
        setHints(
            mapOf(
                DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
                DecodeHintType.TRY_HARDER to true
            )
        )
    }
    val text = runCatching { reader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text }.getOrNull()
    reader.reset()
    text
}.getOrNull()

@Composable
fun InviteStudentQrDialog(
    teacherEmail: String,
    teacherName: String,
    isMr: Boolean,
    onDismiss: () -> Unit,
    onSharedResult: (String) -> Unit = {}
) {
    val ext = NaadTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var defaultLevel by remember { mutableIntStateOf(1) }
    var phoneInput by remember { mutableStateOf("") }
    var copiedFeedback by remember { mutableStateOf(false) }
    var isSharing by remember { mutableStateOf(false) }

    val cleanTeacherEmail = teacherEmail.ifBlank { "naadaguru@gmail.com" }
    val cleanTeacherName = teacherName.ifBlank { "Naad Guru" }
    val payload = remember(cleanTeacherEmail, cleanTeacherName, defaultLevel) {
        buildStudentInvitePayload(cleanTeacherEmail, cleanTeacherName, defaultLevel)
    }
    val qrBitmap = remember(payload) { generateQrBitmap(payload, 560) }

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
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.QrCode2,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = if (isMr) "विद्यार्थ्याला QR कोडने जोडा" else "Invite Student via QR",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ext.ink
                    )
                    Text(
                        text = "$cleanTeacherName · $cleanTeacherEmail",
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isMr) "सुरुवातीचा ABGMV स्तर निवडा" else "Starting ABGMV Level",
                    style = MaterialTheme.typography.labelLarge,
                    color = ext.ink,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (1..7).forEach { lvl ->
                        FilterChip(
                            selected = defaultLevel == lvl,
                            onClick = { defaultLevel = lvl },
                            label = { Text(if (isMr) "स्तर $lvl" else "L$lvl") },
                            modifier = Modifier.testTag("invite_qr_level_$lvl")
                        )
                    }
                }

                if (qrBitmap != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = androidx.compose.ui.graphics.Color.White,
                        border = BorderStroke(1.dp, ext.hairline),
                        shadowElevation = 2.dp
                    ) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = if (isMr) "विद्यार्थी आमंत्रण QR कोड" else "Student invite QR code",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(210.dp)
                                .padding(12.dp)
                                .testTag("invite_qr_bitmap")
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ext.tint,
                    border = BorderStroke(1.dp, ext.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = payload,
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.secondaryInk,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(payload))
                                copiedFeedback = true
                            },
                            modifier = Modifier.testTag("invite_qr_copy_btn")
                        ) {
                            Icon(
                                imageVector = if (copiedFeedback) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                contentDescription = if (isMr) "लिंक कॉपी करा" else "Copy invite link",
                                tint = if (copiedFeedback) ext.sageLogged else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it.take(20) },
                    label = {
                        Text(if (isMr) "WhatsApp नंबर (ऐच्छिक)" else "Student WhatsApp No. (optional)")
                    },
                    placeholder = { Text("+91 98765 43210") },
                    leadingIcon = {
                        Icon(Icons.Filled.Phone, contentDescription = null, tint = ext.secondaryInk, modifier = Modifier.size(18.dp))
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("invite_qr_phone_input")
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(if (isMr) "बंद करा" else "Close")
            }
        },
        confirmButton = {
            Button(
                enabled = !isSharing,
                onClick = {
                    isSharing = true
                    scope.launch {
                        val pngPath = saveInviteQrCardPng(
                            context = context,
                            payload = payload,
                            teacherName = cleanTeacherName,
                            teacherEmail = cleanTeacherEmail,
                            levelOrder = defaultLevel,
                            isMr = isMr
                        )
                        val message = buildStudentInviteWhatsAppMessage(
                            teacherName = cleanTeacherName,
                            teacherEmail = cleanTeacherEmail,
                            levelOrder = defaultLevel,
                            inviteLink = payload,
                            isMr = isMr
                        )
                        val outcome = launchWhatsAppMediaShare(
                            context = context,
                            rawPhone = phoneInput,
                            message = message,
                            mediaPath = pngPath,
                            mediaMimeType = "image/png"
                        )
                        val banner = when (outcome) {
                            WhatsAppLaunchOutcome.OPENED_WHATSAPP ->
                                if (isMr) "QR कोड WhatsApp मध्ये उघडला." else "Opened QR invite in WhatsApp."
                            WhatsAppLaunchOutcome.OPENED_CHOOSER ->
                                if (isMr) "QR कोड शेअर पर्याय उघडले." else "Opened QR share options."
                            WhatsAppLaunchOutcome.COPIED_FALLBACK -> {
                                clipboard.setText(AnnotatedString(message))
                                if (isMr) "WhatsApp आढळले नाही — निमंत्रण कॉपी केले." else "WhatsApp not found — invite copied."
                            }
                        }
                        isSharing = false
                        onSharedResult(banner)
                        onDismiss()
                    }
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("invite_qr_send_whatsapp_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isMr) "WhatsApp वर QR पाठवा" else "Send QR on WhatsApp")
            }
        }
    )
}

@Composable
fun JoinTeacherQrDialog(
    isMr: Boolean,
    onDismiss: () -> Unit,
    onJoinInvite: (StudentInviteData) -> Unit
) {
    val ext = NaadTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showCameraScanner by remember { mutableStateOf(false) }
    var codeInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            errorMsg = null
            showCameraScanner = true
        } else {
            showCameraScanner = false
            errorMsg = if (isMr) {
                "कॅमेरा परवानगी नाकारली आहे. गॅलरीमधून QR फोटो निवडा किंवा लिंक पेस्ट करा."
            } else {
                "Camera permission denied. Choose a QR image from Photos or paste the invite link below."
            }
        }
    }

    val qrPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val decoded = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)?.let { bmp ->
                            val text = decodeQrFromBitmap(bmp)
                            bmp.recycle()
                            text
                        }
                    }
                }.getOrNull()
            }
            val parsed = decoded?.let { parseStudentInvitePayload(it) }
            if (parsed != null) {
                errorMsg = null
                onJoinInvite(parsed)
                onDismiss()
            } else {
                errorMsg = if (isMr) {
                    "निवडलेल्या फोटोमध्ये वैध नाद गुरु QR कोड आढळला नाही."
                } else {
                    "Could not find a valid Naad Guru QR code in that photo."
                }
            }
        }
    }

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
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.QrCodeScanner,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = if (isMr) "गुरु QR कोडने सामील व्हा" else "Join Guru via QR Code",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ext.ink
                    )
                    Text(
                        text = if (isMr) "QR स्कॅन करा, फोटो निवडा किंवा लिंक पेस्ट करा" else "Scan QR, upload image, or paste invite link",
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (showCameraScanner) {
                    CameraQrScannerPreview(
                        isMr = isMr,
                        onQrDetected = { raw ->
                            val parsed = parseStudentInvitePayload(raw)
                            if (parsed != null) {
                                showCameraScanner = false
                                errorMsg = null
                                onJoinInvite(parsed)
                                onDismiss()
                            } else {
                                errorMsg = if (isMr) {
                                    "हा QR कोड नाद गुरु आमंत्रण नाही."
                                } else {
                                    "Scanned QR is not a Naad Guru invite."
                                }
                            }
                        },
                        onCameraError = { err ->
                            showCameraScanner = false
                            errorMsg = err
                        },
                        onCloseCamera = { showCameraScanner = false }
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    errorMsg = null
                                    showCameraScanner = true
                                } else {
                                    cameraPermLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("join_qr_scan_camera_btn")
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isMr) "कॅमेरा स्कॅन" else "Scan QR", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                qrPhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            border = BorderStroke(1.dp, ext.hairline),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("join_qr_pick_photo_btn")
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isMr) "QR फोटो" else "QR Image", maxLines = 1)
                        }
                    }
                }

                OutlinedTextField(
                    value = codeInput,
                    onValueChange = {
                        codeInput = it
                        errorMsg = null
                    },
                    label = {
                        Text(if (isMr) "किंवा आमंत्रण लिंक / गुरु ईमेल पेस्ट करा" else "Or paste invite link / Guru email")
                    },
                    placeholder = { Text("naad://join?teacher=...") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("join_qr_code_input")
                )

                errorMsg?.let { err ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(if (isMr) "रद्द करा" else "Cancel")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = parseStudentInvitePayload(codeInput)
                    if (parsed != null) {
                        onJoinInvite(parsed)
                        onDismiss()
                    } else {
                        errorMsg = if (isMr) {
                            "कृपया वैध नाद आमंत्रण लिंक किंवा गुरूंचा ईमेल टाका."
                        } else {
                            "Enter a valid Naad invite link or Guru email."
                        }
                    }
                },
                enabled = codeInput.isNotBlank(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("join_qr_connect_btn")
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isMr) "सामील व्हा" else "Join Class")
            }
        }
    )
}

@Composable
private fun CameraQrScannerPreview(
    isMr: Boolean,
    onQrDetected: (String) -> Unit,
    onCameraError: (String) -> Unit,
    onCloseCamera: () -> Unit
) {
    val ext = NaadTheme.colors
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mainExecutor = remember(context) { ContextCompat.getMainExecutor(context) }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val handled = remember { AtomicBoolean(false) }

    DisposableEffect(Unit) {
        onDispose { analysisExecutor.shutdownNow() }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = androidx.compose.ui.graphics.Color.Black,
        border = BorderStroke(1.dp, ext.hairline),
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp)),
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val providerFuture = ProcessCameraProvider.getInstance(ctx)
                    providerFuture.addListener(
                        {
                            runCatching {
                                val provider = providerFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }
                                val analysis = ImageAnalysis.Builder()
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()
                                    .also { ia ->
                                        ia.setAnalyzer(analysisExecutor) { proxy ->
                                            try {
                                                if (!handled.get()) {
                                                    val text = decodeQrFromImageProxy(proxy)
                                                    if (!text.isNullOrBlank() && handled.compareAndSet(false, true)) {
                                                        mainExecutor.execute { onQrDetected(text) }
                                                    }
                                                }
                                            } finally {
                                                proxy.close()
                                            }
                                        }
                                    }
                                provider.unbindAll()
                                provider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    analysis
                                )
                            }.onFailure { err ->
                                Log.w("JoinTeacherQrDialog", "CameraX preview failed", err)
                                mainExecutor.execute {
                                    onCameraError(
                                        if (isMr) "कॅमेरा सुरू करता आला नाही. कृपया QR फोटो निवडा." else "Camera unavailable on this device. Please choose a QR image."
                                    )
                                }
                            }
                        },
                        mainExecutor
                    )
                    previewView
                }
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.55f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(10.dp)
            ) {
                Text(
                    text = if (isMr) "QR कोड चौकटीत धरा" else "Point camera at Guru QR code",
                    style = MaterialTheme.typography.labelSmall,
                    color = androidx.compose.ui.graphics.Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            IconButton(
                onClick = onCloseCamera,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = if (isMr) "कॅमेरा बंद करा" else "Close camera",
                            tint = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
