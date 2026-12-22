package com.liam.takeout.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liam.takeout.app.dest.DestKind
import com.liam.takeout.app.ui.theme.P

/** Each destination service's brand colour (fixed, theme-independent) — used to tint its tile and glyph. */
fun brandColor(kind: DestKind): Color = when (kind) {
    DestKind.KDRIVE -> Color(0xFF1A7DF0) // Infomaniak kDrive blue
    DestKind.S3 -> Color(0xFF2F9E44)     // object-storage green (S3 / Backblaze B2 bucket)
    DestKind.WEBDAV -> Color(0xFF4C6EF5)
    DestKind.FTP -> Color(0xFF7048E8)
    DestKind.SFTP -> Color(0xFF0CA678)
    DestKind.SCP -> Color(0xFF5C6370)
    DestKind.LOCAL -> Color(0xFFF76707)
}

/** Brand-ish mark per service, drawn in its brand colour. */
@Composable
fun kindGlyph(kind: DestKind, size: Dp) {
    val c = brandColor(kind)
    when (kind) {
        DestKind.KDRIVE -> DropIcon(size, c)
        DestKind.S3 -> BucketIcon(size, c)
        DestKind.WEBDAV -> GlobeIcon(size, c)
        DestKind.FTP -> TransferArrowsIcon(size, c)
        DestKind.SFTP, DestKind.SCP -> LockIcon(size, c)
        DestKind.LOCAL -> DeviceIcon(size, c)
    }
}

/** Tinted tile (soft brand wash) holding the service's brand glyph. */
@Composable
fun kindIcon(kind: DestKind, tile: Dp = 34.dp, corner: Dp = 10.dp, glyph: Dp = 18.dp) =
    IconTile(brandColor(kind).copy(alpha = 0.13f), size = tile, corner = corner) { kindGlyph(kind, glyph) }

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
