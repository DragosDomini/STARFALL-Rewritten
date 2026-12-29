package com.example.data

import android.app.Activity
import android.app.Application
import com.example.R
import com.example.model.SaveData
import com.google.android.gms.games.PlayGames
import com.google.android.gms.games.SnapshotsClient
import com.google.android.gms.games.snapshot.SnapshotMetadataChange
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

data class CloudConflictProposal(
    val localSave: SaveData,
    val cloudSave: SaveData,
    val cloudTimestampMs: Long
)

data class CloudSyncUiState(
    val playGamesConfigured: Boolean = false,
    val isSignedIn: Boolean = false,
    val syncing: Boolean = false,
    val playerDisplayName: String = "Not connected",
    val statusNote: String = "",
    val pendingConflict: CloudConflictProposal? = null
)

/**
 * Manual-only Google Play Games Saved Games manager.
 * Gracefully reports unconfigured when game_services_project_id is still a placeholder.
 */
class PlayGamesCloudManager(private val application: Application) {
    private val snapshotName = "starfall_save_v3"

    private val _uiState = MutableStateFlow(
        CloudSyncUiState(
            playGamesConfigured = isConfigured(),
            playerDisplayName = if (isConfigured()) "Signed out" else "Play Games ID not configured",
            statusNote = if (isConfigured()) "" else "Configure game_services_project_id in strings.xml to enable cloud saves."
        )
    )
    val uiState: StateFlow<CloudSyncUiState> = _uiState.asStateFlow()

    fun isConfigured(): Boolean {
        val raw = runCatching {
            application.getString(R.string.game_services_project_id).trim()
        }.getOrDefault("")
        return raw.isNotBlank() &&
            raw != "0000000000" &&
            !raw.startsWith("00000") &&
            !raw.contains("placeholder", ignoreCase = true)
    }

    suspend fun refreshAuthStatus(activity: Activity?) {
        if (!isConfigured() || activity == null) {
            _uiState.update {
                it.copy(
                    playGamesConfigured = isConfigured(),
                    isSignedIn = false,
                    playerDisplayName = if (isConfigured()) "Signed out" else "Play Games ID not configured"
                )
            }
            return
        }
        val authResult = runCatching {
            suspendCancellableCoroutine<Boolean> { cont ->
                PlayGames.getGamesSignInClient(activity).isAuthenticated
                    .addOnCompleteListener { task ->
                        cont.resume(task.isSuccessful && task.result?.isAuthenticated == true)
                    }
            }
        }.getOrDefault(false)

        if (authResult) {
            val name = fetchPlayerName(activity)
            _uiState.update {
                it.copy(
                    playGamesConfigured = true,
                    isSignedIn = true,
                    playerDisplayName = name,
                    statusNote = "Connected to Google Play Games."
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    playGamesConfigured = true,
                    isSignedIn = false,
                    playerDisplayName = "Signed out"
                )
            }
        }
    }

    suspend fun interactiveSignIn(activity: Activity?): Boolean {
        if (!isConfigured() || activity == null) {
            _uiState.update {
                it.copy(statusNote = "Google Play Games Project ID is not configured yet.")
            }
            return false
        }
        _uiState.update { it.copy(syncing = true, statusNote = "Signing in...") }
        val ok = runCatching {
            suspendCancellableCoroutine<Boolean> { cont ->
                PlayGames.getGamesSignInClient(activity).signIn()
                    .addOnCompleteListener { task ->
                        cont.resume(task.isSuccessful && task.result?.isAuthenticated == true)
                    }
            }
        }.getOrDefault(false)
        val name = if (ok) fetchPlayerName(activity) else "Signed out"
        _uiState.update {
            it.copy(
                syncing = false,
                isSignedIn = ok,
                playerDisplayName = name,
                statusNote = if (ok) "Signed in as $name." else "Play Games sign-in cancelled or unavailable."
            )
        }
        return ok
    }

    suspend fun syncSnapshot(activity: Activity?, localSave: SaveData): Result<SaveData?> {
        if (!isConfigured() || activity == null) {
            return Result.success(null)
        }
        if (!_uiState.value.isSignedIn) {
            _uiState.update { it.copy(statusNote = "Sign in to Play Games first to sync saves.") }
            return Result.success(null)
        }
        _uiState.update { it.copy(syncing = true, statusNote = "Syncing cloud save...") }
        return runCatching {
            val client = PlayGames.getSnapshotsClient(activity)
            val dataOrConflict = suspendCancellableCoroutine<SnapshotsClient.DataOrConflict<com.google.android.gms.games.snapshot.Snapshot>?> { cont ->
                client.open(snapshotName, true, SnapshotsClient.RESOLUTION_POLICY_MOST_RECENTLY_MODIFIED)
                    .addOnCompleteListener { task ->
                        cont.resume(if (task.isSuccessful) task.result else null)
                    }
            }
            val snapshot = dataOrConflict?.data
            if (snapshot == null) {
                _uiState.update { it.copy(syncing = false, statusNote = "Cloud snapshot unavailable.") }
                return@runCatching null
            }
            val bytes = runCatching { snapshot.snapshotContents.readFully() }.getOrNull()
            val cloudTs = snapshot.metadata.lastModifiedTimestamp
            if (bytes == null || bytes.isEmpty()) {
                val uploaded = commitSnapshot(client, snapshot, localSave)
                _uiState.update {
                    it.copy(
                        syncing = false,
                        statusNote = if (uploaded) "Cloud save uploaded." else "Failed to upload cloud save."
                    )
                }
                return@runCatching if (uploaded) {
                    localSave.copy(lastCloudSyncMs = System.currentTimeMillis(), pendingCloudUpload = false)
                } else null
            }

            val cloudSave = SaveCodec.decodeCloudSnapshotBytes(bytes, localSave).getOrNull()
            if (cloudSave == null) {
                val uploaded = commitSnapshot(client, snapshot, localSave)
                _uiState.update {
                    it.copy(
                        syncing = false,
                        statusNote = if (uploaded) "Replaced unreadable cloud snapshot." else "Could not update cloud save."
                    )
                }
                return@runCatching if (uploaded) {
                    localSave.copy(lastCloudSyncMs = System.currentTimeMillis(), pendingCloudUpload = false)
                } else null
            }

            val differs = cloudSave.highScore != localSave.highScore ||
                cloudSave.stardust != localSave.stardust ||
                cloudSave.quantumDust != localSave.quantumDust ||
                cloudSave.storyCurrentLevel != localSave.storyCurrentLevel ||
                cloudSave.totalLines != localSave.totalLines

            if (differs && cloudSave.lastModifiedMs > 0L && localSave.lastModifiedMs > 0L) {
                runCatching { client.discardAndClose(snapshot) }
                _uiState.update {
                    it.copy(
                        syncing = false,
                        statusNote = "Cloud conflict detected — pick a save to keep.",
                        pendingConflict = CloudConflictProposal(localSave, cloudSave, cloudTs)
                    )
                }
                null
            } else if (cloudTs > localSave.lastCloudSyncMs && cloudSave.lastModifiedMs > localSave.lastModifiedMs) {
                runCatching { client.discardAndClose(snapshot) }
                _uiState.update { it.copy(syncing = false, statusNote = "Cloud save restored.") }
                cloudSave.copy(lastCloudSyncMs = System.currentTimeMillis(), pendingCloudUpload = false)
            } else {
                val uploaded = commitSnapshot(client, snapshot, localSave)
                _uiState.update {
                    it.copy(
                        syncing = false,
                        statusNote = if (uploaded) "Cloud save synced." else "Cloud sync failed."
                    )
                }
                if (uploaded) localSave.copy(lastCloudSyncMs = System.currentTimeMillis(), pendingCloudUpload = false) else null
            }
        }.onFailure { err ->
            _uiState.update {
                it.copy(syncing = false, statusNote = "Sync error: ${err.message ?: "unknown"}")
            }
        }
    }

    suspend fun resolveConflict(activity: Activity?, useCloud: Boolean): Result<SaveData?> {
        val proposal = _uiState.value.pendingConflict ?: return Result.success(null)
        val chosen = if (useCloud) {
            proposal.cloudSave.copy(lastCloudSyncMs = System.currentTimeMillis(), pendingCloudUpload = false)
        } else {
            proposal.localSave.copy(lastCloudSyncMs = System.currentTimeMillis(), pendingCloudUpload = false)
        }
        _uiState.update { it.copy(pendingConflict = null, syncing = true) }
        if (!useCloud && activity != null && isConfigured() && _uiState.value.isSignedIn) {
            runCatching {
                val client = PlayGames.getSnapshotsClient(activity)
                val opened = suspendCancellableCoroutine<SnapshotsClient.DataOrConflict<com.google.android.gms.games.snapshot.Snapshot>?> { cont ->
                    client.open(snapshotName, true, SnapshotsClient.RESOLUTION_POLICY_MOST_RECENTLY_MODIFIED)
                        .addOnCompleteListener { task ->
                            cont.resume(if (task.isSuccessful) task.result else null)
                        }
                }
                opened?.data?.let { snap -> commitSnapshot(client, snap, chosen) }
            }
        }
        _uiState.update {
            it.copy(
                syncing = false,
                statusNote = if (useCloud) "Applied cloud save." else "Kept local save."
            )
        }
        return Result.success(chosen)
    }

    fun dismissConflict() {
        _uiState.update { it.copy(pendingConflict = null) }
    }

    private suspend fun fetchPlayerName(activity: Activity): String = runCatching {
        suspendCancellableCoroutine<String> { cont ->
            PlayGames.getPlayersClient(activity).currentPlayer
                .addOnCompleteListener { task ->
                    val name = task.result?.displayName?.takeIf { it.isNotBlank() } ?: "Pilot"
                    cont.resume(if (task.isSuccessful) name else "Pilot")
                }
        }
    }.getOrDefault("Pilot")

    private suspend fun commitSnapshot(
        client: SnapshotsClient,
        snapshot: com.google.android.gms.games.snapshot.Snapshot,
        save: SaveData
    ): Boolean {
        val bytes = SaveCodec.encodeCloudSnapshotBytes(save)
        snapshot.snapshotContents.writeBytes(bytes)
        val change = SnapshotMetadataChange.Builder()
            .setDescription("STARFALL Save (High Score ${save.highScore}, Ch.${save.storyCurrentLevel})")
            .build()
        return suspendCancellableCoroutine { cont ->
            client.commitAndClose(snapshot, change)
                .addOnCompleteListener { task -> cont.resume(task.isSuccessful) }
        }
    }
}
