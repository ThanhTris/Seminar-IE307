# Kịch bản Lời dẫn và Điều phối Demo 4 phút — SEM-47

- **Người thực hiện:** Trang (`rosy179`).
- **Nhiệm vụ:** [SEM-47](../tasks/backlog/SEM-47.md) — Viết phần silent push và lời dẫn demo 4 phút.
- **Ngày cập nhật:** 19/11/2026. Đối chiếu log trên `main` tại `9caaf38`.
- **Khung thời gian:** **Slide 6 (`07:00–11:00`, tổng 240 giây)** theo [PRESENTATION_PLAN.md](../docs/PRESENTATION_PLAN.md).
- **Phân vai cố định:**
  - **Trang (`rosy179`):** Dẫn lời liên tục cả 3 phần (push, periodic, hybrid) để không ngắt quãng buổi nói.
  - **Trí (`ThanhTris`):** Thao tác thiết bị, chạy lệnh CLI và chuyển màn hình log/playback theo nhịp dẫn.

> [!IMPORTANT]
> **Nguyên tắc demo:**
> 1. Chỉ nói câu ở thì hoàn thành (*"đã nhận"*, *"đã áp dụng"*) khi dòng sự kiện hiển thị thật trên màn hình live hoặc trên bản ghi playback.
> 2. **Ngưỡng 30 giây** là quy tắc quản trị thời lượng thuyết trình (timebox 4 phút), **không phải cam kết kỹ thuật (SLA) của FCM**.
> 3. Chọn nhánh trước khi lên sân khấu. Hiện dùng TH5 để minh họa payload. Chỉ dùng nhánh gửi thật sau khi SEM-34 đã quan sát E02 trên bản dùng để demo. Nếu có bản ghi push thật, chuẩn bị đúng run để phát lại. [Trạng thái thực nghiệm](../experiments/SUMMARY.md)

---

## 1. Phân bổ 240 giây và Ngân sách Lời nói

*Tốc độ nói chuẩn: 130–140 từ/phút; để dành khoảng lặng cho thao tác máy và hiển thị log.*

| Phân đoạn | Mốc demo | Mốc toàn bài | Thời lượng | Chế độ | Ngân sách lời nói |
|---|---|---|---:|---|---:|
| **1. Baseline & Background** | `0:00–0:30` | `07:00–07:30` | 30s | **`[LIVE]`** | ~45 từ |
| **2. Push Trigger & Ngưỡng 30s** | `0:30–1:30` | `07:30–08:30` | 60s | **TH5** hiện tại. Khi đã có E02, dùng live hoặc playback | ~85 từ |
| **3. Periodic Tự nhiên** | `1:30–2:30` | `08:30–09:30` | 60s | **`[PLAYBACK — Pilot E01]`** | ~85 từ |
| **4. Hybrid bỏ gửi push** | `2:30–3:30` | `09:30–10:30` | 60s | **`[PLAYBACK — Pilot E06]`** | ~85 từ |
| **5. Kết nối & Chuyển vai** | `3:30–4:00` | `10:30–11:00` | 30s | **`[TỔNG KẾT]`** | ~45 từ |
| **Tổng cộng** | | | **240s** | | **~345 từ** |

*Biến thể 13 phút (rút demo còn 210s):* Giữ nguyên P1 (30s), P2 (60s), P5 (30s); rút P3 còn 45s (~65 từ) và P4 còn 45s (~65 từ).

---

## 2. Kịch bản Thao tác và Lời dẫn Chi tiết

### Phân đoạn 1 (`0:00–0:30`) — `[LIVE]` Baseline và Đưa App về Nền

Trí mở mục "Thiết lập thí nghiệm", nhập run ID và device alias thực của lần demo rồi chọn cách nhận cập nhật theo protocol. Sau cài mới hoặc nâng cấp phải cấu hình lại, vì app không có mode mặc định. Chỉ tiếp tục khi màn hình hiển thị đúng run ID, device alias, cách nhận cập nhật và "Bản tin đang lưu trên máy" (version trong Room), rồi nhấn Home. Trang hỏi “Khi màn hình này đóng, điều gì sẽ khiến dữ liệu trong cache thay đổi?” Nếu gửi FCM thật, kiểm tra quyền mạng cục bộ và fingerprint token trước giờ nói. [Hướng dẫn đọc màn hình](inputs/APP_GUIDE.md) · [Hướng dẫn push](../docs/PUSH.md)

### Phân đoạn 2 (`0:30–1:30`) — Tín hiệu push

**TH5 đang dùng.** Từ thư mục `server/`, Trí chạy lệnh dưới và chiếu JSON trả về. Trang chỉ vào `data`, `signal_id`, `version_hint` và priority `normal`. Lời dẫn: “Lệnh vừa kiểm cấu trúc bản tin tại máy gửi. Khi gửi thật, app nhận tín hiệu rồi giao việc cho WorkManager. Worker sẽ đọc snapshot và cập nhật Room nếu version mới hơn. Nhóm còn chờ log E02 để xác nhận cả luồng.”

```sh
npm run send-push -- --validate-only --run run-demo-01 --mode PUSH --device emulator-01 --update-id update-demo-01 --signal-id signal-demo-01 --version 2
```

**Nhánh gửi thật sau khi đã kiểm E02.** Chuẩn bị server store, token và mode PUSH. Các lệnh sau minh họa run có version đầu bằng 1. Khi diễn tập và quay, dùng ID riêng cho lượt đó ở cả app và hai lệnh, điền version thực vừa được server trả về.

```sh
npm run update -- --update-id update-demo-01 --run run-demo-01 --mode PUSH --device emulator-01 --title "Demo v2" --body "Bản tin cập nhật qua silent push"
npm run send-push -- --send --run run-demo-01 --mode PUSH --device emulator-01 --update-id update-demo-01 --signal-id signal-demo-01 --version 2
```

Trí chỉ từng mốc có thật trên log. Trang đọc `server_updated → push_send_accepted → push_received → work_enqueued → work_started → snapshot_applied`. Đối chiếu run và device, nối signal giữa server và callback rồi nối request/work tới version đã apply trước khi mở UI. Nếu hết 30 giây, nói đến mốc cuối đã thấy và chuyển sang bản ghi E02 đã xác minh hoặc TH5. [Protocol E02](../experiments/PROTOCOL.md#e02--push-emulator-và-oppo)

### Phân đoạn 3 (`1:30–2:30`) — Phát lại pilot periodic E01

Trí mở log emulator của lượt `575a7a`, lọc `work_started` và `snapshot_applied`. Trang nói “Trong 90 phút trên máy ảo này, nhóm quan sát 5 chu kỳ periodic tự nhiên. Cache từ v15 lên v16. Mốc worker bắt đầu và mốc Room ghi version mới cho thấy hai bước riêng trong cùng lần đồng bộ.” [Log E01](../experiments/pilots/run-sem41-pilot-e01-1-20261115-575a7a/events.jsonl) · [Kết quả lọc theo cửa sổ đo](../experiments/pilots/run-sem41-pilot-e01-1-20261115-575a7a/audit.json)

### Phân đoạn 4 (`2:30–3:30`) — Phát lại pilot hybrid E06

Trí mở log lượt `aa16ca`, lần lượt chỉ `server_updated`, `push_send_skipped` và `snapshot_applied` có nguồn PERIODIC. Trang nói “Trong ca thử này, server chủ động bỏ gửi push. Khi periodic worker chạy, nó lấy bản mới và cache từ v21 lên v22. Đây là một lượt pilot trên emulator với cấu hình chưa bật Firebase.” [Log E06](../experiments/pilots/run-sem41-pilot-e06-1-20261116-aa16ca/events.jsonl) · [Manifest thiết bị và build](../experiments/pilots/run-sem41-pilot-e06-1-20261116-aa16ca/manifest.json)

### Phân đoạn 5 (`3:30–4:00`) — `[TỔNG KẾT]` Kết nối lại 3 Câu hỏi và Chuyển vai

- **Thao tác của Trí:** Thu log, chiếu lại sơ đồ kiến trúc tổng kết trên Slide 6.
- **Lời dẫn của Trang (45 từ, ~20 giây):**
  > “Tóm lại, demo trả lời 3 câu hỏi:
  > - **Ai kích hoạt?** Periodic, Push data-only, hoặc Hybrid kết hợp cả hai.
  > - **Ai quyết định thời điểm chạy?** Hệ điều hành Android và WorkManager dựa vào Doze, mạng và quota nền.
  > - **Khi nào dữ liệu đổi?** Khi worker hoàn tất HTTP và giao dịch Room commit `snapshot_applied`.
  >
  > Tiếp theo, Vinh sẽ trình bày kết quả thực nghiệm.”

---

## 3. Ma trận Xử lý Tình huống Trực tiếp tại Bàn Demo

| Tình huống | Thao tác | Câu dẫn |
|---|---|---|
| **TH1: Live xong $\le 30$s** | Tô sáng từ `server_updated` đến `snapshot_applied`; sau đó mới mở app. | *“Trong cửa sổ live, app đã nhận tín hiệu và commit `snapshot_applied` ở nền. Giờ Trí mở lại UI đọc cache mới.”* |
| **TH2: Quá 30s chưa xong** | Dừng live ở 30s. Nếu có run push: mở `[PLAYBACK]`. Nếu chưa có: dùng TH5. | *“Đã hết 30 giây live; đây là ngưỡng thời lượng trình bày, không phải SLA của FCM. Nhóm chuyển sang phần minh họa dự phòng đã chuẩn bị.”* |
| **TH3: Trigger bị từ chối** | Tô sáng `push_received` + `trigger_rejected` (`MODE_DISABLED` / `DUPLICATE_SIGNAL`). | *“Callback đã nhận nhưng adapter từ chối xếp lịch đúng theo chính sách bảo vệ đầu vào.”* |
| **TH4: Sender báo lỗi** | Giữ log lỗi CLI (`push_send_rejected` / `push_send_failed_local`), mở bản ghi E02 có thật hoặc chuyển TH5. | *“Sender ghi nhận trạng thái từ chối rõ ràng, không báo thành công giả. Nhóm sẽ chỉ mốc cuối cùng có trên log.”* |
| **TH5: Chưa có Firebase thật (Blocker B1)** | Chạy lệnh kiểm payload ở phân đoạn 2 rồi mở log E01. | *“Đây là payload CLI đã kiểm ở máy gửi. Tiếp theo chúng ta xem lần WorkManager thật sự cập nhật cache trên emulator.”* |

---

## 4. Giải thích 20 giây: Vì sao `Accepted` khác `Delivered` và `Applied`?

> “`push_send_accepted` kèm `message_id` chỉ chứng minh **máy chủ Google FCM đã tiếp nhận yêu cầu gửi**.
> - Từ FCM đến app (`push_received`): có thể bị hoãn bởi Doze, mạng rớt, Force-stop hoặc ROM OEM.
> - Từ callback vào hàng đợi (`work_enqueued`): có thể bị chặn nếu sai mode hoặc trùng tín hiệu.
> - Từ hàng đợi vào Room cache (`snapshot_applied`): worker phải có mạng, gọi HTTP thành công và vượt qua Version Guard trong giao dịch Room.
> Vì vậy, accepted không đồng nghĩa với delivered, và delivered chưa đồng nghĩa với dữ liệu đã được áp dụng.”
