# SEM-53 — Quy trình tái lập demo

**Tình trạng:** Ngày 17/12/2026 đã quay PUSH thật, PERIODIC và HYBRID trên OPPO Find X9 ([ghi chép](OPPO_2026-12-17.md)); chưa upload Drive. Lượt emulator ngày 12/12/2026 giữ bên dưới. Kết quả từng bước ghi tại [CHECKS](CHECKS.md).

## Các bước trên điện thoại thật có push (17/12/2026)

1. Đặt `android/app/google-services.json` (đã git-ignore) rồi `assembleDebug`; lưu khóa service account ngoài Git.
2. Cài APK, cắm USB, `adb reverse tcp:3000 tcp:3000`, chạy server với `STORE_DIR` riêng.
3. Mở app đến khi token `READY`, chép token bằng `run-as` vào `.local/`, chỉ ghi fingerprint. Xem [PUSH](../../PUSH.md) và [FCM sender](../../setup/FCM_SENDER.md).
4. PUSH: chọn **Chỉ push**, đưa app về nền, `npm run update -- … --mode PUSH`, rồi `npm run send-push -- --send …`; đợi tối đa 120 giây và kiểm `push_received`, `snapshot_applied`.
5. PERIODIC và HYBRID: như các bước 3–4 bên dưới, đổi device alias.

Bàn phím Gboard tiếng Việt (Telex) có thể đổi chữ khi gõ run ID; kiểm lại ID trước khi chọn chế độ.

## Các bước đã chạy ngày 12/12/2026

1. Khởi động `Medium_Phone_API_37.0` với `-gpu host`, đối chiếu SHA-256 của APK đang cài với `demo_artifacts`.
2. Trong `server/`: đặt `STORE_DIR` tới thư mục demo riêng, `npm test`, rồi `npm start`. Trên emulator, app gọi thẳng `http://10.0.2.2:3000` nên không cần `adb reverse` (thiết bị thật thì cần, xem [runbook](../../DEMO_RUNBOOK.md)).
3. PERIODIC: trong app bấm Thiết lập, nhập Run ID và device alias `emulator-main`, chọn **Chỉ định kỳ**. Đợi chu kỳ setup áp dụng baseline. `npm run update` với `--mode PERIODIC`, đưa app về nền, đợi worker tự chạy (khoảng 15 phút).
4. HYBRID: đổi Run ID, chọn **Kết hợp** (chế độ đang chọn bị khóa, muốn đăng ký lại cùng chế độ thì chuyển qua chế độ khác trước). Sau chu kỳ setup, `npm run update` với `--mode HYBRID --skip-push`, đưa app về nền và đợi.
5. PUSH (CONTRACT): `npm run send-push -- --validate-only` với version đã publish.
6. Quay bằng `adb emu screenrecord start --time-limit <giây> --fps 10 <file.webm>`; dựng bằng ffmpeg, cắt thời gian chờ và gắn nhãn CONTRACT/PLAYBACK.

Quy trình chuẩn bị ban đầu giữ ở dưới để dùng khi có Firebase.

## Cài và kiểm tra đầu vào

1. Nhận APK, app/server commit, package/version, SHA-256 và runbook từ SEM-52. Kiểm chữ ký, hash file và hash APK đã cài trên `Medium_Phone_API_37.0`. Ghi profile Firebase theo nguồn bàn giao, giữ token và credential trong vùng lưu riêng.
2. Dùng server loopback với store demo riêng. Kiểm `/health` và GET từ client. Tạo run ID riêng cho mỗi đoạn, đồng bộ baseline bằng MANUAL ngoài đoạn đo, xác minh cache version và đợi work setup kết thúc.
3. Dùng dữ liệu bản tin mẫu của nhóm và chỉ quay UI app, timeline hoặc cửa sổ log đã lọc. Ghi timestamp bắt đầu/kết thúc, target và outcome từ evidence gốc.

## Các đoạn quay

| Đoạn | Bằng chứng cần xuất hiện |
| --- | --- |
| PUSH | Server commit target, FCM data-only normal gửi thật, callback và worker. Có `snapshot_applied` đúng target trước khi mở lại UI đọc cache. |
| PERIODIC | `periodic_registered`, cycle tự nhiên và `snapshot_applied` đúng version. Dùng clip đã ghi, chú thích khoảng thời gian chờ đã cắt. |
| HYBRID | CLI SEM-40 dùng `--skip-push` trên update thật. Log `push_send_skipped` và lần `snapshot_applied` sau đó có source PERIODIC. |

Đóng run và kiểm work đã drain trước khi đổi mode. Gắn nhãn Playback và run ID vào bản dựng. Giữ clip cuối không quá 4 phút và diễn tập đổi sang clip offline sau 30 giây nếu bước live chưa thành công. Ghi riêng phần chưa chạy và báo sai lệch runbook về SEM-52.

## Bàn giao

Rà phụ đề, hình và âm thanh để loại thông tin cá nhân và thông tin truy cập. Tính SHA-256 của video cuối. Upload lên Drive và cấp quyền theo thông báo seminar. Xác minh quyền xem/tải bằng tài khoản được chia sẻ, thử clip offline, rồi điền build, checksum, duration, run links và link Drive vào [VIDEO_MANIFEST](../../../release/VIDEO_MANIFEST.json).

Nguồn: [runbook SEM-52](../../DEMO_RUNBOOK.md), [kịch bản 4 phút](../../PRESENTATION_PLAN.md#kịch-bản-demo-4-phút), [yêu cầu nộp](../../SUBMISSION_REQUIREMENTS.md).
