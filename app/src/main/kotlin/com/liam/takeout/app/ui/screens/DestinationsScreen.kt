package com.liam.takeout.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.liam.takeout.app.R
import com.liam.takeout.app.dest.DestConfig
import com.liam.takeout.app.dest.DestKind
import com.liam.takeout.app.dest.TestResult
import com.liam.takeout.app.ui.str
import java.util.UUID

private fun kindLabel(k: DestKind) = when (k) {
    DestKind.S3 -> R.string.dest_kind_s3
    DestKind.WEBDAV -> R.string.dest_kind_webdav
    DestKind.FTP -> R.string.dest_kind_ftp
    DestKind.SFTP -> R.string.dest_kind_sftp
    DestKind.SCP -> R.string.dest_kind_scp
    DestKind.KDRIVE -> R.string.dest_kind_kdrive
    DestKind.LOCAL -> R.string.dest_kind_local
}

private fun fieldLabel(f: String) = when (f) {
    "endpoint" -> R.string.field_endpoint; "region" -> R.string.field_region; "bucket" -> R.string.field_bucket
    "accessKey" -> R.string.field_access_key; "url" -> R.string.field_url; "host" -> R.string.field_host
    "port" -> R.string.field_port; "user" -> R.string.field_user; "driveId" -> R.string.field_drive_id
    else -> R.string.field_label
}

private fun fieldsOf(k: DestKind) = when (k) {
    DestKind.S3 -> listOf("endpoint", "region", "bucket", "accessKey")
    DestKind.WEBDAV -> listOf("url", "user")
    DestKind.FTP, DestKind.SFTP, DestKind.SCP -> listOf("host", "port", "user")
    DestKind.KDRIVE -> listOf("driveId")
    DestKind.LOCAL -> emptyList()
}

private fun build(kind: DestKind, v: Map<String, String>, treeUri: String) = DestConfig(
    id = UUID.randomUUID().toString(), kind = kind, label = v["label"].orEmpty().ifBlank { kind.name },
    endpoint = v["endpoint"].orEmpty(), region = v["region"].orEmpty().ifBlank { "us-east-1" }, bucket = v["bucket"].orEmpty(),
    accessKey = v["accessKey"].orEmpty(), url = v["url"].orEmpty(), host = v["host"].orEmpty(),
    port = v["port"]?.toIntOrNull() ?: 0, user = v["user"].orEmpty(), driveId = v["driveId"].orEmpty(), treeUri = treeUri,
)

@Composable
fun DestinationsScreen(
    dests: List<DestConfig>,
    results: Map<String, TestResult>,
    pickedTree: String?,
    onPickFolder: () -> Unit,
    onAdd: (DestConfig, String) -> Unit,
    onTest: (DestConfig) -> Unit,
    onDelete: (DestConfig) -> Unit,
    onContinue: (() -> Unit)?,
) {
    var adding by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.destinations_title), style = MaterialTheme.typography.headlineSmall)
        if (dests.isEmpty()) Text(stringResource(R.string.destinations_empty))
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(dests, key = { it.id }) { d ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("${d.label} (${stringResource(kindLabel(d.kind))})", style = MaterialTheme.typography.titleMedium)
                        results[d.id]?.let {
                            Text(if (it.ok) stringResource(R.string.destinations_test_ok)
                            else stringResource(R.string.destinations_test_fail, str(it.reasonKey)))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton({ onTest(d) }) { Text(stringResource(R.string.destinations_test)) }
                            TextButton({ onDelete(d) }) { Text(stringResource(R.string.destinations_delete)) }
                        }
                    }
                }
            }
            item {
                if (adding) AddForm(pickedTree, onPickFolder) { cfg, secret -> onAdd(cfg, secret); adding = false }
                else OutlinedButton({ adding = true }, Modifier.fillMaxWidth()) { Text(stringResource(R.string.destinations_add)) }
            }
        }
        if (onContinue != null) Button(onContinue, enabled = dests.isNotEmpty(), modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text(stringResource(R.string.destinations_continue))
        }
    }
}

@Composable
private fun AddForm(pickedTree: String?, onPickFolder: () -> Unit, onSave: (DestConfig, String) -> Unit) {
    var kind by remember { mutableStateOf(DestKind.S3) }
    val v: SnapshotStateMap<String, String> = remember { mutableStateMapOf() }
    var secret by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DestKind.entries.forEach { k -> FilterChip(kind == k, { kind = k }, { Text(stringResource(kindLabel(k))) }) }
        }
        (listOf("label") + fieldsOf(kind)).forEach { f ->
            OutlinedTextField(v[f].orEmpty(), { v[f] = it }, label = { Text(stringResource(fieldLabel(f))) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        if (kind == DestKind.LOCAL) OutlinedButton(onPickFolder) { Text(stringResource(R.string.destinations_pick_folder)) }
        else OutlinedTextField(secret, { secret = it }, label = { Text(stringResource(R.string.field_secret)) }, singleLine = true,
            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Button({ onSave(build(kind, v, pickedTree.orEmpty()), secret) }, enabled = kind != DestKind.LOCAL || pickedTree != null) {
            Text(stringResource(R.string.destinations_save))
        }
    }
}
