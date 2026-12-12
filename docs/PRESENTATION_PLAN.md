# Dàn ý thuyết trình 15 phút — Chủ đề 12

Đây là kế hoạch nội dung, chưa phải bộ slide hoàn chỉnh hoặc kết quả demo. Mục tiêu: người nghe hiểu trigger → hệ điều hành → worker → dữ liệu, rồi thấy bằng chứng và giới hạn.

## Phân bổ chính xác 15 phút

| Mốc | Thời lượng | Nội dung / slide | Thông điệp và bằng chứng |
|---|---:|---|---|
| 00:00–00:45 | 0:45 | 1. Bài toán bảng tin | Khi app không mở, làm sao dữ liệu mới đến cache? |
| 00:45–02:00 | 1:15 | 2. Hai cách kích hoạt | Định kỳ chủ động hỏi server; push báo cần kiểm tra dữ liệu |
| 02:00–04:00 | 2:00 | 3. Cơ chế fetch nền | Scheduler, constraints, worker; một timeline thực của periodic |
| 04:00–06:00 | 2:00 | 4. Cơ chế silent push | Server/FCM/callback/work; phân biệt notification và data-only v1 |
| 06:00–07:00 | 1:00 | 5. Kiến trúc demo | Cùng sync engine, version guard và ba mode; một sơ đồ |
| 07:00–11:00 | 4:00 | 6. Demo | Kiểm payload hoặc gửi FCM khi đã chạy thử E02. Phát lại log periodic và hybrid có nhãn pilot |
| 11:00–12:45 | 1:45 | 7. Kết quả thực nghiệm | 8 pilot hợp lệ trong 20 lần thử SEM-41. E01 có 5 chu kỳ trong 90 phút. Tập chính 0 lượt, OPPO chưa đo |
| 12:45–14:00 | 1:15 | 8. Lập luận và lựa chọn | Hai nghiên cứu hỗ trợ giả thuyết; kết quả nào phù hợp/khác và vì sao |
| 14:00–15:00 | 1:00 | 9. Kết luận | Dùng khi nào, hạn chế nào, cách phục hồi; nguồn và repo ở chân slide |

Nếu giảng viên tính cả hỏi đáp trong 15 phút: dùng biến thể 13 phút trình bày + 2 phút hỏi đáp; rút mỗi phần cơ chế 30 giây, demo 30 giây và kết quả 30 giây. Phương án chính hiện là 15 phút trình bày gồm demo theo xác nhận của người dùng.

## Phân vai trình bày đề xuất

| Phần theo lịch phía trên | Người trình bày |
|---|---|
| Mở bài 00:00–00:45 | Trí |
| Hai cách kích hoạt 00:45–02:00 | Trung |
| Periodic 02:00–04:00 | Trung |
| Silent push 04:00–06:00 | Trang |
| Kiến trúc 06:00–07:00 | Tâm |
| Demo 07:00–11:00 | Trang dẫn toàn bộ; Trí thao tác thiết bị và mở log/video dự phòng |
| Kết quả 11:00–12:45 | Vinh |
| Đối chiếu nghiên cứu 12:45–14:00 | Tuấn |
| Kết luận 14:00–15:00 | Tuấn |

Gộp thành 7 lượt nói liên tục: Trí → Trung → Trang → Tâm → Trang (demo) → Vinh → Tuấn. Chỉ có 6 lần chuyển người; dành 5 giây mỗi lần ngay trong khung thời gian đã chia, tổng 30 giây chuyển tiếp và tối đa 14 phút 30 giây nội dung. Trang dẫn cả periodic/Doze trong demo để không đổi người giữa thao tác. Không thêm thời gian giới thiệu thành viên. Đây là phân vai nói, không thay phân công triển khai trong [TEAM_ASSIGNMENTS](TEAM_ASSIGNMENTS.md).

## Kịch bản demo 4 phút

Trang dẫn, Trí thao tác. Dùng chung [kịch bản theo từng mốc](../slides/DEMO_SCRIPT.md). Trước khi có lượt E02 thật, dùng lệnh kiểm payload và ghi rõ trạng thái silent push. Phần phát lại dùng log E01 và E06 của SEM-41. Khi đã kiểm được luồng FCM, thay phần kiểm payload bằng gửi thật trong cùng khung 60 giây. Chờ tối đa 30 giây trên sân khấu rồi chuyển sang bản ghi đã có. [Bằng chứng từng lượt](../experiments/SUMMARY.md)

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

SEM-50 (Tuấn) bàn giao báo cáo LaTeX/PDF, CLAIMS và bibliography; SEM-51 (Tuấn) bàn giao PPTX/PDF/notes. SEM-52 (Trung) giao APK/runbook; SEM-53 (Trí) tái lập và video demo trên Drive; SEM-54 (Tuấn) ghi diễn tập; SEM-55 (Tuấn) chốt manifest và file ZIP nộp. Yêu cầu nộp của giảng viên ở [SUBMISSION_REQUIREMENTS.md](SUBMISSION_REQUIREMENTS.md). Mỗi task chỉ một người thực hiện. Phụ lục dành cho sơ đồ chi tiết, metadata, payload đã loại token và tài liệu API mới; không nhồi vào 15 phút.
