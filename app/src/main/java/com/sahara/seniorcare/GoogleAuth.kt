package com.sahara.seniorcare

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.sahara.seniorcare.data.SaharaPreferences
import kotlinx.coroutines.tasks.await

suspend fun signInWithGoogle(
    context: Context,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    try {
        val credentialManager = CredentialManager.create(context)

        val googleOption = GetSignInWithGoogleOption.Builder(
            context.getString(R.string.default_web_client_id)
        ).build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()

        val result = credentialManager.getCredential(context, request)
        val credential = result.credential

        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
            val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)

            FirebaseAuth.getInstance().signInWithCredential(firebaseCredential).await()
            onSuccess()
        } else {
            onError("Unexpected credential type")
        }
    } catch (e: GetCredentialCancellationException) {
        onError("Sign-in cancelled")
    } catch (e: GetCredentialException) {
        Log.e("GoogleSignIn", "GetCredentialException", e)
        onError(e.message ?: "Could not get Google credential")
    } catch (e: Exception) {
        Log.e("GoogleSignIn", "Unexpected error", e)
        onError(e.message ?: "Firebase Google sign-in failed")
    }
}

suspend fun signOut(context: Context) {
    runCatching { FirebaseAuth.getInstance().signOut() }
    runCatching { SaharaPreferences.clearSession(context) }
    runCatching {
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
    }
}
