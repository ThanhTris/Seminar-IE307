# SEM-53 — Ảnh minh chứng demo

Push thật chỉ có ở mục [Lượt OPPO Find X9](#lượt-oppo-find-x9-17122026) (ảnh 10–17).

## Lượt emulator (12/12/2026)

Emulator API 37, APK demo source `f06d75c`, giờ Việt Nam. Số liệu và sai lệch so với runbook xem [timeline](../EMULATOR_2026-12-12.md).

Mỗi loại là **một lượt minh họa**, không phải số đo thí nghiệm. **Lượt này chưa chạy push thật** (khi đó chưa cấu hình Firebase), nên không dùng ảnh 01–09 làm bằng chứng app đã nhận push.

Ảnh 06 và 09 là khung trích từ video, ghi lại kết quả lệnh đã lưu, không phải ảnh chụp màn hình terminal.

### PERIODIC — run `sem53-periodic-r1`

| Trước: cache v4 | Sau: worker tự chạy, cache v5 | Nhật ký |
| --- | --- | --- |
| <img src="01-periodic-truoc-v4.png" width="240" alt="App giữ bản tin v4"> | <img src="02-periodic-sau-v5.png" width="240" alt="App đã lưu bản tin v5 từ lịch định kỳ"> | <img src="03-periodic-nhat-ky.png" width="240" alt="Nhật ký lượt định kỳ"> |

- **Hình 1.** App giữ v4 sau chu kỳ setup lúc 20:06:35.
- **Hình 2.** Chu kỳ tự nhiên 20:22:33 lưu v5. Ô ① để mờ vì lịch định kỳ không có tín hiệu riêng.
- **Hình 3.** Nhật ký phân biệt đăng ký lịch với lần chạy. Dòng 14:41:58 là dữ liệu cũ, không thuộc lượt này.

### HYBRID — run `sem53-hybrid-r1`

| Chọn Kết hợp | Trước: cache v6 | Server bỏ gửi push |
| --- | --- | --- |
| <img src="04-hybrid-chon-ket-hop.png" width="240" alt="Hộp thoại chọn chế độ Kết hợp"> | <img src="05-hybrid-truoc-v6.png" width="240" alt="App giữ bản tin v6"> | <img src="06-hybrid-skip-push.png" width="360" alt="Kết quả lệnh update với skip-push"> |

| Sau: periodic kéo v7 về | Nhật ký |
| --- | --- |
| <img src="07-hybrid-sau-v7.png" width="240" alt="App đã lưu bản tin v7"> | <img src="08-hybrid-nhat-ky.png" width="240" alt="Nhật ký lượt Kết hợp"> |

- **Hình 4.** Chọn chế độ Kết hợp với run ID mới.
- **Hình 5.** Chu kỳ setup 20:32:21 lưu v6.
- **Hình 6.** Server lên v7 và cố ý không gửi push (`FAULT_INJECTION_SKIP`).
- **Hình 7.** Chu kỳ định kỳ 20:47:29 lưu v7.
- **Hình 8.** Nhật ký chỉ có nguồn Định kỳ, không có `push_received`.

### PUSH — chỉ kiểm hợp đồng

<img src="09-push-contract.png" width="640" alt="Kết quả validate-only, nhãn CONTRACT">

- **Hình 9.** `fcm-sender --validate-only` trả `validated_locally`. Chỉ kiểm cấu trúc bản tin tại máy gửi.

## Lượt OPPO Find X9 (17/12/2026)

Điện thoại thật, APK có Firebase, **push thật đã chạy**. Số liệu xem [ghi chép OPPO](../OPPO_2026-12-17.md). Ảnh 16 và 17 là khung trích từ video, ghi lại log và kết quả lệnh đã lưu.

| PUSH trước: v1 | PUSH sau: v2 | Nhật ký PUSH |
| --- | --- | --- |
| <img src="10-oppo-push-truoc-v1.png" width="240" alt="OPPO giữ bản tin v1"> | <img src="11-oppo-push-sau-v2.png" width="240" alt="OPPO đã lưu v2 nhờ push im lặng"> | <img src="12-oppo-push-nhat-ky.png" width="240" alt="Nhật ký có nguồn Push im lặng"> |

| PERIODIC: v3 | HYBRID: v4 | Nhật ký HYBRID |
| --- | --- | --- |
| <img src="13-oppo-periodic-sau-v3.png" width="240" alt="OPPO đã lưu v3 từ lịch định kỳ"> | <img src="14-oppo-hybrid-sau-v4.png" width="240" alt="OPPO đã lưu v4 từ lịch định kỳ ở chế độ Kết hợp"> | <img src="15-oppo-hybrid-nhat-ky.png" width="240" alt="Nhật ký lượt Kết hợp"> |

<img src="16-oppo-push-timeline.png" width="640" alt="Timeline nhận push trên OPPO">

<img src="17-oppo-hybrid-skip-push.png" width="640" alt="Kết quả lệnh update bỏ gửi push">

