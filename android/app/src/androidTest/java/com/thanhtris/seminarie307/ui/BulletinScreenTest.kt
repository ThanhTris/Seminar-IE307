package com.thanhtris.seminarie307.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.thanhtris.seminarie307.integration.BulletinItem
import com.thanhtris.seminarie307.integration.BulletinUiGateway
import com.thanhtris.seminarie307.integration.BulletinUiState
import com.thanhtris.seminarie307.integration.CorrelationUi
import com.thanhtris.seminarie307.integration.ManualEnqueueResult
import com.thanhtris.seminarie307.integration.ManualSyncContext
import com.thanhtris.seminarie307.integration.SyncMode
import com.thanhtris.seminarie307.integration.SyncSource
import com.thanhtris.seminarie307.integration.TimelineEvent
import com.thanhtris.seminarie307.ui.theme.SeminarTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BulletinScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    /** The bulletin tab is one scrolling list; bring a row into view before asserting on it. */
    private fun scrollToText(text: String) {
        composeRule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(text))
    }

    @Test
    fun emptyScaffoldShowsBothTabsAndKeepsManualDisabled() {
        var enqueueCount = 0
        composeRule.setContent {
            SeminarTheme {
                BulletinScreen(viewState = BulletinViewState(), onManualSync = { enqueueCount++ }, onModeSelected = { _, _, _ -> })
            }
        }

        composeRule.onNodeWithText("Bản tin").assertIsDisplayed()
        composeRule.onNodeWithText("Nhật ký").assertIsDisplayed()
        composeRule.onNodeWithText("Bản tin trên máy").assertIsDisplayed()
        composeRule.onNodeWithText("Chưa chọn").assertIsDisplayed()
        scrollToText("Chưa có bản tin trong cache")
        composeRule.onNodeWithText("Chưa có bản tin trong cache").assertIsDisplayed()
        scrollToText("Đồng bộ thủ công")
        composeRule.onNodeWithText("Đồng bộ thủ công").assertIsNotEnabled()
        scrollToText("Bấm Thiết lập ở góc trên để bắt đầu.")
        // Setup lives in a dialog opened from the top bar, not on the main screen.
        composeRule.onNodeWithText("Mã lượt (Run ID)").assertDoesNotExist()
        composeRule.onNodeWithText("Thiết lập").performClick()
        composeRule.onNodeWithText("Mã lượt (Run ID)").assertIsDisplayed()
        assertEquals(0, enqueueCount)
    }

    @Test
    fun manualUsesActiveRunContextAndAcceptedMessageDoesNotClaimApplied() {
        val expectedContext = ManualSyncContext(runId = "run-live-7", mode = SyncMode.HYBRID, deviceAlias = "emulator-test-1")
        val gateway = RecordingGateway(sampleState(activeRunId = expectedContext.runId))
        val viewModel = BulletinViewModel(gateway)
        composeRule.setContent {
            SeminarTheme {
                val viewState by viewModel.state.collectAsState()
                BulletinScreen(viewState = viewState, onManualSync = viewModel::enqueueManual, onModeSelected = viewModel::configureMode)
            }
        }

        scrollToText("Đồng bộ thủ công")
        composeRule.onNodeWithText("Đồng bộ thủ công").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) { gateway.enqueueCount == 1 }
        assertEquals(expectedContext, gateway.receivedContext)
        assertEquals(1, gateway.enqueueCount)
        scrollToText("Đã gửi yêu cầu; kết quả hiện ở thẻ phía trên.")
        composeRule.onNodeWithText("Đã gửi yêu cầu; kết quả hiện ở thẻ phía trên.").assertIsDisplayed()
        composeRule.onNodeWithText("Bản tin trên máy").assertIsDisplayed()
        composeRule.onNodeWithText("v41").assertIsDisplayed()
    }

    @Test
    fun flowCardShowsOnlyStepsThatHappenedAndNeverClaimsSavedEarly() {
        composeRule.setContent {
            SeminarTheme {
                BulletinScreen(
                    viewState = BulletinViewState(data = sampleState(activeRunId = "run-live-7").copy(timeline = pendingChain())),
                    onManualSync = {},
                    onModeSelected = { _, _, _ -> },
                )
            }
        }

        scrollToText("Lượt đồng bộ gần nhất")
        composeRule.onNodeWithText("Lượt đồng bộ gần nhất").assertIsDisplayed()
        scrollToText("Kết quả: Chưa lưu vào máy (đang chờ)")
        composeRule.onNodeWithText("Kết quả: Chưa lưu vào máy (đang chờ)").assertIsDisplayed()
    }

    @Test
    fun flowCardNamesTheSavedVersionWhenTheChainCompletes() {
        composeRule.setContent {
            SeminarTheme {
                BulletinScreen(
                    viewState = BulletinViewState(data = sampleState(activeRunId = "run-live-7")),
                    onManualSync = {},
                    onModeSelected = { _, _, _ -> },
                )
            }
        }

        scrollToText("Kết quả: Đã lưu bản tin v41 vào máy")
        composeRule.onNodeWithText("Kết quả: Đã lưu bản tin v41 vào máy").assertIsDisplayed()
    }

    @Test
    fun setupDialogShowsFieldsAndModesAndClosesAgain() {
        composeRule.setContent {
            SeminarTheme {
                BulletinScreen(
                    viewState = BulletinViewState(data = sampleState(activeRunId = "run-live-7")),
                    onManualSync = {},
                    onModeSelected = { _, _, _ -> },
                )
            }
        }

        composeRule.onNodeWithText("Mã lượt (Run ID)").assertDoesNotExist()
        composeRule.onNodeWithText("Thiết lập").performClick()
        composeRule.onNodeWithText("Mã lượt (Run ID)").assertIsDisplayed()
        composeRule.onNodeWithText("Chỉ push").assertIsDisplayed()
        composeRule.onNodeWithText("Đóng").performClick()
        composeRule.onNodeWithText("Mã lượt (Run ID)").assertDoesNotExist()
    }

    @Test
    fun logGroupsEventsIntoSyncsAndRunFilterRestoresAfterRecreation() {
        val restorationTester = StateRestorationTester(composeRule)
        val context = ManualSyncContext(runId = "run-live-7", mode = SyncMode.HYBRID, deviceAlias = "emulator-test-1")
        var received: ManualSyncContext? = null
        restorationTester.setContent {
            SeminarTheme {
                BulletinScreen(
                    viewState = BulletinViewState(data = sampleState(activeRunId = context.runId)),
                    onManualSync = { received = it },
                    onModeSelected = { _, _, _ -> },
                )
            }
        }

        composeRule.onNodeWithText("Nhật ký").performClick()
        composeRule.onNodeWithText("Bấm tay").assertIsDisplayed()
        composeRule.onNodeWithText("Push im lặng").assertIsDisplayed()
        composeRule.onNodeWithText("Đã lưu bản tin v41 vào máy").assertIsDisplayed()
        // The run id is a technical detail: hidden until the card is opened.
        composeRule.onNodeWithText("run_id: run-a").assertDoesNotExist()
        composeRule.onNodeWithText("Đã lưu bản tin v41 vào máy").performClick()
        composeRule.onNodeWithText("run_id: run-a").assertIsDisplayed()
        composeRule.onNodeWithText("request_id: request-test").assertIsDisplayed()
        composeRule.onNodeWithText("snapshot_applied").assertIsDisplayed()
        composeRule.onNodeWithText("Lọc theo mã lượt (run_id)").performTextInput(" run-a ")
        composeRule.onNodeWithText("run_id: run-a").assertIsDisplayed()
        composeRule.onNodeWithText("run_id: run-ab").assertDoesNotExist()

        restorationTester.emulateSavedInstanceStateRestore()
        composeRule.onNodeWithText("Nhật ký").assertIsSelected()
        composeRule.onNodeWithText(" run-a ").assertIsDisplayed()

        composeRule.onNodeWithText("Bản tin").performClick()
        scrollToText("Đồng bộ thủ công")
        composeRule.onNodeWithText("Đồng bộ thủ công").performClick()
        assertEquals(context, received)
    }

    @Test
    fun darkThemeAndLargeFontKeepSnapshotScrollable() {
        val state = sampleState(activeRunId = "run-live-7").copy(
            snapshot = (1..12).map { index ->
                BulletinItem("item-$index", "Tin mẫu $index", "Nội dung bản tin $index.", 41)
            },
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = 1.6f)) {
                SeminarTheme(darkTheme = true) {
                    BulletinScreen(viewState = BulletinViewState(data = state), onManualSync = {}, onModeSelected = { _, _, _ -> })
                }
            }
        }

        composeRule.onNodeWithText("Bản tin").assertIsDisplayed()
        // Only the newest bulletins show first; the rest open on request.
        composeRule.onNodeWithText("Tin mẫu 12").assertDoesNotExist()
        scrollToText("Xem thêm 10 tin cũ")
        composeRule.onNodeWithText("Xem thêm 10 tin cũ").performClick()
        scrollToText("Tin mẫu 12")
        composeRule.onNodeWithText("Tin mẫu 12").assertIsDisplayed()
        scrollToText("Đồng bộ thủ công")
        composeRule.onNodeWithText("Đồng bộ thủ công").assertIsDisplayed()
    }

    private fun pendingChain() = listOf(
        TimelineEvent(
            eventId = "p-1",
            source = SyncSource.MANUAL,
            eventType = "work_enqueued",
            occurredAtEpochMillis = 100,
            occurredAtUtc = "2026-10-31T05:00:00Z",
            runId = "run-live-7",
            correlation = CorrelationUi(requestId = "req-pending"),
        ),
        TimelineEvent(
            eventId = "p-2",
            source = SyncSource.MANUAL,
            eventType = "work_started",
            occurredAtEpochMillis = 200,
            occurredAtUtc = "2026-10-31T05:00:01Z",
            runId = "run-live-7",
            correlation = CorrelationUi(requestId = "req-pending"),
        ),
    )

    private fun sampleState(activeRunId: String) = BulletinUiState(
        cachedVersion = 41,
        mode = SyncMode.HYBRID,
        activeRunId = activeRunId,
        deviceAlias = "emulator-test-1",
        lastSyncAtUtc = "2026-10-31T05:00:00Z",
        snapshot = listOf(BulletinItem("item-1", "Tin mẫu", "Fixture cho UI test.", 41)),
        timeline = listOf(
            TimelineEvent(
                eventId = "event-a",
                source = SyncSource.MANUAL,
                eventType = "snapshot_applied",
                occurredAtEpochMillis = 20,
                occurredAtUtc = "2026-10-31T05:00:00Z",
                runId = "run-a",
                version = 41,
                outcome = "applied",
                correlation = CorrelationUi(requestId = "request-test"),
            ),
            TimelineEvent(
                eventId = "event-ab",
                source = SyncSource.PUSH,
                eventType = "push_received",
                occurredAtEpochMillis = 10,
                occurredAtUtc = "2026-10-31T04:59:00Z",
                runId = "run-ab",
            ),
        ),
        manualAvailable = true,
    )

    private class RecordingGateway(initialState: BulletinUiState) : BulletinUiGateway {
        override val state: Flow<BulletinUiState> = flowOf(initialState)
        var enqueueCount: Int = 0
            private set
        var receivedContext: ManualSyncContext? = null
            private set

        override suspend fun enqueueManual(context: ManualSyncContext): ManualEnqueueResult {
            enqueueCount += 1
            receivedContext = context
            return ManualEnqueueResult.Accepted
        }

        override suspend fun configureMode(mode: SyncMode, runId: String, deviceAlias: String) = Unit
    }
}
