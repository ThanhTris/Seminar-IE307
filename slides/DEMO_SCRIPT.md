# Kịch bản demo bằng ảnh chụp (app "Tin tức")

Trên lớp chỉ dùng ảnh chụp trên slide 3, 4 và 5, không phát video. Mỗi demo có ba ảnh: trước, laptop, sau. Ảnh và giờ thật nằm ở `docs/evidence/SEM-56/` (PR app "Tin tức"); các ảnh đã được ghép sẵn trong PPTX.

| Demo | Chế độ | Ảnh 1 | Ảnh 2 (cửa sổ lệnh thật) | Ảnh 3 |
|---|---|---|---|---|
| A, slide 3 | Chỉ định kỳ | Bản 1, đăng ký lịch 20:12:00 | Đăng Bản 2 lúc 20:12:49, không gửi push | Android tự chạy lúc 20:27:26, mở app lúc bật máy bay: Bản 2 |
| B, slide 4 | Chỉ push | Bản 2, thoát app | Đăng Bản 3, FCM nhận 20:28:55 | Nhận và lưu 20:29:12, đủ 4 ô, không chuông |
| C, slide 5 | Kết hợp | Bản 3, thoát app | Đăng Bản 4 với `--skip-push` lúc 20:30:20, server báo skipped | Lưu 20:30:36, nguồn "Định kỳ" |

## Nói thật

- Mỗi demo chỉ một lần chạy, máy đang cắm sạc và USB: minh họa, không phải số đo.
- Không nói độ trễ server tới máy: hai đồng hồ chưa đồng bộ.
- Demo C: lượt định kỳ đầu chạy 29 giây sau khi đăng ký nên Bản 4 về sau khoảng 16 giây. Ảnh chỉ chứng minh không có tín hiệu mà Bản 4 vẫn vào máy nhờ lịch định kỳ.
- Chưa có ảnh thanh thông báo trống cho demo B. Lời nói "không có thông báo nào từ app" dựa trên quan sát tại chỗ; cần chụp lại sau khi xóa thông báo cá nhân nếu muốn có ảnh.
- Chế độ máy bay chỉ bật ngay trước khi chụp, không dùng để ép chạy; không ép JobScheduler.
