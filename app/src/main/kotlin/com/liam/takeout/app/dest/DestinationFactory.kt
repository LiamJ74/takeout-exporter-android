package com.liam.takeout.app.dest

import android.content.Context
import android.net.Uri
import com.liam.takeout.cloud.*
import com.liam.takeout.engine.Destination
import java.io.File

/** Minimal seam so tests can fake the encrypted store. */
interface Secrets { fun get(id: String): String? }

enum class DestKind { S3, WEBDAV, FTP, SFTP, SCP, KDRIVE, LOCAL }

/** UI-facing, secret-free. The secret lives in SecretStore under [id]. */
data class DestConfig(
    val id: String,
    val kind: DestKind,
    val label: String,
    val endpoint: String = "",
    val region: String = "us-east-1",
    val bucket: String = "",
    val accessKey: String = "",
    val url: String = "",
    val host: String = "",
    val port: Int = 0,
    val user: String = "",
    val driveId: String = "",
    val treeUri: String = "",
)

internal fun storageFor(cfg: DestConfig): Storage {
    val kind = Kind.valueOf(cfg.kind.name) // LOCAL has no cloud Kind; callers never reach here with it
    return Storage(
        id = cfg.id, name = cfg.label, kind = kind, endpoint = cfg.endpoint, region = cfg.region,
        bucket = if (kind == Kind.KDRIVE) cfg.driveId else cfg.bucket,
        accessKey = cfg.accessKey, url = cfg.url, host = cfg.host, port = cfg.port, user = cfg.user,
    )
}

fun buildDestination(
    context: Context,
    cfg: DestConfig,
    secrets: Secrets,
    tmpDir: File,
    makeBackend: (Storage, String, (String) -> Unit) -> Backend = { s, sec, h -> backend(s, sec, h) },
): Destination {
    if (cfg.kind == DestKind.LOCAL) return SafDestination(DocumentTreeWriter(context, Uri.parse(cfg.treeUri)), cfg.label)
    val storage = storageFor(cfg)
    val secret = secrets.get(cfg.id) ?: ""
    // ponytail: SSH host key not persisted yet (no-op), so TOFU is unpinned; wire to storage on first real SFTP use.
    return CloudDestination(cfg.label, makeBackend(storage, secret) { }, storage, tmpDir)
}

data class TestResult(val ok: Boolean, val reasonKey: String? = null)

/** Any answer from exists() (true or false) means reachable and authenticated. */
fun test(dest: Destination): TestResult = try {
    dest.exists("__te_probe__/.keep"); TestResult(true)
} catch (e: CloudException) {
    TestResult(false, "destinations_test_reason_" + e.reason.name.lowercase())
} catch (e: Exception) {
    TestResult(false, "destinations_test_reason_http")
}
