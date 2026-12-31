package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.model.UserRole
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

const val NAAD_GURU_EMAIL = "naadaguru@gmail.com"
const val NAAD_GURU_DISPLAY_NAME = "Naad Guru"
const val SHILPA_EMAIL = "shilpa.a.khopade@gmail.com"
const val AARNA_EMAIL = "aarna.khopade@gmail.com"
const val SAANVI_EMAIL = "saanvi.khopade@gmail.com"

val NAAD_ADMIN_EMAILS = setOf(
    NAAD_GURU_EMAIL
)

fun isGuruAdminEmail(email: String): Boolean =
    email.trim().lowercase() in NAAD_ADMIN_EMAILS

fun FirebaseUser?.isVerifiedNaadAdmin(): Boolean =
    this != null && isEmailVerified &&
        NAAD_ADMIN_EMAILS.any { it.equals(email, ignoreCase = true) }

fun allowedRolesForEmail(email: String, isVerifiedAdmin: Boolean): List<UserRole> {
    val normalized = email.trim().lowercase()
    return when {
        isVerifiedAdmin -> listOf(UserRole.TEACHER, UserRole.ADMIN)
        normalized in NAAD_ADMIN_EMAILS -> listOf(UserRole.TEACHER)
        normalized == SHILPA_EMAIL -> listOf(UserRole.STUDENT, UserRole.PARENT)
        normalized == AARNA_EMAIL || normalized == SAANVI_EMAIL -> listOf(UserRole.STUDENT)
        else -> listOf(UserRole.STUDENT, UserRole.TEACHER, UserRole.PARENT)
    }
}

fun defaultRoleForEmail(
    email: String,
    currentRole: UserRole,
    isVerifiedAdmin: Boolean
): UserRole {
    val allowed = allowedRolesForEmail(email, isVerifiedAdmin)
    return if (currentRole in allowed) currentRole else allowed.first()
}

fun defaultDisplayNameForEmail(email: String, rawName: String): String {
    val clean = rawName.trim()
    return if (
        isGuruAdminEmail(email) &&
        (clean.isBlank() || clean.contains("ananya", ignoreCase = true))
    ) {
        NAAD_GURU_DISPLAY_NAME
    } else {
        clean
    }
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

suspend fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager
): Boolean {
    if (Firebase.auth.currentUser != null) return true
    val activity = context.findActivity() ?: return false
    val clientId = runCatching { context.getString(R.string.default_web_client_id) }.getOrNull()
        ?.takeIf { it.isNotBlank() } ?: return false

    val autoOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(autoOption)
        .build()

    return try {
        val cred = credentialManager.getCredential(activity, request).credential
        if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
            Firebase.auth.signInWithCredential(
                GoogleAuthProvider.getCredential(token, null)
            ).await()
            true
        } else {
            false
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: NoCredentialException) {
        false
    } catch (_: GetCredentialCancellationException) {
        false
    } catch (e: Exception) {
        Log.d("Auth", "Silent auto sign-in unavailable: ${e.message}")
        false
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }

    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(
                    GoogleAuthProvider.getCredential(token, null)
                ).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type returned.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Sign in failed")
        }
    }
}

fun signOutGoogle(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onBeforeSignOut: suspend () -> Unit = {},
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            runCatching { onBeforeSignOut() }
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
