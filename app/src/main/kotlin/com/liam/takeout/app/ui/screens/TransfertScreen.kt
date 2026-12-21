package com.liam.takeout.app.ui.screens

import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.liam.takeout.app.R
import com.liam.takeout.app.ui.Step
import com.liam.takeout.app.ui.UiState
import com.liam.takeout.app.ui.str

/** Every in-flight / interrupted transfer state. Expired and NeedsAttention are resumable; Failed offers a retry. */
@Composable
fun TransfertScreen(s: UiState, onSignIn: () -> Unit, onRecreate: () -> Unit, onResume: () -> Unit, onRetry: () -> Unit) {
    when (s) {
        is UiState.Transferring -> Step(stringResource(R.string.transfer_title), stringResource(R.string.transfer_progress, s.sent)) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        UiState.PausedWifi -> Step(stringResource(R.string.transfer_title), stringResource(R.string.transfer_paused_wifi))
        is UiState.NeedsAttention -> Step(
            stringResource(R.string.attention_title), s.destinations.joinToString(", "),
            cta = stringResource(R.string.attention_resume), onCta = onResume,
        )
        UiState.Expired -> Step(stringResource(R.string.state_expired), stringResource(R.string.transfer_paused_auth),
            cta = stringResource(R.string.connexion_cta), onCta = onSignIn) {
            OutlinedButton(onRecreate, Modifier.fillMaxWidth()) { Text(stringResource(R.string.state_recreate)) }
        }
        is UiState.Failed -> Step(stringResource(R.string.transfer_title), str(s.msg.key),
            cta = stringResource(R.string.attention_resume), onCta = onRetry)
        else -> Unit
    }
}
