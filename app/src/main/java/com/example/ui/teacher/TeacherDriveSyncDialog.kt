package com.example.ui.teacher

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.PlaybackState
import com.example.data.local.HomeworkEntity
import com.example.data.local.StudentProfileEntity
import com.example.data.remote.DriveAuthOutcome
import com.example.data.remote.DriveHomeworkFile
import com.example.data.remote.GoogleDriveHomeworkService
import com.example.data.remote.buildGoogleDriveFolderUrl
import com.example.data.remote.extractGoogleDriveFolderId
import com.example.data.remote.formatDriveFileSize
import com.example.data.remote.formatDriveModifiedDate
import com.example.ui.components.StatusBadge
import com.example.ui.theme.NaadTheme
import kotlinx.coroutines.launch

data class StudentDriveFolderResult(
    val student: StudentProfileEntity,
    val folderName: String,
    val files: List<DriveHomeworkFile>,
    val errorMessage: String? = null
)

@Composable
internal fun StudentDriveFolderDialog(
    student: StudentProfileEntity,
    teacherEmail: String,
    isMr: Boolean,
    onDismiss: () -> Unit,
    onSave: (folderId: String, folderName: String) -> Unit
) {
    val ext = NaadTheme.colors
    val context = LocalContext.current
    var rawInput by remember(student.id) {
        mutableStateOf(
            if (student.driveFolderId.isNotBlank()) buildGoogleDriveFolderUrl(student.driveFolderId) else ""
        )
    }
    var folderLabel by remember(student.id) { mutableStateOf(student.driveFolderName) }
    val parsedId = remember(rawInput) { extractGoogleDriveFolderId(rawInput) }
    val isInputValid = rawInput.isBlank() || parsedId != null

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.card,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.FolderShared,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = if (isMr) "Google Drive फोल्डर" else "Shared Drive Folder",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ext.ink
                    )
                    Text(
                        text = student.name,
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
                    text = if (isMr) {
                        "हा फोल्डर $teacherEmail सोबत Viewer म्हणून शेअर करा जेणेकरून नाद सबमिट केलेला गृहपाठ वाचू शकेल."
                    } else {
                        "Share this folder with $teacherEmail (Viewer access) so Naad can sync submitted homework."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.secondaryInk
                )
                OutlinedTextField(
                    value = rawInput,
                    onValueChange = { rawInput = it },
                    label = { Text(if (isMr) "Drive फोल्डर लिंक किंवा ID" else "Drive folder link or ID") },
                    placeholder = { Text("https://drive.google.com/drive/folders/...") },
                    isError = !isInputValid,
                    supportingText = if (!isInputValid) {
                        { Text(if (isMr) "वैध Google Drive फोल्डर लिंक किंवा ID टाका." else "Enter a valid Google Drive folder link or ID.") }
                    } else if (parsedId != null) {
                        { Text(if (isMr) "फोल्डर ID: $parsedId" else "Folder ID: $parsedId", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    } else {
                        null
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_drive_folder_input")
                )
                OutlinedTextField(
                    value = folderLabel,
                    onValueChange = { folderLabel = it },
                    label = { Text(if (isMr) "फोल्डर नाव (ऐच्छिक)" else "Folder label (optional)") },
                    placeholder = { Text(if (isMr) "उदा. ${student.name} गृहपाठ" else "e.g. ${student.name} Homework") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_drive_label_input")
                )
                if (parsedId != null) {
                    OutlinedButton(
                        onClick = {
                            GoogleDriveHomeworkService.openExternalUrl(
                                context,
                                buildGoogleDriveFolderUrl(parsedId)
                            )
                        },
                        border = BorderStroke(1.dp, ext.hairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("student_drive_open_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isMr) "Google Drive मध्ये उघडा" else "Open in Google Drive")
                    }
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (student.driveFolderId.isNotBlank()) {
                    TextButton(
                        onClick = { onSave("", "") },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("student_drive_clear_btn")
                    ) {
                        Text(if (isMr) "काढा" else "Clear", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(if (isMr) "रद्द" else "Cancel")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanId = parsedId.orEmpty()
                    onSave(cleanId, if (cleanId.isBlank()) "" else folderLabel.trim())
                },
                enabled = isInputValid,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("student_drive_save_btn")
            ) {
                Text(if (isMr) "जतन करा" else "Save")
            }
        }
    )
}

@Composable
internal fun TeacherDriveSyncDialog(
    students: List<StudentProfileEntity>,
    homework: List<HomeworkEntity>,
    playbackState: PlaybackState,
    teacherEmail: String,
    isMr: Boolean,
    initialFilterStudentId: String? = null,
    onPlayAudio: (String, String) -> Unit,
    onStopAudio: () -> Unit,
    onSaveStudentFolder: (StudentProfileEntity, String, String) -> Unit,
    onAttachDriveSubmission: (HomeworkEntity, String?, String, String) -> Unit,
    onShowBanner: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val ext = NaadTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val configuredStudents = remember(students, initialFilterStudentId) {
        val withFolder = students.filter { it.driveFolderId.isNotBlank() }
        if (initialFilterStudentId != null) {
            withFolder.filter { it.id == initialFilterStudentId }.ifEmpty { withFolder }
        } else {
            withFolder
        }
    }

    var accessToken by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var results by remember { mutableStateOf<List<StudentDriveFolderResult>>(emptyList()) }
    var busyFileId by remember { mutableStateOf<String?>(null) }
    var linkingTarget by remember { mutableStateOf<Pair<StudentProfileEntity, DriveHomeworkFile>?>(null) }
    var editingStudentFolder by remember { mutableStateOf<StudentProfileEntity?>(null) }

    fun loadAllFolders(token: String) {
        if (configuredStudents.isEmpty()) {
            results = emptyList()
            isLoading = false
            return
        }
        scope.launch {
            isLoading = true
            errorMessage = null
            val loaded = mutableListOf<StudentDriveFolderResult>()
            var authExpired = false
            for (stu in configuredStudents) {
                val folderNameResult = GoogleDriveHomeworkService.fetchFolderName(token, stu.driveFolderId)
                val resolvedName = folderNameResult.getOrNull()
                    ?.takeIf { it.isNotBlank() }
                    ?: stu.driveFolderName.ifBlank { "${stu.name} Drive" }
                if (resolvedName != stu.driveFolderName && folderNameResult.isSuccess) {
                    onSaveStudentFolder(stu, stu.driveFolderId, resolvedName)
                }
                val filesResult = GoogleDriveHomeworkService.listFolderFiles(token, stu.driveFolderId)
                filesResult.fold(
                    onSuccess = { files ->
                        loaded.add(
                            StudentDriveFolderResult(
                                student = stu,
                                folderName = resolvedName,
                                files = files
                            )
                        )
                    },
                    onFailure = { err ->
                        if (err is com.example.data.remote.DriveApiException && err.statusCode == 401) {
                            authExpired = true
                        }
                        loaded.add(
                            StudentDriveFolderResult(
                                student = stu,
                                folderName = resolvedName,
                                files = emptyList(),
                                errorMessage = err.message ?: "Unable to read folder."
                            )
                        )
                    }
                )
            }
            if (authExpired) {
                accessToken = null
                errorMessage = if (isMr) {
                    "Google Drive परवानगी संपली. पुन्हा जोडा."
                } else {
                    "Google Drive authorization expired. Tap Refresh to reconnect."
                }
            }
            results = loaded
            isLoading = false
        }
    }

    val consentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { activityResult ->
        if (activityResult.resultCode == Activity.RESULT_OK) {
            val token = GoogleDriveHomeworkService.getAccessTokenFromIntent(context, activityResult.data)
            if (!token.isNullOrBlank()) {
                accessToken = token
                loadAllFolders(token)
            } else {
                isLoading = false
                errorMessage = if (isMr) "Google Drive प्रवेश टोकन मिळाले नाही." else "Could not obtain Google Drive access."
            }
        } else {
            isLoading = false
            errorMessage = if (isMr) "Google Drive परवानगी रद्द केली." else "Google Drive permission was cancelled."
        }
    }

    fun startAuthorizeAndSync() {
        if (configuredStudents.isEmpty()) return
        val existing = accessToken
        if (!existing.isNullOrBlank()) {
            loadAllFolders(existing)
            return
        }
        scope.launch {
            isLoading = true
            errorMessage = null
            when (val outcome = GoogleDriveHomeworkService.authorizeReadOnly(context)) {
                is DriveAuthOutcome.Authorized -> {
                    accessToken = outcome.accessToken
                    loadAllFolders(outcome.accessToken)
                }
                is DriveAuthOutcome.NeedsConsent -> {
                    try {
                        consentLauncher.launch(
                            IntentSenderRequest.Builder(outcome.pendingIntent.intentSender).build()
                        )
                    } catch (e: Exception) {
                        isLoading = false
                        errorMessage = e.message ?: "Unable to launch Google Drive sign-in."
                    }
                }
                is DriveAuthOutcome.Error -> {
                    isLoading = false
                    errorMessage = outcome.message
                }
            }
        }
    }

    LaunchedEffect(configuredStudents.map { "${it.id}:${it.driveFolderId}" }) {
        if (configuredStudents.isNotEmpty() && accessToken == null && !isLoading && errorMessage == null) {
            startAuthorizeAndSync()
        } else if (configuredStudents.isNotEmpty() && !accessToken.isNullOrBlank()) {
            loadAllFolders(accessToken!!)
        }
    }

    AlertDialog(
        onDismissRequest = {
            onStopAudio()
            onDismiss()
        },
        containerColor = ext.card,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.CloudSync, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = if (isMr) "Google Drive सिंक" else "Sync from Google Drive",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ext.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (configuredStudents.isNotEmpty()) {
                    IconButton(
                        onClick = { startAuthorizeAndSync() },
                        enabled = !isLoading,
                        modifier = Modifier.testTag("drive_sync_refresh_btn")
                    ) {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = if (isMr) "ताजे करा" else "Refresh",
                            tint = ext.ink
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (configuredStudents.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isMr) {
                                "कोणत्याही विद्यार्थ्यासाठी अजून Google Drive फोल्डर जोडलेला नाही. प्रथम विद्यार्थ्याचा शेअर केलेला फोल्डर निवडा."
                            } else {
                                "No student Drive folders are linked yet. Tap a student below to add their shared folder link."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryInk
                        )
                        students.forEach { stu ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.tint,
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { editingStudentFolder = stu }
                                    .testTag("drive_setup_student_${stu.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = stu.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = ext.ink,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = if (isMr) "फोल्डर जोडा" else "Link Folder",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                } else {
                    if (isLoading) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = if (isMr) "Drive फाइल्स वाचत आहे..." else "Reading Drive folders...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.secondaryInk
                            )
                        }
                    }
                    errorMessage?.let { err ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                OutlinedButton(
                                    onClick = { startAuthorizeAndSync() },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(if (isMr) "पुन्हा प्रयत्न करा" else "Try Again")
                                }
                            }
                        }
                    }
                    if (!isLoading && results.isNotEmpty()) {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(results, key = { it.student.id }) { folderResult ->
                                val stu = folderResult.student
                                val linkedTitles = homework
                                    .filter { it.studentId == stu.id }
                                    .mapNotNull { it.submittedRecordingTitle }
                                    .toSet()
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = stu.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = ext.ink
                                            )
                                            Text(
                                                text = folderResult.folderName,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ext.secondaryInk,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                GoogleDriveHomeworkService.openExternalUrl(
                                                    context,
                                                    buildGoogleDriveFolderUrl(stu.driveFolderId)
                                                )
                                            }
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Filled.OpenInNew,
                                                contentDescription = if (isMr) "Drive मध्ये उघडा" else "Open in Drive",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    when {
                                        folderResult.errorMessage != null -> {
                                            Text(
                                                text = folderResult.errorMessage,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                        folderResult.files.isEmpty() -> {
                                            Text(
                                                text = if (isMr) "या फोल्डरमध्ये अजून कोणतीही फाइल नाही." else "No files in this folder yet.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ext.secondaryInk
                                            )
                                        }
                                        else -> {
                                            folderResult.files.forEach { file ->
                                                val isLinked = file.name in linkedTitles
                                                val isBusy = busyFileId == file.id
                                                val streamId = "drive_preview_${file.id}"
                                                val isPlaying = playbackState.isPlaying && playbackState.activeStreamId == streamId
                                                val metaParts = listOfNotNull(
                                                    formatDriveModifiedDate(file.modifiedTime).takeIf { it.isNotBlank() },
                                                    formatDriveFileSize(file.sizeBytes).takeIf { it.isNotBlank() }
                                                ).joinToString(" · ")

                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = ext.tint,
                                                    border = BorderStroke(1.dp, ext.hairline),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(10.dp),
                                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = when {
                                                                    file.isAudio -> Icons.Filled.AudioFile
                                                                    file.isVideo -> Icons.Filled.VideoFile
                                                                    file.isImage -> Icons.Filled.Image
                                                                    else -> Icons.Filled.Description
                                                                },
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text(
                                                                    text = file.name,
                                                                    style = MaterialTheme.typography.bodyMedium,
                                                                    fontWeight = FontWeight.Medium,
                                                                    color = ext.ink,
                                                                    maxLines = 2,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                                if (metaParts.isNotBlank()) {
                                                                    Text(
                                                                        text = metaParts,
                                                                        style = MaterialTheme.typography.labelSmall,
                                                                        color = ext.secondaryInk
                                                                    )
                                                                }
                                                            }
                                                            if (isLinked) {
                                                                StatusBadge(
                                                                    label = if (isMr) "जोडलेले" else "Linked",
                                                                    containerColor = ext.sageContainer,
                                                                    contentColor = ext.sageLogged
                                                                )
                                                            }
                                                        }
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            if (file.isAudio) {
                                                                OutlinedButton(
                                                                    onClick = {
                                                                        if (isPlaying) {
                                                                            onStopAudio()
                                                                        } else {
                                                                            val tok = accessToken ?: return@OutlinedButton
                                                                            scope.launch {
                                                                                busyFileId = file.id
                                                                                val dl = GoogleDriveHomeworkService.downloadFileToCache(context, tok, file)
                                                                                busyFileId = null
                                                                                dl.fold(
                                                                                    onSuccess = { cached ->
                                                                                        onPlayAudio(streamId, cached.absolutePath)
                                                                                    },
                                                                                    onFailure = { err ->
                                                                                        onShowBanner(err.message ?: "Unable to play file.")
                                                                                    }
                                                                                )
                                                                            }
                                                                        }
                                                                    },
                                                                    enabled = !isBusy,
                                                                    border = BorderStroke(1.dp, ext.hairline),
                                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                                ) {
                                                                    if (isBusy) {
                                                                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                                                    } else {
                                                                        Icon(
                                                                            if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                                                            contentDescription = null,
                                                                            modifier = Modifier.size(16.dp)
                                                                        )
                                                                    }
                                                                    Spacer(Modifier.width(4.dp))
                                                                    Text(if (isPlaying) (if (isMr) "थांबवा" else "Stop") else (if (isMr) "ऐका" else "Play"))
                                                                }
                                                            } else {
                                                                OutlinedButton(
                                                                    onClick = {
                                                                        GoogleDriveHomeworkService.openExternalUrl(context, file.effectiveWebLink)
                                                                    },
                                                                    border = BorderStroke(1.dp, ext.hairline),
                                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                                ) {
                                                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                                                                    Spacer(Modifier.width(4.dp))
                                                                    Text(if (isMr) "उघडा" else "Open")
                                                                }
                                                            }
                                                            Button(
                                                                onClick = { linkingTarget = stu to file },
                                                                enabled = !isBusy,
                                                                modifier = Modifier.heightIn(min = 48.dp)
                                                            ) {
                                                                Icon(Icons.Filled.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                                                                Spacer(Modifier.width(4.dp))
                                                                Text(if (isMr) "गृहपाठाशी जोडा" else "Attach")
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = ext.hairline, modifier = Modifier.padding(top = 4.dp))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onStopAudio()
                    onDismiss()
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(if (isMr) "बंद करा" else "Close")
            }
        }
    )

    editingStudentFolder?.let { stu ->
        StudentDriveFolderDialog(
            student = stu,
            teacherEmail = teacherEmail,
            isMr = isMr,
            onDismiss = { editingStudentFolder = null },
            onSave = { folderId, folderName ->
                onSaveStudentFolder(stu, folderId, folderName)
                editingStudentFolder = null
            }
        )
    }

    linkingTarget?.let { (stu, file) ->
        val candidateHomework = homework.filter { it.studentId == stu.id && it.status != "REVIEWED" }
        AlertDialog(
            onDismissRequest = { linkingTarget = null },
            containerColor = ext.card,
            title = {
                Text(
                    text = if (isMr) "कोणत्या गृहपाठाशी जोडायचे?" else "Attach to Homework",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ext.ink
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${stu.name} · ${file.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (candidateHomework.isEmpty()) {
                        Text(
                            text = if (isMr) {
                                "${stu.name} साठी सध्या कोणताही प्रलंबित गृहपाठ नाही."
                            } else {
                                "No open homework found for ${stu.name}. Assign homework first."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.secondaryInk
                        )
                    } else {
                        candidateHomework.forEach { hw ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.tint,
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        val tok = accessToken
                                        linkingTarget = null
                                        scope.launch {
                                            var localPath: String? = null
                                            if (file.isAudio && !tok.isNullOrBlank()) {
                                                busyFileId = file.id
                                                localPath = GoogleDriveHomeworkService
                                                    .downloadFileToCache(context, tok, file)
                                                    .getOrNull()
                                                    ?.absolutePath
                                                busyFileId = null
                                            }
                                            val note = if (localPath != null) {
                                                if (isMr) "Google Drive मधून सिंक केले" else "Synced from Google Drive"
                                            } else {
                                                if (isMr) "Google Drive: ${file.effectiveWebLink}" else "Google Drive: ${file.effectiveWebLink}"
                                            }
                                            onAttachDriveSubmission(hw, localPath, file.name, note)
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = hw.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = ext.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isMr) "अंतिम दिनांक: ${hw.dueDateIso}" else "Due ${hw.dueDateIso}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.secondaryInk
                                        )
                                    }
                                    Icon(
                                        Icons.Filled.CloudDone,
                                        contentDescription = null,
                                        tint = ext.sageLogged,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { linkingTarget = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(if (isMr) "बंद करा" else "Cancel")
                }
            }
        )
    }
}
