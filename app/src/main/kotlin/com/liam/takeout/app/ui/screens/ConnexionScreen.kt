package com.liam.takeout.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.liam.takeout.app.R
import com.liam.takeout.app.ui.Step

@Composable
fun ConnexionScreen(onSignIn: () -> Unit) = Step(
    title = stringResource(R.string.connexion_title),
    body = stringResource(R.string.connexion_subtitle),
    cta = stringResource(R.string.connexion_cta),
    onCta = onSignIn,
)
