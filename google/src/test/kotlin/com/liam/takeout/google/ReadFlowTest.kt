package com.liam.takeout.google

import kotlin.test.Test
import kotlin.test.assertEquals

class ReadFlowTest {
    private val job = "1a2b3c4d-5e6f-7890-abcd-ef1234567890"
    private fun manage(state: String) =
        """<a href="https://takeout.google.com/manage/archive/$job?j=x&hl=en" class="row"><div class="mMsbvc">Photos</div><div>$state</div></a>"""
    private val archive = (0..2).joinToString("") {
        """<a href="https://takeout.google.com/takeout/download?j=$job&i=$it&user=123456789">Download</a>"""
    }

    @Test fun readyReturnsOrderedUrls() {
        val calls = mutableListOf<String>()
        val urls = planDownload(manage("Completed")) { calls += it; archive }
        assertEquals(listOf(job), calls)
        assertEquals((0..2).map { "https://takeout.google.com/takeout/download?j=$job&user=123456789&i=$it" }, urls)
    }

    @Test fun preparingDoesNotFetch() {
        var called = false
        assertEquals(emptyList(), planDownload(manage("In progress")) { called = true; archive })
        assertEquals(false, called)
    }

    @Test fun readyButArchiveMissing() {
        assertEquals(emptyList(), planDownload(manage("Completed")) { null })
    }
}
