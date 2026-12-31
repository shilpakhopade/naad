package com.example.ui.teacher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.NotationParser
import com.example.audio.PlaybackState
import com.example.data.local.CurriculumItemEntity
import com.example.data.local.HomeworkEntity
import com.example.data.local.StudentProfileEntity
import com.example.ui.components.StatusBadge
import com.example.ui.theme.NaadTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private const val WHATSAPP_PREFS_NAME = "naad_whatsapp_contacts"

internal fun buildWhatsAppHomeworkMessage(
    studentName: String,
    title: String,
    instructions: String,
    dueDateIso: String,
    teacherFeedback: String,
    linkedRaag: CurriculumItemEntity?,
    isMr: Boolean
): String {
    val cleanTitle = title.trim()
    val cleanInstr = instructions.trim()
    val cleanFeedback = teacherFeedback.trim()
    val raagSummary = linkedRaag?.let { raag ->
        val aroh = NotationParser.parseSwaraTokens(raag.arohTokens).joinToString(" ") {
            if (isMr) it.devanagari else it.roman
        }
        val avroh = NotationParser.parseSwaraTokens(raag.avrohTokens).joinToString(" ") {
            if (isMr) it.devanagari else it.roman
        }
        val pakad = NotationParser.parseSwaraTokens(raag.pakadTokens).joinToString(" ") {
            if (isMr) it.devanagari else it.roman
        }
        buildString {
            append(if (isMr) "राग: ${raag.raagOrTopic}" else "Raag: ${raag.raagOrTopic}")
            if (aroh.isNotBlank()) append(if (isMr) "\nआरोह: $aroh" else "\nAroh: $aroh")
            if (avroh.isNotBlank()) append(if (isMr) "\nअवरोह: $avroh" else "\nAvroh: $avroh")
            if (pakad.isNotBlank()) append(if (isMr) "\nपकड: $pakad" else "\nPakad: $pakad")
        }
    }.orEmpty()

    return buildString {
        if (isMr) {
            append("*नाद संगीत — सराव गृहपाठ*\n")
            append("नमस्ते $studentName,\n\n")
            append("*विषय:* $cleanTitle\n")
            if (dueDateIso.isNotBlank()) append("*अंतिम दिनांक:* $dueDateIso\n")
            if (cleanInstr.isNotBlank()) append("\n*सूचना:*\n$cleanInstr\n")
            if (raagSummary.isNotBlank()) append("\n$raagSummary\n")
            if (cleanFeedback.isNotBlank()) append("\n*गुरु अभिप्राय:* $cleanFeedback\n")
            append("\nकृपया सराव करून नाद अ‍ॅपमध्ये ऑडिओ सादर करा.")
        } else {
            append("*Naad Music — Practice Homework*\n")
            append("Namaste $studentName,\n\n")
            append("*Assignment:* $cleanTitle\n")
            if (dueDateIso.isNotBlank()) append("*Due Date:* $dueDateIso\n")
            if (cleanInstr.isNotBlank()) append("\n*Instructions:*\n$cleanInstr\n")
            if (raagSummary.isNotBlank()) append("\n$raagSummary\n")
            if (cleanFeedback.isNotBlank()) append("\n*Guru Feedback:* $cleanFeedback\n")
            append("\nPlease record and submit your practice audio in the Naad app.")
        }
    }
}

internal fun loadSavedWhatsAppPhone(context: Context, studentId: String): String {
    val prefs = context.getSharedPreferences(WHATSAPP_PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getString("phone_$studentId", "").orEmpty()
}

internal fun saveWhatsAppPhone(context: Context, studentId: String, phone: String) {
    val prefs = context.getSharedPreferences(WHATSAPP_PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().putString("phone_$studentId", phone.trim()).apply()
}

internal fun isPackageInstalled(context: Context, packageName: String): Boolean {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(packageName, 0)
        }
        true
    } catch (_: Exception) {
        false
    }
}

internal enum class WhatsAppLaunchOutcome {
    OPENED_WHATSAPP,
    OPENED_CHOOSER,
    COPIED_FALLBACK
}

internal fun launchWhatsAppShare(
    context: Context,
    rawPhone: String,
    message: String
): WhatsAppLaunchOutcome {
    val digits = rawPhone.filter { it.isDigit() }
    val whatsAppPkg = when {
        isPackageInstalled(context, "com.whatsapp") -> "com.whatsapp"
        isPackageInstalled(context, "com.whatsapp.w4b") -> "com.whatsapp.w4b"
        else -> null
    }

    if (digits.length >= 7) {
        val url = "https://api.whatsapp.com/send?phone=$digits&text=${Uri.encode(message)}"
        val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (whatsAppPkg != null) setPackage(whatsAppPkg)
        }
        val openedTargeted = runCatching { context.startActivity(viewIntent) }.isSuccess
        if (openedTargeted) {
            return if (whatsAppPkg != null) WhatsAppLaunchOutcome.OPENED_WHATSAPP else WhatsAppLaunchOutcome.OPENED_CHOOSER
        }
        val genericView = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(genericView) }.isSuccess) {
            return WhatsAppLaunchOutcome.OPENED_CHOOSER
        }
    }

    if (whatsAppPkg != null) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
            setPackage(whatsAppPkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(sendIntent) }.isSuccess) {
            return WhatsAppLaunchOutcome.OPENED_WHATSAPP
        }
    }

    val chooser = Intent.createChooser(
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        },
        "Share Homework via WhatsApp"
    ).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return if (runCatching { context.startActivity(chooser) }.isSuccess) {
        WhatsAppLaunchOutcome.OPENED_CHOOSER
    } else {
        WhatsAppLaunchOutcome.COPIED_FALLBACK
    }
}

@Composable
internal fun WhatsAppHomeworkShareDialog(
    homework: HomeworkEntity,
    student: StudentProfileEntity?,
    availableRaags: List<CurriculumItemEntity>,
    isMr: Boolean,
    onDismiss: () -> Unit,
    onSharedResult: (String) -> Unit = {}
) {
    val ext = NaadTheme.colors
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val studentName = student?.name ?: homework.studentId

    var phoneInput by remember(homework.studentId) {
        mutableStateOf(loadSavedWhatsAppPhone(context, homework.studentId))
    }
    var selectedRaagId by remember(homework.id) {
        val autoMatch = availableRaags.firstOrNull {
            homework.title.contains(it.raagOrTopic, ignoreCase = true)
        }?.id
        mutableStateOf(autoMatch)
    }
    var raagMenuExpanded by remember { mutableStateOf(false) }

    val selectedRaag = remember(selectedRaagId, availableRaags) {
        availableRaags.firstOrNull { it.id == selectedRaagId }
    }

    var editableMessage by remember(homework.id, selectedRaagId, isMr) {
        mutableStateOf(
            buildWhatsAppHomeworkMessage(
                studentName = studentName,
                title = homework.title,
                instructions = homework.instructions,
                dueDateIso = homework.dueDateIso,
                teacherFeedback = homework.teacherFeedback,
                linkedRaag = selectedRaag,
                isMr = isMr
            )
        )
    }
    var copiedFeedback by remember { mutableStateOf(false) }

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
                        text = if (isMr) "WhatsApp वर गृहपाठ पाठवा" else "Share Homework via WhatsApp",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ext.ink
                    )
                    Text(
                        text = if (isMr) "विद्यार्थी: $studentName" else "Student: $studentName",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk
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
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it.take(20) },
                    label = {
                        Text(
                            if (isMr) "विद्यार्थी/पालक WhatsApp नंबर (ऐच्छिक)"
                            else "Student / Parent WhatsApp No. (optional)"
                        )
                    },
                    placeholder = { Text("+91 98765 43210") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Phone,
                            contentDescription = null,
                            tint = ext.secondaryInk,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("whatsapp_phone_input")
                )

                // Optional Raag Swara attachment selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.tint,
                        border = BorderStroke(1.dp, ext.hairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { raagMenuExpanded = true }
                            .testTag("whatsapp_raag_attach_dropdown")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MusicNote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = selectedRaag?.let {
                                        if (isMr) "राग जोडलेला: ${it.raagOrTopic}" else "Attached Raag: ${it.raagOrTopic}"
                                    } ?: if (isMr) "संदर्भ राग स्वरलिपी जोडा (ऐच्छिक)" else "Attach Raag Aroh/Avroh (optional)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = if (isMr) "राग निवडा" else "Select Raag",
                                tint = ext.secondaryInk
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = raagMenuExpanded,
                        onDismissRequest = { raagMenuExpanded = false },
                        modifier = Modifier
                            .background(ext.card)
                            .widthIn(min = 240.dp)
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (isMr) "काही नाही" else "None") },
                            onClick = {
                                selectedRaagId = null
                                raagMenuExpanded = false
                            }
                        )
                        availableRaags.sortedBy { it.levelOrder }.forEach { raag ->
                            DropdownMenuItem(
                                text = {
                                    Text("${raag.raagOrTopic} (L${raag.levelOrder})")
                                },
                                onClick = {
                                    selectedRaagId = raag.id
                                    raagMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Text(
                    text = if (isMr) "संदेश पूर्वदृश्य (संपादन करण्यायोग्य)" else "Message Preview (Editable)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.secondaryInk
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.sageContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, ext.sageLogged.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = editableMessage,
                        onValueChange = { editableMessage = it },
                        minLines = 5,
                        maxLines = 9,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                            .testTag("whatsapp_message_preview_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (copiedFeedback) {
                        StatusBadge(
                            label = if (isMr) "संदेश कॉपी केला!" else "Copied!",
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
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("whatsapp_copy_btn")
                    ) {
                        Icon(
                            imageVector = if (copiedFeedback) Icons.Filled.Check else Icons.Filled.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isMr) "संदेश कॉपी करा" else "Copy Message")
                    }
                }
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
                onClick = {
                    if (phoneInput.isNotBlank()) {
                        saveWhatsAppPhone(context, homework.studentId, phoneInput)
                    }
                    val outcome = launchWhatsAppShare(context, phoneInput, editableMessage)
                    val msg = when (outcome) {
                        WhatsAppLaunchOutcome.OPENED_WHATSAPP ->
                            if (isMr) "WhatsApp मध्ये संदेश उघडला." else "Opened homework in WhatsApp."
                        WhatsAppLaunchOutcome.OPENED_CHOOSER ->
                            if (isMr) "शेअर पर्याय उघडले." else "Opened share options for homework."
                        WhatsAppLaunchOutcome.COPIED_FALLBACK -> {
                            clipboard.setText(AnnotatedString(editableMessage))
                            if (isMr) "WhatsApp आढळले नाही — संदेश क्लिपबोर्डवर कॉपी केला." else "WhatsApp not found — message copied to clipboard."
                        }
                    }
                    onSharedResult(msg)
                    onDismiss()
                },
                enabled = editableMessage.isNotBlank(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("whatsapp_send_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(if (isMr) "WhatsApp पाठवा" else "Send via WhatsApp")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AssignHomeworkDialog(
    students: List<StudentProfileEntity>,
    availableRaags: List<CurriculumItemEntity> = emptyList(),
    isMr: Boolean,
    onDismiss: () -> Unit,
    onAssign: (List<String>, String, String, String) -> Unit,
    onAssignAndShareWhatsApp: ((studentId: String, title: String, instructions: String, dueDate: String) -> Unit)? = null
) {
    val ext = NaadTheme.colors
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val dateForOffset: (Int) -> String = remember(dateFormat) {
        { days ->
            Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, days) }.let { dateFormat.format(it.time) }
        }
    }
    val defaultDue = remember { dateForOffset(7) }

    var selectedTargetId by remember { mutableStateOf<String?>(students.firstOrNull()?.id) }
    var targetDropdownExpanded by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf(defaultDue) }
    var raagPickerExpanded by remember { mutableStateOf(false) }
    var linkedRaagName by remember { mutableStateOf<String?>(null) }
    var shareOnWhatsAppAfterAssign by remember { mutableStateOf(false) }

    val selectedLabel = remember(selectedTargetId, students, isMr) {
        if (selectedTargetId == null) {
            if (isMr) "सर्व विद्यार्थी (${students.size})" else "All Students (${students.size})"
        } else {
            students.firstOrNull { it.id == selectedTargetId }?.name
                ?: (if (isMr) "विद्यार्थी निवडा" else "Select Student")
        }
    }

    val finalInstructions = instructions.trim().ifBlank {
        if (isMr) "सराव करून ऑडिओ रेकॉर्डिंग सादर करा." else "Record and submit audio."
    }
    val finalDue = dueDate.trim().ifBlank { defaultDue }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.card,
        title = {
            Text(
                text = if (isMr) "नवीन गृहपाठ द्या" else "Assign Homework",
                style = MaterialTheme.typography.titleLarge,
                color = ext.ink
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.tint,
                        border = BorderStroke(1.dp, ext.hairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { targetDropdownExpanded = true }
                            .testTag("assign_hw_student_dropdown")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = ext.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = if (isMr) "विद्यार्थी निवडा" else "Select student",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = targetDropdownExpanded,
                        onDismissRequest = { targetDropdownExpanded = false },
                        modifier = Modifier
                            .background(ext.card)
                            .widthIn(min = 240.dp)
                    ) {
                        if (students.size > 1) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (isMr) "सर्व विद्यार्थी (${students.size})" else "All Students (${students.size})",
                                        fontWeight = if (selectedTargetId == null) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (selectedTargetId == null) MaterialTheme.colorScheme.primary else ext.ink
                                    )
                                },
                                onClick = {
                                    selectedTargetId = null
                                    targetDropdownExpanded = false
                                }
                            )
                        }
                        students.forEach { stu ->
                            val selected = selectedTargetId == stu.id
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stu.name,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (selected) MaterialTheme.colorScheme.primary else ext.ink
                                    )
                                },
                                onClick = {
                                    selectedTargetId = stu.id
                                    targetDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                if (availableRaags.isNotEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ext.tint,
                            border = BorderStroke(1.dp, ext.hairline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { raagPickerExpanded = true }
                                .testTag("assign_hw_raag_template_dropdown")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MusicNote,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = linkedRaagName?.let {
                                            if (isMr) "निवडलेला राग: $it" else "Raag Template: $it"
                                        } ?: if (isMr) "रागावरून गृहपाठ भरा (ऐच्छिक)" else "Prefill from Raag (optional)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.ArrowDropDown,
                                    contentDescription = if (isMr) "राग निवडा" else "Pick Raag",
                                    tint = ext.secondaryInk
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = raagPickerExpanded,
                            onDismissRequest = { raagPickerExpanded = false },
                            modifier = Modifier
                                .background(ext.card)
                                .widthIn(min = 240.dp)
                        ) {
                            availableRaags.sortedBy { it.levelOrder }.forEach { raag ->
                                DropdownMenuItem(
                                    text = { Text("${raag.raagOrTopic} (L${raag.levelOrder})") },
                                    onClick = {
                                        linkedRaagName = raag.raagOrTopic
                                        title = if (isMr) {
                                            "${raag.raagOrTopic} — बंदिश व आलाप सराव"
                                        } else {
                                            "${raag.raagOrTopic} — Bandish & Aroh/Avroh Practice"
                                        }
                                        if (instructions.isBlank()) {
                                            instructions = if (isMr) {
                                                "${raag.raagOrTopic} चा आरोह, अवरोह, पकड आणि स्थायी तालात गाऊन रेकॉर्डिंग सादर करा."
                                            } else {
                                                "Practice Aroh, Avroh, Pakad and Bandish Sthayi in ${raag.raagOrTopic}, then record & submit audio."
                                            }
                                        }
                                        raagPickerExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isMr) "गृहपाठाचे शीर्षक *" else "Title *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("assign_hw_title_input")
                )

                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    label = { Text(if (isMr) "सूचना" else "Instructions") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("assign_hw_instructions_input")
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = { dueDate = it },
                        label = { Text(if (isMr) "अंतिम दिनांक (YYYY-MM-DD)" else "Due Date (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("assign_hw_due_date_input")
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            3 to (if (isMr) "+३ दिवस" else "+3 days"),
                            7 to (if (isMr) "+७ दिवस" else "+7 days"),
                            14 to (if (isMr) "+१४ दिवस" else "+14 days")
                        ).forEach { (days, label) ->
                            val candidate = dateForOffset(days)
                            FilterChip(
                                selected = dueDate == candidate,
                                onClick = { dueDate = candidate },
                                label = { Text(label) }
                            )
                        }
                    }
                }
                val targetIds = if (selectedTargetId == null) {
                    students.map { it.id }
                } else {
                    listOfNotNull(selectedTargetId)
                }
                if (onAssignAndShareWhatsApp != null && targetIds.size == 1) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.sageContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, ext.sageLogged.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { shareOnWhatsAppAfterAssign = !shareOnWhatsAppAfterAssign }
                            .testTag("assign_hw_whatsapp_toggle")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = null,
                                    tint = ext.sageLogged,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isMr) "दिल्यानंतर WhatsApp वर शेअर करा" else "Share on WhatsApp after assigning",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ext.ink
                                )
                            }
                            Switch(
                                checked = shareOnWhatsAppAfterAssign,
                                onCheckedChange = { shareOnWhatsAppAfterAssign = it }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            val targetIds = if (selectedTargetId == null) {
                students.map { it.id }
            } else {
                listOfNotNull(selectedTargetId)
            }
            val canSubmit = title.trim().isNotEmpty() && targetIds.isNotEmpty()
            val willShare = shareOnWhatsAppAfterAssign &&
                onAssignAndShareWhatsApp != null &&
                targetIds.size == 1
            Button(
                onClick = {
                    if (willShare && onAssignAndShareWhatsApp != null) {
                        onAssignAndShareWhatsApp(
                            targetIds.first(),
                            title.trim(),
                            finalInstructions,
                            finalDue
                        )
                    } else {
                        onAssign(targetIds, title.trim(), finalInstructions, finalDue)
                    }
                },
                enabled = canSubmit,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(if (willShare) "assign_hw_whatsapp_button" else "assign_hw_submit_button")
            ) {
                if (willShare) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = if (willShare) {
                        if (isMr) "द्या व WhatsApp करा" else "Assign & Share"
                    } else {
                        if (isMr) "गृहपाठ द्या" else "Assign"
                    }
                )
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HomeworkReviewDialog(
    homework: HomeworkEntity,
    studentName: String,
    isMr: Boolean,
    playbackState: PlaybackState,
    onPlayAudio: (String, String) -> Unit,
    onStopAudio: () -> Unit,
    onDismiss: () -> Unit,
    onSubmitReview: (String) -> Unit
) {
    val ext = NaadTheme.colors
    var feedbackDraft by remember(homework.id) { mutableStateOf(homework.teacherFeedback) }
    val recPath = homework.submittedRecordingPath?.takeIf { it.isNotBlank() }

    val quickChips = if (isMr) {
        listOf(
            "स्वरांची स्थिरता उत्तम आहे.",
            "लय व तालाची पकड चांगली आहे.",
            "पकड व कोमल स्वरांचा मंद गतीने सराव करा."
        )
    } else {
        listOf(
            "Steady swara intonation.",
            "Good taal & laya control.",
            "Practice Pakad slowly with tanpura."
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.card,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isMr) "गृहपाठ तपासणी" else "Review Homework",
                    style = MaterialTheme.typography.titleLarge,
                    color = ext.ink
                )
                Text(
                    text = studentName,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.secondaryInk
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = homework.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.ink
                )
                if (homework.studentNote.isNotBlank()) {
                    Text(
                        text = if (isMr) "विद्यार्थ्याची नोंद: ${homework.studentNote}" else "Student note: ${homework.studentNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk
                    )
                }
                if (recPath != null) {
                    val streamId = "t_dlg_hw_${homework.id}"
                    val isPlaying = playbackState.isPlaying && playbackState.activeStreamId == streamId
                    OutlinedButton(
                        onClick = { if (isPlaying) onStopAudio() else onPlayAudio(streamId, recPath) },
                        border = BorderStroke(1.dp, ext.hairline),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isPlaying) {
                                if (isMr) "थांबवा" else "Stop Audio"
                            } else {
                                homework.submittedRecordingTitle ?: (if (isMr) "ऑडिओ ऐका" else "Play Submission")
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                HorizontalDivider(color = ext.hairline)
                Text(
                    text = if (isMr) "त्वरित अभिप्राय" else "Quick Feedback Suggestions",
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.secondaryInk
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickChips.forEach { snippet ->
                        FilterChip(
                            selected = feedbackDraft.contains(snippet),
                            onClick = {
                                feedbackDraft = if (feedbackDraft.isBlank()) snippet else "$feedbackDraft $snippet".trim()
                            },
                            label = { Text(snippet, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }
                OutlinedTextField(
                    value = feedbackDraft,
                    onValueChange = { feedbackDraft = it },
                    label = { Text(if (isMr) "शिक्षकांचा अभिप्राय" else "Teacher Feedback") },
                    placeholder = {
                        Text(
                            if (isMr) "उदा. स्वरांची स्थिरता उत्तम आहे..."
                            else "e.g. Steady swara intonation. Keep practicing..."
                        )
                    },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("teacher_review_feedback_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalFeedback = feedbackDraft.trim().ifBlank {
                        if (isMr) "उत्तम सराव! स्वरांची स्थिरता अशीच टिकवा."
                        else "Well practiced! Keep refining swara steadiness."
                    }
                    onSubmitReview(finalFeedback)
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("teacher_review_submit_button")
            ) {
                Text(if (isMr) "अभिप्राय जतन करा" else "Save Review")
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
