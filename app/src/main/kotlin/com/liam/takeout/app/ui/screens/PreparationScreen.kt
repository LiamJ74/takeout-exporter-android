package com.liam.takeout.app.ui.screens

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.liam.takeout.app.R
import com.liam.takeout.app.ui.Step

/** created=false: the export does not exist yet, show the format guidance and the create action. */
@Composable
fun PreparationScreen(created: Boolean, onCreate: () -> Unit) = Step(
    title = stringResource(if (created) R.string.state_creating else R.string.state_create),
    body = stringResource(R.string.state_preparing).takeIf { created },
    cta = stringResource(R.string.state_create).takeIf { !created },
    onCta = onCreate,
) { Text(stringResource(R.string.guidance_format)) }
