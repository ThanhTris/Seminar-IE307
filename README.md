# Seminar IE307 - Nhóm 4 - Chủ đề 12

**Xử lý việc tìm nạp nền và thông báo đẩy im lặng**, minh họa trên Android bằng ứng dụng "Tin tức".

Ứng dụng có ba cách lấy bài mới khi đang chạy nền:

| Cách | Hoạt động | Công nghệ |
|---|---|---|
| 1. Tìm nạp định kỳ | Tự hỏi máy chủ theo lịch, khoảng lặp ngắn nhất 15 phút | WorkManager |
| 2. Thông báo đẩy im lặng | Máy chủ gửi tín hiệu ngầm, ứng dụng tự lên lấy bài, không hiện thông báo | Firebase Cloud Messaging |
| 3. Kết hợp | Có tín hiệu thì lấy ngay, lịch định kỳ lấy bù khi sót tín hiệu | Cả hai |

## Cấu trúc thư mục

| Thư mục | Nội dung |
|---|---|
| `android/` | Ứng dụng Android (Kotlin, Compose, Room, WorkManager, FCM) |
| `server/` | Máy chủ Node.js, công cụ đăng bài và gửi tín hiệu |
| `experiments/` | Quy trình thử, nhật ký và kết quả các lượt chạy |
| `docs/` | Tài liệu cơ chế, cài đặt, cấu hình và bằng chứng |
| `research/` | Ghi chú hai bài nghiên cứu đã đọc |
| `slides/` | Tư liệu chuẩn bị thuyết trình |
| `tasks/` | Phân công công việc |

## Chạy nhanh trên Windows (PowerShell)

Cần có Android Studio (Android SDK 37), Node.js 22 trở lên, Python 3.10 trở lên (cho kiểm thử máy chủ) và Git.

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

Trong ứng dụng, bấm "Thiết lập", nhập mã lượt và tên thiết bị rồi chọn cách nhận. Cách 2 và 3 cần cấu hình Firebase riêng, xem [docs/PUSH.md](docs/PUSH.md) và [docs/setup/FCM_SENDER.md](docs/setup/FCM_SENDER.md). Hướng dẫn đầy đủ: [docs/SETUP.md](docs/SETUP.md).

Không đưa `google-services.json`, khóa tài khoản dịch vụ, mã đăng ký thiết bị hoặc `.env` lên Git.

## Kết quả đến ngày 24/12/2026

- Minh họa đủ ba cách trên điện thoại OPPO Find X9 (Android 17), ngày 18/12/2026: [ảnh và mốc giờ](docs/evidence/SEM-56/DEMO_2026-12-18.md).
- Kiểm thử tự động: 52 bài đơn vị và 7 bài giao diện trên Android, 22 bài máy chủ, tất cả đạt.
- Đo bổ sung trên điện thoại (23/12): 5/5 lượt tín hiệu ngầm lưu được bài mới, không hiện thông báo; một lần thử buộc dừng app: [chi tiết](docs/evidence/SEM-56/BO_SUNG_2026-12-23.md).
- Chạy thử: 23 lượt, trong đó 10 lượt hợp lệ ([results.csv](experiments/results.csv)).
- **Chưa thực hiện:** 33 lượt đo chính thức, đo pin, thử khi máy ngủ sâu trên điện thoại thật. Vì vậy nhóm không kết luận về tỷ lệ thành công hay độ trễ trung bình.

## Tài liệu chính

- [Yêu cầu báo cáo và gói nộp](docs/SUBMISSION_REQUIREMENTS.md)
- [Cơ chế tìm nạp nền và thông báo đẩy im lặng](docs/MECHANISMS.md)
- [Kế hoạch](docs/PLAN.md) và [phân công 6 thành viên](docs/TEAM_ASSIGNMENTS.md)
- [Quy trình thử nghiệm](experiments/PROTOCOL.md) và [tổng hợp ngày 16/11](experiments/SUMMARY.md)
- [Tài liệu tham khảo](research/README.md)

Repo: [ThanhTris/Seminar-IE307](https://github.com/ThanhTris/Seminar-IE307).
