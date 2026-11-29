package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class GoogleSignInCancelledException : Exception("Google Sign-In cancelled by user")

object GoogleAuthHelper {

    fun currentUserOrNull(): FirebaseUser? {
        return runCatching { Firebase.auth.currentUser }.getOrNull()
    }

    /**
     * Resolves the Google Services generated `default_web_client_id` string resource dynamically
     * so release CI builds without a committed `google-services.json` still compile cleanly.
     */
    @SuppressLint("DiscouragedApi")
    private fun resolveWebClientId(context: Context): String {
        val resId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        if (resId == 0) return ""
        return runCatching { context.getString(resId) }.getOrNull().orEmpty().trim()
    }

    fun authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
        val firebaseAuth = runCatching { Firebase.auth }.getOrNull()
        if (firebaseAuth == null) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser)
        }
        firebaseAuth.addAuthStateListener(listener)
        trySend(firebaseAuth.currentUser)
        awaitClose {
            firebaseAuth.removeAuthStateListener(listener)
        }
    }

    /**
     * Silently signs in a returning/reinstalled user if they previously authorized an account
     * on this device, using GetGoogleIdOption with filterByAuthorizedAccounts = true.
     */
    suspend fun attemptAutoSignIn(activityContext: Context): Result<FirebaseUser?> {
        val existingUser = currentUserOrNull()
        if (existingUser != null) {
            return Result.success(existingUser)
        }

        val webClientId = resolveWebClientId(activityContext)
        if (webClientId.isBlank()) {
            Log.w("Auth", "default_web_client_id is missing; skipping auto sign-in")
            return Result.success(null)
        }

        val credentialManager = CredentialManager.create(activityContext)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(true)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return try {
            val response = credentialManager.getCredential(
                request = request,
                context = activityContext
            )
            val user = exchangeCredentialForFirebaseUser(response.credential)
            Result.success(user)
        } catch (e: NoCredentialException) {
            Log.w("Auth", "No previously authorized Google account for silent auto sign-in", e)
            Result.success(null)
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Auto sign-in dismissed by user", e)
            Result.success(null)
        } catch (e: GetCredentialException) {
            Log.w("Auth", "Auto sign-in unavailable: ${e.message}", e)
            Result.success(null)
        } catch (e: Exception) {
            Log.e("Auth", "Unexpected error during auto sign-in", e)
            Result.failure(e)
        }
    }

    /**
     * Launches the interactive Google Sign-In bottom sheet when the user taps Sync with Gmail.
     */
    suspend fun signInWithGoogle(activityContext: Context): Result<FirebaseUser> {
        val webClientId = resolveWebClientId(activityContext)
        if (webClientId.isBlank()) {
            val err = IllegalStateException("Google Sign-In client ID is not configured in this build")
            Log.e("Auth", err.message, err)
            return Result.failure(err)
        }

        val credentialManager = CredentialManager.create(activityContext)
        val signInOption = GetSignInWithGoogleOption.Builder(webClientId)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        return try {
            val response = credentialManager.getCredential(
                request = request,
                context = activityContext
            )
            val user = exchangeCredentialForFirebaseUser(response.credential)
                ?: return Result.failure(IllegalStateException("Google Sign-In succeeded but returned no Firebase user"))
            Result.success(user)
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "User cancelled Google Sign-In", e)
            Result.failure(GoogleSignInCancelledException())
        } catch (e: GetCredentialException) {
            Log.e("Auth", "Google Sign-In credential error: ${e.message}", e)
            Result.failure(e)
        } catch (e: Exception) {
            Log.e("Auth", "Unexpected Google Sign-In failure: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun signOut(context: Context) {
        withContext(NonCancellable) {
            runCatching { Firebase.auth.signOut() }
                .onFailure { Log.w("Auth", "Firebase signOut warning", it) }
            runCatching {
                CredentialManager.create(context.applicationContext)
                    .clearCredentialState(ClearCredentialStateRequest())
            }.onFailure { Log.w("Auth", "CredentialManager clearCredentialState warning", it) }
        }
    }

    private suspend fun exchangeCredentialForFirebaseUser(
        credential: androidx.credentials.Credential
    ): FirebaseUser? {
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            val authResult = Firebase.auth.signInWithCredential(firebaseCredential).await()
            return authResult.user
        }
        throw IllegalStateException("Unexpected credential type: ${credential.type}")
    }
}
