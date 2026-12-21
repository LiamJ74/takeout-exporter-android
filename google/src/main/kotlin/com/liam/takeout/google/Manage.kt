package com.liam.takeout.google

data class ExportInfo(val jobId: String, val product: String, val completed: Boolean, val expired: Boolean)

private val ARCHIVE = Regex("""manage/archive/([0-9a-f-]+)[^>]*>([\s\S]*?)</a>""")
private val PRODUCT = Regex("""class="mMsbvc"[^>]*>([^<]+)<""")
private val COMPLETED = Regex("Completed", RegexOption.IGNORE_CASE)
// ponytail: "expir" marker is a best guess (no captured fixture); confirm on-device at the :app milestone.
private val EXPIRED = Regex("expir", RegexOption.IGNORE_CASE)

fun parseManage(html: String): List<ExportInfo> = ARCHIVE.findAll(html).map { m ->
    val body = m.groupValues[2]
    ExportInfo(
        jobId = m.groupValues[1],
        product = PRODUCT.find(body)?.groupValues?.get(1)?.trim() ?: "",
        completed = COMPLETED.containsMatchIn(body),
        expired = EXPIRED.containsMatchIn(body),
    )
}.toList()
