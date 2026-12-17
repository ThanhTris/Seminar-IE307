# SEM-53 — Kiểm tra chuẩn bị tái lập và quay demo

## Lượt quay demo trên OPPO Find X9 ngày 17/12/2026

APK debug có Firebase, source `0e30546`. [Timeline và sai lệch](OPPO_2026-12-17.md). [Ảnh minh chứng](images/README.md#lượt-oppo-find-x9-17122026).

| Kiểm tra | Expected | Actual | Kết quả |
| --- | --- | --- | --- |
| Tái lập đúng build | Hash bản cài trùng bản build | `83FC5316…8B3E` trùng. | Pass |
| PUSH live | FCM thật, có callback và applied | `sem53-oppo-push-r1`: app ở nền, `push_received` 14:02:54, applied v2 cùng lượt. | Pass |
| PERIODIC playback | Có clip từ cycle tự nhiên | `sem53-oppo-periodic-r1`: cache 2 → 3, source PERIODIC, một chu kỳ. | Pass |
| HYBRID playback | Có `push_send_skipped` và applied từ PERIODIC | `sem53-oppo-hybrid-r1`: bỏ gửi ở version 4, PERIODIC applied 4. | Pass |
| Video | Clip thật ≤4 phút, có hash | 134 giây, SHA-256 `3B643113…E302`. Lưu ngoài Git. | Pass |
| Drive | Upload, chia sẻ, kiểm bằng tài khoản được chia sẻ | Chưa upload. | Not run |
| Playback offline và đổi sang clip sau 30 giây | Người trình bày diễn tập | Chưa diễn tập. | Not run |

SEM-53 chưa Done: còn Drive và diễn tập.

## Lượt quay demo ngày 12/12/2026

APK demo source `f06d75c` trên emulator API 37. [Timeline và sai lệch runbook](EMULATOR_2026-12-12.md). [Ảnh minh chứng và chú thích cho báo cáo](images/README.md).

| Kiểm tra | Expected | Actual | Kết quả |
| --- | --- | --- | --- |
| Tái lập đúng build | APK cài trên emulator trùng hash bàn giao | `8E9EB840…` trùng `demo_artifacts` trong BUILD_MANIFEST. | Pass |
| PUSH live | FCM thật, có callback và applied | Chưa cấu hình Firebase. Chỉ `--validate-only` trả `validated_locally`, hiển thị với nhãn CONTRACT. | Not run |
| PERIODIC playback | Có clip từ cycle tự nhiên | `sem53-periodic-r1`: cache 4 → 5 khi app ở nền, source PERIODIC, một chu kỳ. | Pass |
| HYBRID playback | Có `push_send_skipped` và applied từ PERIODIC | `sem53-hybrid-r1`: server bỏ gửi ở version 7, PERIODIC applied 7 sau đó khoảng 15 phút. | Pass |
| Video | Clip thật ≤4 phút, có hash | 153 giây, 1920×1080, SHA-256 `41BE57B0…688F`. Lưu ngoài Git trên máy người quay. | Pass |
| Drive | Upload, chia sẻ, kiểm bằng tài khoản được chia sẻ | Chưa upload. | Not run |
| Playback offline và đổi sang clip sau 30 giây | Người trình bày diễn tập | Mới kiểm khung hình bằng ffmpeg, chưa diễn tập. | Not run |

- App commit `f06d75ca58ac0dadcdb721624573fd5d7e5b3bf7`, server commit `82cc4095e3b902b8b342fd801ffebf81fe68b057`, build debug, emulator gọi `http://10.0.2.2:3000`.
- Blocker: `FIREBASE_NOT_CONFIGURED`, `DRIVE_UPLOAD_PENDING`. Mục `demo_artifacts` chỉ có trong BUILD_MANIFEST trên `main`; nhánh này cần gộp `main` thì tham chiếu mới khớp.
- Đầu ra bàn giao: video `.local/sem53-demo/sem53-demo.mp4` trên máy người quay (SHA-256 `41BE57B08107E895A31705B3681C549AB303062F5731BBA3024CEC699C07688F`, H.264), [VIDEO_MANIFEST](../../../release/VIDEO_MANIFEST.json), timeline ở trên.

SEM-53 chưa Done: còn PUSH live và Drive.

## Kết quả runtime ngày 20/11/2026

Dùng cặp APK debug đã xác minh từ commit app/server `76fece00110e0dba83c59b3e56bdabd2b4b7934e`. E01 được ghi ở pha `pilot`. [Hash hai APK và các bộ dữ liệu](https://github.com/ThanhTris/Seminar-IE307/blob/a7f7d2b4148d97280affd468fbcabdc288868173/docs/evidence/SEM-42/CHECKS.md)

| Hạng mục | Kết quả |
| --- | --- |
| Emulator MANUAL | HTTP 200 và áp dụng v2 trong `demo-manual-76fece0-r2`. |
| Emulator E01 PERIODIC | Cache v2 → v3 trong cửa sổ 90 phút. Quan sát 2 chu kỳ tự nhiên, dưới mục tiêu 3. Android export báo `PARTIAL` với 1 omission `periodic_cancelled`. |
| Đối chiếu trên OPPO Find X9 | Lượt hoàn tất `run-sem42-oppo-e01-03` có 5 chu kỳ tự nhiên trong 90 phút. Cache v4 → v5 khi app ở nền, OPPO cắm USB qua ADB reverse. Lượt `run-sem42-oppo-e01-02` dừng khi app trở lại tiền cảnh và có dữ liệu riêng. |
| E02 silent push | `NOT_RUN`, preflight ghi `FIREBASE_NOT_CONFIGURED`. |
| Video | `NOT_RUN`. Dữ liệu E01 đã có để chuẩn bị đoạn PERIODIC playback. |

[Timeline emulator](EMULATOR_2026-11-20.md)

## Kiểm tra chuẩn bị ngày 19/11/2026

- Base: `9caaf38f3932269bdcdd74aa0bfef0e9fc148271`.
- Kiểm ngày 19/11/2026 (UTC+7) trên Windows. Dùng emulator cho demo.
- Trạng thái video: **NOT_RUN**. [VIDEO_MANIFEST](../../../release/VIDEO_MANIFEST.json) chưa có APK, video, hash hay link Drive.

| Kiểm tra | Expected | Actual | Kết quả |
| --- | --- | --- | --- |
| Bản phát hành SEM-52 | APK và SHA-256 đúng source cùng runbook | Project Done. Build manifest `NOT_BUILT`, APK và hash null. Không có APK bàn giao trong GitHub Releases hoặc Actions. | Blocked |
| Tái lập đúng build | Cài và chạy đúng APK SEM-52 trên emulator | Chưa nhận APK. | Not run |
| PUSH live | FCM thật, có callback và applied của target | Chưa có cấu hình Firebase chuẩn cho workspace và chưa có APK bàn giao. | Not run |
| PERIODIC playback | Có clip từ cycle tự nhiên của build bàn giao | Chưa có ca video đúng build. | Not run |
| HYBRID playback | Có `push_send_skipped` và applied từ PERIODIC | Chưa có ca video đúng build. | Not run |
| Video và Drive | Clip thật ≤4 phút, hash, link kiểm bằng tài khoản được chia sẻ và playback offline | Chưa tạo video hoặc upload. | Not run |

Trong đợt chuẩn bị chung, bản development từ `9caaf38` đã assemble app/test APK và qua 32/32 unit tests. Server build và đạt 22/22 tests trên Windows. Các kiểm tra này chuẩn bị môi trường để tái lập khi nhận đúng artifact SEM-52.

Emulator đã cài app/test APK development và đối chiếu SHA-256 của bản cài. Probe GET đạt sau khi mạng emulator ổn định. MANUAL áp dụng v1, lịch PERIODIC đăng ký và hủy được. Export kiểm tra trả `PARTIAL` do một event `periodic_cancelled` chưa được schema v2 hỗ trợ. Phiên thử và server loopback đã dừng.

Tài liệu chạy lại: [REPRODUCTION](REPRODUCTION.md). Khi video đủ ba phần và link đã kiểm, bàn giao manifest cho SEM-54/55.
