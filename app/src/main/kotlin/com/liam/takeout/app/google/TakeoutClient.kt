package com.liam.takeout.app.google

import com.liam.takeout.google.CreateTokens
import com.liam.takeout.google.ExportAction
import com.liam.takeout.google.buildCreateRequest
import com.liam.takeout.google.decideExportAction
import com.liam.takeout.google.isCreateAccepted
import com.liam.takeout.google.parseManage
import com.liam.takeout.google.planDownload
import java.io.File

private const val MANAGE = "https://takeout.google.com/manage?hl=en"
private fun archiveUrl(jobId: String) = "https://takeout.google.com/manage/archive/$jobId?hl=en"

/** Google-specific headers are set here; Cookie + User-Agent are attached by the transport. */
class TakeoutClient(private val http: HttpTransport, private val tokens: () -> CreateTokens) {
    fun currentAction(): ExportAction = decideExportAction(parseManage(http.get(MANAGE, emptyMap())))

    fun create(): Boolean {
        val spec = buildCreateRequest(tokens())
        val headers = spec.headers + mapOf(
            "X-Same-Domain" to "1",
            "Origin" to "https://takeout.google.com",
            "Referer" to "https://takeout.google.com/",
        )
        return isCreateAccepted(http.post(spec.url, headers, spec.body))
    }

    fun partUrls(): List<String> =
        planDownload(http.get(MANAGE, emptyMap())) { http.get(archiveUrl(it), emptyMap()) }

    fun downloadPart(url: String, dest: File, range: Long? = null, onBytes: (Long) -> Unit = {}) =
        http.download(url, emptyMap(), dest, range, onBytes)
}
