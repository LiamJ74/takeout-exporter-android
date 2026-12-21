package com.liam.takeout.app.ui.screens

import androidx.compose.material3.AssistChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.liam.takeout.app.R
import com.liam.takeout.app.ui.Step

@Composable
fun PretScreen(onTransferAll: () -> Unit) = Step(
    title = stringResource(R.string.ready_title),
    cta = stringResource(R.string.ready_cta),
    onCta = onTransferAll,
) { AssistChip(onClick = {}, label = { Text(stringResource(R.string.transfer_wifi_only)) }) }
