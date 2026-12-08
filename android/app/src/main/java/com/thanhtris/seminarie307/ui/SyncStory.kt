package com.thanhtris.seminarie307.ui

import com.thanhtris.seminarie307.integration.SyncSource
import com.thanhtris.seminarie307.integration.TimelineEvent

enum class StoryResult { SAVED_NEW, UNCHANGED, STALE, FAILED, RETRYING, REJECTED, PENDING, INFO }

/** One of the four stages of a sync; [event] is null when that stage has not happened (yet). */
data class StoryStep(
    val step: FlowStep,
    val event: TimelineEvent?,
    val delayFromPreviousMs: Long?,
    val note: String? = null,
)

/** All timeline events that belong to one logical sync, read as a story with a single outcome. */
data class SyncStory(
    val key: String,
    val source: SyncSource?,
    val runId: String?,
    val startedAtMillis: Long,
    val events: List<TimelineEvent>,
    val steps: List<StoryStep>,
    val result: StoryResult,
    val resultText: String,
) {
    /** False for bookkeeping entries such as "schedule registered", which have no sync stages. */
    val isSync: Boolean get() = steps.any { it.event != null }
}

/**
 * Groups timeline events into syncs, newest first. Events are joined by `request_id`; a push
 * callback has no request id yet, so it joins the sync that carries the same FCM message id.
 * Events that fit neither rule stay as separate one-event entries. Nothing is invented: a stage
 * with no event stays empty and a delay is only shown when both events carry elapsed time.
 */
fun buildSyncStories(events: List<TimelineEvent>): List<SyncStory> {
    val sorted = events.sortedWith(compareBy({ it.occurredAtEpochMillis }, { it.eventId }))
    val groups = LinkedHashMap<String, MutableList<TimelineEvent>>()
    val keyByMessage = HashMap<String, String>()

    fun requestIdOf(event: TimelineEvent) = event.correlation?.requestId?.takeIf { it.isNotBlank() }
    fun messageIdOf(event: TimelineEvent) = event.correlation?.messageId?.takeIf { it.isNotBlank() }

    sorted.forEach { event ->
        val requestId = requestIdOf(event) ?: return@forEach
        val key = "req:$requestId"
        groups.getOrPut(key) { mutableListOf() }.add(event)
        messageIdOf(event)?.let { keyByMessage.putIfAbsent("${event.runId}|$it", key) }
    }
    sorted.forEach { event ->
        if (requestIdOf(event) != null) return@forEach
        val messageId = messageIdOf(event)
        val key = when {
            messageId != null -> keyByMessage["${event.runId}|$messageId"] ?: "msg:${event.runId}|$messageId"
            else -> "event:${event.eventId}"
        }
        groups.getOrPut(key) { mutableListOf() }.add(event)
    }

    return groups.map { (key, members) -> toStory(key, members.sortedWith(compareBy({ it.occurredAtEpochMillis }, { it.eventId }))) }
        .sortedWith(compareByDescending<SyncStory> { it.startedAtMillis }.thenBy { it.key })
}

/** The most recent real sync (not a bookkeeping entry), or null if there is none. */
fun latestSync(stories: List<SyncStory>): SyncStory? = stories.firstOrNull { it.isSync }

private fun toStory(key: String, events: List<TimelineEvent>): SyncStory {
    val source = events.firstNotNullOfOrNull { it.source }
    val rawSteps = FlowStep.entries.map { flowStep ->
        val candidates = events.filter { EventLabels.step(it.eventType) == flowStep }
        val picked = when (flowStep) {
            FlowStep.SIGNAL, FlowStep.WORKER -> candidates.firstOrNull()
            FlowStep.SERVER, FlowStep.SAVED -> candidates.lastOrNull()
        }
        flowStep to picked
    }
    var previousElapsed: Long? = null
    val steps = rawSteps.map { (flowStep, event) ->
        val elapsed = event?.elapsedRealtimeMillis
        val delay = if (elapsed != null && previousElapsed != null) (elapsed - previousElapsed!!).takeIf { it >= 0 } else null
        if (elapsed != null) previousElapsed = elapsed
        val note = if (flowStep == FlowStep.SIGNAL && event == null && source == SyncSource.PERIODIC) "theo lịch, không có tín hiệu riêng" else null
        StoryStep(flowStep, event, delay, note)
    }
    val (result, text) = resultOf(events)
    return SyncStory(
        key = key,
        source = source,
        runId = events.firstNotNullOfOrNull { it.runId },
        startedAtMillis = events.first().occurredAtEpochMillis,
        events = events,
        steps = steps,
        result = result,
        resultText = text,
    )
}

private fun resultOf(events: List<TimelineEvent>): Pair<StoryResult, String> {
    fun last(type: String) = events.lastOrNull { it.eventType == type }
    last("snapshot_applied")?.let { return StoryResult.SAVED_NEW to EventLabels.describe(it) }
    last("snapshot_stale")?.let { return StoryResult.STALE to EventLabels.describe(it) }
    last("snapshot_unchanged")?.let { return StoryResult.UNCHANGED to EventLabels.describe(it) }
    last("sync_failed")?.let { return StoryResult.FAILED to EventLabels.describe(it) }
    last("trigger_rejected")?.let { return StoryResult.REJECTED to EventLabels.describe(it) }
    last("sync_retrying")?.let { return StoryResult.RETRYING to "Đang thử lại sau lỗi tạm thời" }
    if (events.all { EventLabels.step(it.eventType) == null }) {
        return StoryResult.INFO to EventLabels.describe(events.first())
    }
    return StoryResult.PENDING to "Chưa lưu vào máy (đang chờ)"
}
