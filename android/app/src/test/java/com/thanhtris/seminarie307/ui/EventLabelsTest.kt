package com.thanhtris.seminarie307.ui

import com.thanhtris.seminarie307.integration.SyncMode
import com.thanhtris.seminarie307.integration.SyncSource
import com.thanhtris.seminarie307.integration.TimelineEvent
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EventLabelsTest {
    private fun event(type: String, outcome: String? = null, reason: String? = null, version: Long? = null) = TimelineEvent(
        eventId = "e-$type",
        source = SyncSource.PUSH,
        eventType = type,
        occurredAtEpochMillis = 0,
        occurredAtUtc = "1970-01-01T00:00:00Z",
        runId = "run-1",
        version = version,
        outcome = outcome,
        reason = reason,
    )

    @Test
    fun everyStoredEventTypeMapsToTheRightStageOrToNone() {
        assertEquals(FlowStep.SIGNAL, EventLabels.step("push_received"))
        assertEquals(FlowStep.SIGNAL, EventLabels.step("work_enqueued"))
        assertEquals(FlowStep.SIGNAL, EventLabels.step("trigger_rejected"))
        assertEquals(FlowStep.WORKER, EventLabels.step("work_started"))
        assertEquals(FlowStep.SERVER, EventLabels.step("snapshot_fetch_started"))
        assertEquals(FlowStep.SERVER, EventLabels.step("snapshot_fetch_completed"))
        assertEquals(FlowStep.SERVER, EventLabels.step("sync_retrying"))
        assertEquals(FlowStep.SERVER, EventLabels.step("sync_failed"))
        assertEquals(FlowStep.SAVED, EventLabels.step("snapshot_applied"))
        assertEquals(FlowStep.SAVED, EventLabels.step("snapshot_unchanged"))
        assertEquals(FlowStep.SAVED, EventLabels.step("snapshot_stale"))
        assertNull(EventLabels.step("periodic_registered"))
        assertNull(EventLabels.step("periodic_cancelled"))
        assertNull(EventLabels.step("something_new"))
    }

    @Test
    fun fetchOutcomeDecidesWhetherServerHadNewData() {
        assertEquals("Server có bản mới (HTTP 200)", EventLabels.describe(event("snapshot_fetch_completed", outcome = "success")))
        assertEquals("Server báo không có gì mới (HTTP 304)", EventLabels.describe(event("snapshot_fetch_completed", outcome = "not_modified")))
        assertEquals("Không lấy được dữ liệu từ server", EventLabels.describe(event("snapshot_fetch_completed", outcome = "failure")))
    }

    @Test
    fun appliedNamesTheVersionAndOnlyAppliedClaimsTheDataWasSaved() {
        assertEquals("Đã lưu bản tin v5 vào máy", EventLabels.describe(event("snapshot_applied", version = 5)))
        assertEquals("Đã xin Android chạy đồng bộ", EventLabels.describe(event("work_enqueued")))
        assertEquals("Nhận tín hiệu push im lặng từ server", EventLabels.describe(event("push_received")))
    }

    @Test
    fun reasonsAreTranslatedAndUnknownOnesAreShownAsIs() {
        assertEquals("Từ chối tín hiệu: tín hiệu trùng", EventLabels.describe(event("trigger_rejected", reason = "DUPLICATE_SIGNAL")))
        assertEquals("không rõ lý do", EventLabels.reasonText(null))
        assertEquals("SOMETHING_ELSE", EventLabels.reasonText("SOMETHING_ELSE"))
    }

    @Test
    fun unknownEventTypeKeepsItsTechnicalName() {
        assertEquals("something_new", EventLabels.describe(event("something_new")))
    }

    @Test
    fun modeAndSourceLabelsAreInPlainVietnamese() {
        assertEquals("Kết hợp", EventLabels.modeTitle(SyncMode.HYBRID))
        assertEquals("Chỉ push", EventLabels.modeTitle(SyncMode.PUSH))
        assertEquals("Chỉ định kỳ", EventLabels.modeTitle(SyncMode.PERIODIC))
        assertEquals("Chưa chọn", EventLabels.modeTitle(null))
        assertEquals("Bấm tay", EventLabels.sourceLabel(SyncSource.MANUAL))
        assertEquals("Định kỳ", EventLabels.sourceLabel(SyncSource.PERIODIC))
        assertEquals("Push im lặng", EventLabels.sourceLabel(SyncSource.PUSH))
    }

    @Test
    fun clockUsesTheGivenZoneAndFallsBackToRawTextWhenUnparseable() {
        val vietnam = ZoneId.of("Asia/Ho_Chi_Minh")
        assertEquals("12:12:38", EventLabels.formatUtcAsClock("2026-11-20T05:12:38.399Z", vietnam))
        assertEquals("not-a-time", EventLabels.formatUtcAsClock("not-a-time", vietnam))
        assertNull(EventLabels.formatUtcAsClock(null, vietnam))
        assertEquals("00:00:00", EventLabels.formatClock(0, ZoneId.of("UTC")))
    }

    @Test
    fun delayIsFormattedWithoutDependingOnTheDeviceLocale() {
        assertEquals("+0 ms", EventLabels.formatDelay(0))
        assertEquals("+420 ms", EventLabels.formatDelay(420))
        assertEquals("+1,4 giây", EventLabels.formatDelay(1450))
        assertEquals("+930,0 giây", EventLabels.formatDelay(930_021))
    }
}
