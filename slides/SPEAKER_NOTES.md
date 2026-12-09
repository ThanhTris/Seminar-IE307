# Lời dẫn Seminar IE307

Chủ đề 12 về tìm nạp nền và thông báo đẩy im lặng trên Android. Chín slide chạy trong 15 phút, gồm 14:30 nội dung và 0:30 chuyển người. Sáu lần chuyển người nằm trong 5 giây cuối của các slide 1, 3, 4, 5, 6 và 7. Thời lượng dưới đây là kế hoạch cho SEM-54 bấm giờ. [Dàn ý 15 phút](../docs/PRESENTATION_PLAN.md)

| Slide | Khung giờ | Người nói | Nội dung | Chuyển người |
| --- | --- | --- | --- | --- |
| 1 | 00:00–00:45 | Trí | 0:40 | 0:05 |
| 2 | 00:45–02:00 | Trung | 1:15 | 0:00 |
| 3 | 02:00–04:00 | Trung | 1:55 | 0:05 |
| 4 | 04:00–06:00 | Trang | 1:55 | 0:05 |
| 5 | 06:00–07:00 | Tâm | 0:55 | 0:05 |
| 6 | 07:00–11:00 | Trang, Trí thao tác | 3:55 | 0:05 |
| 7 | 11:00–12:45 | Vinh | 1:40 | 0:05 |
| 8 | 12:45–14:00 | Tuấn | 1:15 | 0:00 |
| 9 | 14:00–15:00 | Tuấn | 1:00 | 0:00 |

## 1. Tìm nạp nền và push im lặng

- Mở bằng câu hỏi: “Khi app đang ở nền, làm sao bản tin mới tới được máy?” Giải thích ô Bản tin trên máy cho biết phiên bản mà người dùng có thể đọc ngay từ máy.
- Chỉ nhanh ảnh emulator. Đây là lượt Bấm tay minh họa giao diện và trạng thái lưu. Để ngỏ câu hỏi về cơ chế chạy nền cho Trung.
- 00:40–00:45 chuyển sang Trung.

Nguồn: [Lời dẫn của Trí](inputs/TRI.md), [hướng dẫn giao diện và ảnh](inputs/APP_GUIDE.md).

## 2. Hai cách kích hoạt cập nhật

- Định kỳ chủ động hỏi máy chủ khi Android cho chạy công việc. Push data-only báo cho app khi server có thay đổi. Cả hai đi qua cùng worker và cache.
- Phân biệt Bấm tay là thao tác vận hành. Trong Thiết lập, Chỉ định kỳ/Chỉ push/Kết hợp là cấu hình. Nguồn thực tế của mỗi lượt xuất hiện trong Nhật ký.
- Với Kết hợp, một lịch định kỳ tạo thêm cơ hội hỏi server nếu tín hiệu không đến.

Nguồn: [Cơ chế định kỳ](../docs/mechanisms/PERIODIC_FETCH.md), [hướng dẫn giao diện](inputs/APP_GUIDE.md), [tài liệu push](inputs/TRANG.md). Phần 2–3 tổng hợp từ tài liệu đã bàn giao, đang chờ Trung duyệt lời dẫn.

## 3. Android quyết định lúc worker chạy

- Giải thích WorkManager đăng ký công việc định kỳ tối thiểu 15 phút. Android chọn thời điểm chạy dựa trên điều kiện mạng, pin và Doze. Trong Nhật ký, phân biệt Đã đăng ký lịch với `work_started`.
- Đọc biểu đồ từ đầu cửa sổ 90 phút của OPPO. Mốc xấp xỉ 15,5 phút đi cùng áp dụng v5. Bốn mốc sau trả HTTP 304 và giữ v5. Năm mốc là các request định kỳ đầu tiên, mỗi chu kỳ một request riêng.
- Nêu điều kiện OPPO cắm USB và dùng ADB reverse. Đây là thời gian từ đầu cửa sổ theo Android elapsed. Đồng hồ hai máy chưa được kiểm để suy độ trễ từ server tới Android.
- 03:55–04:00 chuyển sang Trang.

Nguồn: [Periodic](../docs/PERIODIC.md), [manifest OPPO](../experiments/pilots/run-sem42-oppo-e01-03/manifest.json), [log OPPO](../experiments/pilots/run-sem42-oppo-e01-03/events.jsonl), [kiểm chứng SEM-45](../docs/evidence/SEM-45/CHECKS.md).

## 4. Từ tín hiệu FCM đến bản tin trong máy

- Phân biệt data-only với notification. Tín hiệu normal priority mang mã đối chiếu và gợi ý phiên bản. Callback kiểm tín hiệu rồi đưa việc vào hàng đợi. Worker mới lấy dữ liệu từ server.
- Chỉ từng mốc: Firebase chấp nhận yêu cầu gửi, app nhận callback, Android chạy worker, Room áp dụng snapshot. Khi callback chưa xuất hiện thì chưa xác định được thiết bị đã nhận.
- E02 chưa chạy đầu cuối do môi trường chưa có Firebase. Trong demo, dùng kiểm hợp đồng cục bộ để minh họa đầu vào đã lược bí mật.
- 05:55–06:00 chuyển sang Tâm.

Nguồn: [Lời dẫn silent push](inputs/TRANG.md), [tài liệu sender](../docs/setup/FCM_SENDER.md), [SEM-34 CHECKS](../docs/evidence/SEM-34/CHECKS.md).

## 5. Một worker và một cache

- Lần theo sơ đồ từ WorkManager hoặc callback đến worker và HTTP GET. Worker đọc ETag và xử lý HTTP 304 bằng cách giữ dữ liệu hiện tại.
- Nếu snapshot hợp lệ và có phiên bản mới hơn, repository ghi bản tin, metadata và sự kiện áp dụng trong cùng giao dịch Room. Khi phản hồi đến trễ, kiểm phiên bản trong giao dịch giữ cache khỏi bị ghi lùi. Compose đọc từ cache.
- 06:55–07:00 chuyển sang Trang, Trí đứng sẵn ở thiết bị.

Nguồn: [Kiến trúc và lời dẫn của Tâm](inputs/TAM.md), [hợp đồng sync](../docs/SYNC_CORE_API.md).

## 6. Demo trong 4 phút

- 07:00–07:30, **LIVE nếu emulator sẵn sàng**. Trí mở bìa trạng thái, đọc cache version và cấu hình, rồi đưa app về nền. Nếu emulator lỗi, dùng ảnh Bấm tay có nhãn **ẢNH MINH HỌA**. Baseline chỉ để chuẩn bị.
- 07:30–08:30, **CONTRACT**. Với hiện trạng thiếu Firebase, vào thẳng phương án TH5 bằng lệnh `--validate-only` trong runbook. Chỉ kết quả kiểm payload tại máy gửi. Nếu có Firebase, token hợp lệ và điều kiện live đã được xác minh trước giờ, mới chọn nhánh LIVE. Chờ tối đa 30 giây từ lần gửi rồi chuyển TH5 hoặc playback push thật nếu đã bàn giao. Mốc 30 giây chỉ để giữ thời lượng.
- 08:30–09:30, **PLAYBACK E01**. Mở log hoặc timeline OPPO run-03, trỏ lần đầu áp dụng v5 và các lần giữ cache sau đó. Màn hình slide 3 là dự phòng nếu cửa sổ log chưa mở.
- 09:30–10:30, **PLAYBACK E06**. Đối chiếu log server `push_send_skipped` và bằng chứng periodic áp dụng target trong pilot E06. Khi chỉ chiếu file SEM-40, ghi rõ đoạn log đó ở phía server. Đối chiếu riêng phía Android bằng run `aa16ca` trên pilot SEM-41. Doze là ví dụ chính sách nếu cần thay đoạn phát lại.
- 10:30–10:55, nối ba mốc nhận tín hiệu, chạy worker và áp dụng bản tin. Trí mở lại slide. 10:55–11:00 chuyển sang Vinh. Việc chạy thật và bấm giờ thuộc SEM-54.

Nguồn: [Kịch bản Trang](DEMO_SCRIPT.md), [tín hiệu Trí](inputs/TRI.md), [kiểm hợp đồng](../docs/setup/FCM_SENDER.md), [evidence server SEM-40](../docs/evidence/SEM-40/FAULT_INJECTION.md), [playback E06 SEM-41](../experiments/pilots/run-sem41-pilot-e06-1-20261116-aa16ca/events.jsonl).

## 7. Kết quả pilot và phạm vi kết luận

- Nguồn SEM-45 có 23 lượt pilot, 10 hợp lệ và hoàn tất theo manifest, 13 không hợp lệ. Nhãn kết quả khai báo gồm 15 SUCCESS, 5 TIMEOUT, 2 FAILURE và 1 UNKNOWN. Trình bày trạng thái hợp lệ trước khi nói về kết quả.
- Main có 0 lượt đủ điều kiện trong 33 lượt theo kế hoạch. Để tỷ lệ hoàn thành và độ trễ main ở N/A. OPPO E01 có 5 chu kỳ trong 90 phút. Hai thiết bị dùng tuyến khác nhau, điều kiện toàn nhóm còn hạn chế.
- E02 thiếu Firebase. Kiểm thử đơn vị, giao diện và server là bằng chứng triển khai, với lần bàn giao lần lượt 52/52, 7/7 và 22/22.
- 12:40–12:45 chuyển sang Tuấn.

Nguồn: [CSV SEM-45](../experiments/results.csv), [kiểm chứng SEM-45](../docs/evidence/SEM-45/CHECKS.md), [kết quả chính và kế hoạch 33 lượt](../experiments/SUMMARY.md), [TEST_GUIDE](../docs/TEST_GUIDE.md).

## 8. Hai nghiên cứu gợi ý cách đọc pilot

- Simon và cộng sự ghi nhận 96.792 trên 100.000 chu kỳ Mendeley đồng bộ rỗng. Điều này gợi ý đếm GET dẫn đến thay đổi cache. Bốn phản hồi 304 trong lượt OPPO là quan sát riêng ở demo.
- González-Pérez và cộng sự khảo sát độ tin cậy của lịch tác vụ trên nhiều thiết bị Android với AlarmManager, wake lock và NTD. Liên hệ với cách nhóm công bố điều kiện thiết bị khi đọc WorkManager, giữ riêng kết quả của từng môi trường.
- Dữ liệu hiện tại chưa đủ để so pin hay độ trễ hai cơ chế. Chuyển sang cách chọn theo nhu cầu.

Nguồn: [Simon và cộng sự](https://doi.org/10.4108/eai.30-6-2017.152756), [González-Pérez và cộng sự](https://doi.org/10.1016/j.pmcj.2022.101550), [lời dẫn SEM-49](inputs/TAM.md), [báo cáo SEM-50, Draft PR #38](https://github.com/ThanhTris/Seminar-IE307/pull/38).

## 9. Chọn cơ chế theo độ mới cần thiết

- Định kỳ phù hợp với dữ liệu chấp nhận chờ. Push phù hợp khi server biết thời điểm có bản mới. Kết hợp thêm một cơ hội kiểm tra khi nền được phép chạy.
- Thiết kế trước cách xác nhận snapshot đã lưu và cách phục hồi khi kết nối gián đoạn. Nếu có điều kiện đo tiếp, ưu tiên Firebase E02 đầu cuối và dữ liệu main với đồng hồ đã kiểm.
- Chốt bằng câu hỏi mở đầu. Bản tin chỉ đổi khi worker áp dụng snapshot vào cache.

Nguồn: [Repo seminar](https://github.com/ThanhTris/Seminar-IE307), [protocol](../experiments/PROTOCOL.md), [báo cáo SEM-50](https://github.com/ThanhTris/Seminar-IE307/pull/38).
