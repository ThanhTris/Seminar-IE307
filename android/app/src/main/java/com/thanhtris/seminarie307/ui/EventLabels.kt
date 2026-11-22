package com.thanhtris.seminarie307.ui

import com.thanhtris.seminarie307.integration.SyncMode
import com.thanhtris.seminarie307.integration.SyncSource
import com.thanhtris.seminarie307.integration.TimelineEvent
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** The four stages every sync goes through; only the last one means the cache really changed. */
enum class FlowStep(val number: Int, val title: String, val hint: String, val circled: String) {
    SIGNAL(1, "Có tín hiệu", "báo tin mới", "①"),
    WORKER(2, "Được chạy", "Android quyết", "②"),
    SERVER(3, "Hỏi server", "có gì mới?", "③"),
    SAVED(4, "Lưu vào máy", "đã cập nhật", "④"),
}

/**
 * Plain-language labels for what the timeline records. Display only: stored event names and
 * fields are unchanged, so exports and analysis keep using the technical identifiers.
 */
object EventLabels {
    private val clockFormat = DateTimeFormatter.ofPattern("HH:mm:ss")

    fun sourceLabel(source: SyncSource?): String = when (source) {
        SyncSource.MANUAL -> "Bấm tay"
        SyncSource.PERIODIC -> "Định kỳ"
        SyncSource.PUSH -> "Push im lặng"
        null -> "Nguồn chưa rõ"
    }

    /** Short on purpose: shown on a stat block and on the mode buttons. */
    fun modeTitle(mode: SyncMode?): String = when (mode) {
        SyncMode.PERIODIC -> "Chỉ định kỳ"
        SyncMode.PUSH -> "Chỉ push"
        SyncMode.HYBRID -> "Kết hợp"
        null -> "Chưa chọn"
    }

    /** Which of the four stages an event belongs to; null for bookkeeping events (schedule set/cancelled). */
    fun step(eventType: String): FlowStep? = when (eventType) {
        "push_received", "trigger_rejected", "work_enqueued" -> FlowStep.SIGNAL
        "work_started" -> FlowStep.WORKER
        "snapshot_fetch_started", "snapshot_fetch_completed", "sync_retrying", "sync_failed" -> FlowStep.SERVER
        "snapshot_applied", "snapshot_unchanged", "snapshot_stale" -> FlowStep.SAVED
        else -> null
    }

    fun describe(event: TimelineEvent): String = when (event.eventType) {
        "push_received" -> "Nhận tín hiệu push im lặng từ server"
        "trigger_rejected" -> "Từ chối tín hiệu: ${reasonText(event.reason)}"
        "periodic_registered" -> "Đã đăng ký lịch định kỳ (chưa có nghĩa là đã chạy)"
        "periodic_cancelled" -> "Đã hủy lịch định kỳ"
        "work_enqueued" -> "Đã xin Android chạy đồng bộ"
        "work_started" -> "Android cho worker chạy"
        "snapshot_fetch_started" -> "Bắt đầu hỏi server"
        "snapshot_fetch_completed" -> when (event.outcome) {
            "success" -> "Server có bản mới (HTTP 200)"
            "not_modified" -> "Server báo không có gì mới (HTTP 304)"
            "failure" -> "Không lấy được dữ liệu từ server"
            else -> "Server đã trả lời"
        }
        "snapshot_applied" -> event.version?.let { "Đã lưu bản tin v$it vào máy" } ?: "Đã lưu bản tin mới vào máy"
        "snapshot_unchanged" -> "Không có tin mới, bản tin trên máy giữ nguyên"
        "snapshot_stale" -> "Bản nhận được cũ hơn bản đang lưu nên bị bỏ qua"
        "sync_retrying" -> "Lỗi tạm thời, sẽ thử lại"
        "sync_failed" -> "Đồng bộ thất bại: ${reasonText(event.reason)}"
        else -> event.eventType
    }

    fun reasonText(reason: String?): String = when (reason) {
        null, "" -> "không rõ lý do"
        "DUPLICATE_SIGNAL" -> "tín hiệu trùng"
        "RUN_CONFIG_NOT_READY" -> "chưa chọn mã lượt thí nghiệm hoặc tên thiết bị"
        "MODE_DISABLED" -> "chế độ hiện tại không nhận push"
        "RETRY_EXHAUSTED" -> "đã hết số lần thử lại"
        "VERSION_STALE" -> "bản nhận được cũ hơn bản đang lưu"
        "HTTP_ERROR" -> "server trả lỗi"
        "NETWORK_ERROR" -> "lỗi mạng"
        "INVALID_RESPONSE" -> "dữ liệu server không hợp lệ"
        else -> reason
    }

    fun formatClock(epochMillis: Long, zone: ZoneId = ZoneId.systemDefault()): String =
        clockFormat.withZone(zone).format(Instant.ofEpochMilli(epochMillis))

    /** Local clock time for an ISO-8601 UTC string; falls back to the raw text when it cannot be parsed. */
    fun formatUtcAsClock(utc: String?, zone: ZoneId = ZoneId.systemDefault()): String? {
        if (utc == null) return null
        return runCatching { formatClock(Instant.parse(utc).toEpochMilli(), zone) }.getOrDefault(utc)
    }

    /** "+420 ms" or "+1,4 giây"; built by hand so the decimal separator does not depend on the device locale. */
    fun formatDelay(milliseconds: Long): String {
        if (milliseconds < 1000) return "+$milliseconds ms"
        val tenths = milliseconds / 100
        return "+${tenths / 10},${tenths % 10} giây"
    }
}
