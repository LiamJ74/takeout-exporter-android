package com.liam.takeout.google

sealed interface ExportAction {
    data object CreateNew : ExportAction
    data object Preparing : ExportAction
    data class Ready(val jobId: String) : ExportAction
}

fun decideExportAction(exports: List<ExportInfo>, product: String = "photos"): ExportAction {
    val live = exports.filter { it.product.contains(product, ignoreCase = true) && !it.expired }
    return live.firstOrNull { it.completed }?.let { ExportAction.Ready(it.jobId) }
        ?: if (live.isNotEmpty()) ExportAction.Preparing else ExportAction.CreateNew
}
