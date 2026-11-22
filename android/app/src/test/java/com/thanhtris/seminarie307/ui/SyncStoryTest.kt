package com.thanhtris.seminarie307.ui

import com.thanhtris.seminarie307.integration.CorrelationUi
import com.thanhtris.seminarie307.integration.SyncSource
import com.thanhtris.seminarie307.integration.TimelineEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncStoryTest {
    private fun event(
        id: String,
        type: String,
        time: Long,
        source: SyncSource? = SyncSource.MANUAL,
        request: String? = null,
        message: String? = null,
        outcome: String? = null,
        reason: String? = null,
        version: Long? = null,
        elapsed: Long? = null,
        run: String? = "run-1",
    ) = TimelineEvent(
        eventId = id,
        source = source,
        eventType = type,
        occurredAtEpochMillis = time,
        occurredAtUtc = "1970-01-01T00:00:00Z",
        runId = run,
        version = version,
        outcome = outcome,
        reason = reason,
        correlation = CorrelationUi(requestId = request, messageId = message),
        elapsedRealtimeMillis = elapsed,
    )

    @Test
    fun manualSyncThatSavedNewDataLightsFourStagesAndNamesTheVersion() {
        val stories = buildSyncStories(
            listOf(
                event("1", "work_enqueued", 100, request = "req-a", elapsed = 1_000),
                event("2", "work_started", 200, request = "req-a", elapsed = 1_400),
                event("3", "snapshot_fetch_started", 210, request = "req-a", elapsed = 1_410),
                event("4", "snapshot_fetch_completed", 300, request = "req-a", outcome = "success", version = 5, elapsed = 1_900),
                event("5", "snapshot_applied", 310, request = "req-a", outcome = "applied", version = 5, elapsed = 1_950),
            ),
        )
        val story = stories.single()
        assertEquals(StoryResult.SAVED_NEW, story.result)
        assertEquals("Đã lưu bản tin v5 vào máy", story.resultText)
        assertEquals(SyncSource.MANUAL, story.source)
        assertEquals(listOf("1", "2", "4", "5"), story.steps.map { it.event?.eventId })
        assertEquals(listOf(null, 400L, 500L, 50L), story.steps.map { it.delayFromPreviousMs })
        assertEquals(100L, story.startedAtMillis)
        assertTrue(story.isSync)
    }

    @Test
    fun periodicCycleWithNotModifiedIsUnchangedAndSignalStageHasANoteNotAnInventedEvent() {
        val story = buildSyncStories(
            listOf(
                event("1", "work_started", 500, source = SyncSource.PERIODIC, request = "req-p"),
                event("2", "snapshot_fetch_completed", 600, source = SyncSource.PERIODIC, request = "req-p", outcome = "not_modified"),
                event("3", "snapshot_unchanged", 610, source = SyncSource.PERIODIC, request = "req-p", outcome = "unchanged"),
            ),
        ).single()
        assertEquals(StoryResult.UNCHANGED, story.result)
        val signal = story.steps.first { it.step == FlowStep.SIGNAL }
        assertNull(signal.event)
        assertEquals("theo lịch, không có tín hiệu riêng", signal.note)
        assertEquals(listOf("1", "2", "3"), story.steps.mapNotNull { it.event?.eventId })
    }

    @Test
    fun pushCallbackWithoutRequestIdJoinsTheSyncCarryingTheSameMessageId() {
        val stories = buildSyncStories(
            listOf(
                event("1", "push_received", 100, source = SyncSource.PUSH, message = "m-1"),
                event("2", "work_enqueued", 110, source = SyncSource.PUSH, request = "req-x", message = "m-1"),
                event("3", "work_started", 200, source = SyncSource.PUSH, request = "req-x"),
                event("4", "snapshot_applied", 300, source = SyncSource.PUSH, request = "req-x", version = 7),
            ),
        )
        val story = stories.single()
        assertEquals(SyncSource.PUSH, story.source)
        assertEquals("1", story.steps.first { it.step == FlowStep.SIGNAL }.event?.eventId)
        assertEquals(StoryResult.SAVED_NEW, story.result)
        assertEquals(4, story.events.size)
    }

    @Test
    fun sameMessageIdInAnotherRunDoesNotJoin() {
        val stories = buildSyncStories(
            listOf(
                event("1", "push_received", 100, source = SyncSource.PUSH, message = "m-1", run = "run-a"),
                event("2", "work_enqueued", 110, source = SyncSource.PUSH, request = "req-x", message = "m-1", run = "run-b"),
            ),
        )
        assertEquals(2, stories.size)
    }

    @Test
    fun duplicateSignalIsARejectedStoryWithAReadableReason() {
        val story = buildSyncStories(
            listOf(event("1", "trigger_rejected", 100, source = SyncSource.PUSH, request = "req-d", outcome = "rejected", reason = "DUPLICATE_SIGNAL")),
        ).single()
        assertEquals(StoryResult.REJECTED, story.result)
        assertEquals("Từ chối tín hiệu: tín hiệu trùng", story.resultText)
    }

    @Test
    fun retryThenFailureReportsFailureAndRetryThenSuccessReportsSaved() {
        val failed = buildSyncStories(
            listOf(
                event("1", "work_started", 100, request = "req-r"),
                event("2", "sync_retrying", 150, request = "req-r", reason = "NETWORK_ERROR"),
                event("3", "sync_failed", 400, request = "req-r", reason = "RETRY_EXHAUSTED"),
            ),
        ).single()
        assertEquals(StoryResult.FAILED, failed.result)
        assertEquals("Đồng bộ thất bại: đã hết số lần thử lại", failed.resultText)

        val recovered = buildSyncStories(
            listOf(
                event("1", "work_started", 100, request = "req-r"),
                event("2", "sync_retrying", 150, request = "req-r", reason = "NETWORK_ERROR"),
                event("3", "snapshot_applied", 400, request = "req-r", version = 9),
            ),
        ).single()
        assertEquals(StoryResult.SAVED_NEW, recovered.result)
    }

    @Test
    fun startedButNotSavedStaysPendingAndNeverClaimsSaved() {
        val story = buildSyncStories(
            listOf(
                event("1", "work_enqueued", 100, request = "req-w"),
                event("2", "work_started", 200, request = "req-w"),
            ),
        ).single()
        assertEquals(StoryResult.PENDING, story.result)
        assertNull(story.steps.first { it.step == FlowStep.SAVED }.event)
    }

    @Test
    fun scheduleBookkeepingIsNotASyncAndLatestSyncSkipsIt() {
        val stories = buildSyncStories(
            listOf(
                event("1", "work_started", 100, request = "req-1"),
                event("2", "snapshot_unchanged", 120, request = "req-1"),
                event("3", "periodic_registered", 500, source = SyncSource.PERIODIC),
            ),
        )
        assertEquals(listOf("event:3", "req:req-1"), stories.map { it.key })
        assertFalse(stories.first().isSync)
        assertEquals(StoryResult.INFO, stories.first().result)
        assertEquals("req:req-1", latestSync(stories)?.key)
        assertNull(latestSync(buildSyncStories(emptyList())))
    }

    @Test
    fun missingOrNegativeElapsedTimeLeavesDelayEmpty() {
        val story = buildSyncStories(
            listOf(
                event("1", "work_enqueued", 100, request = "req-e", elapsed = 5_000),
                event("2", "work_started", 200, request = "req-e", elapsed = null),
                event("3", "snapshot_applied", 300, request = "req-e", elapsed = 4_000, version = 1),
            ),
        ).single()
        assertEquals(listOf(null, null, null, null), story.steps.map { it.delayFromPreviousMs })
        assertNotNull(story.steps.last().event)
    }

    @Test
    fun storiesAreNewestFirstAndEventsInsideAreChronological() {
        val stories = buildSyncStories(
            listOf(
                event("b2", "snapshot_applied", 900, request = "req-b", version = 2),
                event("a1", "work_started", 100, request = "req-a"),
                event("b1", "work_started", 800, request = "req-b"),
                event("a2", "snapshot_unchanged", 150, request = "req-a"),
            ),
        )
        assertEquals(listOf("req:req-b", "req:req-a"), stories.map { it.key })
        assertEquals(listOf("b1", "b2"), stories.first().events.map { it.eventId })
    }
}
