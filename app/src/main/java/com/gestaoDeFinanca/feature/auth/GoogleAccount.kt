package com.gestaoDeFinanca.feature.auth

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

class GoogleAccountException(val code: String, cause: Throwable? = null) : Exception(code, cause)

class GoogleAccount(private val context: Context) {
    val configured: Boolean = FirebaseApp.getApps(context).isNotEmpty()
    val auth: FirebaseAuth? = if (configured) FirebaseAuth.getInstance() else null
    private val credentials = CredentialManager.create(context)

    suspend fun signIn() {
        val firebaseAuth = auth ?: throw GoogleAccountException("not_configured")
        val resource = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        if (resource == 0) throw GoogleAccountException("missing_oauth")
        val googleOption = GetGoogleIdOption.Builder()
            .setServerClientId(context.getString(resource))
            .setFilterByAuthorizedAccounts(false)
            .build()
        val request = GetCredentialRequest.Builder().addCredentialOption(googleOption).build()
        try {
            val credential = credentials.getCredential(context, request).credential
            if (credential !is CustomCredential ||
                credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) throw GoogleAccountException("invalid_credential")
            val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
            firebaseAuth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
        } catch (error: GetCredentialCancellationException) {
            throw GoogleAccountException("cancelled", error)
        } catch (error: GetCredentialException) {
            throw GoogleAccountException("credential_error", error)
        } catch (error: GoogleIdTokenParsingException) {
            throw GoogleAccountException("invalid_credential", error)
        } catch (error: FirebaseException) {
            throw GoogleAccountException("firebase_auth", error)
        }
    }

    suspend fun signOut() {
        auth?.signOut()
        try {
            credentials.clearCredentialState(ClearCredentialStateRequest())
        } catch (error: ClearCredentialException) {
            throw GoogleAccountException("clear_credentials", error)
        }
    }
}
