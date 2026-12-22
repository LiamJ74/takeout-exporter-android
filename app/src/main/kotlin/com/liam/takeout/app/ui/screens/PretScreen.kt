package com.liam.takeout.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.liam.takeout.app.R
import com.liam.takeout.app.dest.DestConfig
import com.liam.takeout.app.ui.*
import com.liam.takeout.app.ui.theme.P

@Composable
fun PretScreen(dests: List<DestConfig>, onTransferAll: () -> Unit) {
    Screen {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            FilledCheckIcon(30.dp, P.Green)
            Text(stringResource(R.string.ready_title), style = MaterialTheme.typography.titleLarge, color = P.Ink)
        }
        Spacer(Modifier.height(24.dp))

        SectionLabel(stringResource(R.string.ready_section))
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            dests.forEach { DestRow(it.label, it.kind) }
        }

        Spacer(Modifier.weight(1f))
        InfoNote(stringResource(R.string.ready_wifi_note), leading = { WifiIcon(17.dp, P.Faint) })
        Spacer(Modifier.height(14.dp))
        PrimaryButton(stringResource(R.string.ready_cta), onTransferAll)
    }
}
