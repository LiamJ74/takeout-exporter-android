package com.liam.takeout.app.transfer

import android.content.Context

/**
 * Seam between the Android shells and app wiring (client, destinations, DB), which Task 9 installs.
 * Until set, shells report Failed instead of crashing.
 */
object TransferHost {
    @Volatile var engineFactory: ((Context, (TransferState) -> Unit) -> TransferEngine)? = null

    fun run(context: Context, onState: (TransferState) -> Unit): TransferState =
        engineFactory?.invoke(context, onState)?.run() ?: TransferState.Failed("not configured")
}
