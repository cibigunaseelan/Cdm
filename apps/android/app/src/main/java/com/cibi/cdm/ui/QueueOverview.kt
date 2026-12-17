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
