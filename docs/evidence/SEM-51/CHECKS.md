# Kiểm chứng và bàn giao SEM-51

Tuấn (`mtuan2491`), 09/12/2026. Nhánh `codex/SEM-51-seminar-deck` từ `main` tại `3a1cce4`. Commit lời dẫn `6c4f978`, commit PPTX/PDF `88c0f32c9533e016835bb0181eae3caf78ba4c19`.

## Đầu ra

- [PPTX chỉnh sửa được](../../../slides/seminar-ie307.pptx) · SHA-256 `88960f226179b49dda193eed11c12d6b148343af8419ea0c7de7a694fa0ddc84`
- [PDF trình chiếu](../../../slides/seminar-ie307.pdf) · SHA-256 `2d29d439caddcdf11cd649d57de7fa7e1dbdccb4d12195227b2c0dc6c6f262f7`
- [Speaker notes, bảng thời lượng và liên kết nguồn](../../../slides/SPEAKER_NOTES.md)

## Kiểm chứng

| Kiểm tra | Mong đợi | Kết quả thực tế | Trạng thái |
| --- | --- | --- | --- |
| Dựng và xuất | Có 9 slide tỷ lệ 16:9, sửa được và có PDF cùng nội dung | Kiểm bản phác HTML bằng Edge headless. Dựng PPTX bằng Artifact Tool, qua kiểm cấu trúc, cỡ slide, font Arial và nhập lại. Mở chính file PPTX trong PowerPoint để xuất PDF 9 trang. Render và kiểm hình ảnh từng trang PDF | Pass |
| Lời dẫn | Có ghi chú và nguồn theo slide | Kiểm XML của 9 slide, cả 9 đều có đối tượng chữ và speaker notes nhúng với lời dẫn, nguồn. Các link tệp tương đối trong bản Markdown trỏ tới tệp có thật | Pass |
| Thời lượng kế hoạch | 15:00 gồm 7 lượt nói, 30 giây chuyển tiếp và 4 phút demo | Đối chiếu từng mốc với [PRESENTATION_PLAN](../../PRESENTATION_PLAN.md). Tổng 14:30 nội dung, 6 lần chuyển × 5 giây. Demo nằm trong 07:00–11:00 và gồm 5 giây bàn giao cuối | Pass cho kế hoạch |
| Số liệu | Phân biệt pilot và main, có thể truy lại run | Đếm 23 dòng pilot trong [CSV](../../../experiments/results.csv), 10 VALID và 13 INVALID, 0 eligible. Đối chiếu 33 lượt main theo kế hoạch trong [SUMMARY](../../../experiments/SUMMARY.md). Dựng 5 mốc E01 từ thời điểm Android của [run-03](../../../experiments/pilots/run-sem42-oppo-e01-03/events.jsonl), HTTP 200 ở chu kỳ đầu và 304 ở bốn chu kỳ sau | Pass |
| Nhãn demo | Có nhãn đúng cho từng loại bằng chứng | Ảnh bìa ghi **Bấm tay**. Slide 6 ghi **LIVE nếu sẵn sàng** cho bước chuẩn bị, **CONTRACT** cho `--validate-only`, **PLAYBACK** cho log E01/E06. Kiểm E06 pilot `aa16ca` có `push_send_skipped` phía server và Android áp dụng v22 từ PERIODIC. [Kịch bản](../../../slides/DEMO_SCRIPT.md) · [Log E06](../../../experiments/pilots/run-sem41-pilot-e06-1-20261116-aa16ca/events.jsonl) | Pass cho nội dung |
| Chạy thử trên thiết bị | Có kết quả demo thiết bị và hai lượt diễn tập bấm giờ | SEM-51 kiểm deck và tài liệu bàn giao. Chưa chạy demo hoặc xác minh thời gian nói thực tế trong SEM-51. [SEM-54](../../../tasks/backlog/SEM-54.md) | Not run |

## Giới hạn và bàn giao

- Phần Định kỳ được tổng hợp từ [tài liệu PERIODIC](../../PERIODIC.md) và kế hoạch trình bày. Trung cần duyệt lời dẫn cho slide 2–3 trong lần diễn tập.
- E02 đầu cuối còn thiếu Firebase. Dùng phương án kiểm hợp đồng và phát lại log pilot có sẵn. Video dự phòng từ SEM-53 chưa bàn giao và phần chạy demo thực tế để SEM-54 kiểm. [PR SEM-53 #34](https://github.com/ThanhTris/Seminar-IE307/pull/34)
- Tham chiếu báo cáo theo [Draft PR SEM-50 #38](https://github.com/ThanhTris/Seminar-IE307/pull/38). Bộ slide, PDF và ghi chú đã có để SEM-54 dùng diễn tập và SEM-55 chuẩn bị đóng gói.

## Cập nhật 17/12/2026: rút còn 10 phút

Trí (`ThanhTris`). Buổi trình bày là 10 phút gồm hỏi đáp, một người nói, demo bằng video. Mục này thay cho đầu ra và các dòng thời lượng, demo ở trên; phần trên giữ làm lịch sử.

- PPTX: SHA-256 `da3e88f2…e148`
- PDF: SHA-256 `d88d5738…ef2b`
- Video demo (ngoài Git): `sem53-demo-10min.mp4`, SHA-256 `709f88c2ef739fe6aea0489bd8c23bbb5e498dc3cce0bac2d0c76bf898c7b131`

| Kiểm tra | Kết quả thực tế | Trạng thái |
| --- | --- | --- |
| Dựng và xuất | Sửa PPTX cũ bằng script python-pptx (không đưa vào repo), xuất PDF bằng PowerPoint. 8 trang gồm 7 slide và 1 phụ lục. Đã xem hình từng trang | Pass |
| Số liệu mới | Mốc OPPO 17/12 (14:02:54.152 → 14:02:54.245; đăng ký 14:05, chạy 14:20) lấy từ `docs/evidence/SEM-53/OPPO_2026-12-17.md` trong PR #42. Mỗi chế độ một lượt, máy đang sạc | Pass cho nội dung |
| Video | 88 giây, H.264, đã xem tờ khung hình | Pass |
| Thời lượng | Phân bổ 8:00 cho 7 slide. Ước tính từ độ dài lời dẫn và video | Ước tính, chưa bấm giờ |
| Diễn tập | Chưa chạy. [SEM-54](../../../tasks/backlog/SEM-54.md) | Not run |

## Cập nhật 18/12/2026 (bài nói mới, app "Tin tức")

Trí (`ThanhTris`). Bài nói mới của Trí thay cho dàn 17/12: kể chuyện đọc tin lúc mất mạng không chuông, ba cách và ba demo A/B/C bằng ảnh chụp. Deck dựng lại 8 slide và 1 phụ lục; mục này thay các mục trước về đầu ra, thời lượng và demo.

- PPTX: SHA-256 `da3e88f2…e148`
- PDF: SHA-256 `d88d5738…ef2b`
- Ảnh và giờ demo: `docs/evidence/SEM-56/` trong PR app "Tin tức" (ảnh cũng được nhúng sẵn trong PPTX).

| Kiểm tra | Kết quả thực tế | Trạng thái |
| --- | --- | --- |
| Dựng và xuất | Dựng lại bằng script python-pptx (không đưa vào repo), xuất PDF bằng PowerPoint, 9 trang (8 slide và 1 phụ lục, Cách 3 tách hai slide: tín hiệu đến và tín hiệu không đến, chữ trên slide viết cho người không rành IT), đã xem hình từng trang | Pass |
| Demo | Ba demo (C có hai phần: có tín hiệu rồi mất tín hiệu), mỗi phần ba ảnh, lấy từ OPPO Find X9 ngày 18/12/2026; giờ khớp `timeline_events` của app. Mỗi demo một lần chạy, máy đang cắm sạc | Pass, giới hạn nêu trong `slides/DEMO_SCRIPT.md` |
| Giới hạn | Mỗi demo một lần chạy, máy đang cắm sạc; chưa có ảnh thanh thông báo trống của demo B (thanh thông báo chứa tin nhắn cá nhân) | Đã nêu trên slide, notes và phụ lục |
| Số đo | Slide chỉ dùng số đã có: 23 pilot (10 hợp lệ), main 0/33, E02 chưa chạy, độ trễ N/A, kiểm thử 52/7/22 (UI 7/7 chạy lại trên OPPO ngày 18/12 sau khi đổi tên app; unit 52 và server 22 chưa chạy lại) | Pass |
| Thời lượng | Phân bổ 7:30 theo bài nói của Trí | Ước tính, chưa bấm giờ |
| Diễn tập | Chưa chạy. [SEM-54](../../../tasks/backlog/SEM-54.md) | Not run |
