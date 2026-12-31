package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.firebase.configureAppCheck
import com.example.model.NaadThemePalette
import com.example.ui.AuthSessionState
import com.example.ui.NaadAppShell
import com.example.ui.NaadViewModel
import com.example.ui.auth.AuthErrorScreen
import com.example.ui.auth.AuthLoadingScreen
import com.example.ui.auth.FirstTimeOnboardingScreen
import com.example.ui.auth.WelcomeAuthScreen
import com.example.ui.theme.NaadTheme

class MainActivity : ComponentActivity() {

    private val naadViewModel: NaadViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Mandatory: Initialize Firebase App Check with intent BEFORE UI / ViewModel Firebase usage
        configureAppCheck(this, intent)
        naadViewModel.consumeIncomingInviteUri(intent?.dataString)
        enableEdgeToEdge()
        setContent {
            val appState by naadViewModel.appState.collectAsStateWithLifecycle()
            val authState by naadViewModel.authSessionState.collectAsStateWithLifecycle()
            val pendingInvite by naadViewModel.pendingInvite.collectAsStateWithLifecycle()
            val palette = appState.prefs.themePalette
            val isDarkCanvas = palette == NaadThemePalette.ROYAL_PURPLE_GOLD ||
                palette == NaadThemePalette.ARCHIVAL_SINDOOR
            LaunchedEffect(isDarkCanvas) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !isDarkCanvas
                controller.isAppearanceLightNavigationBars = true
            }
            NaadTheme(palette = palette) {
                when (val session = authState) {
                    AuthSessionState.Checking -> {
                        AuthLoadingScreen(language = appState.prefs.language)
                    }
                    AuthSessionState.SignedOut -> {
                        WelcomeAuthScreen(
                            language = appState.prefs.language,
                            onSelectLanguage = { naadViewModel.setLanguage(it) },
                            onContinueAsGuest = { naadViewModel.enterGuestMode() }
                        )
                    }
                    AuthSessionState.Guest -> {
                        NaadAppShell(
                            viewModel = naadViewModel,
                            authSession = session
                        )
                    }
                    is AuthSessionState.NeedsOnboarding -> {
                        key(session.uid) {
                            FirstTimeOnboardingScreen(
                                state = session,
                                levels = appState.levels,
                                initialLanguage = appState.prefs.language,
                                pendingInvite = pendingInvite,
                                onConsumePendingInvite = { naadViewModel.clearPendingInvite() },
                                onCompleteSignUp = { name, role, levelOrder, lang, teacherEmail, teacherName ->
                                    naadViewModel.completeSignUpOnboarding(
                                        displayName = name,
                                        role = role,
                                        approvedLevelOrder = levelOrder,
                                        language = lang,
                                        invitedTeacherEmail = teacherEmail,
                                        invitedTeacherName = teacherName
                                    )
                                },
                                onBeforeSignOut = { naadViewModel.prepareForSignOut() }
                            )
                        }
                    }
                    is AuthSessionState.Error -> {
                        AuthErrorScreen(
                            message = session.message,
                            language = appState.prefs.language,
                            onRetry = { naadViewModel.retryAuthProfileLoad() },
                            onBeforeSignOut = { naadViewModel.prepareForSignOut() }
                        )
                    }
                    is AuthSessionState.Ready -> {
                        key(session.uid) {
                            NaadAppShell(
                                viewModel = naadViewModel,
                                authSession = session
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        naadViewModel.consumeIncomingInviteUri(intent.dataString)
    }
}
