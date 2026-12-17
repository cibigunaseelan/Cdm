package com.cibi.cdm.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class QueueOverviewTest {
    private data class Sample(override val name: String, override val progress: Float, override val state: QueueState) :
        QueueRow

    private val rows = listOf(
        Sample("Zulu", 0.3f, QueueState.Downloading),
        Sample("alpha", 1f, QueueState.Seeding),
        Sample("Bravo", 0.6f, QueueState.Paused),
        Sample("beta", 0f, QueueState.Waiting),
        Sample("broken", 0.6f, QueueState.Failed)
    )

    @Test
    fun separatesWaitingFromRunningAndSeedingFromActiveDownloads() {
        val counts = rows.queueCounts()
        assertEquals(1, counts[QueueState.Waiting])
        assertEquals(1, counts[QueueState.Downloading])
        assertEquals(listOf("Zulu", "beta"), rows.filter { it.state.isInProgress() }.map { it.name })
        assertEquals(listOf("alpha"), rows.filter { it.state.isFinished() }.map { it.name })
    }

    @Test
    fun sortsCaseInsensitivelyAndKeepsEquivalentProgressInQueueOrder() {
        assertEquals(rows, rows.sortQueue(QueueSort.Queue))
        assertEquals(listOf("alpha", "beta", "Bravo", "broken", "Zulu"), rows.sortQueue(QueueSort.Name).map { it.name })
        assertEquals(
            listOf("alpha", "Bravo", "broken", "Zulu", "beta"),
            rows.sortQueue(QueueSort.Progress).map {
                it.name
            }
        )
    }
}
