package com.liam.takeout.app.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.liam.takeout.app.Graph
import com.liam.takeout.app.R
import com.liam.takeout.app.dest.DestConfig
import com.liam.takeout.app.dest.TestResult
import com.liam.takeout.app.google.SignInActivity
import com.liam.takeout.app.ui.screens.*

/**
 * Single-Activity navigation: the screen is a pure function of [UiState] (+ the destinations list).
 * Compact width = phone column; Medium/Expanded (unfolded) = two panes: destinations left, current step right.
 */
@Composable
fun AppNav(vm: AppViewModel, width: WindowWidthSizeClass) {
    val ctx = LocalContext.current
    var ui by remember { mutableStateOf(vm.ui) }
    DisposableEffect(vm) { vm.listener = { ui = it }; ui = vm.ui; onDispose { vm.listener = null } }
    LaunchedEffect(Unit) { vm.restore(Graph.last) }

    var dests by remember { mutableStateOf(Graph.dests.load()) }
    val results = remember { mutableStateMapOf<String, TestResult>() }
    var picked by remember { mutableStateOf<String?>(null) }
    var showDests by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    val signIn = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) vm.refresh()
    }
    val pickTree = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        if (uri != null) {
            ctx.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            picked = uri.toString()
        }
    }
    val doSignIn = { signIn.launch(Intent(ctx, SignInActivity::class.java)) }

    val destPane: @Composable (Boolean) -> Unit = { withContinue ->
        DestinationsScreen(
            dests, results, picked, { pickTree.launch(null) },
            onAdd = { c: DestConfig, s -> Graph.dests.add(c, s); dests = Graph.dests.load(); picked = null },
            onTest = { c -> Thread { results[c.id] = Graph.testDest(c) }.start() },
            onDelete = { c -> Graph.dests.remove(c.id); dests = Graph.dests.load() },
            onContinue = if (withContinue) ({ showDests = false; vm.refresh() }) else null,
        )
    }
    val step: @Composable () -> Unit = {
        when (val s = ui) {
            UiState.SignedOut -> ConnexionScreen(doSignIn)
            UiState.NeedDestinations -> if (width == WindowWidthSizeClass.Compact) destPane(true) else CenterNote(stringResource(R.string.destinations_empty))
            is UiState.Preparing -> PreparationScreen(s.created, vm::createExport)
            is UiState.Ready -> HomeScreen(
                s.bytes, s.parts, dests,
                Graph.history.lastAt, Graph.history.lastPhotos, Graph.history.spaceSavedBytes,
                onTransferAll = vm::transferAll, onDestinations = { showDests = true },
            )
            is UiState.Finished -> TermineScreen(s.sent, s.destinations, dests, vm::refresh)
            else -> TransfertScreen(s, doSignIn, vm::recreate, vm::resume, vm::refresh)
        }
    }

    Surface(Modifier.fillMaxSize().safeDrawingPadding(), color = com.liam.takeout.app.ui.theme.P.Bg) {
        if (showSettings) SettingsScreen(
            Graph.settings, onBack = { showSettings = false },
            onDestinations = { showSettings = false; showDests = true },
        ) else Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp), horizontalArrangement = Arrangement.End) {
                IconButton({ showSettings = true }) { GearIcon(22.dp, com.liam.takeout.app.ui.theme.P.Faint) }
            }
            Box(Modifier.weight(1f)) {
                if (width == WindowWidthSizeClass.Compact) {
                    if (showDests) destPane(true)
                    else Column {
                        if (ui != UiState.SignedOut && ui != UiState.NeedDestinations)
                            TextButton({ showDests = true }) { Text(stringResource(R.string.destinations_title)) }
                        Box(Modifier.weight(1f)) { step() }
                    }
                } else Row {
                    if (ui != UiState.SignedOut) Box(Modifier.weight(1f)) { destPane(ui == UiState.NeedDestinations) }
                    Box(Modifier.weight(1f)) { step() }
                }
            }
        }
    }
}
