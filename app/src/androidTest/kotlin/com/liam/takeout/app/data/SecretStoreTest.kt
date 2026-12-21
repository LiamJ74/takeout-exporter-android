package com.liam.takeout.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

@RunWith(AndroidJUnit4::class)
class SecretStoreTest {
    private val ctx: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun roundTrip() {
        val s = SecretStore(ctx)
        s.put("s3-key", "SECRET")
        assertEquals("SECRET", s.get("s3-key"))
        assertNull(s.get("absent"))
        s.remove("s3-key")
        assertNull(s.get("s3-key"))
    }

    @Test
    fun notPlaintextAtRest() {
        SecretStore(ctx).put("s3-key", "SECRET")
        val f = File(ctx.applicationInfo.dataDir, "shared_prefs/takeout_secrets.xml")
        assertFalse(!f.exists())
        assertFalse(String(f.readBytes()).contains("SECRET"))
    }
}
