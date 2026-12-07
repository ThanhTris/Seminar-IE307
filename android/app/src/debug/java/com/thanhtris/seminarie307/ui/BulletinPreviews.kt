package com.thanhtris.seminarie307.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.thanhtris.seminarie307.integration.BulletinItem
import com.thanhtris.seminarie307.integration.BulletinUiState
import com.thanhtris.seminarie307.integration.CorrelationUi
import com.thanhtris.seminarie307.integration.SyncMode
import com.thanhtris.seminarie307.integration.SyncSource
import com.thanhtris.seminarie307.integration.TimelineEvent
import com.thanhtris.seminarie307.ui.theme.SeminarTheme

private fun previewEvent(
    id: String,
    type: String,
    millis: Long,
    elapsed: Long,
    outcome: String? = null,
    version: Long? = null,
) = TimelineEvent(
    eventId = id,
    source = SyncSource.PUSH,
    eventType = type,
    occurredAtEpochMillis = millis,
    occurredAtUtc = "2026-10-31T05:00:00Z",
    runId = "preview-run-01",
    version = version,
    outcome = outcome,
    correlation = CorrelationUi(requestId = "preview-request-01", messageId = "preview-message-01"),
    elapsedRealtimeMillis = elapsed,
)

private val PreviewState = BulletinUiState(
    cachedVersion = 42,
    mode = SyncMode.HYBRID,
    activeRunId = "preview-run-01",
    deviceAlias = "preview-device",
    lastSyncAtUtc = "2026-10-31T05:00:00Z",
    snapshot = listOf(
        BulletinItem(
            id = "preview-1",
            title = "Bản tin minh họa",
            body = "Fixture này chỉ dùng trong Compose Preview, không xuất hiện khi chạy app.",
            version = 42,
        ),
    ),
    // One full push sync: signal, worker start, server answer, saved. Fixture only.
    timeline = listOf(
        previewEvent("preview-event-1", "work_enqueued", 1_793_426_400_000, 10_000),
        previewEvent("preview-event-2", "work_started", 1_793_426_400_400, 10_400),
        previewEvent("preview-event-3", "snapshot_fetch_completed", 1_793_426_400_900, 10_900, outcome = "success", version = 42),
        previewEvent("preview-event-4", "snapshot_applied", 1_793_426_400_950, 10_950, outcome = "applied", version = 42),
    ),
    manualAvailable = true,
)

@Preview(showBackground = true, name = "Bản tin (fixture)")
@Composable
private fun BulletinPreview() {
    SeminarTheme {
        BulletinScreen(
            viewState = BulletinViewState(data = PreviewState),
            onManualSync = {},
            onModeSelected = { _, _, _ -> },
        )
    }
}

@Preview(showBackground = true, name = "Trạng thái rỗng")
@Composable
private fun EmptyBulletinPreview() {
    SeminarTheme {
        BulletinScreen(
            viewState = BulletinViewState(),
            onManualSync = {},
            onModeSelected = { _, _, _ -> },
        )
    }
}
