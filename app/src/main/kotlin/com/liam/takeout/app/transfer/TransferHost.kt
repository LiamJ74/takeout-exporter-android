package com.liam.takeout.app.transfer

import android.content.Context

/**
 * Seam between the Android shells and app wiring (client, destinations, DB), which Task 9 installs.
 * Until set, shells report Failed instead of crashing.
 */
object TransferHost {
    @Volatile var engineFactory: ((Context, (TransferState) -> Unit) -> TransferEngine)? = null

    fun run(context: Context, onState: (TransferState) -> Unit): TransferState =
        try {
            engineFactory?.invoke(context, onState)?.run() ?: TransferState.Failed("not configured")
        } catch (e: Exception) { // e.g. session dead while listing parts
            when ((classifyDownloadError(e) as? PausedException)?.reason) {
                PauseReason.WIFI -> TransferState.PausedWifi
                PauseReason.AUTH -> TransferState.PausedAuth
                null -> TransferState.Failed(e.javaClass.simpleName)
            }
        }
}
