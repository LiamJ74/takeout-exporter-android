package com.liam.takeout.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.liam.takeout.app.R
import com.liam.takeout.app.ui.Step

@Composable
fun TermineScreen(sent: Int, destinations: Int) = Step(
    title = stringResource(R.string.done_title),
    body = stringResource(R.string.done_summary, sent, destinations),
)
