package com.example.ui.admin

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.onGoogleSignInClicked
import com.example.data.local.CurriculumItemEntity
import com.example.data.local.PublicSubmissionEntity
import com.example.model.NaadLanguage
import com.example.model.SaTonic
import com.example.ui.NaadAppState
import com.example.ui.SharedCloudStatus
import com.example.ui.components.ExpandableSectionCard
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.localizedBody
import com.example.ui.components.localizedName
import com.example.ui.components.localizedTitle
import com.example.ui.localization.NaadStrings
import com.example.ui.theme.NaadTheme

private data class AdminLibraryTile(
    val pillar: String,
    val title: String,
    val countLabel: String,
    @param:DrawableRes val iconRes: Int,
    val testTag: String
)

/**
 * Clean Curriculum Library mirroring the Student Dashboard tile layout,
 * where every Raag, Taal, Theory lesson, and Chart is directly editable.
 * Public Review Queue is intentionally removed.
 */
@Composable
fun AdminWorkspaceScreen(
    state: NaadAppState,
    strings: NaadStrings,
    sharedCloudStatus: SharedCloudStatus,
    onSaveCurriculumItem: (CurriculumItemEntity) -> Unit,
    onSetItemStatus: (CurriculumItemEntity, String) -> Unit,
    onVerifyItem: (CurriculumItemEntity) -> Unit = {},
    onSaveServerConfig: (announcement: String, featuredRaagId: String, activeExamTerm: String, defaultSaTonic: String) -> Unit,
    onReviewPublicSubmission: (PublicSubmissionEntity, Boolean, String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val ext = NaadTheme.colors
    val language = state.prefs.language
    val isMr = language == NaadLanguage.MR
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var activePillar by remember { mutableStateOf<String?>(null) }
    var raagEditorItem by remember { mutableStateOf<CurriculumItemEntity?>(null) }
    var itemEditorTarget by remember { mutableStateOf<Pair<String, CurriculumItemEntity?>?>(null) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    // Server Variables (collapsed cleanly below the library grid)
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

    // Track which level accordions are expanded (Prarambhik Level 1 expanded by default)
    val expandedLevels = remember {
        mutableStateMapOf(1 to true)
    }

    val isSignedIn = !sharedCloudStatus.signedInEmail.isNullOrBlank()
    val allItems = remember(state.allCurriculum) {
        state.allCurriculum.filter { it.sharingTier != "ONLY_ME" }
    }

    BackHandler(enabled = activePillar != null) {
        activePillar = null
    }

    if (activePillar == null) {
        // Home: Clean 2×2 Curriculum Library Grid matching StudentDashboardScreen
        val raagCount = allItems.count { it.pillar == "RAAG" }
        val taalCount = allItems.count { it.pillar == "TAALS" }
        val theoryCount = allItems.count { it.pillar == "THEORY" }
        val chartCount = allItems.count { it.pillar == "CHARTS" }

        val tileRows = listOf(
            listOf(
                AdminLibraryTile(
                    pillar = "RAAG",
                    title = AdminRaagOptions.pillarLabel("RAAG", language),
                    countLabel = if (isMr) "$raagCount संपादनयोग्य" else "$raagCount editable",
                    iconRes = R.drawable.img_home_raags,
                    testTag = "admin_library_tile_raag"
                ),
                AdminLibraryTile(
                    pillar = "TAALS",
                    title = AdminRaagOptions.pillarLabel("TAALS", language),
                    countLabel = if (isMr) "$taalCount संपादनयोग्य" else "$taalCount editable",
                    iconRes = R.drawable.img_home_taals,
                    testTag = "admin_library_tile_taals"
                )
            ),
            listOf(
                AdminLibraryTile(
                    pillar = "THEORY",
                    title = AdminRaagOptions.pillarLabel("THEORY", language),
                    countLabel = if (isMr) "$theoryCount संपादनयोग्य" else "$theoryCount editable",
                    iconRes = R.drawable.img_home_theory,
                    testTag = "admin_library_tile_theory"
                ),
                AdminLibraryTile(
                    pillar = "CHARTS",
                    title = AdminRaagOptions.pillarLabel("CHARTS", language),
                    countLabel = if (isMr) "$chartCount संपादनयोग्य" else "$chartCount editable",
                    iconRes = R.drawable.img_home_quizzes,
                    testTag = "admin_library_tile_charts"
                )
            )
        )

        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Slim sync status row
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.card,
                    border = BorderStroke(1.dp, ext.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (sharedCloudStatus.isLiveConnected) {
                                    Icons.Filled.CloudDone
                                } else {
                                    Icons.Filled.CloudOff
                                },
                                contentDescription = null,
                                tint = if (sharedCloudStatus.isLiveConnected) ext.sageLogged else ext.saffronToday,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isSignedIn) {
                                    if (isMr) "${strings.adminContentTitle} · थेट सिंक सुरू" else "${strings.adminContentTitle} · Live synced"
                                } else {
                                    if (isMr) "${strings.adminContentTitle} · स्थानिक मोड" else "${strings.adminContentTitle} · Local mode"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = ext.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (!isSignedIn) {
                            OutlinedButton(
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
                                border = BorderStroke(1.dp, ext.hairline),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("admin_google_sign_in_button")
                            ) {
                                if (isSigningIn) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Text(if (isMr) "साइन इन" else "Sign in")
                                }
                            }
                        } else {
                            StatusBadge(
                                label = if (isMr) "${sharedCloudStatus.syncedCount} सिंक झाले" else "${sharedCloudStatus.syncedCount} synced",
                                containerColor = ext.sageContainer,
                                contentColor = ext.sageLogged
                            )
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

                // 2×2 Curriculum Library tiles matching Student Dashboard
                tileRows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        pair.forEach { tile ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 152.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable { activePillar = tile.pillar }
                                    .testTag(tile.testTag),
                                shape = RoundedCornerShape(22.dp),
                                color = ext.card,
                                shadowElevation = if (ext.isDarkCanvas) 4.dp else 1.5.dp,
                                border = BorderStroke(1.dp, if (ext.isDarkCanvas) ext.cardBorder else ext.hairline)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 152.dp)
                                        .padding(horizontal = 16.dp, vertical = 20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
                                ) {
                                    Image(
                                        painter = painterResource(id = tile.iconRes),
                                        contentDescription = tile.title,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(56.dp)
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = tile.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ext.ink,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = tile.countLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Neatly collapsed App Settings (Server Variables)
                val activeRaags = remember(allItems) {
                    allItems.filter { it.pillar == "RAAG" && it.contentStatus == "ACTIVE" }
                }
                ExpandableSectionCard(
                    title = if (isMr) "ॲप सेटिंग्ज" else "App Settings",
                    summary = if (isMr) "सूचना फलक, विशेष राग, परीक्षा सत्र व मूळ सा" else "Banner, featured Raag, exam term & default Sa",
                    expanded = configExpanded,
                    onToggle = { configExpanded = !configExpanded },
                    leadingIcon = Icons.Filled.Tune
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = cfgAnnouncement,
                            onValueChange = { cfgAnnouncement = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                Text(
                                    if (isMr) "सूचना फलक (रिकामे = लपवलेले)" else "Announcement Banner (blank = hidden)"
                                )
                            },
                            minLines = 2
                        )
                        OutlinedTextField(
                            value = cfgExamTerm,
                            onValueChange = { cfgExamTerm = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(if (isMr) "सक्रिय परीक्षा सत्र" else "Active Exam Term") },
                            singleLine = true
                        )
                        Text(if (isMr) "विशेष राग" else "Featured Raag", style = MaterialTheme.typography.labelLarge, color = ext.ink)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = cfgFeaturedRaagId.isBlank(),
                                onClick = { cfgFeaturedRaagId = "" },
                                label = { Text(if (isMr) "काही नाही" else "None") }
                            )
                            activeRaags.forEach { raag ->
                                FilterChip(
                                    selected = cfgFeaturedRaagId == raag.id,
                                    onClick = { cfgFeaturedRaagId = raag.id },
                                    label = {
                                        Text(
                                            if (isMr) {
                                                raag.localizedTitle(language).substringBefore("—").trim()
                                            } else {
                                                raag.raagOrTopic.ifBlank { raag.titleEn }
                                            }
                                        )
                                    }
                                )
                            }
                        }
                        Text(if (isMr) "मूळ सा स्वर (श्रुती)" else "Default Sa Tonic", style = MaterialTheme.typography.labelLarge, color = ext.ink)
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
                                onSaveServerConfig(cfgAnnouncement, cfgFeaturedRaagId, cfgExamTerm, cfgDefaultTonic)
                                configExpanded = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_save_server_config_button")
                        ) {
                            Text(
                                if (isSignedIn) {
                                    if (isMr) "ॲप सेटिंग्ज प्रकाशित करा" else "Publish App Settings"
                                } else {
                                    if (isMr) "स्थानिक पातळीवर जतन करा" else "Save Locally"
                                }
                            )
                        }
                    }
                }
            }
        }
    } else {
        // Inside selected Pillar: clean collapsible ABGMV Levels (L1 expanded by default)
        val pillar = activePillar!!
        val pillarTitle = AdminRaagOptions.pillarLabel(pillar, language)
        val itemsForPillar = remember(allItems, pillar) {
            allItems.filter { it.pillar == pillar }
        }

        Column(
            modifier = modifier
                .fillMaxSize()
                .widthIn(max = 920.dp)
        ) {
            // Clean header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = { activePillar = null }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isMr) "ग्रंथालयाकडे परत" else "Back to library",
                            tint = ext.onCanvas
                        )
                    }
                    Text(
                        text = pillarTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.onCanvas,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = {
                        if (pillar == "RAAG") {
                            raagEditorItem = CurriculumItemEntity(
                                id = "raag_adm_${System.currentTimeMillis()}",
                                levelOrder = 1,
                                pillar = "RAAG",
                                subType = "RAAG_COMPLETE",
                                raagOrTopic = "New Raag",
                                thaatOrGroup = "Bilawal Thaat",
                                sourceId = "ABGMV-L1-CUSTOM",
                                sourceCitation = "Official ABGMV Admin Curriculum",
                                titleEn = "New Raag",
                                titleHi = "नवीन राग",
                                titleMr = "नवीन राग",
                                bodyEn = "Thaat: Bilawal | Vadi: Sa | Samvadi: Pa | Jaati: Sampoorna–Sampoorna | Time: Morning (1st Prahar).",
                                bodyHi = "",
                                bodyMr = buildRaagBodyMr(
                                    thaat = "Bilawal Thaat",
                                    vadi = "Sa",
                                    samvadi = "Pa",
                                    jaati = "Sampoorna–Sampoorna",
                                    time = "Morning (1st Prahar)",
                                    extraNotes = ""
                                ),
                                sharingTier = "OFFICIAL",
                                createdByRole = "ADMIN",
                                contentVersion = 0
                            )
                        } else {
                            itemEditorTarget = pillar to null
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .testTag("admin_add_pillar_item")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isMr) "जोडा" else "Add")
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.levels, key = { it.levelOrder }) { level ->
                    val levelItems = itemsForPillar.filter { it.levelOrder == level.levelOrder }
                    val isExpanded = expandedLevels[level.levelOrder] == true
                    val chevronRotation by animateFloatAsState(
                        targetValue = if (isExpanded) 180f else 0f,
                        label = "admin_level_chevron_${level.levelOrder}"
                    )

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { expandedLevels[level.levelOrder] = !isExpanded }
                                .padding(horizontal = 4.dp, vertical = 10.dp)
                                .testTag("admin_level_accordion_${level.levelOrder}"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = run {
                                        val prefix = if (isMr) "स्तर ${com.example.ui.student.toDevanagariDigits(level.levelOrder.toString())}" else "L${level.levelOrder}"
                                        "$prefix: ${level.localizedName(state.prefs.language).substringBefore(" (")}"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ext.onCanvas,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                StatusBadge(
                                    label = "${levelItems.size}",
                                    containerColor = if (levelItems.isNotEmpty()) ext.tint else ext.canvasChipContainer,
                                    contentColor = if (levelItems.isNotEmpty()) ext.ink else ext.onCanvasMuted
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = if (isExpanded) {
                                    if (isMr) "बंद करा" else "Collapse"
                                } else {
                                    if (isMr) "उघडा" else "Expand"
                                },
                                tint = ext.onCanvas,
                                modifier = Modifier
                                    .size(22.dp)
                                    .rotate(chevronRotation)
                            )
                        }

                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp, bottom = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (levelItems.isEmpty()) {
                                    Text(
                                        text = if (isMr) {
                                            "या स्तरावर अद्याप कोणतेही $pillarTitle उपलब्ध नाहीत."
                                        } else {
                                            "No $pillarTitle in this level yet."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.onCanvasMuted,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                                    )
                                } else {
                                    levelItems.forEach { item ->
                                        val isHidden = item.contentStatus != "ACTIVE"
                                        val summaryLine = if (item.pillar == "RAAG") {
                                            val meta = parseRaagMetadata(item.bodyEn, item.thaatOrGroup)
                                            "${AdminRaagOptions.thaatLabel(meta.thaat, language)} · ${AdminRaagOptions.vadiLabel(meta.vadi, language)}/${AdminRaagOptions.vadiLabel(meta.samvadi, language)} · ${AdminRaagOptions.jaatiLabel(meta.jaati, language)}"
                                        } else {
                                            item.localizedBody(language).lineSequence().firstOrNull().orEmpty()
                                        }
                                        val itemDisplayTitle = if (item.pillar == "RAAG") {
                                            if (isMr) {
                                                item.localizedTitle(language).substringBefore("—").trim()
                                            } else {
                                                item.raagOrTopic.ifBlank { item.localizedTitle(language) }
                                            }
                                        } else {
                                            item.localizedTitle(language)
                                        }
                                        ManuscriptCard {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        if (item.pillar == "RAAG") {
                                                            raagEditorItem = item
                                                        } else {
                                                            itemEditorTarget = item.pillar to item
                                                        }
                                                    }
                                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                                    .testTag("admin_edit_${item.id}"),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = itemDisplayTitle,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = ext.ink,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = summaryLine,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = ext.secondaryInk,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        StatusBadge(
                                                            label = "${item.contentSource} v${item.contentVersion}",
                                                            containerColor = ext.tint,
                                                            contentColor = ext.ink
                                                        )
                                                        if (isHidden) {
                                                            StatusBadge(
                                                                label = if (isMr) "लपवलेले" else "HIDDEN",
                                                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                                                            )
                                                        }
                                                    }
                                                }
                                                IconButton(
                                                    onClick = {
                                                        if (item.pillar == "RAAG") {
                                                            raagEditorItem = item
                                                        } else {
                                                            itemEditorTarget = item.pillar to item
                                                        }
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Edit,
                                                        contentDescription = if (isMr) "$itemDisplayTitle संपादित करा" else "Edit $itemDisplayTitle",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        onSetItemStatus(item, if (isHidden) "ACTIVE" else "HIDDEN")
                                                    },
                                                    modifier = Modifier.testTag("admin_toggle_${item.id}")
                                                ) {
                                                    Icon(
                                                        imageVector = if (isHidden) Icons.Filled.Restore else Icons.Filled.VisibilityOff,
                                                        contentDescription = if (isHidden) {
                                                            if (isMr) "पुन्हा दाखवा" else "Restore"
                                                        } else {
                                                            if (isMr) "लपवा" else "Hide"
                                                        },
                                                        tint = ext.secondaryInk,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = ext.onCanvas.copy(alpha = 0.14f))
                    }
                }
            }
        }
    }

    raagEditorItem?.let { raagToEdit ->
        AdminRaagEditorDialog(
            raag = raagToEdit,
            levels = state.levels,
            language = state.prefs.language,
            notationSystem = state.prefs.notationSystem,
            isSignedIn = isSignedIn,
            onDismiss = { raagEditorItem = null },
            onConfirmSave = { updated ->
                onSaveCurriculumItem(updated)
                raagEditorItem = null
            }
        )
    }

    itemEditorTarget?.let { (pillar, existing) ->
        AdminItemEditorDialog(
            existingItem = existing,
            pillar = pillar,
            defaultLevelOrder = 1,
            levels = state.levels,
            language = state.prefs.language,
            isSignedIn = isSignedIn,
            onDismiss = { itemEditorTarget = null },
            onConfirmSave = { updated ->
                onSaveCurriculumItem(updated)
                itemEditorTarget = null
            }
        )
    }
}
