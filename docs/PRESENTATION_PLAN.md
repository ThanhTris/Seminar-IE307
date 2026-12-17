# Dàn ý thuyết trình 10 phút — Chủ đề 12

Buổi trình bày 10 phút gồm cả hỏi đáp, một người nói, demo bằng video. Mục tiêu: người nghe hiểu trigger → hệ điều hành → worker → dữ liệu, rồi thấy bằng chứng và giới hạn.

## Phân bổ

| Mốc | Thời lượng | Slide | Thông điệp và bằng chứng |
|---|---:|---|---|
| 00:00–00:40 | 0:40 | 1. Bài toán bảng tin | Khi app ở nền, bản tin mới đến máy thế nào? |
| 00:40–02:00 | 1:20 | 2. Đưa tin về máy: có hai cách | Định kỳ và push dùng chung worker, ETag/304, Room |
| 02:00–03:10 | 1:10 | 3. Cách 1, tự đi hỏi: không đúng giờ | Timeline E01 trên OPPO |
| 03:10–04:20 | 1:10 | 4. Cách 2, được báo: qua bốn mốc mới tới | Gửi, nhận, chạy, lưu |
| 04:20–06:05 | 1:45 | 5. App thử ba cách trên điện thoại thật | Video OPPO ngày 17/12, [kịch bản](../slides/DEMO_SCRIPT.md) |
| 06:05–07:20 | 1:15 | 6. App chạy được. Đo được tới đâu? | 10/23 pilot hợp lệ, 0/33 main, kiểm thử triển khai |
| 07:20–08:00 | 0:40 | 7. Vậy chọn cách nào để đưa tin về? | Chọn theo độ mới cần thiết |
| 08:00–10:00 | 2:00 | Hỏi đáp | Mở slide phụ lục khi cần |

Khung giờ là phân bổ dự kiến, chưa được bấm giờ khi diễn tập. Lời nói của từng slide ở [SPEAKER_NOTES](../slides/SPEAKER_NOTES.md).

## Những điều phải nhìn thấy trong evidence

- Version trước/sau; mode; device alias; run_id; UTC thời điểm và event type.
- Có snapshot_applied trước khi UI mở lại; không có foreground auto-refresh trong ca này.
- Ghi rõ live hay phát lại, thiết bị nào, điều kiện nào.
- Không lộ token, service-account key hoặc định danh thiết bị cá nhân.

## Câu hỏi người thuyết trình phải trả lời

- Đặt chu kỳ 15 phút có bảo đảm chạy đúng từng mốc không?
- Silent push khác một thông báo bị tắt tiếng ở chỗ nào?
- Vì sao FCM đã trả về message ID mà cache vẫn cũ?
- Callback nhận push có thể làm việc dài tùy ý không?
- Đóng app, vuốt recent và force-stop có cùng ý nghĩa không?
- Nếu tín hiệu trùng hoặc version cũ đến muộn thì xử lý thế nào?
- Hybrid có vượt qua Doze/force-stop không, hay chỉ thêm cơ hội cập nhật khi được phép?
- Kết quả trên OPPO có đủ đại diện cho Android nói chung không?
- Số request giảm có chứng minh pin giảm không?
- Demo đang dùng nhánh API FCM nào, vì sao không dùng EAP?

## Bộ tài liệu cuối

SEM-50 (Tuấn) bàn giao báo cáo LaTeX/PDF, CLAIMS và bibliography; SEM-51 (Tuấn) bàn giao PPTX/PDF/notes. SEM-52 (Trung) giao APK/runbook; SEM-53 (Trí) tái lập và video demo trên Drive; SEM-54 (Tuấn) ghi diễn tập; SEM-55 (Tuấn) chốt manifest và file ZIP nộp. Yêu cầu nộp của giảng viên ở [SUBMISSION_REQUIREMENTS.md](SUBMISSION_REQUIREMENTS.md). Mỗi task chỉ một người thực hiện. Phụ lục dành cho sơ đồ chi tiết, metadata, payload đã loại token và tài liệu API mới; không nhồi vào phần nói chính.
