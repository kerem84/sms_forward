package com.smsforward.data.repository

import android.accounts.Account
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GmailAuthManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val TAG = "GmailAuthManager"
        private const val GMAIL_SCOPE = "https://mail.google.com/"
        private const val KEY_GMAIL_EMAIL = "gmail_email"
        private const val KEY_USE_GMAIL_API = "use_gmail_api"
    }

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "gmail_auth_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestEmail()
        .requestScopes(Scope(GMAIL_SCOPE))
        .build()

    fun getSignInIntent(): Intent = GoogleSignIn.getClient(context, gso).signInIntent

    fun isSignedIn(): Boolean = prefs.getBoolean(KEY_USE_GMAIL_API, false) &&
        prefs.getString(KEY_GMAIL_EMAIL, null) != null

    fun getEmail(): String? = prefs.getString(KEY_GMAIL_EMAIL, null)

    fun handleSignInResult(data: Intent?): Result<String> = runCatching {
        val task = GoogleSignIn.getSignedInAccountFromIntent(data)
        val account = task.getResult(Exception::class.java)
        val email = account.email ?: throw IllegalStateException("Email not available")

        // Persist sign-in state for background workers
        prefs.edit()
            .putString(KEY_GMAIL_EMAIL, email)
            .putBoolean(KEY_USE_GMAIL_API, true)
            .apply()

        Log.i(TAG, "Google sign-in successful: $email")
        email
    }

    suspend fun getAccessToken(): String = withContext(Dispatchers.IO) {
        val email = getEmail() ?: throw IllegalStateException("Not signed in to Google")
        Log.d(TAG, "Getting access token for $email")
        GoogleAuthUtil.getToken(context, Account(email, "com.google"), "oauth2:$GMAIL_SCOPE")
    }

    suspend fun signOut() {
        prefs.edit()
            .remove(KEY_GMAIL_EMAIL)
            .putBoolean(KEY_USE_GMAIL_API, false)
            .apply()
        runCatching { GoogleSignIn.getClient(context, gso).signOut() }
        Log.i(TAG, "Signed out")
    }
}
