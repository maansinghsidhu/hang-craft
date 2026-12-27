package com.northfield.hangcraft.data.sync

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
import com.google.firebase.firestore.SetOptions
import com.northfield.hangcraft.BuildConfig
import com.northfield.hangcraft.domain.FrameSpec
import com.northfield.hangcraft.domain.WallLayoutMode
import com.northfield.hangcraft.domain.WallProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object FirebaseAvailability {
    fun isConfigured(context: Context): Boolean {
        return runCatching {
            val appCtx = context.applicationContext
            if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
                true
            } else {
                FirebaseApp.initializeApp(appCtx) != null
            }
        }.getOrDefault(false)
    }
}

data class CloudAccountState(
    val isFirebaseConfigured: Boolean = false,
    val isSignedIn: Boolean = false,
    val uid: String? = null,
    val displayName: String? = null,
    val email: String? = null,
    val isSyncing: Boolean = false,
    val statusMessage: String? = null,
)

class CloudSyncRepository(
    private val context: Context,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _accountState = MutableStateFlow(CloudAccountState())
    val accountState: StateFlow<CloudAccountState> = _accountState.asStateFlow()

    fun refreshSession() {
        val configured = FirebaseAvailability.isConfigured(context)
        if (!configured) {
            _accountState.value = CloudAccountState(
                isFirebaseConfigured = false,
                statusMessage = "Local Studio mode (Firebase config inactive in this build).",
            )
            return
        }
        val auth = runCatching {
            FirebaseAuth.getInstance().apply {
                tenantId = BuildConfig.FIREBASE_TENANT_ID
            }
        }.getOrNull()
        val user = auth?.currentUser
        _accountState.value = CloudAccountState(
            isFirebaseConfigured = true,
            isSignedIn = user != null,
            uid = user?.uid,
            displayName = user?.displayName,
            email = user?.email,
        )
    }

    suspend fun signInWithGoogle(activity: Activity): Result<Unit> {
        if (!FirebaseAvailability.isConfigured(context)) {
            val msg = "Cloud sign-in requires a configured Play release build."
            _accountState.update { it.copy(statusMessage = msg) }
            return Result.failure(IllegalStateException(msg))
        }

        val webClientResId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        if (webClientResId == 0) {
            val msg = "Google OAuth client ID is not configured in this build."
            _accountState.update { it.copy(statusMessage = msg) }
            return Result.failure(IllegalStateException(msg))
        }

        return runCatching {
            val serverClientId = context.getString(webClientResId)
            val credentialManager = CredentialManager.create(activity)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(activity, request)
            val idTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(idTokenCredential.idToken, null)
            val auth = FirebaseAuth.getInstance().apply {
                tenantId = BuildConfig.FIREBASE_TENANT_ID
            }
            auth.signInWithCredential(firebaseCred).await()
            refreshSession()
            _accountState.update {
                it.copy(statusMessage = "Signed in to ${BuildConfig.FIREBASE_TENANT_ID} studio cloud.")
            }
        }.onFailure { err ->
            _accountState.update { it.copy(statusMessage = err.localizedMessage ?: "Sign-in cancelled.") }
        }
    }

    fun signOut() {
        if (FirebaseAvailability.isConfigured(context)) {
            runCatching {
                FirebaseAuth.getInstance().apply {
                    tenantId = BuildConfig.FIREBASE_TENANT_ID
                }.signOut()
            }
        }
        refreshSession()
        _accountState.update { it.copy(statusMessage = "Signed out of cloud sync.") }
    }

    suspend fun pushWallsToCloud(projects: List<WallProject>): Result<Int> =
        withContext(Dispatchers.IO) {
            if (!FirebaseAvailability.isConfigured(context)) {
                return@withContext Result.failure(IllegalStateException("Cloud sync inactive in local build."))
            }
            val auth = FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }
            val uid = auth.currentUser?.uid
                ?: return@withContext Result.failure(IllegalStateException("Sign in first to sync walls."))

            _accountState.update { it.copy(isSyncing = true, statusMessage = "Syncing ${projects.size} walls...") }
            runCatching {
                val db = FirebaseFirestore.getInstance(
                    FirebaseApp.getInstance(),
                    BuildConfig.FIRESTORE_DATABASE_ID,
                )
                for (project in projects) {
                    val payload = mapOf(
                        "id" to project.id,
                        "name" to project.name,
                        "roomName" to project.roomName,
                        "wallWidthInches" to project.wallWidthInches,
                        "wallHeightInches" to project.wallHeightInches,
                        "eyeLevelInches" to project.eyeLevelInches,
                        "layoutMode" to project.layoutMode.name,
                        "uniformGapInches" to project.uniformGapInches,
                        "gapLocked" to project.gapLocked,
                        "rakeAngleDegrees" to project.rakeAngleDegrees,
                        "baseboardHeightInches" to project.baseboardHeightInches,
                        "furnitureAnchorWidthInches" to project.furnitureAnchorWidthInches,
                        "furnitureHeightInches" to project.furnitureHeightInches,
                        "framesJson" to json.encodeToString(project.frames),
                        "updatedAtEpochMs" to project.updatedAtEpochMs,
                    )
                    db.collection("users")
                        .document(uid)
                        .collection("records")
                        .document("wall_projects")
                        .collection("items")
                        .document(project.id)
                        .set(payload, SetOptions.merge())
                        .await()
                }
                _accountState.update {
                    it.copy(isSyncing = false, statusMessage = "Synced ${projects.size} walls to Firestore.")
                }
                projects.size
            }.onFailure { err ->
                _accountState.update {
                    it.copy(isSyncing = false, statusMessage = "Sync failed: ${err.localizedMessage}")
                }
            }
        }

    suspend fun pullWallsFromCloud(): Result<List<WallProject>> =
        withContext(Dispatchers.IO) {
            if (!FirebaseAvailability.isConfigured(context)) {
                return@withContext Result.failure(IllegalStateException("Cloud sync inactive in local build."))
            }
            val auth = FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }
            val uid = auth.currentUser?.uid
                ?: return@withContext Result.failure(IllegalStateException("Sign in first to restore walls."))

            _accountState.update { it.copy(isSyncing = true, statusMessage = "Fetching cloud walls...") }
            runCatching {
                val db = FirebaseFirestore.getInstance(
                    FirebaseApp.getInstance(),
                    BuildConfig.FIRESTORE_DATABASE_ID,
                )
                val snap = db.collection("users")
                    .document(uid)
                    .collection("records")
                    .document("wall_projects")
                    .collection("items")
                    .get()
                    .await()

                val restored = snap.documents.mapNotNull { doc ->
                    val id = doc.getString("id") ?: doc.id
                    val name = doc.getString("name") ?: return@mapNotNull null
                    val frames = runCatching {
                        json.decodeFromString<List<FrameSpec>>(doc.getString("framesJson") ?: "[]")
                    }.getOrDefault(emptyList())
                    val mode = runCatching {
                        WallLayoutMode.valueOf(doc.getString("layoutMode") ?: WallLayoutMode.EYE_LEVEL_ROW.name)
                    }.getOrDefault(WallLayoutMode.EYE_LEVEL_ROW)
                    WallProject(
                        id = id,
                        name = name,
                        roomName = doc.getString("roomName") ?: "Gallery",
                        wallWidthInches = doc.getDouble("wallWidthInches") ?: 120.0,
                        wallHeightInches = doc.getDouble("wallHeightInches") ?: 96.0,
                        eyeLevelInches = doc.getDouble("eyeLevelInches") ?: 57.0,
                        layoutMode = mode,
                        uniformGapInches = doc.getDouble("uniformGapInches") ?: 2.5,
                        gapLocked = doc.getBoolean("gapLocked") ?: true,
                        rakeAngleDegrees = doc.getDouble("rakeAngleDegrees") ?: 32.0,
                        baseboardHeightInches = doc.getDouble("baseboardHeightInches") ?: 4.5,
                        furnitureAnchorWidthInches = doc.getDouble("furnitureAnchorWidthInches"),
                        furnitureHeightInches = doc.getDouble("furnitureHeightInches") ?: 32.0,
                        frames = frames,
                        updatedAtEpochMs = doc.getLong("updatedAtEpochMs") ?: System.currentTimeMillis(),
                    )
                }
                _accountState.update {
                    it.copy(isSyncing = false, statusMessage = "Restored ${restored.size} walls from cloud.")
                }
                restored
            }.onFailure { err ->
                _accountState.update {
                    it.copy(isSyncing = false, statusMessage = "Restore failed: ${err.localizedMessage}")
                }
            }
        }
}
