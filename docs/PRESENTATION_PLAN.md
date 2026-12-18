# Dàn ý thuyết trình 10 phút — Chủ đề 12

Buổi trình bày 10 phút gồm cả hỏi đáp, một người nói, demo bằng ảnh chụp trong app "Tin tức". Câu chuyện: đọc tin lúc mất mạng mà không bị reo chuông, rồi ba cách đưa tin về máy (tự hẹn giờ, tín hiệu ngầm, kết hợp), mỗi cách đi kèm một demo.

## Phân bổ

| Mốc | Thời lượng | Slide | Thông điệp và bằng chứng |
|---|---:|---|---|
| 0:00–0:50 | 0:50 | 1. Đọc tin lúc mất mạng, không reo chuông | Nêu tình huống và tên chủ đề |
| 0:50–1:40 | 0:50 | 2. Cuốn sổ trong máy và 3 bước cập nhật | Mở app đọc từ sổ; Android chỉ cho xin chạy |
| 1:40–3:00 | 1:20 | 3. Cách 1, tự hẹn giờ đi hỏi + Demo A | Tối thiểu 15 phút, Mendeley 96.792/100.000, OPPO 90 phút |
| 3:00–4:25 | 1:25 | 4. Cách 2, tín hiệu ngầm + Demo B | Bốn bước: đồng ý gửi, nhận, được chạy, lưu |
| 4:25–4:55 | 0:30 | 5. Cách 3, tín hiệu đến bình thường + Demo C phần 1 | Kết hợp: có tín hiệu thì lấy bài ngay |
| 4:55–5:35 | 0:40 | 6. Cách 3, tín hiệu không đến, lịch hẹn giờ lấy bù + Demo C phần 2 | Lưới an toàn; ngủ sâu hay buộc dừng thì cả hai chờ |
| 5:35–6:40 | 1:05 | 7. Ưu và nhược điểm | Bảng 3 cách |
| 6:40–7:30 | 0:50 | 8. Làm app thì chọn cách nào | Ba thẻ ví dụ |
| 7:30–10:00 | 2:30 | Hỏi đáp | Mở slide phụ lục khi cần |

Khung giờ là phân bổ theo bài nói, chưa được bấm giờ khi diễn tập. Lời nói của từng slide ở [SPEAKER_NOTES](../slides/SPEAKER_NOTES.md); cách dùng ảnh demo ở [DEMO_SCRIPT](../slides/DEMO_SCRIPT.md).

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
