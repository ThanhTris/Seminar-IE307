# Kịch bản demo bằng ảnh chụp (app "Tin tức")

Trên lớp chỉ dùng ảnh chụp trên slide 3, 4, 5 và 6, không phát video. Mỗi demo có ba ảnh: trước, laptop, sau. Ảnh và giờ thật nằm ở `docs/evidence/SEM-56/` (PR app "Tin tức"); các ảnh đã được ghép sẵn trong PPTX.

| Demo | Chế độ | Ảnh 1 | Ảnh 2 (cửa sổ lệnh thật) | Ảnh 3 |
|---|---|---|---|---|
| A, slide 3 | Chỉ định kỳ | Bản 1, đăng ký lịch 20:40:49 | Đăng Bản 2 lúc 20:41:04, không gửi push | Android tự chạy lúc 20:56:01, mở app lúc bật máy bay: Bản 2 |
| B, slide 4 | Chỉ push | Bản 2, ô ① "Có tín hiệu" còn xám | Đăng Bản 3 lúc 23:34:47, FCM nhận | Nhận và lưu 23:34:50, ô ① sáng, đủ 4 ô, không chuông |
| C phần 1, slide 5 | Kết hợp | Bản 3, đăng ký 23:35:27 | Đăng Bản 4 và gửi tín hiệu lúc 23:36:52 | Nhận và lưu 23:36:54, nguồn "Push im lặng" |
| C phần 2, slide 6 | Kết hợp | Bản 4 | Đăng Bản 5 với `--skip-push` lúc 23:37:28, server báo skipped | Lưu 23:50:27, nguồn "Định kỳ" |

## Nói thật

- Mỗi demo chỉ một lần chạy, máy đang cắm sạc và USB: minh họa, không phải số đo.
- Không nói độ trễ server tới máy: hai đồng hồ chưa đồng bộ.
- Demo C: Bản 5 đăng sau lượt đầu hơn 2 phút, rồi chờ đến 23:50:27, khoảng 15 phút sau khi đăng ký, mới có lượt định kỳ tự chạy.
- Demo B và C quay trên một lần cài mới (mã lượt sem56-news-b2), khác lần cài của demo A.
- Chưa có ảnh thanh thông báo trống cho demo B. Lời nói "không có thông báo nào từ app" dựa trên quan sát tại chỗ; cần chụp lại sau khi xóa thông báo cá nhân nếu muốn có ảnh.
- Chế độ máy bay chỉ bật ngay trước khi chụp, không dùng để ép chạy; không ép JobScheduler.
