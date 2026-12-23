package com.thanhtris.seminarie307.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.thanhtris.seminarie307.integration.BulletinItem
import com.thanhtris.seminarie307.integration.BulletinUiState
import com.thanhtris.seminarie307.integration.CorrelationUi
import com.thanhtris.seminarie307.integration.ManualSyncContext
import com.thanhtris.seminarie307.integration.SyncMode

private enum class BulletinTab(val label: String) {
    BULLETIN("Bản tin"),
    LOG("Nhật ký"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BulletinScreen(
    viewState: BulletinViewState,
    onManualSync: (ManualSyncContext) -> Unit,
    onModeSelected: (SyncMode, String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTabName by rememberSaveable { mutableStateOf(BulletinTab.BULLETIN.name) }
    var runFilter by rememberSaveable { mutableStateOf("") }
    var showSetup by rememberSaveable { mutableStateOf(false) }
    val selectedTab = BulletinTab.valueOf(selectedTabName)

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Tin tức") },
                actions = { TextButton(onClick = { showSetup = true }) { Text("Thiết lập") } },
            )
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
        ) {
            StatusSummary(viewState.data)
            PrimaryTabRow(selectedTabIndex = selectedTab.ordinal) {
                BulletinTab.entries.forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTabName = tab.name },
                        text = { Text(tab.label) },
                    )
                }
            }

            when (selectedTab) {
                BulletinTab.BULLETIN -> BulletinContent(
                    data = viewState.data,
                    viewState = viewState,
                    onManualSync = onManualSync,
                    modifier = Modifier.weight(1f),
                )

                BulletinTab.LOG -> LogContent(
                    state = viewState.data,
                    filter = runFilter,
                    onFilterChange = { runFilter = it },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    if (showSetup) {
        SetupDialog(
            data = viewState.data,
            onModeSelected = onModeSelected,
            onDismiss = { showSetup = false },
        )
    }
}

/** Three numbers only: what is stored, how updates arrive, and when it last changed. */
@Composable
private fun StatusSummary(state: BulletinUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StatBlock(
            value = state.cachedVersion?.let { "v$it" } ?: "—",
            label = "Bản trên máy",
            modifier = Modifier.weight(1f),
        )
        StatBlock(
            value = EventLabels.modeTitle(state.mode),
            label = "Cách nhận",
            modifier = Modifier.weight(1f),
        )
        StatBlock(
            value = EventLabels.formatUtcAsClock(state.lastSyncAtUtc) ?: "—",
            label = "Cập nhật lúc",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun StatBlock(value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

/** For the person running the demo; kept out of the main screen so the audience sees only results. */
@Composable
private fun SetupDialog(
    data: BulletinUiState,
    onModeSelected: (SyncMode, String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var runId by rememberSaveable(data.activeRunId) { mutableStateOf(data.activeRunId.orEmpty()) }
    var deviceAlias by rememberSaveable(data.deviceAlias) { mutableStateOf(data.deviceAlias.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thiết lập (người chạy demo)") },
        text = {
            // Scrolls so the three mode buttons stay reachable in landscape.
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = runId,
                    onValueChange = { runId = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Mã lượt (Run ID)") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = deviceAlias,
                    onValueChange = { deviceAlias = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Tên thiết bị (Device alias)") },
                    singleLine = true,
                )
                SyncMode.entries.forEach { mode ->
                    val selected = mode == data.mode && runId == data.activeRunId && deviceAlias == data.deviceAlias
                    val enabled = !selected && runId.isNotBlank() && deviceAlias.isNotBlank()
                    val onClick = { onModeSelected(mode, runId, deviceAlias) }
                    val label = EventLabels.modeTitle(mode) + if (selected) " ✓" else ""
                    if (mode == data.mode) {
                        FilledTonalButton(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth()) { Text(label) }
                    } else {
                        OutlinedButton(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth()) { Text(label) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Đóng") } },
    )
}

@Composable
private fun FlowCard(story: SyncStory?) {
    var showDetail by rememberSaveable(story?.key) { mutableStateOf(false) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Lượt đồng bộ gần nhất", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (story == null) {
                Text(
                    "Chưa có lượt nào.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                return@Column
            }
            Text(
                "${EventLabels.sourceLabel(story.source)} · ${EventLabels.formatClock(story.startedAtMillis)}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            StepRow(story)
            ResultLine(story)
            Text(
                if (showDetail) "Ẩn chi tiết" else "Xem chi tiết",
                modifier = Modifier.clickable { showDetail = !showDetail },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            if (showDetail) story.steps.forEach { StepDetail(it) }
        }
    }
}

@Composable
private fun StepRow(story: SyncStory) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        story.steps.forEach { step ->
            val event = step.event
            val lit = event != null
            val isFailure = event != null &&
                (event.outcome == "failure" || event.eventType == "sync_failed" || event.eventType == "trigger_rejected")
            // Stage 4 only counts as "saved" when data really changed; unchanged/stale stay neutral.
            val neutralOutcome = event != null && (event.eventType == "snapshot_unchanged" || event.eventType == "snapshot_stale")
            val title = when (event?.eventType) {
                "snapshot_unchanged" -> "Không đổi"
                "snapshot_stale" -> "Bỏ qua"
                else -> step.step.title
            }
            val hint = when (event?.eventType) {
                "snapshot_unchanged" -> "giữ nguyên"
                "snapshot_stale" -> "bản cũ hơn"
                else -> step.step.hint
            }
            val container = when {
                isFailure -> MaterialTheme.colorScheme.errorContainer
                neutralOutcome -> MaterialTheme.colorScheme.surface
                lit -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            }
            val content = when {
                neutralOutcome -> MaterialTheme.colorScheme.onSurfaceVariant
                lit -> MaterialTheme.colorScheme.onPrimaryContainer
                else -> MaterialTheme.colorScheme.outline
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
                Card(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = container),
                    border = if (neutralOutcome) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(step.step.circled, style = MaterialTheme.typography.titleMedium, color = content)
                        Text(
                            title,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            color = content,
                        )
                        Text(hint, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, color = content)
                        if (event != null) {
                            Text(
                                EventLabels.formatClock(event.occurredAtEpochMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = content,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepDetail(step: StoryStep) {
    val event = step.event
    val text = when {
        event != null -> {
            val delay = step.delayFromPreviousMs?.let { " (${EventLabels.formatDelay(it)})" }.orEmpty()
            "${step.step.circled} ${EventLabels.describe(event)}$delay"
        }
        step.note != null -> "${step.step.circled} ${step.note}"
        else -> "${step.step.circled} chưa xảy ra"
    }
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = if (event != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
    )
}

@Composable
private fun ResultLine(story: SyncStory) {
    val color = when (story.result) {
        StoryResult.SAVED_NEW -> MaterialTheme.colorScheme.primary
        StoryResult.FAILED, StoryResult.REJECTED -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Text(
        "Kết quả: ${story.resultText}",
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold,
        color = color,
    )
}

@Composable
private fun BulletinContent(
    data: BulletinUiState,
    viewState: BulletinViewState,
    onManualSync: (ManualSyncContext) -> Unit,
    modifier: Modifier = Modifier,
) {
    val latest = latestSync(buildSyncStories(data.timeline))
    var showAll by rememberSaveable { mutableStateOf(false) }
    val visibleItems = if (showAll) data.snapshot else data.snapshot.take(VISIBLE_BULLETINS)
    val hiddenCount = data.snapshot.size - VISIBLE_BULLETINS
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { FlowCard(latest) }

        // The button sits right under the card it feeds, so nobody has to scroll to find it.
        item {
            val context = data.manualContextOrNull()
            val canEnqueue = data.canEnqueueManual && !viewState.isEnqueueing
            Button(
                onClick = { context?.let(onManualSync) },
                enabled = canEnqueue,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (viewState.isEnqueueing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.size(8.dp))
                }
                Text(if (viewState.isEnqueueing) "Đang xếp lịch…" else "Đồng bộ thủ công")
            }
        }

        if (!data.canEnqueueManual) {
            item {
                Text(
                    text = "Bấm Thiết lập ở góc trên để bắt đầu.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        viewState.manualFeedback?.let { message ->
            item {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        if (data.snapshot.isEmpty()) {
            item { EmptyCard(title = "Chưa có bản tin trong cache", description = "Sẽ hiện sau lượt đồng bộ đầu tiên.") }
        } else {
            items(visibleItems, key = BulletinItem::id) { item ->
                BulletinCard(item)
            }
            if (hiddenCount > 0) {
                item {
                    TextButton(onClick = { showAll = !showAll }) {
                        Text(if (showAll) "Thu gọn" else "Xem thêm $hiddenCount tin cũ")
                    }
                }
            }
        }
    }
}

private const val VISIBLE_BULLETINS = 2

@Composable
private fun EmptyCard(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun BulletinCard(item: BulletinItem) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(item.body, style = MaterialTheme.typography.bodyLarge)
            Text("Phiên bản v${item.version}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun LogContent(
    state: BulletinUiState,
    filter: String,
    onFilterChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val stories = buildSyncStories(filterTimeline(state.timeline, filter))
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = filter,
            onValueChange = onFilterChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            label = { Text("Lọc theo mã lượt (run_id)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None),
        )

        if (stories.isEmpty()) {
            EmptyCard(
                title = if (filter.isBlank()) "Chưa có lượt nào" else "Không có lượt nào cho mã này",
                description = if (filter.isBlank()) "Mỗi lượt đồng bộ sẽ hiện ở đây." else "Kiểm tra mã hoặc xóa bộ lọc.",
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(stories, key = SyncStory::key) { story ->
                    StoryCard(story)
                }
            }
        }
    }
}

@Composable
private fun StoryCard(story: SyncStory) {
    var expanded by rememberSaveable(story.key) { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = EventLabels.sourceLabel(story.source),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    EventLabels.formatClock(story.startedAtMillis),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(story.resultText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)

            if (expanded) {
                Text("run_id: ${story.runId ?: "—"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalDivider(Modifier.padding(vertical = 4.dp))
                if (story.isSync) story.steps.forEach { StepDetail(it) }
                HorizontalDivider(Modifier.padding(vertical = 4.dp))
                story.events.forEach { event ->
                    Text(event.eventType, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text(event.occurredAtUtc, style = MaterialTheme.typography.bodySmall)
                    val details = listOfNotNull(event.version?.let { "v$it" }, event.outcome, event.reason).joinToString(" · ")
                    if (details.isNotEmpty()) Text(details, style = MaterialTheme.typography.bodySmall)
                    CorrelationDetails(event.correlation)
                }
            }
        }
    }
}

@Composable
private fun CorrelationDetails(correlation: CorrelationUi?) {
    if (correlation == null || !correlation.hasAnyId()) return
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        correlation.requestId?.let { Text("request_id: $it", style = MaterialTheme.typography.bodySmall) }
        correlation.workId?.let { Text("work_id: $it", style = MaterialTheme.typography.bodySmall) }
        correlation.messageId?.let { Text("message_id: $it", style = MaterialTheme.typography.bodySmall) }
    }
}

private fun CorrelationUi?.hasAnyId(): Boolean =
    this != null && listOf(requestId, workId, messageId).any { !it.isNullOrBlank() }
