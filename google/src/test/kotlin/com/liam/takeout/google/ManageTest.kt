package com.liam.takeout.google

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ManageTest {
    private fun block(id: String, product: String, state: String) =
        """<a href="https://takeout.google.com/manage/archive/$id?j=x&hl=en" class="row"><div class="mMsbvc">$product</div><div>$state</div></a>"""

    @Test fun completedPhotos() {
        val r = parseManage(block("ab12-cd34", "Photos", "Completed"))
        assertEquals(listOf(ExportInfo("ab12-cd34", "Photos", completed = true, expired = false)), r)
    }

    @Test fun preparingPhotos() {
        val r = parseManage(block("ab12", "Photos", "In progress"))
        assertEquals(1, r.size)
        assertTrue(r[0].product.contains("Photos"))
        assertEquals(false, r[0].completed)
    }

    @Test fun frenchIsNotCompleted() {
        assertEquals(false, parseManage(block("ab12", "Photos", "Terminé")).single().completed)
    }

    @Test fun expired() {
        assertEquals(true, parseManage(block("ab12", "Photos", "Expired")).single().expired)
    }

    @Test fun emptyOrTruncated() {
        assertEquals(emptyList(), parseManage(""))
        assertEquals(emptyList(), parseManage("""<a href="manage/archive/ab12?x"><div class="mMsbvc">Pho"""))
    }

    @Test fun expiresCountdownIsNotExpired() {
        val r = parseManage(block("ab12", "Photos", "Completed - Expires in 7 days")).single()
        assertEquals(true, r.completed)
        assertEquals(false, r.expired)
    }

    @Test fun nonPhotosProductIsNotFiltered() {
        assertEquals(listOf(ExportInfo("ab12", "Drive", completed = true, expired = false)),
            parseManage(block("ab12", "Drive", "Completed")))
    }

    @Test fun twoBlocksStaySeparate() {
        val r = parseManage(block("aa11", "Photos", "Completed") + block("bb22", "Drive", "In progress"))
        assertEquals(listOf(
            ExportInfo("aa11", "Photos", completed = true, expired = false),
            ExportInfo("bb22", "Drive", completed = false, expired = false)), r)
    }
}
