package com.liam.takeout.app.ui.screens

import android.text.format.DateUtils
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liam.takeout.app.R
import com.liam.takeout.app.dest.DestConfig
import com.liam.takeout.app.ui.*
import com.liam.takeout.app.ui.theme.Grotesk
import com.liam.takeout.app.ui.theme.P

/**
 * Home dashboard, shown when an export is ready: at-a-glance recap of the export, the configured
 * destinations, the last transfer and the space moved off the phone, plus the primary "transfer all".
 */
@Composable
fun HomeScreen(
    bytes: Long, parts: Int, dests: List<DestConfig>,
    lastAt: Long, lastPhotos: Int, spaceSaved: Long,
    onTransferAll: () -> Unit, onDestinations: () -> Unit,
) {
    Screen {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            FilledCheckIcon(30.dp, P.Green)
            Text(stringResource(R.string.ready_title), style = MaterialTheme.typography.titleLarge, color = P.Ink)
        }

        if (bytes > 0) {
            Spacer(Modifier.height(18.dp))
            AppCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(52.dp).clip(RoundedCornerShape(15.dp)), Alignment.Center) {
                        Image(painterResource(R.drawable.logo_google_photos), contentDescription = null, modifier = Modifier.fillMaxSize().padding(9.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(sizeText(bytes), style = TextStyle(brush = accentBrush, fontFamily = Grotesk, fontWeight = FontWeight.Bold, fontSize = 26.sp))
                        if (parts > 0) Text(stringResource(R.string.ready_stat_files, parts), color = P.Muted, fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            val last = if (lastAt > 0) DateUtils.getRelativeTimeSpanString(lastAt).toString() else stringResource(R.string.home_never)
            StatTile(Modifier.weight(1f), stringResource(R.string.home_last_transfer), last)
            val saved = if (spaceSaved > 0) sizeText(spaceSaved) else "—"
            StatTile(Modifier.weight(1f), stringResource(R.string.home_space_saved), saved)
        }

        Spacer(Modifier.height(22.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            SectionLabel(stringResource(R.string.ready_section))
            TextButton(onDestinations) { Text(stringResource(R.string.home_manage), color = P.Indigo, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
        }
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            dests.forEach { DestRow(it.label, it.kind, it.endpoint) }
        }

        Spacer(Modifier.weight(1f))
        InfoNote(stringResource(R.string.ready_wifi_note, networkLabel()))
        Spacer(Modifier.height(14.dp))
        PrimaryButton(stringResource(R.string.ready_cta), onTransferAll)
        Spacer(Modifier.height(10.dp))
        Text(
            stringResource(R.string.google_disclaimer), color = P.Fainter, fontSize = 10.5.sp, lineHeight = 14.sp,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** A labelled stat card ("Dernier transfert", "Espace économisé"). */
@Composable
private fun StatTile(modifier: Modifier, label: String, value: String) = AppCard(modifier) {
    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        SectionLabel(label)
        Text(value, fontFamily = Grotesk, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = P.Ink)
    }
}
