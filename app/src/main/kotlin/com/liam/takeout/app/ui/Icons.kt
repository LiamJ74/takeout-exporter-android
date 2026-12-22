package com.liam.takeout.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size as sizeMod
import com.liam.takeout.app.ui.theme.P

/* Faithful reproduction of the mockup SVGs: the exact `d` strings, drawn on a
 * 24-unit grid scaled to the icon size. One primitive, no icon dependency. */

private fun path(d: String) = PathParser().parsePathString(d).toPath()

private fun DrawScope.sp(d: String, c: Color, w: Float) =
    drawPath(path(d), c, style = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round))

private fun DrawScope.fp(d: String, c: Color) = drawPath(path(d), c)

private fun DrawScope.sr(x: Float, y: Float, w: Float, h: Float, r: Float, c: Color, sw: Float) =
    drawRoundRect(c, Offset(x, y), Size(w, h), CornerRadius(r), style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))

private fun DrawScope.fc(cx: Float, cy: Float, r: Float, c: Color) = drawCircle(c, r, Offset(cx, cy))

private fun DrawScope.sc(cx: Float, cy: Float, r: Float, c: Color, w: Float) =
    drawCircle(c, r, Offset(cx, cy), style = Stroke(w))

/** Draws on a 0..24 grid regardless of [size]. Strokes are in grid units. */
@Composable
private fun Glyph(size: Dp, draw: DrawScope.() -> Unit) = Canvas(Modifier.sizeMod(size)) {
    val s = this.size.minDimension / 24f
    scale(s, s, Offset.Zero) { draw() }
}

@Composable
fun AppLogoIcon(size: Dp = 26.dp, color: Color = P.Card) = Glyph(size) {
    sr(3f, 8f, 12f, 11f, 2.5f, color, 1.8f)
    sp("M14 5h6v6", color, 1.8f)
    sp("M12.5 11.5L19.5 5.5", color, 1.8f)
}

@Composable
fun ExportArrowIcon(size: Dp = 40.dp, color: Color = P.Indigo) = Glyph(size) {
    sr(3f, 7f, 13f, 12f, 2.5f, color, 1.7f)
    sp("M15 4h5v5", color, 1.7f)
}

@Composable
fun CloudIcon(size: Dp = 24.dp, color: Color = P.Green) = Glyph(size) {
    sp("M6 17a4 4 0 010-8 5 5 0 019.6-1.3A3.5 3.5 0 0118 17H6z", color, 1.7f)
}

@Composable
fun ServerIcon(size: Dp = 24.dp, color: Color = P.Indigo, dots: Boolean = true) = Glyph(size) {
    sr(4f, 5f, 16f, 6f, 1.5f, color, 1.7f)
    sr(4f, 13f, 16f, 6f, 1.5f, color, 1.7f)
    if (dots) { fc(8f, 8f, 1f, color); fc(8f, 16f, 1f, color) }
}

@Composable
fun DeviceIcon(size: Dp = 24.dp, color: Color = P.Orange) = Glyph(size) {
    sr(5f, 3f, 14f, 18f, 2.5f, color, 1.7f)
    sp("M10 18h4", color, 1.7f)
}

@Composable
fun CheckLineIcon(size: Dp = 14.dp, color: Color = P.Green, w: Float = 2.4f) = Glyph(size) {
    sp("M5 12.5l4 4 10-10.5", color, w)
}

/** Feature bullet: tinted disc + accent check. */
@Composable
fun FeatureCheckIcon(size: Dp = 22.dp, disc: Color = P.CheckTint, tick: Color = P.Indigo) = Glyph(size) {
    fc(12f, 12f, 11f, disc)
    sp("M7.5 12.3l3 3 6-6.6", tick, 1.9f)
}

/** Filled accent disc + white check (done state, success headers). */
@Composable
fun FilledCheckIcon(size: Dp = 24.dp, disc: Color = P.Green) = Glyph(size) {
    fc(12f, 12f, 11f, disc)
    sp("M7 12.5l3.5 3.5 7-8", P.Card, 2.0f)
}

@Composable
fun BellIcon(size: Dp = 20.dp, color: Color = P.Indigo) = Glyph(size) {
    sp("M12 3a6 6 0 00-6 6c0 4-2 5-2 5h16s-2-1-2-5a6 6 0 00-6-6z", color, 1.6f)
    sp("M10 19a2 2 0 004 0", color, 1.6f)
}

@Composable
fun ShieldCheckIcon(size: Dp = 20.dp, color: Color = P.Green) = Glyph(size) {
    sp("M12 3l7 3v5c0 4.5-3 7.5-7 9-4-1.5-7-4.5-7-9V6l7-3z", color, 1.6f)
    sp("M9 12l2 2 4-4.3", color, 1.6f)
}

@Composable
fun WifiIcon(size: Dp = 17.dp, color: Color = P.Faint) = Glyph(size) {
    sp("M5 12.5a10 10 0 0114 0", color, 1.7f)
    sp("M8 16a5 5 0 018 0", color, 1.7f)
    fc(12f, 19.5f, 1.3f, color)
}

@Composable
fun PlusIcon(size: Dp = 20.dp, color: Color = P.Indigo) = Glyph(size) {
    sp("M12 5v14M5 12h14", color, 2f)
}

@Composable
fun BackIcon(size: Dp = 20.dp, color: Color = P.Ink, flip: Boolean = false) = Glyph(size) {
    sp(if (flip) "M9 5l7 7-7 7" else "M15 5l-7 7 7 7", color, 1.9f)
}

/** Settings glyph: three slider tracks with knobs — reads cleaner than a cog at 22dp.
 *  Knobs are punched out with [P.Bg] (the top bar it sits on) so the rail shows through the ring. */
@Composable
fun GearIcon(size: Dp = 22.dp, color: Color = P.Ink) = Glyph(size) {
    val w = 1.8f
    sp("M4 7.5h16", color, w)
    sp("M4 12h16", color, w)
    sp("M4 16.5h16", color, w)
    for ((x, y) in listOf(14f to 7.5f, 8f to 12f, 16f to 16.5f)) {
        fc(x, y, 2.9f, P.Bg); sc(x, y, 2.9f, color, w)
    }
}
