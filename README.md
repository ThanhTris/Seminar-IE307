<div align="center">

<img src="docs/images/banner.png" width="100%" alt="App Tin tức trên ba màn hình điện thoại: định kỳ, đẩy im lặng và kết hợp">

# Xử lý việc tìm nạp nền và thông báo đẩy im lặng trên Android

**Seminar IE307 · Lớp IE307.R11 · Nhóm 4 · Chủ đề 12**<br>
Minh họa bằng app "Tin tức"

![Android SDK 37](https://img.shields.io/badge/Android-SDK%2037-3DDC84?logo=android&logoColor=white) ![Kotlin 2.4](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white) ![Jetpack Compose](https://img.shields.io/badge/Jetpack-Compose-4285F4?logo=jetpackcompose&logoColor=white) ![Firebase Cloud Messaging](https://img.shields.io/badge/Firebase-FCM-DD2C00?logo=firebase&logoColor=white) ![Node.js 22 trở lên](https://img.shields.io/badge/Node.js-22%2B-5FA04E?logo=nodedotjs&logoColor=white) ![TypeScript 5.9](https://img.shields.io/badge/TypeScript-5.9-3178C6?logo=typescript&logoColor=white)

[Thành viên](#thành-viên) · [Ba cách](#ba-cách-lấy-bài-mới) · [Minh họa](#minh-họa-trên-điện-thoại-thật) · [Kiến trúc](#kiến-trúc) · [Chạy thử](#chạy-thử-trên-windows) · [Kết quả](#kết-quả) · [Tài liệu](#tài-liệu)

</div>

Bạn mở app đọc tin trong thang máy, nơi không có mạng, mà bài mới vẫn có sẵn. Muốn vậy, app phải tải bài từ trước, lúc không hiện trên màn hình, và không kêu chuông làm phiền.

Repo này gồm app, máy chủ và kết quả thử ba cách làm việc đó.

## Thành viên

<table>
<tr>
<td align="center" valign="top" width="33%">
<a href="https://github.com/HoaiTam"><img src="https://avatars.githubusercontent.com/u/306978700?v=4&amp;s=192" width="96" height="96" alt="Ảnh đại diện của Trần Minh Hoài Tâm"></a><br>
<b>Trần Minh Hoài Tâm</b><br>
<a href="https://github.com/HoaiTam">@HoaiTam</a><br>
<sub>Máy chủ, API, công cụ đăng bài và gửi tín hiệu; kiểm tra kết quả đo</sub>
</td>
<td align="center" valign="top" width="33%">
<a href="https://github.com/rosy179"><img src="https://avatars.githubusercontent.com/u/175200445?v=4&amp;s=192" width="96" height="96" alt="Ảnh đại diện của Lê Thị Thùy Trang"></a><br>
<b>Lê Thị Thùy Trang</b><br>
<a href="https://github.com/rosy179">@rosy179</a><br>
<sub>Phần nhận tín hiệu ngầm trên Android, mã đăng ký, lời dẫn demo</sub>
</td>
<td align="center" valign="top" width="33%">
<a href="https://github.com/ThanhTris"><img src="https://avatars.githubusercontent.com/u/175307030?v=4&amp;s=192" width="96" height="96" alt="Ảnh đại diện của Nguyễn Thanh Trí"></a><br>
<b>Nguyễn Thanh Trí</b> (Trưởng nhóm)<br>
<a href="https://github.com/ThanhTris">@ThanhTris</a><br>
<sub>Khung app, giao diện, hướng dẫn cài đặt; chạy trên OPPO, quay video</sub>
</td>
</tr>
<tr>
<td align="center" valign="top" width="33%">
<a href="https://github.com/TrungNQ2645"><img src="https://avatars.githubusercontent.com/u/219775349?v=4&amp;s=192" width="96" height="96" alt="Ảnh đại diện của Nguyễn Quốc Trung"></a><br>
<b>Nguyễn Quốc Trung</b><br>
<a href="https://github.com/TrungNQ2645">@TrungNQ2645</a><br>
<sub>Bộ đồng bộ dùng chung, lịch định kỳ, tích hợp ba cách, bản cài APK</sub>
</td>
<td align="center" valign="top" width="33%">
<a href="https://github.com/mtuan2491"><img src="https://avatars.githubusercontent.com/u/175194173?v=4&amp;s=192" width="96" height="96" alt="Ảnh đại diện của Nguyễn Minh Tuấn"></a><br>
<b>Nguyễn Minh Tuấn</b><br>
<a href="https://github.com/mtuan2491">@mtuan2491</a><br>
<sub>Xử lý nhật ký, báo cáo, slide, diễn tập và gói bài nộp</sub>
</td>
<td align="center" valign="top" width="33%">
<a href="https://github.com/Vinh5905"><img src="https://avatars.githubusercontent.com/u/139760800?v=4&amp;s=192" width="96" height="96" alt="Ảnh đại diện của Phạm Hoàng Vinh"></a><br>
<b>Phạm Hoàng Vinh</b><br>
<a href="https://github.com/Vinh5905">@Vinh5905</a><br>
<sub>Quy trình thử, chạy thử trên máy ảo, tổng hợp kết quả và biểu đồ</sub>
</td>
</tr>
</table>

Chi tiết từng đầu việc: [bảng phân công](docs/TEAM_ASSIGNMENTS.md).

## Ba cách lấy bài mới

| Cách | Hoạt động | Ưu điểm | Nhược điểm |
|---|---|---|---|
| **1. Tìm nạp định kỳ** | App tự hỏi máy chủ theo lịch bằng WorkManager, khoảng lặp ngắn nhất 15 phút | Đơn giản, không cần gửi tín hiệu | Phải chờ tới lịch, nhiều lần hỏi thừa |
| **2. Thông báo đẩy im lặng** | Máy chủ gửi tín hiệu ngầm qua Firebase Cloud Messaging, app tự lên lấy bài, không hiện thông báo | Ít lần hỏi thừa, có thể cập nhật sớm hơn | Mất tín hiệu thì app vẫn giữ bản cũ |
| **3. Kết hợp** | Có tín hiệu thì lấy ngay, lịch định kỳ lấy bù khi sót tín hiệu | Có cơ hội cập nhật sớm, sót thì có lịch lấy bù | Viết app phức tạp hơn, vẫn bị giới hạn chạy nền |

![Các bước của ba cách: định kỳ, đẩy im lặng và kết hợp](docs/images/ba_cach.png)

> Ở cả ba cách, app chỉ được **yêu cầu** chạy nền. Chạy lúc nào là do Android quyết định.

## Minh họa trên điện thoại thật

<table>
<tr>
<td align="center" valign="top" width="33%">
<b>Cách 1: định kỳ</b><br><br>
<img src="docs/evidence/SEM-56/images/A3b_ban2_bantin.png" width="230" alt="Cách 1: ô 1 xám, app lưu Bản 2 lúc 20:56:01"><br><br>
<sub>Đăng bài lúc 20:41, tới lịch app tự lưu lúc 20:56</sub>
</td>
<td align="center" valign="top" width="33%">
<b>Cách 2: đẩy im lặng</b><br><br>
<img src="docs/evidence/SEM-56/images/B3_ban3_mayfbay.png" width="230" alt="Cách 2: đủ bốn ô sáng, app lưu Bản 3 lúc 23:34:50"><br><br>
<sub>Đăng bài và gửi tín hiệu lúc 23:34:47, app lưu lúc 23:34:50</sub>
</td>
<td align="center" valign="top" width="33%">
<b>Cách 3: kết hợp</b><br><br>
<img src="docs/evidence/SEM-56/images/C3a_ban4_tinhieu.png" width="230" alt="Cách 3: đủ bốn ô sáng, app lưu Bản 4 lúc 23:36:54"><br><br>
<sub>Có tín hiệu thì lưu ngay. Cố ý bỏ tín hiệu thì lịch lấy bù lúc 23:50</sub>
</td>
</tr>
</table>

Bốn ô trên màn hình cho biết bài mới đã đi tới đâu:

- **① Có tín hiệu:** sáng khi máy nhận được tín hiệu ngầm, xám khi lần cập nhật này không nhờ tín hiệu.
- **② Được chạy:** Android đã cho app chạy.
- **③ Hỏi server:** app hỏi máy chủ có bài mới hơn không.
- **④ Lưu vào máy:** bài mới đã nằm trong máy, mất mạng vẫn đọc được.

Ảnh chụp trên OPPO Find X9 (Android 17) ngày 18/12/2026, để minh họa chứ không phải kết quả đo. Máy bật chế độ máy bay lúc chụp để thấy bài đã nằm sẵn trong máy. Xem [đủ ảnh và mốc giờ](docs/evidence/SEM-56/DEMO_2026-12-18.md).

## Kiến trúc

![Máy chủ Node.js, Firebase Cloud Messaging và app Android nối với nhau](docs/images/kien_truc.png)

- Tín hiệu ngầm chỉ báo có bản mới, không chứa nội dung bài. App vẫn phải tự lên máy chủ lấy.
- Cả ba cách dùng chung một bộ đồng bộ (`SyncWorker` và `SyncRepository`), chỉ lưu khi máy chủ có bản mới hơn.
- Màn hình đọc bài từ bộ nhớ máy (Room), nên mất mạng vẫn dùng được.

## Chạy thử trên Windows

Cần có Android Studio (Android SDK 37), Node.js 22 trở lên, Python 3.10 trở lên (cho kiểm thử máy chủ) và Git. Các lệnh dưới đây chạy trong PowerShell.

```powershell
# Cửa sổ 1: máy chủ (đứng tại thư mục gốc)
cd server
npm ci
npm test
npm start
```

Dừng máy chủ bằng `Ctrl+C`. Nếu báo `STORE_UNAVAILABLE_OR_LOCKED`, xem [cách xử lý](docs/SETUP.md#6-khắc-phục-sự-cố-thường-gặp-troubleshooting).

```powershell
# Cửa sổ 2: ứng dụng (đứng tại thư mục gốc)
cd android
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:Path += ";$env:ANDROID_HOME\platform-tools"
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb reverse tcp:3000 tcp:3000
```

```powershell
# Cửa sổ 3: đăng bài mới (đứng trong thư mục server)
npm run update -- --update-id tin-1 --run demo-1 --mode PERIODIC --device oppo-x9 --title "Tin 1" --body "Noi dung bai moi"
```

Trong app, bấm **Thiết lập**, nhập mã lượt và tên thiết bị rồi chọn cách nhận. Cách 2 và 3 cần cấu hình Firebase riêng, xem [docs/PUSH.md](docs/PUSH.md) và [docs/setup/FCM_SENDER.md](docs/setup/FCM_SENDER.md). Hướng dẫn đầy đủ: [docs/SETUP.md](docs/SETUP.md).

> [!WARNING]
> Không đưa `google-services.json`, khóa tài khoản dịch vụ, mã đăng ký thiết bị hoặc `.env` lên Git.

## Kết quả

Tính đến ngày 24/12/2026:

| Hạng mục | Kết quả |
|---|---|
| Minh họa trên OPPO Find X9 | Đủ ba cách, có [ảnh và mốc giờ](docs/evidence/SEM-56/DEMO_2026-12-18.md) |
| Kiểm thử tự động | 81/81 đạt: 52 bài đơn vị và 7 bài giao diện trên Android, 22 bài máy chủ |
| Đo bổ sung tín hiệu ngầm | 5/5 lượt lưu được bài mới, không hiện thông báo; thêm một lần thử buộc dừng app ([chi tiết](docs/evidence/SEM-56/BO_SUNG_2026-12-23.md)) |
| Chạy thử | 23 lượt, trong đó 10 lượt hợp lệ ([results.csv](experiments/results.csv)) |
| Chưa thực hiện | 33 lượt đo chính thức, đo pin, thử khi máy ngủ sâu trên điện thoại thật |

Vì chưa đo chính thức, nhóm không kết luận về tỷ lệ thành công hay độ trễ trung bình.

## Cấu trúc thư mục

| Thư mục | Nội dung |
|---|---|
| [`android/`](android) | App Android (Kotlin, Compose, Room, WorkManager, FCM) |
| [`server/`](server) | Máy chủ Node.js, công cụ đăng bài và gửi tín hiệu |
| [`experiments/`](experiments) | Quy trình thử, nhật ký và kết quả các lượt chạy |
| [`docs/`](docs) | Tài liệu cơ chế, cài đặt, cấu hình và bằng chứng |
| [`research/`](research) | Ghi chú hai bài nghiên cứu đã đọc |
| [`slides/`](slides) | Tư liệu chuẩn bị thuyết trình |
| [`tasks/`](tasks) | Từng đầu việc của nhóm |
| [`release/`](release) | Hồ sơ các bản dựng |

## Tài liệu

- [Cơ chế tìm nạp nền và thông báo đẩy im lặng](docs/MECHANISMS.md)
- [Hướng dẫn cài đặt](docs/SETUP.md) và [hướng dẫn chạy demo](docs/DEMO_RUNBOOK.md)
- [Quy trình thử nghiệm](experiments/PROTOCOL.md) và [tổng hợp ngày 16/11](experiments/SUMMARY.md)
- [Kế hoạch](docs/PLAN.md) và [yêu cầu báo cáo, gói nộp](docs/SUBMISSION_REQUIREMENTS.md)
- [Tài liệu tham khảo](research/README.md)
