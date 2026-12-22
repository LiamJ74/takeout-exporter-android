package com.liam.takeout.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liam.takeout.app.R
import com.liam.takeout.app.settings.NetworkPolicy
import com.liam.takeout.app.settings.ThemeMode
import com.liam.takeout.app.ui.*
import com.liam.takeout.app.ui.theme.DYNAMIC_ID
import com.liam.takeout.app.ui.theme.P
import com.liam.takeout.app.ui.theme.THEMES

@Composable
fun SettingsScreen(settings: AppSettings, onBack: () -> Unit, onDestinations: () -> Unit) {
    Column(Modifier.fillMaxSize().background(P.Bg)) {
        Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 20.dp, top = 12.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onBack) { BackIcon(22.dp, P.Ink) }
            Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineSmall, color = P.Ink)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Spacer(Modifier.height(4.dp))

            Section(stringResource(R.string.settings_appearance)) {
                SectionLabel(stringResource(R.string.settings_theme))
                ThemeSwatches(settings)
                Spacer(Modifier.height(14.dp))
                SectionLabel(stringResource(R.string.settings_mode))
                Segmented(
                    listOf(
                        stringResource(R.string.mode_system) to ThemeMode.SYSTEM,
                        stringResource(R.string.mode_light) to ThemeMode.LIGHT,
                        stringResource(R.string.mode_dark) to ThemeMode.DARK,
                    ),
                    settings.theme, settings::chooseTheme,
                )
            }

            Section(stringResource(R.string.settings_network)) {
                Segmented(
                    listOf(
                        stringResource(R.string.network_wifi_only) to NetworkPolicy.WIFI_ONLY,
                        stringResource(R.string.network_mobile) to NetworkPolicy.ALLOW_MOBILE,
                    ),
                    settings.network, settings::chooseNetwork,
                )
                Spacer(Modifier.height(12.dp))
                ToggleRow(
                    stringResource(R.string.network_roaming_guard), stringResource(R.string.network_roaming_desc),
                    settings.blockRoaming, settings::chooseBlockRoaming,
                )
            }

            Section(stringResource(R.string.settings_data)) {
                LinkRow(stringResource(R.string.destinations_title), stringResource(R.string.settings_destinations_desc), onDestinations)
            }

            InfoNote(stringResource(R.string.done_shield), Modifier.padding(vertical = 8.dp), leading = { ShieldCheckIcon(16.dp, P.Green) })
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) = AppCard(Modifier.fillMaxWidth()) {
    Column(Modifier.padding(16.dp)) {
        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = P.Ink)
        Spacer(Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun ThemeSwatches(settings: AppSettings) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        THEMES.forEach { Swatch(it.accent, settings.themeId == it.id) { settings.chooseThemeId(it.id) } }
        // Material You: wallpaper-tinted, shown with the app's accent as a hint.
        Swatch(P.Indigo, settings.themeId == DYNAMIC_ID, dynamic = true) { settings.chooseThemeId(DYNAMIC_ID) }
    }
}

@Composable
private fun Swatch(color: Color, selected: Boolean, dynamic: Boolean = false, onClick: () -> Unit) = Box(
    Modifier.size(38.dp).clip(CircleShape).background(color)
        .then(if (selected) Modifier.border(3.dp, P.Ink, CircleShape) else Modifier.border(1.dp, P.Border, CircleShape))
        .clickable(onClick = onClick),
    Alignment.Center,
) { if (dynamic) Text("✦", color = Color.White, fontSize = 15.sp) else if (selected) CheckLineIcon(18.dp, Color.White) }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> Segmented(options: List<Pair<String, T>>, selected: T, onSelect: (T) -> Unit) =
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { i, (label, value) ->
            SegmentedButton(
                selected = selected == value, onClick = { onSelect(value) },
                shape = SegmentedButtonDefaults.itemShape(i, options.size),
                colors = SegmentedButtonDefaults.colors(activeContainerColor = P.IndigoTint, activeContentColor = P.Indigo, inactiveContainerColor = P.Card),
            ) { Text(label, fontSize = 13.sp) }
        }
    }

@Composable
private fun ToggleRow(title: String, desc: String, checked: Boolean, onChange: (Boolean) -> Unit) =
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 14.5.sp, color = P.Ink, fontWeight = FontWeight.Medium)
            Text(desc, fontSize = 12.5.sp, color = P.Faint, lineHeight = 16.sp)
        }
        Switch(checked, onChange, colors = SwitchDefaults.colors(checkedTrackColor = P.Indigo, checkedThumbColor = P.Card))
    }

@Composable
private fun LinkRow(title: String, desc: String, onClick: () -> Unit) =
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick).padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 14.5.sp, color = P.Ink, fontWeight = FontWeight.Medium)
            Text(desc, fontSize = 12.5.sp, color = P.Faint)
        }
        BackIcon(18.dp, P.Faint, flip = true)
    }
