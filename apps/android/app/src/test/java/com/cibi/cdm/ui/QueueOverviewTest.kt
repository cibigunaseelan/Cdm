package com.cibi.cdm.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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

    @Test
    fun emptyStatesSeparateStartupFailureNewUserAndSearchRecovery() {
        assertEquals("Preparing downloads", queueEmptyState(false, 0, false, false, DownloadFilter.All).title)
        val unavailable = queueEmptyState(false, 0, true, false, DownloadFilter.All)
        assertEquals("Download queue unavailable", unavailable.title)
        assertNull(unavailable.action)
        assertEquals(QueueEmptyAction.Add, queueEmptyState(true, 0, false, false, DownloadFilter.All).action)
        assertEquals(QueueEmptyAction.ClearSearch, queueEmptyState(true, 2, false, true, DownloadFilter.Video).action)
        val paused = queueEmptyState(true, 2, false, false, DownloadFilter.Paused)
        assertEquals("No paused downloads", paused.title)
        assertEquals(QueueEmptyAction.ShowAll, paused.action)
    }

    @Test
    fun usesStackedSummaryAtNarrowWidthsOrEnlargedFontSizes() {
        assertTrue(stackQueueTiles(widthDp = 289f, fontScale = 1f))
        assertTrue(stackQueueTiles(widthDp = 370f, fontScale = 1.3f))
        assertFalse(stackQueueTiles(widthDp = 290f, fontScale = 1f))
    }
}
