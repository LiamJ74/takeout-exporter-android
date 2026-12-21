package com.liam.takeout.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.liam.takeout.app.R

/** Resolves a string-resource key (Txt / TestResult.reasonKey) to its text. Unknown key -> generic error. */
@Composable
fun str(key: String?): String {
    val c = LocalContext.current
    val id = key?.let { c.resources.getIdentifier(it, "string", c.packageName) } ?: 0
    return c.getString(if (id != 0) id else R.string.error_generic)
}

/** Shared step layout: title, optional body, content, optional primary CTA. */
@Composable
fun Step(
    title: String,
    body: String? = null,
    cta: String? = null,
    onCta: () -> Unit = {},
    ctaEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        if (body != null) Text(body, style = MaterialTheme.typography.bodyLarge)
        content()
        Spacer(Modifier.weight(1f))
        if (cta != null) Button(onCta, enabled = ctaEnabled, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text(cta) }
    }
}

@Composable
fun CenterNote(text: String) = Box(Modifier.fillMaxSize().padding(24.dp), Alignment.Center) { Text(text) }
