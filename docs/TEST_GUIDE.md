# Hướng dẫn kiểm thử — dùng cái gì để test, mục đích, và đọc kết quả thế nào

Tài liệu này gom mọi thứ dùng để kiểm tra dự án (app Android, server, script phân tích, thí nghiệm đo) vào một chỗ. Số liệu ghi theo lần chạy ngày 22/11/2026 trên Windows, emulator Android 17 (API 37). Con số là kết quả đã chạy, không phải chỉ tiêu.

## 0. Tóm tắt một trang

Có **bảy lớp** kiểm tra, mỗi lớp trả lời một câu hỏi khác nhau. Lớp trên rẻ và nhanh, lớp dưới gần thực tế hơn nhưng chậm và cần thiết bị.

| Lớp | Công cụ | Số lượng | Trả lời câu hỏi | Trạng thái |
|---|---|---|---|---|
| A. Unit test Android | JUnit trên máy tính | 52 | Logic của app có đúng không? | 52/52 đạt |
| B. Test giao diện | Compose test trên emulator | 7 | Màn hình hiện đúng chữ, đúng nút không? | 7/7 đạt |
| C. Test server | `node --test` | 22 | Server/CLI lưu và gửi đúng không? | 22/22 đạt |
| D. Test script Python | `unittest` | 170 | Công cụ xuất log và phân tích có đúng không? | 169 đạt, 1 lỗi do Windows (mục 4) |
| E. Script kiểm bằng chứng | Python/Node chỉ đọc | 6 script | Dữ liệu đã nộp có khớp nhau không? | Chạy được, xem mục 5 |
| F. Bộ điều khiển thiết bị | `adb shell am instrument` | 2 bộ | Dựng và thu dữ liệu trên máy thật | Dùng khi chạy pilot, xem mục 6 |
| G. Thí nghiệm đo E01–E06 | Protocol + log thật | 6 ca | Hành vi nền thật của Android ra sao? | Mới có **pilot**, chưa có run chính (mục 7) |

Ý nghĩa của từng lớp với buổi seminar:
- A, B, C, D chứng minh **phần mềm không có lỗi logic**. Chúng chạy trên máy tính hoặc emulator, **không** chứng minh Android thật chạy nền đúng lịch.
- G mới chứng minh **hành vi thật**, và hiện chỉ là pilot (một thiết bị, đồng hồ chưa kiểm soát, bản build chưa chốt).
- Nói rõ điều này khi thuyết trình: "test đạt" khác "đã đo được hành vi thiết bị".

## 1. Lớp A — Unit test Android (52 test)

**Mục đích:** kiểm các quy tắc không cần thiết bị: nhận push, chống trùng, token, chọn địa chỉ server, nhãn tiếng Việt cho giao diện.

| Lớp test | Số test | Mục đích |
|---|---:|---|
| `FcmTokenManagerTest` | 8 | Lưu token và dấu vân tay (fingerprint); đổi token thì ghi nhận xoay vòng; token sai không được lưu; thiếu cấu hình Firebase chỉ ghi trạng thái, không lưu token; fingerprint không chứa token |
| `PushInputPolicyTest` | 15 | Chống trùng tín hiệu push (theo `signal_id` hoặc FCM `message_id`, trong cùng run); gửi trùng đồng thời chỉ xếp lịch một lần; tín hiệu có `version_hint` cũ vẫn được xếp lịch vì worker mới là nơi so version; enqueue lỗi không bị "ghi nhớ" nên gửi lại được; sổ chống trùng giới hạn 64 mục |
| `PushSyncEnqueueAdapterTest` | 7 | Callback FCM: từ chối payload có `notification`, từ chối payload rỗng, thiếu run_id thì không tạo event giả, chế độ không nhận push thì từ chối, chưa cấu hình mode thì ghi `trigger_rejected`, payload hợp lệ thì xếp lịch worker |
| `ServerEndpointTest` | 2 | Emulator dùng `10.0.2.2:3000`; máy thật dùng `127.0.0.1:3000` (qua `adb reverse`) |
| `RunIdFilterTest` | 2 | Lọc nhật ký theo run_id: so khớp chính xác, phân biệt hoa thường |
| `EventLabelsTest` | 8 | Mỗi tên event gốc ứng với đúng bước 1–4 hoặc không ứng bước nào; nhãn tiếng Việt; giờ và độ trễ định dạng đúng |
| `SyncStoryTest` | 10 | Gom event thành từng lượt đồng bộ: theo `request_id`, push gom theo FCM message id; kết quả lưu/không đổi/lỗi/đang chờ; không bịa bước chưa xảy ra |

**Chạy** (Windows, dùng JDK của Android Studio):

```bash
cd android
echo 'sdk.dir=C:/Users/<ten>/AppData/Local/Android/Sdk' > local.properties   # lần đầu
export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"
./gradlew.bat :app:testDebugUnitTest
```

**Kết quả mong đợi:** `BUILD SUCCESSFUL`, 52 test, 0 lỗi. Báo cáo ở `android/app/build/test-results/testDebugUnitTest/*.xml`.

**Giới hạn:** test chạy trên JVM, không có hệ điều hành Android thật; không kiểm WorkManager, Doze, hay FCM thật.

## 2. Lớp B — Test giao diện trên emulator (7 test)

**Mục đích:** kiểm màn hình app đúng như người xem thấy, đặc biệt các điều **không được nói sai** (không khẳng định đã lưu khi chưa lưu).

| Test (`BulletinScreenTest`) | Kiểm gì |
|---|---|
| `emptyScaffoldShowsBothTabsAndKeepsManualDisabled` | Màn hình rỗng: có 2 tab, nút "Đồng bộ thủ công" bị khóa, Run ID chỉ nằm trong hộp Thiết lập |
| `manualUsesActiveRunContextAndAcceptedMessageDoesNotClaimApplied` | Bấm nút gửi đúng mã lượt, chế độ, tên thiết bị; thông báo sau khi bấm chỉ nói "đã gửi yêu cầu", không nói "đã lưu" |
| `flowCardShowsOnlyStepsThatHappenedAndNeverClaimsSavedEarly` | Mới có "xếp lịch" và "bắt đầu chạy" thì kết quả là "Chưa lưu vào máy", không có bước ④ |
| `flowCardNamesTheSavedVersionWhenTheChainCompletes` | Đủ chuỗi thì kết quả nêu đúng "Đã lưu bản tin v41 vào máy" |
| `setupDialogShowsFieldsAndModesAndClosesAgain` | Hộp Thiết lập mở ra có ô nhập và 3 cách nhận; đóng được |
| `logGroupsEventsIntoSyncsAndRunFilterRestoresAfterRecreation` | Nhật ký gom theo lượt; `run_id` chỉ hiện khi mở thẻ; bộ lọc còn nguyên sau khi xoay màn hình/khôi phục |
| `darkThemeAndLargeFontKeepSnapshotScrollable` | Chữ phóng 1,6 lần và giao diện tối vẫn cuộn được; tin cũ mở bằng "Xem thêm" |

**Chạy** (phải có emulator đang bật):

```bash
cd android
./gradlew.bat :app:connectedDebugAndroidTest
```

**Kết quả mong đợi:** 7 test của `BulletinScreenTest` đạt. Báo cáo ở `android/app/build/outputs/androidTest-results/connected/debug/TEST-*.xml`.

**Lưu ý hay gây hiểu nhầm:** báo cáo có thêm 2 mục `PeriodicPilotControl` và `PushPilotControl` hiện là "fail". Đó **không phải lỗi**: đây là bộ điều khiển pilot (mục 6), tự bỏ qua khi không được truyền lệnh, nên Gradle báo `AssumptionViolatedException`. Gradle vẫn kết thúc thành công.

Lệnh `connectedDebugAndroidTest` **gỡ app khỏi emulator** sau khi chạy xong; muốn dùng app thì cài lại.

## 3. Lớp C — Test server Node (22 test)

**Mục đích:** server giữ bản tin và công cụ gửi push phải đúng trước khi dùng cho thí nghiệm.

| File | Số test | Kiểm gì |
|---|---:|---|
| `server/test/server.test.js` | 9 | Phiên bản (v0, ETag), nhật ký `events.jsonl` phục hồi sau khi khởi động lại; cập nhật đồng thời không mất version; từ chối dữ liệu sai; đầy 100 mục vẫn replay được nhưng từ chối ID mới; kho dữ liệu hỏng không tự reset; chỉ một server giữ khóa; process bị tắt đột ngột phục hồi được |
| `server/test/fcm-sender.test.js` | 9 | Payload push là data-only, ưu tiên normal, TTL tính bằng mili-giây; không lộ token; FCM từ chối/lỗi mạng được phân loại; thiếu cấu hình Firebase thì ghi lỗi cục bộ và **không gọi FCM**; `--validate-only` không gửi |
| `server/test/skip-push.test.js` | 4 | `--skip-push` (bỏ gửi push có chủ ý cho ca E06): vẫn cập nhật thật, replay không nhân đôi, không có "accepted" giả |

**Chạy:**

```bash
cd server
npm ci --ignore-scripts
npm test
```

**Kết quả mong đợi:** `# tests 22`, `# pass 22`, `# fail 0`. (Dùng `npm test`, không dùng `node --test test/` vì lệnh đó không đọc thư mục như mong đợi.)

**Giới hạn:** không gọi Firebase thật (chưa có cấu hình). Việc gửi FCM thật chưa được kiểm.

## 4. Lớp D — Test script Python (170 test)

**Mục đích:** các script xuất log và phân tích kết quả thí nghiệm phải đúng, vì số liệu trong báo cáo đến từ đó.

| File (trong `experiments/scripts/tests/`) | Số test | Mục đích |
|---|---:|---|
| `test_analyze.py` | 82 | Bộ phân tích: quy tắc từng ca E01–E06, cửa sổ quan sát, đồng hồ, cờ loại mẫu, `results.csv` tái tạo giống từng byte |
| `test_export_logs.py` | 36 | Bộ xuất log: kiểm schema 2.0, che token/serial, từ chối dữ liệu thiếu |
| `test_sem41_pilot_review.py` | 16 | Quy tắc rà bằng chứng pilot |
| `test_audit_main_runs.py` | 13 | Bộ kiểm độc lập dữ liệu run chính |
| `test_sem41_job_probe.py` | 10 | Đọc lịch job của hệ điều hành |
| `test_sem41_scheduler_observation.py` | 7 | Quan sát lịch chạy |
| `test_sem41_pilot_control.py` | 5 | Điều khiển pilot |
| `test_verify_sem44.py` | 1 | Kiểm độc lập bằng chứng và CSV |

**Chạy:**

```bash
python -B -m unittest discover -s experiments/scripts/tests
```

**Kết quả mong đợi:** `Ran 170 tests`. Trên **Windows** có **1 lỗi** ở `test_sem41_pilot_control` (`WinError 1314: A required privilege is not held`): test tạo liên kết tượng trưng (symlink), Windows chỉ cho phép khi bật Developer Mode hoặc chạy quyền quản trị. Đây là giới hạn môi trường, không phải lỗi mã. Trên Linux/macOS, hoặc Windows đã bật Developer Mode, kỳ vọng 170/170.

**Bộ test của biểu đồ** (`slides/inputs/results/tests/`) cần thư viện vẽ: chạy `pip install -r slides/inputs/results/requirements.txt` rồi mới chạy được; chưa chạy trong lần kiểm này.

## 5. Lớp E — Script kiểm bằng chứng (chỉ đọc)

**Mục đích:** các tài liệu/dữ liệu đã nộp phải khớp nhau; script **không** sửa gì (trừ khi ghi rõ).

| Lệnh | Kiểm gì | Kết quả mong đợi |
|---|---|---|
| `python docs/evidence/SEM-26/validate_fixtures.py` | Ví dụ JSON và event trong tài liệu API hợp lệ, phát hiện đúng 3 snapshot sai và 4 event sai | `PASS: 5 ví dụ JSON API, 4 JSONL events...` |
| `python docs/evidence/SEM-29/validate_pilot.py experiments/runs/run-sem29-periodic-emulator-20261107-r2` | Số chu kỳ định kỳ và lượt phục hồi của pilot SEM-29 khớp `analysis.json` | In JSON tổng hợp, `clock_controlled: false` |
| `node docs/evidence/SEM-19/validate_docs.mjs` | Tài liệu cơ chế (SEM-19): liên kết và sơ đồ Mermaid hợp lệ | In JSON kèm commit đã kiểm |
| `python experiments/scripts/audit_main_runs.py` | Kiểm độc lập các run **chính** so với `results.csv` | Hiện tại `status: NOT_RUN`, `runs: 0` — đúng, vì **chưa có run chính nào**; không được đọc là "đạt" |
| `python scripts/update_task_snapshot.py --check` | Bảng task trong repo khớp GitHub Project (cần đăng nhập `gh`) | JSON có `verified: 45` |
| `python -B experiments/scripts/analyze.py --dataset pilot --source-index docs/evidence/SEM-45/INPUTS.json --output-base .local/x --batch-id a` (chạy hai lần với `--batch-id` khác nhau) | Phân tích tái tạo được | `results.csv` và `summary.json` hai lần giống nhau từng byte, và giống bản đã commit |

Quy tắc: script báo `NOT_RUN` nghĩa là **chưa có dữ liệu để kiểm**, không phải đã đạt.

## 6. Lớp F — Bộ điều khiển thiết bị (không phải test đạt/trượt)

**Mục đích:** dựng tình huống và thu dữ liệu trên emulator/OPPO. Chúng nằm trong APK test (`app-debug-androidTest.apk`) và chỉ chạy khi được truyền lệnh qua `adb`.

| Bộ | Lệnh (`sem29_action` hoặc tương đương) | Dùng để |
|---|---|---|
| `PeriodicPilotControl` | `probe` | Kiểm app gọi được server bằng chính HTTP client của app (làm trước mỗi lượt đo) |
| | `diagnose` | Đăng ký hai lần phải ra đúng một lịch, rồi hủy |
| | `register` | Đăng ký lịch định kỳ cho một lượt (**gán cứng tên thiết bị `emulator-main`**, trên OPPO hãy dùng hộp Thiết lập thay vì lệnh này) |
| | `snapshot`, `export-v2`, `cancel` | Sau khi hết cửa sổ đo: lấy log từ Room, xuất theo schema 2.0, hủy lịch |
| `PushPilotControl` | `preflight`, `prepare`, `snapshot`, `cleanup` | Dựng và thu pilot push; từ chối bật chế độ push khi thiếu token Firebase |

Ví dụ:

```bash
adb -s <serial> shell am instrument -w -r \
  -e class 'com.thanhtris.seminarie307.experiments.PeriodicPilotControl#control' \
  -e sem29_action probe -e sem29_run_id run-ten-lan-do \
  com.thanhtris.seminarie307.test/androidx.test.runner.AndroidJUnitRunner
```

**Kết quả mong đợi của `probe`:** `OK (1 test)`. Không dùng các lệnh này **trong cửa sổ đo** vì có thể khởi động lại tiến trình app.

## 7. Lớp G — Thí nghiệm đo E01–E06

**Mục đích:** trả lời các câu hỏi của đề tài bằng dữ liệu thật: tín hiệu đến, worker chạy, dữ liệu cập nhật là ba sự kiện khác nhau; việc chạy nền bị hệ điều hành trì hoãn thế nào. Chi tiết quy trình ở `experiments/PROTOCOL.md`.

| Ca | Câu hỏi | Cách tạo tình huống | Số lượt tối thiểu | Hiện có |
|---|---|---|---|---|
| E01 | Định kỳ có chạy tự nhiên khi app ở nền? | Đăng ký lịch, về Home, đợi | 1 phiên 90 phút/máy, mục tiêu ≥ 3 lần chạy | Pilot: emulator và OPPO Find X9 (run-03: 5 chu kỳ) |
| E02 | Push im lặng đưa tín hiệu và cập nhật cache thế nào? | Tắt định kỳ, gửi push data-only | 5 lượt × 120 giây/máy | **NOT_RUN** (chưa có Firebase) |
| E03 | Doze ảnh hưởng ra sao? | Vào Doze đã xác nhận, 20 phút | 2 lượt/trigger | Pilot emulator |
| E04 | Mất mạng rồi có lại thì phục hồi thế nào? | Cắt mạng 2 phút, cập nhật server, nối lại | 3 lượt/trigger | Pilot emulator |
| E05 | Tín hiệu trùng, cũ, hoặc đến khi worker đang chạy có làm sai cache không? | Gửi trùng/cũ/mới chồng nhau | 3 lượt/kịch bản | Chỉ có test logic (`PushInputPolicyTest`, `docs/evidence/SEM-39/CORE_CASES.md`); chưa đo trên thiết bị |
| E06 | Bỏ gửi push có chủ ý, định kỳ có bù không? | `--skip-push` ở chế độ Hybrid | 2 lượt × 45 phút | Pilot emulator |

**Tình trạng dữ liệu hiện tại** (`experiments/results.csv`): 23 lượt pilot, trong đó 10 hợp lệ và 13 không hợp lệ; **run chính = 0**. Các lượt không hợp lệ (hết giờ, bị gián đoạn, thiếu mốc) được **giữ lại**, không xóa.

**Cách đọc nhãn kết quả:**
- `SUCCESS` / `TIMEOUT` / `ABORTED` / `FAILURE`: kết quả khai báo của lượt đo.
- `VALID` / `INVALID`: lượt có đủ điều kiện để đưa vào thống kê hay không.
- `NOT_RUN`: chưa chạy, **không** có số liệu.
- `pilot`: dữ liệu thử, bản build chưa phải bản chốt, không dùng để nói về APK cuối.

**Hạn chế phải nói trong báo cáo:** một thiết bị OPPO, một phiên E01, **đang cắm sạc USB** (tuyến `adb reverse` là đường duy nhất tới server), đồng hồ chưa kiểm soát, chưa có Firebase nên chưa đo push thật.

## 8. Kiểm thủ công trước khi demo (khoảng 5 phút)

Làm trước buổi thuyết trình để biết app và server đang hoạt động. Cách này cũng là kịch bản kiểm giao diện mới.

1. **Server:** `cd server && npm ci --ignore-scripts && npm test`, rồi `PORT=3000 HOST=127.0.0.1 STORE_DIR=../.local/demo node dist/server.js`. Kiểm `curl http://127.0.0.1:3000/health` trả `status: ok`. Không đặt `HOST=0.0.0.0`.
2. **Tạo bản tin v1:** `node server/bin/update-cli.js --update-id u1 --run run-demo --mode PUSH --device emulator-demo --title "Tin 1" --body "Nội dung"`.
3. **Cài app** lên emulator, mở app, chấp nhận quyền mạng cục bộ. **Mong đợi:** ba ô trên cùng ghi "—", "Chưa chọn", "—"; nút "Đồng bộ thủ công" bị khóa kèm dòng "Bấm Thiết lập ở góc trên để bắt đầu".
4. **Thiết lập:** bấm "Thiết lập", nhập mã lượt và tên thiết bị, chọn "Chỉ push", bấm "Đóng". **Mong đợi:** ô "Cách nhận" ghi "Chỉ push", nút đồng bộ bấm được.
5. **Đồng bộ lần 1:** bấm "Đồng bộ thủ công", chờ vài giây. **Mong đợi:** bốn ô ①②③④ đều sáng kèm giờ, kết quả "Đã lưu bản tin v1 vào máy", ô "Bản tin trên máy" ghi v1.
6. **Đồng bộ lần 2 (server không đổi):** bấm lại. **Mong đợi:** ô ④ thành "Không đổi" viền xám, kết quả "Không có tin mới" (server trả HTTP 304).
7. **Tin mới:** chạy lại lệnh `update-cli` với `--update-id u2` rồi bấm đồng bộ. **Mong đợi:** v2 được lưu, bản tin mới nằm trên cùng.
8. **Nhật ký:** mở tab "Nhật ký": mỗi lượt một thẻ; bấm thẻ thấy `run_id` và tên event gốc (`work_enqueued`, `snapshot_applied`...).

Nếu bước nào không ra kết quả mong đợi, xem `docs/SETUP.md` (phần xử lý sự cố) và `docs/DEMO_RUNBOOK.md`.

## 9. Những điều test **không** chứng minh

- App chạy đúng lịch trên mọi máy Android. Mới có một máy OPPO và emulator, ở dạng pilot.
- Push im lặng luôn tới nơi. Chưa có Firebase nên chưa đo; `accepted` của FCM cũng **không** có nghĩa là đã giao.
- Dữ liệu pilot dùng được cho bản APK cuối. Pilot gắn với APK `814347F…`; bản có giao diện mới có hash khác (ghi trong `release/BUILD_MANIFEST.json`), không gộp thống kê hai bản build.
- Pin tiết kiệm hơn. Số request ít hơn là chỉ số công việc, không phải kết luận về pin.

## 10. Chạy nhanh tất cả (máy đã có emulator, JDK, Node, Python)

```bash
# Android: unit test + build + test giao diện
cd android && ./gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:connectedDebugAndroidTest && cd ..
# Server
(cd server && npm ci --ignore-scripts && npm test)
# Python
python -B -m unittest discover -s experiments/scripts/tests
# Bằng chứng
python docs/evidence/SEM-26/validate_fixtures.py
python experiments/scripts/audit_main_runs.py
git diff --check
```

Đọc kết quả theo bảng ở mục 0. Chỉ báo "đạt" cho lớp đã thấy dòng kết quả đạt; lớp nào `NOT_RUN` hoặc chưa chạy thì ghi đúng như vậy.
