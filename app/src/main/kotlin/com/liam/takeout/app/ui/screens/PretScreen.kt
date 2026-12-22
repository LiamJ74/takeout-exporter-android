package com.liam.takeout.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liam.takeout.app.R
import com.liam.takeout.app.dest.DestConfig
import com.liam.takeout.app.ui.*
import com.liam.takeout.app.ui.theme.Grotesk
import com.liam.takeout.app.ui.theme.P
import kotlin.math.roundToInt

@Composable
fun PretScreen(dests: List<DestConfig>, bytes: Long, parts: Int, onTransferAll: () -> Unit) {
    Screen {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            FilledCheckIcon(30.dp, P.Green)
            Text(stringResource(R.string.ready_title), style = MaterialTheme.typography.titleLarge, color = P.Ink)
        }

        if (bytes > 0) {
            Spacer(Modifier.height(18.dp))
            AppCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconTile(P.IndigoTint, size = 52.dp, corner = 15.dp) { ExportArrowIcon(26.dp, P.Indigo) }
                    Column {
                        Text(sizeText(bytes), fontFamily = Grotesk, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = P.Ink)
                        if (parts > 0) Text(stringResource(R.string.ready_stat_files, parts), color = P.Muted, fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        SectionLabel(stringResource(R.string.ready_section))
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            dests.forEach { DestRow(it.label, it.kind, it.endpoint) }
        }

        Spacer(Modifier.weight(1f))
        InfoNote(stringResource(R.string.ready_wifi_note, networkLabel()))
        Spacer(Modifier.height(14.dp))
        PrimaryButton(stringResource(R.string.ready_cta), onTransferAll)
    }
}

/** Google reports the export size in decimal bytes; show it the way Takeout does (Go/Mo, base 1000). */
@Composable
private fun sizeText(bytes: Long): String {
    val gb = bytes / 1_000_000_000.0
    return if (gb >= 1) stringResource(R.string.export_size_gb, gb.roundToInt())
    else stringResource(R.string.export_size_mb, (bytes / 1_000_000.0).roundToInt())
}
