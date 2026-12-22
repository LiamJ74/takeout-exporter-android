package com.liam.takeout.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.liam.takeout.app.R
import com.liam.takeout.app.ui.Step

/** created=false: no live export yet, offer the create action. The tool picks format/part-size itself — never ask the user. */
@Composable
fun PreparationScreen(created: Boolean, onCreate: () -> Unit) = Step(
    title = stringResource(if (created) R.string.state_creating else R.string.state_create),
    body = stringResource(R.string.state_preparing).takeIf { created },
    cta = stringResource(R.string.state_create).takeIf { !created },
    onCta = onCreate,
)
