# APP_GUIDE — Đọc màn hình app và nối slide với demo

Nội dung dành cho Tuấn ghép vào deck (SEM-51) và cho người nói demo. Không thay file của người khác: `TRI.md`, `TRANG.md`, `TAM.md`, `VINH.md` vẫn giữ nguyên, bảng ở mục 5 chỉ ra chỗ cần đổi nhãn khi ghép.

Ảnh trong `app/` chụp từ emulator Android 17 (API 37) bằng bản app có giao diện mới, server chạy trên máy với dữ liệu mẫu ("Lịch thi giữa kỳ", "Nộp báo cáo seminar"). **Đây là ảnh minh họa cách đọc màn hình, không phải số liệu đo.** Số liệu thí nghiệm nằm ở `experiments/` và `slides/inputs/VINH.md`.

## 1. Slide "App demo: nhìn vào đâu"

Dùng ảnh [`app/03_luot_dong_bo.png`](app/03_luot_dong_bo.png), đánh số ① đến ④ như bảng dưới. Mỗi ô một câu ngắn.

| Số trên slide | Vùng trên màn hình | Câu trên slide |
|---|---|---|
| ① | Ba ô đầu trang: **Bản tin trên máy**, **Cách nhận**, **Cập nhật lúc** | "Máy đang giữ bản tin nào, nhận cập nhật bằng cách nào, lần cuối lúc nào." |
| ② | Thẻ **Lượt đồng bộ gần nhất**, hàng 4 ô ① Có tín hiệu, ② Được chạy, ③ Hỏi server, ④ Lưu vào máy | "Một lượt đồng bộ đi qua 4 bước. Ô sáng khi bước đó thật sự xảy ra, kèm giờ." |
| ③ | Dòng **Kết quả** | "Chỉ khi bước ④ sáng mới là dữ liệu đã cập nhật." |
| ④ | Tab **Nhật ký** | "Mỗi lượt là một thẻ; bấm để xem mã sự kiện gốc." |

Nút **Thiết lập** (góc trên) là việc của người chạy demo, không cần giải thích với khán giả. Ảnh [`app/01_chua_cau_hinh.png`](app/01_chua_cau_hinh.png) là màn hình trước khi thiết lập (nút đồng bộ bị khóa) và [`app/02_thiet_lap.png`](app/02_thiet_lap.png) là hộp Thiết lập; chỉ để người nói biết chúng nằm ở đâu.

## 2. Lời dẫn 20 giây khi mở màn hình (đặt ngay trước phân đoạn 1 của demo)

> "Đây là app bảng tin. Ba ô trên cùng cho biết máy đang giữ bản tin nào và nhận cập nhật bằng cách nào. Phần giữa là điều chúng ta sẽ theo dõi: mỗi lượt đồng bộ đi qua bốn bước, và ô nào sáng là bước đó đã xảy ra thật. Chỉ bước thứ tư mới có nghĩa là dữ liệu trong máy đã đổi."

## 3. Bốn bước và mã sự kiện gốc

Mã gốc vẫn là thứ được ghi vào log và xuất cho phân tích; app chỉ thêm nhãn tiếng Việt khi hiển thị.

| Bước | Tên trên app (dòng nhỏ) | Sự kiện gốc | Nói gì được, không nói gì |
|---|---|---|---|
| ① | Có tín hiệu (báo tin mới) | `push_received`, `work_enqueued` (bấm tay thì chỉ có `work_enqueued`; định kỳ không có tín hiệu riêng nên ô ① để mờ, bấm "Xem chi tiết" mới thấy ghi chú "theo lịch, không có tín hiệu riêng") | Có tín hiệu **chưa** có nghĩa là đã chạy |
| ② | Được chạy (Android quyết) | `work_started` | Hệ điều hành quyết định lúc này, app chỉ xin |
| ③ | Hỏi server (có gì mới?) | `snapshot_fetch_started`, `snapshot_fetch_completed` (HTTP 200 có bản mới, HTTP 304 không đổi) | Hỏi server xong chưa có nghĩa là đã lưu |
| ④ | Lưu vào máy (đã cập nhật) | `snapshot_applied` (đã lưu), `snapshot_unchanged` (ô đổi thành "Không đổi / giữ nguyên"), `snapshot_stale` (ô đổi thành "Bỏ qua / bản cũ hơn") | Chỉ `snapshot_applied` là dữ liệu đã cập nhật |

Hai ví dụ có sẵn làm ảnh minh họa:
- [`app/03_luot_dong_bo.png`](app/03_luot_dong_bo.png): bấm tay khi server có bản mới, bốn ô sáng, kết quả "Đã lưu bản tin vN vào máy".
- [`app/04_khong_co_tin_moi.png`](app/04_khong_co_tin_moi.png): bấm lại khi server chưa có bản mới, server trả HTTP 304, ô ④ chuyển xám có viền và ghi "Không đổi", kết quả "Không có tin mới". Dùng ảnh này để nói: chạy rồi vẫn chưa chắc có tin mới.
- [`app/05_nhat_ky.png`](app/05_nhat_ky.png): tab Nhật ký, mỗi lượt một thẻ gọn (nguồn, giờ, kết quả); bấm thẻ mới thấy run_id và mã event gốc; có thể lọc theo mã lượt.

Trên màn hình chính, nút **Đồng bộ thủ công** nằm ngay dưới thẻ lượt đồng bộ; chỉ hai bản tin mới nhất hiện ra, các tin cũ mở bằng "Xem thêm".

## 4. Câu nói gộp ba cách nhận cập nhật (dùng được ở slide 2 và slide 5)

| Trên app | Nghĩa | Nguồn trong log |
|---|---|---|
| Định kỳ | App nhờ Android kiểm tra theo chu kỳ tối thiểu 15 phút; Android quyết định lúc chạy | `PERIODIC` |
| Push im lặng | Server gửi tín hiệu không hiện thông báo; app nhận rồi mới hỏi server | `PUSH` |
| Bấm tay | Chỉ để chuẩn bị và kiểm tra, không tính là đồng bộ nền | `MANUAL` |
| Cách nhận: Chỉ định kỳ / Chỉ push / Kết hợp | Bật một trong hai hoặc cả hai tín hiệu | mode `PERIODIC` / `PUSH` / `HYBRID` |

Thông điệp chung của cả bài: **tín hiệu đến ≠ worker chạy ≠ dữ liệu đã lưu**. Ba cách nhận đều đi qua cùng bốn bước và cùng quy tắc kiểm version.

## 5. Bảng nối slide với phần demo

Theo `docs/PRESENTATION_PLAN.md` (9 slide, demo ở slide 6).

| Slide | Nội dung slide | Điểm trên màn hình app | Ghi chú khi ghép |
|---|---|---|---|
| 1 Bài toán bảng tin | Khi app không mở, tin mới đến cache bằng cách nào? | Ô "Bản tin trên máy" (v1 → v2) | Dùng ảnh 03 làm hình nền câu hỏi |
| 2 Hai cách kích hoạt | Định kỳ chủ động hỏi, push báo cần kiểm tra | Ô "Cách nhận" và nhãn nguồn "Định kỳ" / "Push im lặng" ở đầu thẻ lượt | Nhắc: "Bấm tay" là để chuẩn bị, không tính là nền |
| 3 Cơ chế fetch nền | Scheduler, ràng buộc, worker | Lượt "Định kỳ": ô ① để mờ, ô ②③④ sáng ("Xem chi tiết" ghi "theo lịch, không có tín hiệu riêng"); nhật ký có "Đã đăng ký lịch định kỳ (chưa có nghĩa là đã chạy)" | Số liệu playback là pilot ở `experiments/results.csv`; ghi nhãn pilot, một thiết bị, đang sạc USB, đồng hồ chưa kiểm soát |
| 4 Silent push | Server → FCM → callback → công việc | Ô ① "Có tín hiệu" sáng ("Xem chi tiết" ghi "Nhận tín hiệu push im lặng từ server"); ba mốc khác nhau ①②④ | Chưa có Firebase nên chưa có ảnh push thật; dùng lệnh `--validate-only` như `TRANG.md` hướng dẫn |
| 5 Kiến trúc demo | Ba trigger một đường đồng bộ | Cùng một thẻ 4 ô cho cả ba nguồn | Dùng ảnh 03 (bấm tay) và 04 (không đổi) |
| 6 Demo | Phân đoạn trong `slides/DEMO_SCRIPT.md` | Thẻ "Lượt đồng bộ gần nhất" sáng dần; cần chiếu cả "Nhật ký" cho phân đoạn 3 và 4 | Người điều khiển cấu hình ở "Thiết lập" trước khi lên sân khấu |
| 7 Kết quả | Tỷ lệ, độ trễ, ca chưa đo | Không dùng ảnh app | Số từ `VINH.md` và `results.csv`; không dùng ảnh minh họa làm số đo |
| 8 Lập luận | Hai nghiên cứu hỗ trợ giả thuyết | Không dùng ảnh app | Theo `TAM.md` mục 5 |
| 9 Kết luận | Dùng khi nào, hạn chế, cách phục hồi | Dòng "Kết quả" của lượt không đổi | Chốt: "ô ④ sáng mới là dữ liệu đã cập nhật" |

Nhãn cũ trong các file nội dung khác cần đổi khi ghép deck:

| Cũ | Mới |
|---|---|
| Version cache | "Bản tin trên máy" (version cache) |
| Mode | "Cách nhận" (mode) |
| tab Timeline | tab "Nhật ký" |
| Run ID, Device alias | trong hộp "Thiết lập": "Mã lượt (Run ID)", "Tên thiết bị (Device alias)" |

## 6. Thiếu sót còn lại

- **Chưa có deck** (SEM-51 chưa bàn giao). File này chỉ chuẩn bị nội dung.
- **Chưa có file nội dung cho phần Định kỳ của Trung** (slide 2 và 3, 00:45 đến 04:00); bảng mục 5 chỉ nối phần màn hình app.
- **Chưa có ảnh push thật** vì chưa có Firebase; ảnh hiện có chỉ là lượt "Bấm tay".
- Ảnh chụp từ emulator, chưa chụp trên OPPO Find X9.
- `TRI.md`, `TRANG.md` vẫn dùng nhãn cũ (bảng ở mục 5); Tuấn đổi khi ghép.
