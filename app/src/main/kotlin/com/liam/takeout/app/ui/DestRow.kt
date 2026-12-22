package com.liam.takeout.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liam.takeout.app.dest.DestKind
import com.liam.takeout.app.ui.theme.P

/** kDrive = cloud/green, local = device/orange, everything network = server/indigo. */
@Composable
fun kindIcon(kind: DestKind) = when (kind) {
    DestKind.KDRIVE -> IconTile(P.GreenTint, size = 34.dp, corner = 10.dp) { CloudIcon(18.dp, P.Green) }
    DestKind.LOCAL -> IconTile(P.OrangeTint, size = 34.dp, corner = 10.dp) { DeviceIcon(18.dp, P.Orange) }
    else -> IconTile(P.IndigoTint, size = 34.dp, corner = 10.dp) { ServerIcon(18.dp, P.Indigo) }
}

/** Compact destination row used on the Ready and Done screens. */
@Composable
fun DestRow(label: String, kind: DestKind, trailing: @Composable (() -> Unit)? = null) =
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp), color = P.Card, border = BorderStroke(1.dp, P.Border)) {
        Row(Modifier.padding(horizontal = 15.dp, vertical = 13.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            kindIcon(kind)
            Text(label, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp, color = P.Ink, modifier = Modifier.weight(1f))
            trailing?.invoke()
        }
    }
