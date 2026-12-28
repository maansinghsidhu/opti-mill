package com.northfield.optimill.data.remote

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.optimill.BuildConfig
import com.northfield.optimill.domain.OpticalProfileBackup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAccountInfo(
    val uid: String,
    val email: String,
)

class CloudVaultRepository(private val context: Context) {
    private fun tenantAuth(): FirebaseAuth? {
        if (!FirebaseAvailability.isConfigured(context)) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }

    private fun namedFirestore(): FirebaseFirestore? {
        if (!FirebaseAvailability.isConfigured(context)) return null
        return runCatching {
            FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
        }.getOrNull()
    }

    fun currentAccount(): CloudAccountInfo? {
        val user = tenantAuth()?.currentUser ?: return null
        return CloudAccountInfo(uid = user.uid, email = user.email.orEmpty())
    }

    suspend fun signInWithGoogle(activity: Activity): Result<CloudAccountInfo> =
        withContext(Dispatchers.IO) {
            val auth = tenantAuth()
                ?: return@withContext Result.failure(
                    IllegalStateException("Cloud sync unavailable in local-only mode."),
                )
            val webClientIdRes = context.resources.getIdentifier(
                "default_web_client_id",
                "string",
                context.packageName,
            )
            if (webClientIdRes == 0) {
                return@withContext Result.failure(
                    IllegalStateException("OAuth client ID not provisioned in this build."),
                )
            }
            val webClientId = context.getString(webClientIdRes)
            runCatching {
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()
                val credentialManager = CredentialManager.create(activity)
                val result = credentialManager.getCredential(activity, request)
                val tokenCred = GoogleIdTokenCredential.createFrom(result.credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(tokenCred.idToken, null)
                val authResult = auth.signInWithCredential(firebaseCred).await()
                val user = authResult.user ?: error("Signed-in user missing")
                CloudAccountInfo(uid = user.uid, email = user.email.orEmpty())
            }
        }

    fun signOut() {
        tenantAuth()?.signOut()
    }

    suspend fun syncProfiles(profiles: List<OpticalProfileBackup>): Result<Int> =
        withContext(Dispatchers.IO) {
            val auth = tenantAuth()
            val db = namedFirestore()
            val user = auth?.currentUser
            if (auth == null || db == null || user == null) {
                return@withContext Result.failure(
                    IllegalStateException("Sign in with Google inside Settings to sync to Cloud Vault."),
                )
            }
            runCatching {
                val uid = user.uid
                val baseRef = db.collection("users")
                    .document(uid)
                    .collection("records")
                    .document("optical_profiles")
                    .collection("items")
                profiles.take(50).forEach { profile ->
                    val docId = "profile_${profile.id}"
                    val data = mapOf(
                        "displayName" to profile.displayName,
                        "relationshipLabel" to profile.relationshipLabel,
                        "farPdMm" to profile.farPdMm,
                        "nearPdMm" to profile.nearPdMm,
                        "odMonoPdMm" to profile.odMonoPdMm,
                        "osMonoPdMm" to profile.osMonoPdMm,
                        "segmentHeightMm" to profile.segmentHeightMm,
                        "lensWidthMm" to profile.lensWidthMm,
                        "bridgeMm" to profile.bridgeMm,
                        "templeMm" to profile.templeMm,
                        "lensHeightMm" to profile.lensHeightMm,
                        "readingDistanceMm" to profile.readingDistanceMm,
                        "notes" to profile.notes,
                        "updatedAtMillis" to profile.updatedAtMillis,
                    )
                    baseRef.document(docId).set(data).await()
                }
                profiles.size.coerceAtMost(50)
            }
        }
}
