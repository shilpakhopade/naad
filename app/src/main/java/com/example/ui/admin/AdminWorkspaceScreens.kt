package com.example.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.auth.onGoogleSignInClicked
import com.example.data.local.CurriculumItemEntity
import com.example.data.local.PublicSubmissionEntity
import com.example.model.SaTonic
import com.example.ui.NaadAppState
import com.example.ui.SharedCloudStatus
import com.example.ui.components.ExpandableSectionCard
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.localizedBody
import com.example.ui.components.localizedName
import com.example.ui.components.localizedTitle
import com.example.ui.components.naadCanvasFilterChipBorder
import com.example.ui.components.naadCanvasFilterChipColors
import com.example.ui.localization.NaadStrings
import com.example.ui.theme.NaadTheme

@Composable
fun AdminWorkspaceScreen(
    state: NaadAppState,
    strings: NaadStrings,
    sharedCloudStatus: SharedCloudStatus,
    onSaveCurriculumItem: (CurriculumItemEntity) -> Unit,
    onSetItemStatus: (CurriculumItemEntity, String) -> Unit,
    onVerifyItem: (CurriculumItemEntity) -> Unit,
    onSaveServerConfig: (announcement: String, featuredRaagId: String, activeExamTerm: String, defaultSaTonic: String) -> Unit,
    onReviewPublicSubmission: (PublicSubmissionEntity, Boolean, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var activeTab by remember { mutableIntStateOf(0) }
    var selectedLevelOrder by remember { mutableIntStateOf(3) }
    var selectedPillar by remember { mutableStateOf("ALL") }

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    // Server Variables form state
    val serverConfig = state.prefs.serverConfig
    var configExpanded by remember { mutableStateOf(false) }
    var cfgAnnouncement by remember { mutableStateOf(serverConfig.announcement) }
    var cfgFeaturedRaagId by remember { mutableStateOf(serverConfig.featuredRaagId) }
    var cfgExamTerm by remember { mutableStateOf(serverConfig.activeExamTerm) }
    var cfgDefaultTonic by remember { mutableStateOf(serverConfig.defaultSaTonic) }
    LaunchedEffect(serverConfig) {
        if (!configExpanded) {
            cfgAnnouncement = serverConfig.announcement
            cfgFeaturedRaagId = serverConfig.featuredRaagId
            cfgExamTerm = serverConfig.activeExamTerm
            cfgDefaultTonic = serverConfig.defaultSaTonic
        }
    }

    // Editing an existing preloaded or cloud item preserves its stable ID so cloud overrides win!
    var editingItem by remember { mutableStateOf<CurriculumItemEntity?>(null) }
    var newPillar by remember { mutableStateOf("RAAG") }
    var newTitleEn by remember { mutableStateOf("") }
    var newTitleMr by remember { mutableStateOf("") }
    var newBodyEn by remember { mutableStateOf("") }
    var newBodyMr by remember { mutableStateOf("") }
    var newSourceId by remember { mutableStateOf("ABGMV-L3-CUSTOM") }

    // Raag-specific fields
    var newThaat by remember { mutableStateOf("") }
    var newAroh by remember { mutableStateOf("") }
    var newAvroh by remember { mutableStateOf("") }
    var newPakad by remember { mutableStateOf("") }
    var newPalte by remember { mutableStateOf("") }
    var newBandishTitle by remember { mutableStateOf("") }
    var newBandishTaal by remember { mutableStateOf("") }
    var newBandishLyricsRoman by remember { mutableStateOf("") }
    var newBandishLyricsDevanagari by remember { mutableStateOf("") }

    // Taal-specific fields
    var newTaalBeats by remember { mutableStateOf("") }
    var newTaalBolGrid by remember { mutableStateOf("") }

    var addEntryExpanded by remember { mutableStateOf(false) }
    val isSignedIn = !sharedCloudStatus.signedInEmail.isNullOrBlank()

    fun resetForm() {
        editingItem = null
        newTitleEn = ""
        newTitleMr = ""
        newBodyEn = ""
        newBodyMr = ""
        newSourceId = "ABGMV-L$selectedLevelOrder-CUSTOM"
        newThaat = ""
        newAroh = ""
        newAvroh = ""
        newPakad = ""
        newPalte = ""
        newBandishTitle = ""
        newBandishTaal = ""
        newBandishLyricsRoman = ""
        newBandishLyricsDevanagari = ""
        newTaalBeats = ""
        newTaalBolGrid = ""
    }

    fun startEditing(item: CurriculumItemEntity) {
        editingItem = item
        selectedLevelOrder = item.levelOrder
        newPillar = item.pillar
        newTitleEn = item.titleEn
        newTitleMr = item.titleMr
        newBodyEn = item.bodyEn
        newBodyMr = item.bodyMr
        newSourceId = item.sourceId
        newThaat = item.thaatOrGroup
        newAroh = item.arohTokens
        newAvroh = item.avrohTokens
        newPakad = item.pakadTokens
        newPalte = item.palteTokens
        newBandishTitle = item.bandishTitle
        newBandishTaal = item.bandishTaal
        newBandishLyricsRoman = item.bandishLyricsRoman
        newBandishLyricsDevanagari = item.bandishLyricsDevanagari
        newTaalBeats = if (item.taalBeatsPerCycle > 0) item.taalBeatsPerCycle.toString() else ""
        newTaalBolGrid = item.taalBolGrid
        addEntryExpanded = true
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 920.dp)
    ) {
        val pendingCount = state.publicSubmissions.count { it.status == "PENDING" }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilterChip(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                label = { Text(strings.adminContentTitle, maxLines = 1) },
                colors = naadCanvasFilterChipColors(),
                border = naadCanvasFilterChipBorder(activeTab == 0)
            )
            FilterChip(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                label = { Text("${strings.adminReviewQueueTitle} ($pendingCount)", maxLines = 1) },
                colors = naadCanvasFilterChipColors(),
                border = naadCanvasFilterChipBorder(activeTab == 1)
            )
        }

        if (activeTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Live Shared Database status card
                item {
                    ManuscriptCard {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (sharedCloudStatus.isLiveConnected) {
                                            Icons.Filled.CloudDone
                                        } else {
                                            Icons.Filled.CloudOff
                                        },
                                        contentDescription = null,
                                        tint = if (sharedCloudStatus.isLiveConnected) {
                                            ext.sageLogged
                                        } else {
                                            ext.saffronToday
                                        },
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Live Shared Database",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ext.ink
                                    )
                                }
                                StatusBadge(
                                    label = if (sharedCloudStatus.isLiveConnected) "Live Synced" else "Local Only",
                                    containerColor = if (sharedCloudStatus.isLiveConnected) {
                                        ext.sageContainer
                                    } else {
                                        ext.saffronContainer
                                    },
                                    contentColor = if (sharedCloudStatus.isLiveConnected) {
                                        ext.sageLogged
                                    } else {
                                        ext.saffronToday
                                    }
                                )
                            }
                            if (isSignedIn) {
                                Text(
                                    text = "${sharedCloudStatus.signedInEmail} · ${sharedCloudStatus.syncedCount} cloud entries synced live across devices",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.secondaryInk
                                )
                            } else {
                                Text(
                                    text = "Sign in with Google to publish Raags, Theory, Taals, and Charts live to all signed-in devices.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.secondaryInk
                                )
                                Button(
                                    onClick = {
                                        isSigningIn = true
                                        authError = null
                                        onGoogleSignInClicked(
                                            context = context,
                                            credentialManager = credentialManager,
                                            onAuthSuccess = { isSigningIn = false },
                                            onAuthError = { msg ->
                                                isSigningIn = false
                                                authError = msg
                                            },
                                            scope = scope,
                                            onAuthCancelled = { isSigningIn = false }
                                        )
                                    },
                                    enabled = !isSigningIn,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_google_sign_in_button")
                                ) {
                                    if (isSigningIn) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text(strings.signInWithGoogle)
                                    }
                                }
                            }
                            (authError ?: sharedCloudStatus.errorMessage)?.let { err ->
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }

                item {
                    ManuscriptCard(useParchmentTint = true) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("7 ABGMV Levels & 5-Pillar Library", style = MaterialTheme.typography.titleMedium, color = ext.ink)
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                state.levels.forEach { lvl ->
                                    FilterChip(
                                        selected = selectedLevelOrder == lvl.levelOrder,
                                        onClick = {
                                            selectedLevelOrder = lvl.levelOrder
                                            if (newSourceId.startsWith("ABGMV-L") && newSourceId.endsWith("-CUSTOM")) {
                                                newSourceId = "ABGMV-L${lvl.levelOrder}-CUSTOM"
                                            }
                                        },
                                        label = { Text("L${lvl.levelOrder}: ${lvl.localizedName(state.prefs.language).substringBefore(" (")}") }
                                    )
                                }
                            }
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("ALL", "RAAG", "THEORY", "TAALS", "CHARTS").forEach { p ->
                                    FilterChip(selected = selectedPillar == p, onClick = { selectedPillar = p }, label = { Text(p) })
                                }
                            }
                        }
                    }
                }

                // Server Variables (Live Remote Config)
                item {
                    val activeRaags = remember(state.allCurriculum) {
                        state.allCurriculum.filter { it.pillar == "RAAG" && it.contentStatus == "ACTIVE" }
                    }
                    ExpandableSectionCard(
                        title = "Server Variables",
                        summary = "Config v${serverConfig.curriculumVersion} · Live banner, featured Raag & exam term",
                        expanded = configExpanded,
                        onToggle = { configExpanded = !configExpanded },
                        leadingIcon = Icons.Filled.Tune
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = cfgAnnouncement,
                                onValueChange = { cfgAnnouncement = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Announcement Banner (blank = hidden)") },
                                minLines = 2
                            )
                            OutlinedTextField(
                                value = cfgExamTerm,
                                onValueChange = { cfgExamTerm = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Active Exam Term (e.g. Dec 2026 Session)") },
                                singleLine = true
                            )
                            Text(
                                text = "Featured Raag",
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.ink
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = cfgFeaturedRaagId.isBlank(),
                                    onClick = { cfgFeaturedRaagId = "" },
                                    label = { Text("None") }
                                )
                                activeRaags.forEach { raag ->
                                    FilterChip(
                                        selected = cfgFeaturedRaagId == raag.id,
                                        onClick = { cfgFeaturedRaagId = raag.id },
                                        label = { Text(raag.raagOrTopic.ifBlank { raag.titleEn }) }
                                    )
                                }
                            }
                            Text(
                                text = "Default Sa Tonic",
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.ink
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SaTonic.entries.forEach { tonic ->
                                    FilterChip(
                                        selected = cfgDefaultTonic == tonic.name,
                                        onClick = { cfgDefaultTonic = tonic.name },
                                        label = { Text(tonic.label) }
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    onSaveServerConfig(
                                        cfgAnnouncement,
                                        cfgFeaturedRaagId,
                                        cfgExamTerm,
                                        cfgDefaultTonic
                                    )
                                    configExpanded = false
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_save_server_config_button")
                            ) {
                                Text(
                                    if (isSignedIn) {
                                        "Publish Server Variables"
                                    } else {
                                        "Save Variables Locally"
                                    }
                                )
                            }
                        }
                    }
                }

                // Collapsible Add / Edit Official Curriculum Entry
                item {
                    val activeEdit = editingItem
                    ExpandableSectionCard(
                        title = if (activeEdit != null) {
                            "Edit Entry (v${activeEdit.contentVersion + 1})"
                        } else {
                            "Add Official Curriculum Entry"
                        },
                        summary = when {
                            activeEdit != null -> "Overriding ${activeEdit.raagOrTopic.ifBlank { activeEdit.titleEn }} (stable ID: ${activeEdit.id})"
                            isSignedIn -> "Publish live Raag, Theory, Taal, or Chart for Level $selectedLevelOrder"
                            else -> "Add local Raag, Theory, Taal, or Chart for Level $selectedLevelOrder"
                        },
                        expanded = addEntryExpanded,
                        onToggle = { addEntryExpanded = !addEntryExpanded },
                        leadingIcon = if (activeEdit != null) Icons.Filled.Edit else Icons.Filled.AddCircleOutline
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (activeEdit != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusBadge(
                                        label = "Editing ${activeEdit.contentSource} · v${activeEdit.contentVersion} → v${activeEdit.contentVersion + 1}",
                                        containerColor = ext.saffronContainer,
                                        contentColor = ext.saffronToday
                                    )
                                    TextButton(
                                        onClick = {
                                            resetForm()
                                            addEntryExpanded = false
                                        }
                                    ) {
                                        Text("Cancel Edit")
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("RAAG", "THEORY", "TAALS", "CHARTS").forEach { p ->
                                    FilterChip(
                                        selected = newPillar == p,
                                        onClick = { newPillar = p },
                                        label = { Text(p) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = newTitleEn,
                                onValueChange = { newTitleEn = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Title (English) *") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = newTitleMr,
                                onValueChange = { newTitleMr = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Title (Marathi, optional)") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = newBodyEn,
                                onValueChange = { newBodyEn = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Description / Content (English) *") },
                                minLines = 2
                            )
                            OutlinedTextField(
                                value = newBodyMr,
                                onValueChange = { newBodyMr = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Description / Content (Marathi, optional)") },
                                minLines = 2
                            )

                            if (newPillar == "RAAG") {
                                HorizontalDivider(color = ext.hairline)
                                Text(
                                    text = "Raag Details",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ext.ink
                                )
                                OutlinedTextField(
                                    value = newThaat,
                                    onValueChange = { newThaat = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Thaat (e.g. Kalyan, Bilawal)") },
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = newAroh,
                                    onValueChange = { newAroh = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Aroh (space-separated, e.g. S R G M P D N S')") },
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = newAvroh,
                                    onValueChange = { newAvroh = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Avroh (space-separated, e.g. S' N D P M G R S)") },
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = newPakad,
                                    onValueChange = { newPakad = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Pakad") },
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = newPalte,
                                    onValueChange = { newPalte = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Palte (optional)") },
                                    minLines = 2
                                )
                                OutlinedTextField(
                                    value = newBandishTitle,
                                    onValueChange = { newBandishTitle = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Bandish Title (optional)") },
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = newBandishTaal,
                                    onValueChange = { newBandishTaal = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Bandish Taal (e.g. Teentaal)") },
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = newBandishLyricsRoman,
                                    onValueChange = { newBandishLyricsRoman = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Bandish Lyrics (Roman, optional)") },
                                    minLines = 2
                                )
                                OutlinedTextField(
                                    value = newBandishLyricsDevanagari,
                                    onValueChange = { newBandishLyricsDevanagari = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Bandish Lyrics (Marathi/Devanagari, optional)") },
                                    minLines = 2
                                )
                            } else if (newPillar == "TAALS") {
                                HorizontalDivider(color = ext.hairline)
                                Text(
                                    text = "Taal Details",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ext.ink
                                )
                                OutlinedTextField(
                                    value = newTaalBeats,
                                    onValueChange = { input -> newTaalBeats = input.filter { it.isDigit() } },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Beats per cycle (e.g. 16)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = newTaalBolGrid,
                                    onValueChange = { newTaalBolGrid = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Taal Bol Grid (e.g. Dha Dhin Dhin Dha | ...)") },
                                    minLines = 2
                                )
                            }

                            OutlinedTextField(
                                value = newSourceId,
                                onValueChange = { newSourceId = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Authorized Quiz Source ID") },
                                singleLine = true
                            )
                            Button(
                                onClick = {
                                    if (newTitleEn.isNotBlank() && newBodyEn.isNotBlank()) {
                                        val isRaag = newPillar == "RAAG"
                                        val isTaal = newPillar == "TAALS"
                                        val computedSubType = when (newPillar) {
                                            "RAAG" -> "RAAG_COMPLETE"
                                            "TAALS" -> "TAAL_BOL"
                                            "CHARTS" -> "MEMORY_AID"
                                            else -> "CONCEPT"
                                        }
                                        val thaatOrGroupVal = if (isRaag && newThaat.isNotBlank()) {
                                            newThaat.trim()
                                        } else {
                                            "ABGMV Level $selectedLevelOrder"
                                        }
                                        val currentEdit = editingItem
                                        onSaveCurriculumItem(
                                            CurriculumItemEntity(
                                                id = currentEdit?.id ?: "adm_${System.currentTimeMillis()}",
                                                levelOrder = selectedLevelOrder,
                                                pillar = newPillar,
                                                subType = computedSubType,
                                                raagOrTopic = newTitleEn.trim(),
                                                thaatOrGroup = thaatOrGroupVal,
                                                sourceId = newSourceId.trim().ifBlank { "ABGMV-L$selectedLevelOrder-ADM" },
                                                sourceCitation = currentEdit?.sourceCitation?.ifBlank { "Official ABGMV Admin Curriculum" }
                                                    ?: "Official ABGMV Admin Curriculum",
                                                titleEn = newTitleEn.trim(),
                                                titleHi = newTitleMr.trim().ifBlank { newTitleEn.trim() },
                                                titleMr = newTitleMr.trim().ifBlank { newTitleEn.trim() },
                                                bodyEn = newBodyEn.trim(),
                                                bodyHi = newBodyMr.trim().ifBlank { newBodyEn.trim() },
                                                bodyMr = newBodyMr.trim().ifBlank { newBodyEn.trim() },
                                                arohTokens = if (isRaag) newAroh.trim() else "",
                                                avrohTokens = if (isRaag) newAvroh.trim() else "",
                                                pakadTokens = if (isRaag) newPakad.trim() else "",
                                                palteTokens = if (isRaag) newPalte.trim() else "",
                                                bandishTitle = if (isRaag) newBandishTitle.trim() else "",
                                                bandishTaal = if (isRaag) newBandishTaal.trim() else "",
                                                bandishLyricsDevanagari = if (isRaag) newBandishLyricsDevanagari.trim() else "",
                                                bandishLyricsRoman = if (isRaag) newBandishLyricsRoman.trim() else "",
                                                taalBolGrid = if (isTaal) newTaalBolGrid.trim() else "",
                                                taalBeatsPerCycle = if (isTaal) newTaalBeats.toIntOrNull()?.coerceIn(0, 64) ?: 0 else 0,
                                                sharingTier = currentEdit?.sharingTier ?: "OFFICIAL",
                                                createdByRole = "ADMIN",
                                                studentNote = currentEdit?.studentNote.orEmpty(),
                                                contentVersion = (currentEdit?.contentVersion ?: 0) + 1,
                                                contentStatus = currentEdit?.contentStatus ?: "ACTIVE"
                                            )
                                        )
                                        resetForm()
                                        addEntryExpanded = false
                                    }
                                },
                                enabled = newTitleEn.isNotBlank() && newBodyEn.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_publish_curriculum_button")
                            ) {
                                Text(
                                    when {
                                        editingItem != null && isSignedIn -> "Publish Override Live"
                                        editingItem != null -> "Save Override Locally"
                                        isSignedIn -> "Publish Live to Shared Library"
                                        else -> "Save to This Device"
                                    }
                                )
                            }
                        }
                    }
                }

                val filtered = state.allCurriculum.filter {
                    it.levelOrder == selectedLevelOrder &&
                        (selectedPillar == "ALL" || it.pillar == selectedPillar) &&
                        it.sharingTier != "ONLY_ME"
                }
                items(filtered, key = { it.id }) { item ->
                    val isHidden = item.contentStatus != "ACTIVE"
                    ManuscriptCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusBadge(
                                        label = "${item.pillar} · ${item.contentSource} v${item.contentVersion}",
                                        containerColor = when (item.contentSource) {
                                            "CLOUD" -> ext.sageContainer
                                            "LOCAL_ADMIN" -> ext.saffronContainer
                                            else -> ext.tint
                                        },
                                        contentColor = when (item.contentSource) {
                                            "CLOUD" -> ext.sageLogged
                                            "LOCAL_ADMIN" -> ext.saffronToday
                                            else -> ext.ink
                                        }
                                    )
                                    if (isHidden) {
                                        StatusBadge(
                                            label = item.contentStatus,
                                            containerColor = MaterialTheme.colorScheme.errorContainer,
                                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                    }
                                    if (item.pillar == "RAAG") {
                                        val isVerified = item.sharingTier == "PUBLIC_APPROVED"
                                        StatusBadge(
                                            label = if (isVerified) "Verified" else "To be verified",
                                            containerColor = if (isVerified) ext.sageContainer else ext.saffronContainer,
                                            contentColor = if (isVerified) ext.sageLogged else ext.saffronToday
                                        )
                                    }
                                }
                                Text(item.sourceId, style = MaterialTheme.typography.labelSmall, color = ext.secondaryInk)
                            }
                            Text(item.localizedTitle(state.prefs.language), style = MaterialTheme.typography.titleSmall, color = ext.ink)
                            Text(item.localizedBody(state.prefs.language), style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk, maxLines = 3)
                            HorizontalDivider(color = ext.hairline)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { startEditing(item) },
                                    modifier = Modifier.testTag("admin_edit_${item.id}"),
                                    border = BorderStroke(1.dp, ext.hairline)
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Edit")
                                }
                                OutlinedButton(
                                    onClick = {
                                        onSetItemStatus(item, if (isHidden) "ACTIVE" else "HIDDEN")
                                    },
                                    modifier = Modifier.testTag("admin_toggle_${item.id}"),
                                    border = BorderStroke(1.dp, ext.hairline)
                                ) {
                                    Icon(
                                        imageVector = if (isHidden) Icons.Filled.Restore else Icons.Filled.VisibilityOff,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isHidden) "Restore" else "Hide")
                                }
                                if (item.pillar == "RAAG" && item.sharingTier == "TO_BE_VERIFIED") {
                                    OutlinedButton(
                                        onClick = { onVerifyItem(item) },
                                        modifier = Modifier.testTag("admin_verify_${item.id}"),
                                        border = BorderStroke(1.dp, ext.hairline)
                                    ) {
                                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Verified")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Public Content Review Queue (excludes private notes, group-only items, and homework)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    ManuscriptCard(useParchmentTint = true) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Public Naad Library Review Queue", style = MaterialTheme.typography.titleMedium, color = ext.ink)
                            Text(
                                text = "Private teacher notes, group-only resources, and private homework bypass this queue and are never shown here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk
                            )
                        }
                    }
                }

                items(state.publicSubmissions, key = { it.id }) { sub ->
                    var reviewNote by remember(sub.id) { mutableStateOf(sub.reviewerNote) }
                    ManuscriptCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(sub.title, style = MaterialTheme.typography.titleSmall, color = ext.ink, modifier = Modifier.weight(1f))
                                StatusBadge(
                                    label = sub.status,
                                    containerColor = when (sub.status) {
                                        "APPROVED" -> ext.sageContainer
                                        "RETURNED" -> MaterialTheme.colorScheme.primaryContainer
                                        else -> ext.saffronContainer
                                    },
                                    contentColor = when (sub.status) {
                                        "APPROVED" -> ext.sageLogged
                                        "RETURNED" -> MaterialTheme.colorScheme.onPrimaryContainer
                                        else -> ext.saffronToday
                                    }
                                )
                            }
                            Text("Contributor: ${sub.teacherName} · Level ${sub.levelOrder} · ${sub.pillar}", style = MaterialTheme.typography.bodySmall, color = ext.secondaryInk)
                            Text(sub.contentSummary, style = MaterialTheme.typography.bodyMedium, color = ext.ink)
                            Text("Attribution / Source: ${sub.sourceCitation}", style = MaterialTheme.typography.labelSmall, color = ext.secondaryInk)

                            if (sub.status == "PENDING") {
                                HorizontalDivider(color = ext.hairline)
                                OutlinedTextField(
                                    value = reviewNote,
                                    onValueChange = { reviewNote = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Accuracy & Attribution Review Note") }
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onReviewPublicSubmission(sub, true, reviewNote.ifBlank { "Verified against ABGMV source." }) },
                                        modifier = Modifier.weight(1f).testTag("admin_approve_${sub.id}")
                                    ) {
                                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Approve")
                                    }
                                    OutlinedButton(
                                        onClick = { onReviewPublicSubmission(sub, false, reviewNote.ifBlank { "Please verify source citation." }) },
                                        modifier = Modifier.weight(1f),
                                        border = BorderStroke(1.dp, ext.hairline)
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Return")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
