package com.cibi.cdm.ui

internal enum class QueueState(val label: String) {
    Downloading("Downloading"),
    Waiting("Waiting"),
    Paused("Paused"),
    Complete("Complete"),
    Seeding("Seeding"),
    Failed("Failed"),
    Cancelled("Cancelled")
}

internal enum class QueueSort(val label: String) {
    Queue("Queue order"),
    Name("Name A–Z"),
    Progress("Most complete")
}

internal interface QueueRow {
    val name: String
    val progress: Float
    val state: QueueState
}

internal fun List<QueueRow>.queueCounts(): Map<QueueState, Int> = groupingBy(QueueRow::state).eachCount()

internal fun <T : QueueRow> List<T>.sortQueue(sort: QueueSort): List<T> = when (sort) {
    QueueSort.Queue -> this
    QueueSort.Name -> sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER, QueueRow::name))
    QueueSort.Progress -> sortedByDescending { it.progress }
}

internal fun QueueState.isInProgress(): Boolean = this == QueueState.Downloading || this == QueueState.Waiting

internal fun QueueState.isFinished(): Boolean = this == QueueState.Complete || this == QueueState.Seeding

internal enum class DownloadFilter(val label: String) {
    All("All"),
    Active("Active"),
    Done("Done"),
    Paused("Paused"),
    Issues("Issues"),
    Torrents("Torrents"),
    Video("Video")
}

internal enum class QueueEmptyAction(val label: String) {
    Add("Add download"),
    ClearSearch("Clear search"),
    ShowAll("Show all downloads")
}

internal data class QueueEmpty(val title: String, val detail: String, val action: QueueEmptyAction? = null)

internal fun queueEmptyState(
    ready: Boolean,
    total: Int,
    hasMessage: Boolean,
    searching: Boolean,
    filter: DownloadFilter
): QueueEmpty = when {
    !ready && total == 0 && !hasMessage ->
        QueueEmpty("Preparing downloads", "Cdm is loading your saved queue.")
    !ready && total == 0 ->
        QueueEmpty("Download queue unavailable", "Check the message above before adding a download.")
    searching ->
        QueueEmpty("No matching downloads", "Clear the search to see this filter again.", QueueEmptyAction.ClearSearch)
    total == 0 ->
        QueueEmpty(
            "Ready for your first download",
            "Paste a file or magnet link, or share one from another app.",
            QueueEmptyAction.Add
        )
    else -> QueueEmpty(
        when (filter) {
            DownloadFilter.Active -> "No downloads in progress"
            DownloadFilter.Paused -> "No paused downloads"
            DownloadFilter.Done -> "No completed downloads"
            DownloadFilter.Issues -> "No download issues"
            DownloadFilter.Torrents -> "No torrents"
            DownloadFilter.Video -> "No video downloads"
            DownloadFilter.All -> "No downloads"
        },
        "Your other downloads are still in the queue.",
        QueueEmptyAction.ShowAll
    )
}

internal fun stackQueueTiles(widthDp: Float, fontScale: Float): Boolean = widthDp < 290f || fontScale >= 1.3f
