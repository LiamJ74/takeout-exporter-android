package com.liam.takeout.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val Colors = lightColorScheme(
    primary = P.Indigo,
    onPrimary = P.Card,
    secondary = P.Indigo,
    background = P.Bg,
    onBackground = P.Ink,
    surface = P.Card,
    onSurface = P.Ink,
    surfaceVariant = P.IndigoTint,
    outline = P.Border,
    error = P.Orange,
)

private val Shape = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(18.dp),
)

/** v1 is light-only — the mockups define a single warm light theme. */
@Composable
fun TakeoutTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = Colors, typography = Type, shapes = Shape, content = content)
