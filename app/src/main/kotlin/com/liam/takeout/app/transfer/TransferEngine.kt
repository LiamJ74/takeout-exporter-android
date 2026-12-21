package com.liam.takeout.app.transfer

import com.liam.takeout.app.data.CampaignState
import com.liam.takeout.engine.Destination
import com.liam.takeout.engine.Layout
import com.liam.takeout.engine.SentStore
import com.liam.takeout.engine.runPipeline
import java.io.File

enum class PauseReason { WIFI, AUTH }

/** Thrown by `download` when Wi-Fi is gone or the Google session expired. */
class PausedException(val reason: PauseReason) : Exception(reason.name)

sealed interface TransferState {
    data class Running(val sent: Int) : TransferState
    data object PausedWifi : TransferState
    data object PausedAuth : TransferState
    data class Done(val sent: Int) : TransferState
    data class Failed(val reason: String) : TransferState
}

/** Maps transport failures to a pause; anything else is a real failure. */
fun classifyDownloadError(e: Exception): Exception = when {
    e is PausedException -> e
    e is java.net.UnknownHostException || e is java.net.ConnectException ||
        e is java.net.SocketTimeoutException || e is java.net.NoRouteToHostException -> PausedException(PauseReason.WIFI)
    e is java.io.IOException && Regex("HTTP (401|403)\\b").containsMatchIn(e.message.orEmpty()) -> PausedException(PauseReason.AUTH)
    else -> e
}

/**
 * Pure driver. Resume v1 = re-run runPipeline over ALL parts; anti-dup (SentStore) makes that safe.
 * currentPart is progress info only. ponytail: re-downloads earlier parts on resume; accepted v1 ceiling.
 */
class TransferEngine(
    private val partCount: Int,
    private val partFile: (Int) -> File,
    private val download: (Int, File) -> Unit,
    private val destinations: List<Destination>,
    private val store: SentStore,
    private val layout: Layout,
    private val tmpDir: File,
    private val saveState: (CampaignState) -> Unit,
    private val jobId: String? = null,
    private val userId: String? = null,
    private val signal: () -> PauseReason? = { null },
    private val onState: (TransferState) -> Unit = {},
) {
    fun run(): TransferState {
        val parts = (0 until partCount).map(partFile)
        var current = 0
        fun state(pending: Map<String, List<String>>) = CampaignState(jobId, userId, partCount, current, pending)
        val result = try {
            runPipeline(
                parts, destinations, layout, store, tmpDir,
                onProgress = { onState(TransferState.Running(it)) },
                onPartConsumed = { it.delete() },
                openPart = { f ->
                    // index via identity-ish lookup; partFile is injective so indexOf is exact
                    current = parts.indexOf(f)
                    signal()?.let { throw PausedException(it) }
                    try { download(current, f) } catch (e: Exception) { f.delete(); throw classifyDownloadError(e) }
                    f.inputStream()
                },
            )
        } catch (e: PausedException) {
            saveState(state(emptyMap()))
            return (if (e.reason == PauseReason.WIFI) TransferState.PausedWifi else TransferState.PausedAuth).also(onState)
        } catch (e: Exception) {
            return TransferState.Failed(e.javaClass.simpleName).also(onState)
        }
        saveState(state(result.pending))
        val s = if (result.pending.isEmpty()) TransferState.Done(result.sent)
        else TransferState.Failed("destination failed: ${result.pending.keys.joinToString()}")
        return s.also(onState)
    }
}
