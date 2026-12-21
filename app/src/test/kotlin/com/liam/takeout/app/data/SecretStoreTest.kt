package com.liam.takeout.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import org.junit.Ignore
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
// Robolectric has no AndroidKeyStore provider (KeyStoreException: AndroidKeyStore not found),
// so MasterKey cannot init on the JVM. Faking crypto would prove nothing; run these as
// instrumentation tests on a device/emulator (move to androidTest).
class SecretStoreTest {
    private val ctx: Context = ApplicationProvider.getApplicationContext()

    @Ignore("needs real AndroidKeyStore: instrumentation only")
    @Test
    fun roundTrip() {
        val s = SecretStore(ctx)
        s.put("s3-key", "SECRET")
        assertEquals("SECRET", s.get("s3-key"))
        assertNull(s.get("absent"))
        s.remove("s3-key")
        assertNull(s.get("s3-key"))
    }

    @Ignore("needs real AndroidKeyStore: instrumentation only")
    @Test
    fun notPlaintextAtRest() {
        SecretStore(ctx).put("s3-key", "SECRET")
        val dir = File(ctx.applicationInfo.dataDir, "shared_prefs")
        val files = dir.listFiles().orEmpty()
        assertFalse(files.isEmpty())
        files.forEach { assertFalse(it.readText().contains("SECRET")) }
    }
}
