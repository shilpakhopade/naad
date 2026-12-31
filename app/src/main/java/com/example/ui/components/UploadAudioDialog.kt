package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.teacher.ContentPhotoPickerCard
import com.example.ui.theme.NaadTheme

val COMPOSITION_TYPES = listOf(
    "Bada Khayal",
    "Chhota Khayal",
    "Lakshangeet",
    "Sargam Geet",
    "Dhrupad",
    "Dhamar",
    "Tarana",
    "Thumri",
    "Bhajan",
    "Alap / Jod",
    "Alankar / Palta",
    "Taal / Tabla Solo",
    "Other"
)

fun localizedCompositionType(type: String, isMr: Boolean): String {
    if (!isMr) return type
    return when (type) {
        "Bada Khayal" -> "बडा ख्याल"
        "Chhota Khayal" -> "छोटा ख्याल"
        "Lakshangeet" -> "लक्षणगीत"
        "Sargam Geet" -> "सरगम गीत"
        "Dhrupad" -> "धृपद"
        "Dhamar" -> "धमार"
        "Tarana" -> "तराणा"
        "Thumri" -> "ठुमरी"
        "Bhajan" -> "भजन"
        "Alap / Jod" -> "आलाप / जोड"
        "Alankar / Palta" -> "अलंकार / पलटा"
        "Taal / Tabla Solo" -> "ताल / तबला सोलो"
        "Other" -> "इतर"
        else -> type
    }
}

@Composable
fun UploadAudioDialog(
    availableRaags: List<String>,
    isMr: Boolean,
    onDismiss: () -> Unit,
    onUpload: (title: String, raag: String, compositionType: String, visibility: String, uriString: String) -> Unit = { _, _, _, _, _ -> },
    onUploadWithPhoto: ((title: String, raag: String, compositionType: String, visibility: String, uriString: String, photoUri: String) -> Unit)? = null
) {
    val ext = NaadTheme.colors
    val context = LocalContext.current

    val raagOptions = remember(availableRaags) {
        val cleaned = availableRaags.map { it.trim() }.filter { it.isNotBlank() }.distinct().sorted()
        cleaned + "Other / General"
    }

    var pickedUri by remember { mutableStateOf<String?>(null) }
    var pickedFileName by remember { mutableStateOf<String?>(null) }
    var pickedPhotoUri by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var selectedRaag by remember { mutableStateOf(raagOptions.firstOrNull() ?: "Other / General") }
    var selectedComposition by remember { mutableStateOf(COMPOSITION_TYPES[1]) } // Chhota Khayal
    var visibility by remember { mutableStateOf("RESTRICTED") } // PUBLIC or RESTRICTED

    var raagExpanded by remember { mutableStateOf(false) }
    var compExpanded by remember { mutableStateOf(false) }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Provider may not grant persistable permission; keep transient read grant
            }
            val displayName = resolveAudioDisplayName(context, uri)
            pickedUri = uri.toString()
            pickedFileName = displayName
            if (title.isBlank()) {
                title = displayName.substringBeforeLast('.').replace('_', ' ').trim()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.card,
        title = {
            Text(
                text = if (isMr) "ऑडिओ अपलोड करा" else "Upload Audio",
                style = MaterialTheme.typography.titleLarge,
                color = ext.ink
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Audio File Picker
                OutlinedButton(
                    onClick = { audioPicker.launch(arrayOf("audio/*")) },
                    border = BorderStroke(1.dp, if (pickedUri != null) MaterialTheme.colorScheme.primary else ext.hairline),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("upload_audio_pick_file_btn")
                ) {
                    Icon(
                        imageVector = if (pickedUri != null) Icons.Filled.AudioFile else Icons.Filled.UploadFile,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = pickedFileName ?: (if (isMr) "ऑडिओ फाइल निवडा *" else "Choose Audio File *"),
                        color = if (pickedUri != null) ext.ink else MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // 2. Title
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text(if (isMr) "शीर्षक *" else "Title *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_audio_title_input")
                )

                // 3. Raag Dropdown
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isMr) "राग" else "Raag",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.secondaryInk
                    )
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ext.tint,
                            border = BorderStroke(1.dp, ext.hairline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { raagExpanded = true }
                                .testTag("upload_audio_raag_dropdown")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedRaag,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ext.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Filled.ArrowDropDown,
                                    contentDescription = if (isMr) "राग निवडा" else "Select Raag",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = raagExpanded,
                            onDismissRequest = { raagExpanded = false },
                            modifier = Modifier
                                .background(ext.card)
                                .widthIn(min = 240.dp)
                        ) {
                            raagOptions.forEach { raag ->
                                val selected = raag == selectedRaag
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = raag,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (selected) MaterialTheme.colorScheme.primary else ext.ink
                                        )
                                    },
                                    trailingIcon = if (selected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    } else null,
                                    onClick = {
                                        selectedRaag = raag
                                        raagExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // 4. Composition Type Dropdown
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isMr) "रचना प्रकार" else "Composition Type",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.secondaryInk
                    )
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ext.tint,
                            border = BorderStroke(1.dp, ext.hairline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { compExpanded = true }
                                .testTag("upload_audio_composition_dropdown")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = localizedCompositionType(selectedComposition, isMr),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ext.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Filled.ArrowDropDown,
                                    contentDescription = if (isMr) "रचना प्रकार निवडा" else "Select Composition Type",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = compExpanded,
                            onDismissRequest = { compExpanded = false },
                            modifier = Modifier
                                .background(ext.card)
                                .widthIn(min = 240.dp)
                        ) {
                            COMPOSITION_TYPES.forEach { comp ->
                                val selected = comp == selectedComposition
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = localizedCompositionType(comp, isMr),
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (selected) MaterialTheme.colorScheme.primary else ext.ink
                                        )
                                    },
                                    trailingIcon = if (selected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    } else null,
                                    onClick = {
                                        selectedComposition = comp
                                        compExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // 5. Visibility Selector (Public vs Restricted)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isMr) "दृश्यता" else "Visibility",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.secondaryInk
                    )
                    VisibilityOptionCard(
                        title = if (isMr) "मर्यादित (Restricted)" else "Restricted",
                        subtitle = if (isMr) "फक्त तुमच्या विद्यार्थ्यांसाठी उपलब्ध" else "Only accessible to this teacher's students",
                        icon = Icons.Filled.Lock,
                        selected = visibility == "RESTRICTED",
                        isMr = isMr,
                        onClick = { visibility = "RESTRICTED" },
                        testTag = "upload_audio_visibility_restricted"
                    )
                    VisibilityOptionCard(
                        title = if (isMr) "सार्वजनिक (Public)" else "Public",
                        subtitle = if (isMr) "सर्व वापरकर्त्यांसाठी उपलब्ध" else "Accessible to all learners",
                        icon = Icons.Filled.Public,
                        selected = visibility == "PUBLIC",
                        isMr = isMr,
                        onClick = { visibility = "PUBLIC" },
                        testTag = "upload_audio_visibility_public"
                    )
                }

                if (onUploadWithPhoto != null) {
                    ContentPhotoPickerCard(
                        photoUri = pickedPhotoUri,
                        isMr = isMr,
                        onPhotoSelected = { pickedPhotoUri = it },
                        onRemovePhoto = { pickedPhotoUri = "" },
                        testTagPrefix = "upload_dialog_photo"
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val uri = pickedUri ?: return@Button
                    val cleanRaag = if (selectedRaag == "Other / General") "" else selectedRaag
                    if (onUploadWithPhoto != null) {
                        onUploadWithPhoto(
                            title.trim(),
                            cleanRaag,
                            selectedComposition,
                            visibility,
                            uri,
                            pickedPhotoUri
                        )
                    } else {
                        onUpload(
                            title.trim(),
                            cleanRaag,
                            selectedComposition,
                            visibility,
                            uri
                        )
                    }
                },
                enabled = pickedUri != null && title.trim().isNotEmpty(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("upload_audio_submit_btn")
            ) {
                Text(if (isMr) "अपलोड करा" else "Upload")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(if (isMr) "रद्द करा" else "Cancel")
            }
        }
    )
}

@Composable
private fun VisibilityOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    isMr: Boolean = false,
    onClick: () -> Unit,
    testTag: String
) {
    val ext = NaadTheme.colors
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else ext.tint,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else ext.hairline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else ext.secondaryInk,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = ext.ink
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.secondaryInk
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = if (isMr) "निवडले" else "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun resolveAudioDisplayName(context: Context, uri: Uri): String {
    return try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) cursor.getString(idx)?.takeIf { it.isNotBlank() } else null
            } else null
        }
    } catch (_: Exception) {
        null
    } ?: uri.lastPathSegment?.substringAfterLast('/') ?: "Uploaded_Audio.mp3"
}
