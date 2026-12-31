package com.example.ui.teacher

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.NotationParser
import com.example.audio.PlaybackState
import com.example.audio.RecordingState
import com.example.audio.SwaraToken
import com.example.data.local.AudioRecordingEntity
import com.example.data.local.CurriculumItemEntity
import com.example.model.NaadLanguage
import com.example.ui.NaadAppState
import com.example.ui.admin.createBlankComposition
import com.example.ui.components.COMPOSITION_TYPES
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.MicRecorderControls
import com.example.ui.components.StatusBadge
import com.example.ui.components.UploadAudioDialog
import com.example.ui.components.localizedCompositionType
import com.example.ui.localization.NaadStrings
import com.example.ui.student.BandishComposition
import com.example.ui.student.BandishJsonCodec
import com.example.ui.student.CompositionCategory
import com.example.ui.student.PreloadedQuizCategory
import com.example.ui.student.PreloadedQuizQuestion
import com.example.ui.student.TeacherQuizJsonCodec
import com.example.ui.student.buildBandishesForRaag
import com.example.ui.student.compositionCategory
import com.example.ui.theme.NaadTheme

enum class ContentStudioMode {
    RECORDING,
    NOTATION,
    EXISTING,
    QUIZ
}

private data class ShareContentTarget(
    val title: String,
    val subtitle: String,
    val mediaPath: String? = null,
    val mediaMimeType: String = "image/*",
    val mediaLabel: String = "",
    val attachments: List<ShareMediaAttachment> = emptyList(),
    val messageBuilder: (studentName: String?) -> String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeacherContentStudioScreen(
    state: NaadAppState,
    strings: NaadStrings,
    recordingState: RecordingState,
    playbackState: PlaybackState,
    initialMode: ContentStudioMode = ContentStudioMode.RECORDING,
    onStartMic: () -> Unit,
    onStopMicAndSaveComposition: (title: String, raag: String, compType: String, visibility: String, photoUri: String) -> Unit,
    onUploadAudio: (title: String, raag: String, compType: String, visibility: String, uri: String, photoUri: String) -> Unit,
    onPlayAudio: (String, String) -> Unit,
    onStopAudio: () -> Unit,
    onPlaySwaraTokens: (String, List<SwaraToken>, Boolean) -> Unit,
    onDeleteRecording: (AudioRecordingEntity) -> Unit,
    onSaveRaagCompositions: (raag: CurriculumItemEntity, compositions: List<BandishComposition>, sharingTier: String) -> Unit,
    onSaveNewNotationComposition: (targetRaag: CurriculumItemEntity?, comp: BandishComposition, existingComps: List<BandishComposition>, levelOrder: Int, sharingTier: String, photoUri: String) -> Unit,
    onUpdateNotationItem: (item: CurriculumItemEntity, comp: BandishComposition, sharingTier: String) -> Unit = { _, _, _ -> },
    onSaveQuiz: (
        existingId: String?,
        title: String,
        category: PreloadedQuizCategory,
        levelOrder: Int,
        isPublic: Boolean,
        questions: List<PreloadedQuizQuestion>
    ) -> Unit = { _, _, _, _, _, _ -> },
    onDeleteQuiz: (CurriculumItemEntity) -> Unit = {},
    onShowBanner: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val lang = state.prefs.language
    val isMr = lang == NaadLanguage.MR

    var compositionsExpanded by remember(initialMode) { mutableStateOf(initialMode == ContentStudioMode.RECORDING) }
    var notationsExpanded by remember(initialMode) { mutableStateOf(initialMode == ContentStudioMode.NOTATION) }
    var alaapExpanded by remember(initialMode) { mutableStateOf(initialMode == ContentStudioMode.EXISTING) }
    var quizzesExpanded by remember(initialMode) { mutableStateOf(initialMode == ContentStudioMode.QUIZ) }

    var shareTarget by remember { mutableStateOf<ShareContentTarget?>(null) }

    val allRaags = remember(state.allCurriculum) {
        state.allCurriculum
            .filter { it.pillar == "RAAG" && it.subType == "RAAG_COMPLETE" && it.contentStatus == "ACTIVE" }
            .sortedWith(compareBy<CurriculumItemEntity> { it.levelOrder }.thenBy { it.raagOrTopic })
    }
    val raagNames = remember(allRaags) {
        allRaags.map { it.raagOrTopic.ifBlank { it.titleEn } }.distinct()
    }
    val teacherRecordings = remember(state.recordings) {
        state.recordings
            .filter { it.category.equals("COMPOSITION", ignoreCase = true) || it.ownerRole.equals("TEACHER", ignoreCase = true) }
            .sortedByDescending { it.createdAtMs }
    }
    val teacherNotationItems = remember(state.allCurriculum) {
        state.allCurriculum
            .filter { it.createdByRole.equals("TEACHER", ignoreCase = true) && it.subType == "BANDISH" && it.contentStatus == "ACTIVE" }
            .sortedByDescending { it.updatedAtMs }
    }
    val teacherQuizItems = remember(state.allCurriculum) {
        state.allCurriculum
            .filter { it.pillar == "QUIZZES" && it.subType == "TEACHER_QUIZ" && it.contentStatus == "ACTIVE" }
            .sortedByDescending { it.updatedAtMs }
    }

    // Dialog states
    var showAddCompositionDialog by remember { mutableStateOf(false) }
    var showUploadDialog by remember { mutableStateOf(false) }
    var showAddNotationSetupDialog by remember { mutableStateOf(false) }
    var newCompTargetRaagId by remember(allRaags) { mutableStateOf<String?>(allRaags.firstOrNull()?.id) }
    var newCompLevel by remember { mutableIntStateOf(2) }
    var newCompPhotoUri by remember { mutableStateOf("") }
    var editingNewComposition by remember { mutableStateOf<BandishComposition?>(null) }
    var editingSavedNotationItem by remember { mutableStateOf<Pair<CurriculumItemEntity, BandishComposition>?>(null) }

    var selectedExistingRaagId by remember(allRaags) { mutableStateOf(allRaags.firstOrNull()?.id) }
    val selectedExistingRaag = remember(selectedExistingRaagId, allRaags) {
        allRaags.firstOrNull { it.id == selectedExistingRaagId } ?: allRaags.firstOrNull()
    }
    val existingRaagCompositions = remember(selectedExistingRaag, state.allCurriculum) {
        val raag = selectedExistingRaag ?: return@remember emptyList()
        val extraItems = state.allCurriculum.filter {
            it.subType == "BANDISH" &&
                it.contentStatus == "ACTIVE" &&
                it.sourceId.startsWith("${raag.id}:")
        }
        val aroh = NotationParser.parseSwaraTokens(raag.arohTokens)
        val pakad = NotationParser.parseSwaraTokens(raag.pakadTokens)
        val fallback = (pakad + aroh.take(4)).ifEmpty { aroh }
        buildBandishesForRaag(raag, extraItems, fallback)
    }
    var editingExistingPair by remember { mutableStateOf<Pair<Int, BandishComposition>?>(null) }

    var showQuizEditor by remember { mutableStateOf(false) }
    var editingQuizItem by remember { mutableStateOf<CurriculumItemEntity?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 900.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = strings.navMyContent,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = ext.onCanvas
            )
        }

        // 1. Collapsible: Compositions (Record / Upload Audio + Photo)
        item(key = "section_compositions") {
            CollapsibleContentSectionCard(
                title = if (isMr) "रचना (ऑडिओ)" else "Compositions",
                count = teacherRecordings.size,
                icon = Icons.Filled.Mic,
                expanded = compositionsExpanded,
                onToggle = { compositionsExpanded = !compositionsExpanded },
                onAddClick = {
                    compositionsExpanded = true
                    showAddCompositionDialog = true
                },
                addContentDescription = if (isMr) "रचना जोडा" else "Add composition",
                sectionTestTag = "content_section_compositions",
                addTestTag = "content_add_composition"
            ) {
                if (teacherRecordings.isEmpty()) {
                    Text(
                        text = if (isMr) "अद्याप रचना नाहीत." else "No compositions yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        teacherRecordings.take(20).forEach { rec ->
                            val isPlaying = playbackState.isPlaying && playbackState.activeStreamId == "rec_${rec.id}"
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.tint,
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    IconButton(
                                        onClick = { if (isPlaying) onStopAudio() else onPlayAudio("rec_${rec.id}", rec.filePath) }
                                    ) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                            contentDescription = if (isPlaying) (if (isMr) "थांबवा" else "Stop") else (if (isMr) "ऐका" else "Play"),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    if (rec.photoUri.isNotBlank()) {
                                        ContentPhotoThumbnail(photoUri = rec.photoUri)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rec.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = ext.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = listOfNotNull(
                                                rec.raagTag.takeIf { it.isNotBlank() },
                                                rec.compositionType.takeIf { it.isNotBlank() }?.let { localizedCompositionType(it, isMr) },
                                                if (rec.visibility == "PUBLIC") (if (isMr) "सार्वजनिक" else "Public") else (if (isMr) "माझे विद्यार्थी" else "Restricted")
                                            ).joinToString(" · "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.secondaryInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    WhatsAppShareIconButton(
                                        contentDescription = if (isMr) "WhatsApp वर पाठवा" else "Share on WhatsApp",
                                        onClick = {
                                            val recAttachments = buildList {
                                                if (rec.filePath.isNotBlank()) {
                                                    add(
                                                        ShareMediaAttachment(
                                                            id = "audio",
                                                            label = if (isMr) "ऑडिओ" else "Audio",
                                                            path = rec.filePath,
                                                            mimeType = inferShareMimeType(rec.filePath, "audio/*")
                                                        )
                                                    )
                                                }
                                                if (rec.photoUri.isNotBlank()) {
                                                    add(
                                                        ShareMediaAttachment(
                                                            id = "photo",
                                                            label = if (isMr) "फोटो" else "Photo",
                                                            path = rec.photoUri,
                                                            mimeType = inferShareMimeType(rec.photoUri, "image/*")
                                                        )
                                                    )
                                                }
                                            }
                                            shareTarget = ShareContentTarget(
                                                title = rec.title,
                                                subtitle = listOfNotNull(
                                                    rec.raagTag.takeIf { it.isNotBlank() },
                                                    rec.compositionType.takeIf { it.isNotBlank() }
                                                ).joinToString(" · "),
                                                attachments = recAttachments,
                                                messageBuilder = { studentName ->
                                                    buildWhatsAppRecordingMessage(rec, studentName, isMr)
                                                }
                                            )
                                        },
                                        modifier = Modifier.testTag("studio_rec_whatsapp_${rec.id}")
                                    )
                                    IconButton(onClick = { onDeleteRecording(rec) }) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = if (isMr) "हटवा" else "Delete",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Collapsible: Notations
        item(key = "section_notations") {
            CollapsibleContentSectionCard(
                title = if (isMr) "स्वरलिपी" else "Notations",
                count = teacherNotationItems.size,
                icon = Icons.Filled.MusicNote,
                expanded = notationsExpanded,
                onToggle = { notationsExpanded = !notationsExpanded },
                onAddClick = {
                    notationsExpanded = true
                    showAddNotationSetupDialog = true
                },
                addContentDescription = if (isMr) "स्वरलिपी जोडा" else "Add notation",
                sectionTestTag = "content_section_notations",
                addTestTag = "content_add_notation"
            ) {
                if (teacherNotationItems.isEmpty()) {
                    Text(
                        text = if (isMr) "अद्याप स्वरलिपी नाहीत." else "No notations yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        teacherNotationItems.forEach { item ->
                            val decodedComp = remember(item.compositionsJson) {
                                BandishJsonCodec.decode(item.compositionsJson).firstOrNull()
                            }
                            val effectivePhoto = item.photoUri.ifBlank { decodedComp?.photoUri.orEmpty() }
                            val itemTitle = if (isMr) item.titleMr.ifBlank { item.titleEn } else item.titleEn
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.tint,
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (effectivePhoto.isNotBlank()) {
                                        ContentPhotoThumbnail(photoUri = effectivePhoto)
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = itemTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = ext.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${item.raagOrTopic} · ${item.bandishTaal.ifBlank { item.thaatOrGroup }}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.secondaryInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    StatusBadge(
                                        label = when (item.sharingTier) {
                                            "ONLY_ME" -> if (isMr) "खाजगी" else "Private"
                                            "PUBLIC_APPROVED" -> if (isMr) "सार्वजनिक" else "Public"
                                            else -> if (isMr) "विद्यार्थी" else "Students"
                                        },
                                        containerColor = ext.card,
                                        contentColor = ext.ink
                                    )
                                    if (decodedComp != null) {
                                        IconButton(
                                            onClick = { editingSavedNotationItem = item to decodedComp },
                                            modifier = Modifier.testTag("studio_edit_notation_${item.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Edit,
                                                contentDescription = if (isMr) "संपादित करा" else "Edit notation",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    WhatsAppShareIconButton(
                                        contentDescription = if (isMr) "WhatsApp वर पाठवा" else "Share on WhatsApp",
                                        onClick = {
                                            val lyrics = if (isMr) {
                                                item.bandishLyricsDevanagari.ifBlank { item.bandishLyricsRoman }
                                            } else {
                                                item.bandishLyricsRoman.ifBlank { item.bandishLyricsDevanagari }
                                            }
                                            shareTarget = ShareContentTarget(
                                                title = itemTitle,
                                                subtitle = "${item.raagOrTopic} · ${item.bandishTaal}",
                                                mediaPath = effectivePhoto.takeIf { it.isNotBlank() },
                                                mediaMimeType = "image/*",
                                                mediaLabel = if (isMr) "फोटो जोडा" else "Attach Photo",
                                                messageBuilder = { studentName ->
                                                    buildWhatsAppNotationMessage(
                                                        title = itemTitle,
                                                        raagName = item.raagOrTopic,
                                                        formLabel = decodedComp?.formEn ?: item.thaatOrGroup,
                                                        taal = item.bandishTaal,
                                                        laya = decodedComp?.laya.orEmpty(),
                                                        lyrics = lyrics,
                                                        composition = decodedComp,
                                                        studentName = studentName,
                                                        isMr = isMr
                                                    )
                                                }
                                            )
                                        },
                                        modifier = Modifier.testTag("studio_notation_whatsapp_${item.id}")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Collapsible: Alaap & Taans (Existing Raags)
        item(key = "section_alaap_taans") {
            CollapsibleContentSectionCard(
                title = if (isMr) "आलाप व तान" else "Alaap & Taans",
                count = existingRaagCompositions.size,
                icon = Icons.Filled.QueueMusic,
                expanded = alaapExpanded,
                onToggle = { alaapExpanded = !alaapExpanded },
                onAddClick = {
                    val raag = selectedExistingRaag ?: return@CollapsibleContentSectionCard
                    alaapExpanded = true
                    editingExistingPair = -1 to createBlankComposition(
                        raagId = raag.id,
                        index = existingRaagCompositions.count { it.compositionCategory() == CompositionCategory.ALAAP } + 1,
                        category = CompositionCategory.ALAAP
                    )
                },
                addContentDescription = if (isMr) "आलाप / तान जोडा" else "Add Alaap or Taan",
                sectionTestTag = "content_section_alaap_taans",
                addTestTag = "content_add_alaap_taan"
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (allRaags.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            allRaags.forEach { raag ->
                                val isSelected = selectedExistingRaag?.id == raag.id
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedExistingRaagId = raag.id },
                                    label = { Text("${raag.raagOrTopic.ifBlank { raag.titleEn }} (L${raag.levelOrder})", maxLines = 1) },
                                    modifier = Modifier.testTag("studio_pick_raag_${raag.id}")
                                )
                            }
                        }
                    }

                    selectedExistingRaag?.let { raag ->
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    editingExistingPair = -1 to createBlankComposition(
                                        raagId = raag.id,
                                        index = existingRaagCompositions.count { it.compositionCategory() == CompositionCategory.ALAAP } + 1,
                                        category = CompositionCategory.ALAAP
                                    )
                                },
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("studio_existing_add_alaap")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isMr) "आलाप" else "Alaap")
                            }
                            OutlinedButton(
                                onClick = {
                                    editingExistingPair = -1 to createBlankComposition(
                                        raagId = raag.id,
                                        index = existingRaagCompositions.count { it.compositionCategory() == CompositionCategory.TAAN } + 1,
                                        category = CompositionCategory.TAAN
                                    )
                                },
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("studio_existing_add_taan")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isMr) "तान" else "Taan")
                            }
                            OutlinedButton(
                                onClick = {
                                    editingExistingPair = -1 to createBlankComposition(
                                        raagId = raag.id,
                                        index = existingRaagCompositions.size + 1,
                                        category = CompositionCategory.DHRUT_KHYAL
                                    )
                                },
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("studio_existing_add_bandish")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isMr) "बंदिश" else "Bandish")
                            }
                        }

                        if (existingRaagCompositions.isEmpty()) {
                            Text(
                                text = if (isMr) "रचना नाहीत." else "No items yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                existingRaagCompositions.forEachIndexed { idx, comp ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = ext.tint,
                                        border = BorderStroke(1.dp, ext.hairline),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { editingExistingPair = idx to comp }
                                            .testTag("studio_edit_existing_comp_$idx")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (comp.photoUri.isNotBlank()) {
                                                ContentPhotoThumbnail(photoUri = comp.photoUri)
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Filled.LibraryMusic,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = comp.localizedTitle(lang),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = ext.ink,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${comp.compositionCategory().localizedLabel(lang)} · ${comp.localizedTaal(lang)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = ext.secondaryInk,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            IconButton(
                                                onClick = { editingExistingPair = idx to comp },
                                                modifier = Modifier.testTag("studio_existing_edit_btn_$idx")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Edit,
                                                    contentDescription = if (isMr) "संपादित करा" else "Edit",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            WhatsAppShareIconButton(
                                                contentDescription = if (isMr) "WhatsApp वर पाठवा" else "Share on WhatsApp",
                                                onClick = {
                                                    val title = comp.localizedTitle(lang)
                                                    val lyrics = if (isMr) {
                                                        comp.lyricsDevanagari.ifBlank { comp.lyricsRoman }
                                                    } else {
                                                        comp.lyricsRoman.ifBlank { comp.lyricsDevanagari }
                                                    }
                                                    shareTarget = ShareContentTarget(
                                                        title = title,
                                                        subtitle = "${raag.raagOrTopic} · ${comp.compositionCategory().localizedLabel(lang)}",
                                                        mediaPath = comp.photoUri.takeIf { it.isNotBlank() },
                                                        mediaMimeType = "image/*",
                                                        mediaLabel = if (isMr) "फोटो जोडा" else "Attach Photo",
                                                        messageBuilder = { studentName ->
                                                            buildWhatsAppNotationMessage(
                                                                title = title,
                                                                raagName = raag.raagOrTopic,
                                                                formLabel = comp.compositionCategory().localizedLabel(lang),
                                                                taal = comp.localizedTaal(lang),
                                                                laya = comp.localizedLaya(lang),
                                                                lyrics = lyrics,
                                                                composition = comp,
                                                                studentName = studentName,
                                                                isMr = isMr
                                                            )
                                                        }
                                                    )
                                                },
                                                modifier = Modifier.testTag("studio_existing_whatsapp_$idx")
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Collapsible: Quizzes (Restricted or Public)
        item(key = "section_quizzes") {
            CollapsibleContentSectionCard(
                title = if (isMr) "प्रश्नमंजुषा" else "Quizzes",
                count = teacherQuizItems.size,
                icon = Icons.Filled.Quiz,
                expanded = quizzesExpanded,
                onToggle = { quizzesExpanded = !quizzesExpanded },
                onAddClick = {
                    quizzesExpanded = true
                    editingQuizItem = null
                    showQuizEditor = true
                },
                addContentDescription = if (isMr) "प्रश्नमंजुषा जोडा" else "Create quiz",
                sectionTestTag = "content_section_quizzes",
                addTestTag = "content_add_quiz"
            ) {
                if (teacherQuizItems.isEmpty()) {
                    Text(
                        text = if (isMr) "अद्याप प्रश्नमंजुषा नाहीत." else "No quizzes created yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        teacherQuizItems.forEach { qItem ->
                            val payload = remember(qItem.compositionsJson) {
                                TeacherQuizJsonCodec.decode(qItem.compositionsJson)
                            }
                            val isPublic = qItem.sharingTier == "PUBLIC_APPROVED"
                            val catLabel = if (isMr) payload.category.labelMr else payload.category.labelEn
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.tint,
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = qItem.titleEn,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = ext.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$catLabel · L${qItem.levelOrder} · ${payload.questions.size} ${if (isMr) "प्रश्न" else "Qs"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.secondaryInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    StatusBadge(
                                        label = if (isPublic) {
                                            if (isMr) "सार्वजनिक" else "Public"
                                        } else {
                                            if (isMr) "माझे विद्यार्थी" else "Restricted"
                                        },
                                        containerColor = if (isPublic) ext.sageContainer else ext.card,
                                        contentColor = if (isPublic) ext.sageLogged else ext.ink
                                    )
                                    IconButton(
                                        onClick = {
                                            editingQuizItem = qItem
                                            showQuizEditor = true
                                        },
                                        modifier = Modifier.testTag("studio_edit_quiz_${qItem.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Edit,
                                            contentDescription = if (isMr) "संपादित करा" else "Edit quiz",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    WhatsAppShareIconButton(
                                        contentDescription = if (isMr) "WhatsApp वर पाठवा" else "Share on WhatsApp",
                                        onClick = {
                                            shareTarget = ShareContentTarget(
                                                title = qItem.titleEn,
                                                subtitle = "$catLabel · L${qItem.levelOrder}",
                                                messageBuilder = { studentName ->
                                                    buildWhatsAppTeacherQuizMessage(
                                                        title = qItem.titleEn,
                                                        category = payload.category,
                                                        levelOrder = qItem.levelOrder,
                                                        isPublic = isPublic,
                                                        questions = payload.questions,
                                                        studentName = studentName,
                                                        isMr = isMr
                                                    )
                                                }
                                            )
                                        },
                                        modifier = Modifier.testTag("studio_quiz_whatsapp_${qItem.id}")
                                    )
                                    IconButton(
                                        onClick = { onDeleteQuiz(qItem) },
                                        modifier = Modifier.testTag("studio_delete_quiz_${qItem.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = if (isMr) "काढा" else "Delete quiz",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Composition Dialog (Record / Photo / File)
    if (showAddCompositionDialog) {
        AddCompositionDialog(
            raagNames = raagNames,
            strings = strings,
            isMr = isMr,
            recordingState = recordingState,
            onDismiss = { showAddCompositionDialog = false },
            onStartMic = onStartMic,
            onSaveMicComposition = { title, raag, compType, visibility, photoUri ->
                onStopMicAndSaveComposition(title, raag, compType, visibility, photoUri)
                showAddCompositionDialog = false
            },
            onOpenFileUpload = {
                showAddCompositionDialog = false
                showUploadDialog = true
            }
        )
    }

    if (showUploadDialog) {
        UploadAudioDialog(
            availableRaags = raagNames,
            isMr = isMr,
            onDismiss = { showUploadDialog = false },
            onUploadWithPhoto = { title, raag, compType, visibility, uri, photoUri ->
                onUploadAudio(title, raag, compType, visibility, uri, photoUri)
                showUploadDialog = false
            }
        )
    }

    // Setup Dialog for New Notation
    if (showAddNotationSetupDialog) {
        AddNotationSetupDialog(
            allRaags = allRaags,
            raagNames = raagNames,
            lang = lang,
            isMr = isMr,
            selectedRaagId = newCompTargetRaagId,
            selectedLevel = newCompLevel,
            photoUri = newCompPhotoUri,
            onSelectRaagId = { newCompTargetRaagId = it },
            onSelectLevel = { newCompLevel = it },
            onPhotoChange = { newCompPhotoUri = it },
            onDismiss = { showAddNotationSetupDialog = false },
            onPickCategory = { cat ->
                showAddNotationSetupDialog = false
                editingNewComposition = createBlankComposition(
                    raagId = newCompTargetRaagId ?: "teacher_custom",
                    index = teacherNotationItems.size + 1,
                    category = cat
                ).copy(photoUri = newCompPhotoUri)
            }
        )
    }

    editingNewComposition?.let { draftComp ->
        val targetRaag = allRaags.firstOrNull { it.id == newCompTargetRaagId }
        val targetRaagExisting = remember(targetRaag) {
            if (targetRaag == null) emptyList()
            else {
                val aroh = NotationParser.parseSwaraTokens(targetRaag.arohTokens)
                buildBandishesForRaag(targetRaag, emptyList(), aroh)
            }
        }
        TeacherCompositionEditorDialog(
            initialComposition = draftComp.copy(photoUri = draftComp.photoUri.ifBlank { newCompPhotoUri }),
            raagTitle = targetRaag?.raagOrTopic ?: if (isMr) "नवीन रचना" else "New Composition",
            language = lang,
            notationSystem = state.prefs.notationSystem,
            playbackState = playbackState,
            showSharingSelector = true,
            initialSharingTier = "GROUP",
            onPlaySwaraTokens = onPlaySwaraTokens,
            onStopAudio = onStopAudio,
            onDismiss = { editingNewComposition = null },
            onSave = { savedComp, tier ->
                onSaveNewNotationComposition(
                    targetRaag,
                    savedComp,
                    targetRaagExisting,
                    targetRaag?.levelOrder ?: newCompLevel,
                    tier,
                    savedComp.photoUri
                )
                newCompPhotoUri = ""
                editingNewComposition = null
            },
            onShareWhatsApp = { draft ->
                val title = draft.localizedTitle(lang).ifBlank { if (isMr) "नवीन रचना" else "New Notation" }
                val raagName = targetRaag?.raagOrTopic.orEmpty()
                val lyrics = if (isMr) draft.lyricsDevanagari.ifBlank { draft.lyricsRoman } else draft.lyricsRoman.ifBlank { draft.lyricsDevanagari }
                shareTarget = ShareContentTarget(
                    title = title,
                    subtitle = "$raagName · ${draft.compositionCategory().localizedLabel(lang)}",
                    mediaPath = draft.photoUri.takeIf { it.isNotBlank() },
                    mediaMimeType = "image/*",
                    mediaLabel = if (isMr) "फोटो जोडा" else "Attach Photo",
                    messageBuilder = { studentName ->
                        buildWhatsAppNotationMessage(
                            title = title,
                            raagName = raagName,
                            formLabel = draft.compositionCategory().localizedLabel(lang),
                            taal = draft.localizedTaal(lang),
                            laya = draft.localizedLaya(lang),
                            lyrics = lyrics,
                            composition = draft,
                            studentName = studentName,
                            isMr = isMr
                        )
                    }
                )
            }
        )
    }

    editingSavedNotationItem?.let { (item, existingComp) ->
        TeacherCompositionEditorDialog(
            initialComposition = existingComp.copy(photoUri = existingComp.photoUri.ifBlank { item.photoUri }),
            raagTitle = item.raagOrTopic,
            language = lang,
            notationSystem = state.prefs.notationSystem,
            playbackState = playbackState,
            showSharingSelector = true,
            initialSharingTier = item.sharingTier.ifBlank { "GROUP" },
            onPlaySwaraTokens = onPlaySwaraTokens,
            onStopAudio = onStopAudio,
            onDismiss = { editingSavedNotationItem = null },
            onSave = { savedComp, tier ->
                onUpdateNotationItem(item, savedComp, tier)
                editingSavedNotationItem = null
            },
            onShareWhatsApp = { draft ->
                val title = draft.localizedTitle(lang).ifBlank { item.titleEn }
                val lyrics = if (isMr) draft.lyricsDevanagari.ifBlank { draft.lyricsRoman } else draft.lyricsRoman.ifBlank { draft.lyricsDevanagari }
                shareTarget = ShareContentTarget(
                    title = title,
                    subtitle = "${item.raagOrTopic} · ${draft.compositionCategory().localizedLabel(lang)}",
                    mediaPath = draft.photoUri.takeIf { it.isNotBlank() },
                    mediaMimeType = "image/*",
                    mediaLabel = if (isMr) "फोटो जोडा" else "Attach Photo",
                    messageBuilder = { studentName ->
                        buildWhatsAppNotationMessage(
                            title = title,
                            raagName = item.raagOrTopic,
                            formLabel = draft.compositionCategory().localizedLabel(lang),
                            taal = draft.localizedTaal(lang),
                            laya = draft.localizedLaya(lang),
                            lyrics = lyrics,
                            composition = draft,
                            studentName = studentName,
                            isMr = isMr
                        )
                    }
                )
            }
        )
    }

    editingExistingPair?.let { (editIdx, compToEdit) ->
        val raag = selectedExistingRaag
        if (raag != null) {
            TeacherCompositionEditorDialog(
                initialComposition = compToEdit,
                raagTitle = raag.raagOrTopic,
                language = lang,
                notationSystem = state.prefs.notationSystem,
                playbackState = playbackState,
                showSharingSelector = true,
                initialSharingTier = "GROUP",
                onPlaySwaraTokens = onPlaySwaraTokens,
                onStopAudio = onStopAudio,
                onDismiss = { editingExistingPair = null },
                onSave = { savedComp, tier ->
                    val updatedList = existingRaagCompositions.toMutableList()
                    if (editIdx in updatedList.indices) {
                        updatedList[editIdx] = savedComp
                    } else {
                        updatedList.add(savedComp)
                    }
                    onSaveRaagCompositions(raag, updatedList, tier)
                    editingExistingPair = null
                },
                onShareWhatsApp = { draft ->
                    val title = draft.localizedTitle(lang)
                    val lyrics = if (isMr) draft.lyricsDevanagari.ifBlank { draft.lyricsRoman } else draft.lyricsRoman.ifBlank { draft.lyricsDevanagari }
                    shareTarget = ShareContentTarget(
                        title = title,
                        subtitle = "${raag.raagOrTopic} · ${draft.compositionCategory().localizedLabel(lang)}",
                        mediaPath = draft.photoUri.takeIf { it.isNotBlank() },
                        mediaMimeType = "image/*",
                        mediaLabel = if (isMr) "फोटो जोडा" else "Attach Photo",
                        messageBuilder = { studentName ->
                            buildWhatsAppNotationMessage(
                                title = title,
                                raagName = raag.raagOrTopic,
                                formLabel = draft.compositionCategory().localizedLabel(lang),
                                taal = draft.localizedTaal(lang),
                                laya = draft.localizedLaya(lang),
                                lyrics = lyrics,
                                composition = draft,
                                studentName = studentName,
                                isMr = isMr
                            )
                        }
                    )
                }
            )
        }
    }

    if (showQuizEditor) {
        TeacherQuizEditorDialog(
            existingItem = editingQuizItem,
            isMr = isMr,
            onDismiss = {
                showQuizEditor = false
                editingQuizItem = null
            },
            onSave = { title, category, levelOrder, isPublic, questions ->
                onSaveQuiz(editingQuizItem?.id, title, category, levelOrder, isPublic, questions)
                showQuizEditor = false
                editingQuizItem = null
            }
        )
    }

    shareTarget?.let { target ->
        WhatsAppContentShareDialog(
            contentTitle = target.title,
            subtitle = target.subtitle,
            students = state.students,
            mediaPath = target.mediaPath,
            mediaMimeType = target.mediaMimeType,
            mediaLabel = target.mediaLabel,
            attachments = target.attachments,
            isMr = isMr,
            buildInitialMessage = target.messageBuilder,
            onDismiss = { shareTarget = null },
            onSharedResult = onShowBanner
        )
    }
}

@Composable
private fun CollapsibleContentSectionCard(
    title: String,
    count: Int,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    onAddClick: () -> Unit,
    addContentDescription: String,
    sectionTestTag: String,
    addTestTag: String,
    content: @Composable () -> Unit
) {
    val ext = NaadTheme.colors
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "chevron_$sectionTestTag"
    )

    ManuscriptCard(modifier = Modifier.testTag(sectionTestTag)) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onToggle)
                    .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ext.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(
                    label = count.toString(),
                    containerColor = ext.tint,
                    contentColor = ext.ink
                )
                IconButton(
                    onClick = onAddClick,
                    modifier = Modifier.testTag(addTestTag)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = addContentDescription,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = ext.secondaryInk,
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(chevronRotation)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = ext.hairline)
                    content()
                }
            }
        }
    }
}

@Composable
private fun AddCompositionDialog(
    raagNames: List<String>,
    strings: NaadStrings,
    isMr: Boolean,
    recordingState: RecordingState,
    onDismiss: () -> Unit,
    onStartMic: () -> Unit,
    onSaveMicComposition: (title: String, raag: String, compType: String, visibility: String, photoUri: String) -> Unit,
    onOpenFileUpload: () -> Unit
) {
    val ext = NaadTheme.colors
    var recTitle by remember { mutableStateOf("") }
    var recRaag by remember(raagNames) { mutableStateOf(raagNames.firstOrNull() ?: "Other / General") }
    var recCompType by remember { mutableStateOf(COMPOSITION_TYPES[1]) }
    var recVisibility by remember { mutableStateOf("RESTRICTED") }
    var recPhotoUri by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.card,
        title = {
            Text(
                text = if (isMr) "नवीन रचना जोडा" else "Add Composition",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ext.ink
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = recTitle,
                    onValueChange = { recTitle = it.take(80) },
                    label = { Text(if (isMr) "शीर्षक *" else "Title *") },
                    placeholder = { Text(if (isMr) "उदा. यमन छोटा ख्याल" else "e.g. Yaman Chhota Khayal") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("studio_rec_title_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TeacherDropdownField(
                        label = if (isMr) "राग" else "Raag",
                        selectedLabel = recRaag,
                        options = raagNames + "Other / General",
                        onSelect = { recRaag = it },
                        modifier = Modifier.weight(1f)
                    )
                    TeacherDropdownField(
                        label = if (isMr) "प्रकार" else "Type",
                        selectedLabel = localizedCompositionType(recCompType, isMr),
                        options = COMPOSITION_TYPES,
                        optionLabel = { localizedCompositionType(it, isMr) },
                        onSelect = { recCompType = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                ContentPhotoPickerCard(
                    photoUri = recPhotoUri,
                    isMr = isMr,
                    onPhotoSelected = { recPhotoUri = it },
                    onRemovePhoto = { recPhotoUri = "" },
                    testTagPrefix = "studio_rec_photo"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = recVisibility == "RESTRICTED",
                        onClick = { recVisibility = "RESTRICTED" },
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(if (isMr) "माझे विद्यार्थी" else "Restricted") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = recVisibility == "PUBLIC",
                        onClick = { recVisibility = "PUBLIC" },
                        leadingIcon = { Icon(Icons.Filled.Public, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(if (isMr) "सार्वजनिक" else "Public") },
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(color = ext.hairline)

                MicRecorderControls(
                    recordingState = recordingState,
                    strings = strings,
                    onStartRecording = onStartMic,
                    onStopRecording = {
                        val cleanRaag = if (recRaag == "Other / General") "" else recRaag
                        onSaveMicComposition(
                            recTitle.trim().ifBlank { "$recCompType (${cleanRaag.ifBlank { "Vocal" }})" },
                            cleanRaag,
                            recCompType,
                            recVisibility,
                            recPhotoUri
                        )
                    }
                )

                OutlinedButton(
                    onClick = onOpenFileUpload,
                    border = BorderStroke(1.dp, ext.hairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("studio_open_audio_upload_btn")
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isMr) "ऑडिओ फाइल निवडा" else "Upload Audio File")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(if (isMr) "बंद करा" else "Close")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddNotationSetupDialog(
    allRaags: List<CurriculumItemEntity>,
    raagNames: List<String>,
    lang: NaadLanguage,
    isMr: Boolean,
    selectedRaagId: String?,
    selectedLevel: Int,
    photoUri: String,
    onSelectRaagId: (String?) -> Unit,
    onSelectLevel: (Int) -> Unit,
    onPhotoChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onPickCategory: (CompositionCategory) -> Unit
) {
    val ext = NaadTheme.colors
    val targetRaagOptions = listOf(if (isMr) "स्वतंत्र रचना" else "Standalone") + raagNames
    val selectedTargetLabel = allRaags.firstOrNull { it.id == selectedRaagId }
        ?.let { it.raagOrTopic.ifBlank { it.titleEn } }
        ?: targetRaagOptions.first()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ext.card,
        title = {
            Text(
                text = if (isMr) "स्वरलिपी जोडा" else "Add Notation",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ext.ink
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TeacherDropdownField(
                    label = if (isMr) "राग" else "Raag",
                    selectedLabel = selectedTargetLabel,
                    options = targetRaagOptions,
                    onSelect = { chosen ->
                        onSelectRaagId(
                            allRaags.firstOrNull { it.raagOrTopic.ifBlank { it.titleEn } == chosen }?.id
                        )
                    }
                )

                if (selectedRaagId == null) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (1..7).forEach { lvl ->
                            FilterChip(
                                selected = selectedLevel == lvl,
                                onClick = { onSelectLevel(lvl) },
                                label = { Text("L$lvl") }
                            )
                        }
                    }
                }

                ContentPhotoPickerCard(
                    photoUri = photoUri,
                    isMr = isMr,
                    onPhotoSelected = onPhotoChange,
                    onRemovePhoto = { onPhotoChange("") },
                    testTagPrefix = "studio_notation_photo"
                )

                HorizontalDivider(color = ext.hairline)

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompositionCategory.entries.forEach { cat ->
                        Button(
                            onClick = { onPickCategory(cat) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("studio_new_notation_${cat.name.lowercase()}")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(cat.localizedLabel(lang))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(if (isMr) "बंद करा" else "Close")
            }
        }
    )
}
