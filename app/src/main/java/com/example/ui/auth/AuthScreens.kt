package com.example.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.allowedRolesForEmail
import com.example.auth.attemptAutoSignIn
import com.example.auth.defaultDisplayNameForEmail
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOutGoogle
import com.example.data.local.AbgmvLevelEntity
import com.example.data.local.NaadSeedData
import com.example.model.NaadLanguage
import com.example.model.UserRole
import com.example.ui.AuthSessionState
import com.example.ui.components.JoinTeacherQrDialog
import com.example.ui.components.LanguagePillToggle
import com.example.ui.components.ManuscriptCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudentInviteData
import com.example.ui.components.localizedName
import com.example.ui.components.naadCanvasFilterChipBorder
import com.example.ui.components.naadCanvasFilterChipColors
import com.example.ui.localization.localizedName
import com.example.ui.localization.stringsFor
import com.example.ui.theme.NaadTheme

@Composable
fun AuthLoadingScreen(language: NaadLanguage) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    val spinnerColor = when {
        ext.isDarkCanvas && ext.accent != ext.canvas -> ext.accent
        ext.isDarkCanvas -> ext.onCanvas
        else -> MaterialTheme.colorScheme.primary
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ext.canvas,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                NaadEmblem(size = 88.dp, isMr = isMr)
                LearnExperienceImmerseHeadline(language = language)
                CircularProgressIndicator(
                    color = spinnerColor,
                    modifier = Modifier.size(26.dp),
                    strokeWidth = 2.5.dp
                )
                Text(
                    text = if (isMr) "खाते तपासत आहोत..." else "Checking account...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.onCanvasMuted
                )
            }
        }
    }
}

@Composable
fun WelcomeAuthScreen(
    language: NaadLanguage,
    onSelectLanguage: (NaadLanguage) -> Unit,
    onContinueAsGuest: () -> Unit
) {
    val ext = NaadTheme.colors
    val strings = remember(language) { stringsFor(language) }
    val isMr = language == NaadLanguage.MR
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isTryingAutoSignIn by remember { mutableStateOf(true) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isTryingAutoSignIn = true
        attemptAutoSignIn(context, credentialManager)
        isTryingAutoSignIn = false
    }

    val auraColor = when {
        ext.isDarkCanvas && ext.accent != ext.canvas -> ext.accent.copy(alpha = 0.16f)
        ext.isDarkCanvas -> Color.White.copy(alpha = 0.12f)
        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ext.canvas,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(auraColor, Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.30f),
                            radius = size.minDimension * 0.72f
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.30f),
                        radius = size.minDimension * 0.72f
                    )
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    LanguagePillToggle(
                        language = language,
                        onSelectLanguage = onSelectLanguage
                    )
                }

                Column(
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(26.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        NaadEmblem(size = 104.dp, isMr = isMr)
                        LearnExperienceImmerseHeadline(language = language)
                    }

                    ManuscriptCard(useParchmentTint = false) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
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
                                enabled = !isSigningIn && !isTryingAutoSignIn,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("auth_google_sign_in_button")
                            ) {
                                if (isSigningIn || isTryingAutoSignIn) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = if (isTryingAutoSignIn) {
                                            if (isMr) "तपासत आहोत..." else "Checking account..."
                                        } else {
                                            if (isMr) "साइन इन होत आहे..." else "Signing in..."
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Login,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = strings.signInWithGoogle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = onContinueAsGuest,
                                enabled = !isSigningIn && !isTryingAutoSignIn,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ext.hairline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .testTag("auth_continue_guest_button")
                            ) {
                                Text(
                                    text = if (isMr) "पाहुणे म्हणून पुढे जा" else "Continue as Guest",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ext.ink
                                )
                            }

                            authError?.let { err ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = err,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            Text(
                                text = if (isMr) {
                                    "पाहुणे: प्रारंभिक स्तर · सर्व स्तरांसाठी साइन इन करा"
                                } else {
                                    "Guest includes Prarambhik · Sign in for all levels"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.secondaryInk,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun LearnExperienceImmerseHeadline(language: NaadLanguage) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    val highlightColor = when {
        ext.isDarkCanvas && ext.accent != ext.canvas -> ext.accent
        ext.isDarkCanvas -> Color(0xFFFDE68A)
        else -> MaterialTheme.colorScheme.primary
    }
    val headline = buildAnnotatedString {
        withStyle(SpanStyle(color = ext.onCanvas)) {
            append(if (isMr) "शिका, अनुभवा, " else "Learn, Experience, ")
        }
        withStyle(SpanStyle(color = highlightColor)) {
            append(if (isMr) "तल्लीन व्हा" else "Immerse")
        }
    }
    Text(
        text = headline,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("auth_hero_headline")
    )
}

@Composable
fun FirstTimeOnboardingScreen(
    state: AuthSessionState.NeedsOnboarding,
    levels: List<AbgmvLevelEntity>,
    initialLanguage: NaadLanguage,
    pendingInvite: StudentInviteData? = null,
    onConsumePendingInvite: () -> Unit = {},
    onCompleteSignUp: (
        displayName: String,
        role: UserRole,
        approvedLevelOrder: Int,
        language: NaadLanguage,
        invitedTeacherEmail: String?,
        invitedTeacherName: String?
    ) -> Unit,
    onBeforeSignOut: suspend () -> Unit
) {
    val ext = NaadTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var language by remember(state.uid) { mutableStateOf(initialLanguage) }
    val isMr = language == NaadLanguage.MR

    val availableRoles = remember(state.email, state.isVerifiedAdmin) {
        allowedRolesForEmail(state.email, state.isVerifiedAdmin)
    }

    var displayName by remember(state.uid) {
        mutableStateOf(defaultDisplayNameForEmail(state.email, state.suggestedName))
    }
    var selectedRole by remember(state.uid) {
        mutableStateOf(availableRoles.first())
    }
    var selectedLevelOrder by remember(state.uid) { mutableIntStateOf(1) }
    var invitedTeacher by remember(state.uid) { mutableStateOf<StudentInviteData?>(null) }
    var showJoinQrDialog by remember { mutableStateOf(false) }

    LaunchedEffect(pendingInvite) {
        if (pendingInvite != null) {
            invitedTeacher = pendingInvite
            if (UserRole.STUDENT in availableRoles) {
                selectedRole = UserRole.STUDENT
            }
            selectedLevelOrder = pendingInvite.defaultLevel.coerceIn(1, 7)
            onConsumePendingInvite()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ext.canvas,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NaadEmblem(size = 44.dp, isMr = isMr)
                        Column {
                            Text(
                                text = if (isMr) "तुमचे स्वागत आहे" else "Set Up Your Account",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = ext.ink
                            )
                            if (state.email.isNotBlank()) {
                                Text(
                                    text = state.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.secondaryInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    TextButton(
                        onClick = {
                            signOutGoogle(
                                credentialManager = credentialManager,
                                scope = scope,
                                onBeforeSignOut = onBeforeSignOut
                            )
                        },
                        enabled = !state.isSubmitting,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("onboarding_switch_account_button")
                    ) {
                        Text(if (isMr) "खाते बदला" else "Switch")
                    }
                }

                ManuscriptCard(useParchmentTint = true) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = if (isMr) "१. तुमचे नाव व भाषा" else "1. Display Name & Language",
                            style = MaterialTheme.typography.titleSmall,
                            color = ext.ink
                        )

                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it.take(80) },
                            label = {
                                Text(if (isMr) "पूर्ण नाव *" else "Your Name *")
                            },
                            placeholder = {
                                Text(if (isMr) "उदा. सान्वी खोपडे" else "e.g. Saanvi Khopade")
                            },
                            singleLine = true,
                            enabled = !state.isSubmitting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_name_input")
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NaadLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = language == lang,
                                    onClick = { language = lang },
                                    label = { Text(lang.nativeLabel) },
                                    colors = naadCanvasFilterChipColors(),
                                    border = naadCanvasFilterChipBorder(language == lang),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("onboarding_lang_${lang.code.lowercase()}")
                                )
                            }
                        }
                    }
                }

                ManuscriptCard {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isMr) "२. तुमची भूमिका निवडा" else "2. Choose Your Role",
                            style = MaterialTheme.typography.titleSmall,
                            color = ext.ink
                        )
                        Text(
                            text = if (isMr) {
                                "तुम्ही तुमची भूमिका व स्तर नंतर प्रोफाइलमध्ये बदलू शकता."
                            } else {
                                "You can modify your role and level later from Profile."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.secondaryInk
                        )
                        availableRoles.forEach { role ->
                            val selected = selectedRole == role
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = !state.isSubmitting) { selectedRole = role }
                                    .testTag("onboarding_role_${role.name.lowercase()}"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else ext.card,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else ext.hairline
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = roleIcon(role),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = role.localizedName(language),
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                            color = ext.ink
                                        )
                                        Text(
                                            text = roleDescription(role, isMr),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ext.secondaryInk
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = if (isMr) "निवडलेली भूमिका" else "Selected role",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (selectedRole == UserRole.STUDENT) {
                    ManuscriptCard {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (isMr) "३. सुरुवातीचा ABGMV स्तर" else "3. Starting ABGMV Level",
                                style = MaterialTheme.typography.titleSmall,
                                color = ext.ink
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val levelList = levels.ifEmpty { NaadSeedData.levels }
                                levelList.forEach { lvl ->
                                    val isSelected = selectedLevelOrder == lvl.levelOrder
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedLevelOrder = lvl.levelOrder },
                                        label = {
                                            Text(lvl.localizedName(language).substringBefore(" ("))
                                        },
                                        colors = naadCanvasFilterChipColors(),
                                        border = naadCanvasFilterChipBorder(isSelected),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("onboarding_level_${lvl.levelOrder}")
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val linked = invitedTeacher
                                if (linked != null) {
                                    StatusBadge(
                                        label = linked.teacherName.ifBlank { linked.teacherEmail },
                                        containerColor = ext.sageContainer,
                                        contentColor = ext.sageLogged
                                    )
                                    Spacer(Modifier.weight(1f))
                                }
                                OutlinedButton(
                                    onClick = { showJoinQrDialog = true },
                                    border = BorderStroke(1.dp, ext.hairline),
                                    modifier = Modifier
                                        .then(if (linked == null) Modifier.fillMaxWidth() else Modifier)
                                        .heightIn(min = 48.dp)
                                        .testTag("onboarding_join_qr_btn")
                                ) {
                                    Icon(Icons.Filled.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        if (linked != null) {
                                            if (isMr) "बदला" else "Change"
                                        } else {
                                            if (isMr) "गुरु QR ने सामील व्हा" else "Join Guru via QR"
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                state.errorMessage?.let { err ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                val canSubmit = displayName.trim().isNotEmpty() && !state.isSubmitting
                Button(
                    onClick = {
                        val effectiveLevel = if (selectedRole == UserRole.STUDENT) {
                            selectedLevelOrder
                        } else {
                            7
                        }
                        onCompleteSignUp(
                            displayName.trim(),
                            selectedRole,
                            effectiveLevel,
                            language,
                            invitedTeacher?.teacherEmail,
                            invitedTeacher?.teacherName
                        )
                    },
                    enabled = canSubmit,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("onboarding_submit_button")
                ) {
                    if (state.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(if (isMr) "प्रोफाइल तयार होत आहे..." else "Creating your profile...")
                    } else {
                        Text(
                            text = if (isMr) "प्रोफाइल तयार करा आणि सुरू करा" else "Create Profile & Enter Naad",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showJoinQrDialog) {
        JoinTeacherQrDialog(
            isMr = isMr,
            onDismiss = { showJoinQrDialog = false },
            onJoinInvite = { invite ->
                invitedTeacher = invite
                selectedLevelOrder = invite.defaultLevel.coerceIn(1, 7)
            }
        )
    }
}

@Composable
fun AuthErrorScreen(
    message: String,
    language: NaadLanguage,
    onRetry: () -> Unit,
    onBeforeSignOut: suspend () -> Unit
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ext.canvas,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            ManuscriptCard(modifier = Modifier.widthIn(max = 460.dp)) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    NaadEmblem(size = 64.dp, isMr = isMr)
                    StatusBadge(
                        label = if (isMr) "कनेक्शन त्रुटी" else "Account Verification Issue",
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.ink,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onRetry,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("auth_retry_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (isMr) "पुन्हा प्रयत्न करा" else "Retry")
                    }
                    OutlinedButton(
                        onClick = {
                            signOutGoogle(
                                credentialManager = credentialManager,
                                scope = scope,
                                onBeforeSignOut = onBeforeSignOut
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("auth_sign_out_button")
                    ) {
                        Icon(Icons.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (isMr) "साइन आउट" else "Sign Out")
                    }
                }
            }
        }
    }
}

@Composable
private fun NaadEmblem(size: androidx.compose.ui.unit.Dp, isMr: Boolean = false) {
    val ext = NaadTheme.colors
    Surface(
        shape = CircleShape,
        color = ext.canvas,
        border = BorderStroke(2.dp, ext.canvasChipSelectedBorder),
        shadowElevation = 4.dp,
        modifier = Modifier.size(size)
    ) {
        Image(
            painter = painterResource(id = R.drawable.naad_logo_royal_1797628833443),
            contentDescription = if (isMr) "नाद चिन्ह" else "Naad Emblem",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        )
    }
}

private fun roleIcon(role: UserRole): ImageVector = when (role) {
    UserRole.STUDENT -> Icons.Filled.MusicNote
    UserRole.TEACHER -> Icons.Filled.School
    UserRole.PARENT -> Icons.Filled.SupervisorAccount
    UserRole.ADMIN -> Icons.Filled.VerifiedUser
}

private fun roleDescription(role: UserRole, isMr: Boolean): String = when (role) {
    UserRole.STUDENT -> if (isMr) "राग, ताल, रियाझ, गृहपाठ आणि प्रश्नमंजुषा" else "Raags, Taals, Riyaaz, homework & quizzes"
    UserRole.TEACHER -> if (isMr) "विद्यार्थी, सराव योजना, गृहपाठ व साहित्य" else "Students, practice plans, homework & content"
    UserRole.PARENT -> if (isMr) "विद्यार्थ्यांच्या प्रगतीचे वाचन व सराव" else "Read-only progress tracking & practice quizzes"
    UserRole.ADMIN -> if (isMr) "७ स्तर अभ्यासक्रम ग्रंथालय आणि सर्व्हर व्यवस्था" else "Manage 7 ABGMV levels & shared curriculum"
}
