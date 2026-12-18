# Kịch bản demo bằng ảnh chụp (app "Tin tức")

Trên lớp chỉ dùng ảnh chụp trên slide 3, 4 và 5, không phát video. Mỗi demo có ba ảnh: trước, laptop, sau. Ảnh và giờ thật nằm ở `docs/evidence/SEM-56/` (PR app "Tin tức"); các ảnh đã được ghép sẵn trong PPTX.

| Demo | Chế độ | Ảnh 1 | Ảnh 2 (cửa sổ lệnh thật) | Ảnh 3 |
|---|---|---|---|---|
| A, slide 3 | Chỉ định kỳ | Bản 1, đăng ký lịch 20:40:49 | Đăng Bản 2 lúc 20:41:04, không gửi push | Android tự chạy lúc 20:56:01, mở app lúc bật máy bay: Bản 2 |
| B, slide 4 | Chỉ push | Bản 2, thoát app | Đăng Bản 3, đăng 20:57:09, FCM nhận | Nhận 20:57:12, lưu 20:57:13, đủ 4 ô, không chuông |
| C, slide 5 | Kết hợp | Bản 3, thoát app | Đăng Bản 4 với `--skip-push` lúc 20:59:41, server báo skipped | Lưu 21:13:01, nguồn "Định kỳ" |

## Nói thật

- Mỗi demo chỉ một lần chạy, máy đang cắm sạc và USB: minh họa, không phải số đo.
- Không nói độ trễ server tới máy: hai đồng hồ chưa đồng bộ.
- Demo C: Bản 4 đăng sau lượt đầu hơn 1 phút, rồi chờ khoảng 15 phút 6 giây mới có lượt định kỳ tự chạy.
- Chưa có ảnh thanh thông báo trống cho demo B. Lời nói "không có thông báo nào từ app" dựa trên quan sát tại chỗ; cần chụp lại sau khi xóa thông báo cá nhân nếu muốn có ảnh.
- Chế độ máy bay chỉ bật ngay trước khi chụp, không dùng để ép chạy; không ép JobScheduler.
