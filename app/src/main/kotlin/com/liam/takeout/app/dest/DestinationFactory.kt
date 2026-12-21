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
    /** SSH host-key fingerprint pinned on first use. Public, not a secret. */
    val hostKey: String? = null,
)

internal fun storageFor(cfg: DestConfig): Storage {
    val kind = Kind.valueOf(cfg.kind.name) // LOCAL has no cloud Kind; callers never reach here with it
    return Storage(
        id = cfg.id, name = cfg.label, kind = kind, endpoint = cfg.endpoint, region = cfg.region,
        bucket = if (kind == Kind.KDRIVE) cfg.driveId else cfg.bucket,
        accessKey = cfg.accessKey, url = cfg.url, host = cfg.host, port = cfg.port, user = cfg.user, hostKey = cfg.hostKey,
    )
}

fun buildDestination(
    context: Context,
    cfg: DestConfig,
    secrets: Secrets,
    tmpDir: File,
    onHostKeyLearned: (destId: String, fingerprint: String) -> Unit,
    makeBackend: (Storage, String, (String) -> Unit) -> Backend = { s, sec, h -> backend(s, sec, h) },
): Destination {
    if (cfg.kind == DestKind.LOCAL) return SafDestination(DocumentTreeWriter(context, Uri.parse(cfg.treeUri)), cfg.label)
    val storage = storageFor(cfg)
    val secret = secrets.get(cfg.id) ?: ""
    // WARNING: no host-key verification yet. Until Task 9 persists the learned fingerprint back into
    // cfg.hostKey, cfg.hostKey is null on every build, so the SSH backend ACCEPTS ANY host key on EVERY
    // connect and a changed key is NOT detected. Real TOFU (reject-on-change) only takes effect once the
    // learned fingerprint is persisted and reloaded into cfg.hostKey. SFTP/SCP must not be offered in
    // the UI until then.
    return CloudDestination(cfg.label, makeBackend(storage, secret) { fp -> onHostKeyLearned(cfg.id, fp) }, storage, tmpDir)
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
