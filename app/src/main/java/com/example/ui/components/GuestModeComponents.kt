package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.auth.onGoogleSignInClicked
import com.example.model.NaadLanguage
import com.example.ui.theme.NaadTheme

@Composable
fun GuestDisclaimerBanner(
    language: NaadLanguage,
    onSignUpClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("guest_disclaimer_banner"),
        shape = RoundedCornerShape(18.dp),
        color = ext.saffronContainer,
        border = BorderStroke(1.dp, ext.saffronToday.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = if (compact) 12.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = ext.saffronToday.copy(alpha = 0.16f),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.LockOpen,
                            contentDescription = null,
                            tint = ext.saffronToday,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = if (isMr) {
                            "पाहुणे पूर्वदृश्य · प्रारंभिक खुले"
                        } else {
                            "Guest Preview · Prarambhik Open"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.ink
                    )
                    Text(
                        text = if (isMr) {
                            "प्रारंभिक धडे मोफत पहा. पुढील स्तर, रियाझ आणि गृहपाठासाठी Google ने साइन अप करा."
                        } else {
                            "Explore Prarambhik lessons free. Sign up with Google to unlock higher levels, Riyaaz, and Homework."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.secondaryInk
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onSignUpClick,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ext.accent,
                        contentColor = ext.canvasChipSelectedLabel
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("guest_banner_sign_up_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Login,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isMr) "साइन अप करा" else "Sign up to unlock",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun GuestUnlockDialog(
    language: NaadLanguage,
    lockedFeatureTitle: String?,
    onDismiss: () -> Unit,
    onSignedIn: () -> Unit = {}
) {
    val ext = NaadTheme.colors
    val isMr = language == NaadLanguage.MR
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    val heading = if (!lockedFeatureTitle.isNullOrBlank()) {
        if (isMr) "\"$lockedFeatureTitle\" अनलॉक करा" else "Unlock \"$lockedFeatureTitle\""
    } else {
        if (isMr) "संपूर्ण अभ्यासक्रम अनलॉक करा" else "Unlock Full Access"
    }

    AlertDialog(
        onDismissRequest = { if (!isSigningIn) onDismiss() },
        containerColor = ext.sheetBackground,
        icon = {
            Surface(
                shape = CircleShape,
                color = ext.saffronContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = ext.saffronToday,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        },
        title = {
            Text(
                text = heading,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = ext.ink
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isMr) {
                        "पाहुणे मोडमध्ये फक्त प्रारंभिक अभ्यासक्रम खुला आहे. पुढील स्तर, रियाझ आणि गृहपाठासाठी Google ने मोफत साइन अप करा."
                    } else {
                        "Guest mode includes Prarambhik only. Sign up free with Google to unlock higher levels, Riyaaz tracking, and Homework."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.secondaryInk
                )
                authError?.let { err ->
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
        confirmButton = {
            Button(
                onClick = {
                    isSigningIn = true
                    authError = null
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isSigningIn = false
                            onSignedIn()
                            onDismiss()
                        },
                        onAuthError = { msg ->
                            isSigningIn = false
                            authError = msg
                        },
                        scope = scope,
                        onAuthCancelled = { isSigningIn = false }
                    )
                },
                enabled = !isSigningIn,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("guest_dialog_sign_in_button")
            ) {
                if (isSigningIn) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (isMr) "साइन इन होत आहे..." else "Signing in...")
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Login,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isMr) "Google ने साइन अप करा" else "Sign up with Google",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSigningIn,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("guest_dialog_dismiss_button")
            ) {
                Text(if (isMr) "प्रारंभिक पहा" else "Stay in Prarambhik")
            }
        }
    )
}
