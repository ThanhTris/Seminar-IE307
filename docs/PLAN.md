# Kế hoạch hiện hành — Chủ đề 12

Rà soát ngày **19/11/2026** trên `main` tại `9caaf38`. Ngày **13/11/2026 (UTC+7)** là mốc cuối của lịch ba tuần ban đầu. Hạn nộp đã được dời, ngày mới chưa được ghi trong repo. Lịch gốc ở mục 6, tiến độ và việc cần làm tiếp ở mục 10.

## 1. Kết quả cần đạt

Trong 15 phút gồm demo, người nghe hiểu:
1. Tìm nạp nền là gì, ai quyết định khi nào công việc được chạy.
2. Push im lặng đưa tín hiệu cập nhật đến app như thế nào.
3. Vì sao tín hiệu đến, worker chạy và dữ liệu cập nhật là ba sự kiện khác nhau.
4. Cách xử lý trì hoãn, mất mạng, trùng sự kiện và dữ liệu cũ.
5. Những gì demo đã đo được và những giới hạn chưa kiểm chứng.

Tỷ lệ 80/20 là công sức, không áp đặt tỷ lệ số slide. Phần demo phải cho thấy cơ chế và giới hạn, có lịch sử sự kiện kiểm tra được.

## 2. Quyết định phạm vi

| Hạng mục | Quyết định |
|---|---|
| Nền tảng | Android; Kotlin + Compose, Room, WorkManager, Firebase Messaging |
| Backend | Node.js + TypeScript, Firebase Admin SDK; API nhỏ và lệnh CLI, không làm dashboard web |
| Bài toán | Một bảng tin môn học, mỗi bản cập nhật có version tăng đơn điệu |
| Dữ liệu | Một snapshot nhỏ, lưu cache; lấy bản hiện hành từ server |
| Thiết bị | Máy ảo có Google Play services cho ca kiểm soát; OPPO Find X9 cho đối chiếu |
| Trình bày | 15 phút gồm 4 phút demo; phân bổ chi tiết tại PRESENTATION_PLAN.md |
| Ngoài phạm vi cốt lõi | iOS, đa người dùng, đăng nhập sản phẩm, thiết kế UI cầu kỳ, benchmark pin, phát hành store |
| Bài báo | 2 nghiên cứu phù hợp được đọc kỹ; bài thứ 3–4 là mở rộng |
| Nhân sự | 6 người: Trí, Trang, Vinh, Trung, Tâm, Tuấn; mỗi task một người thực hiện theo [bảng phân công](TEAM_ASSIGNMENTS.md) |

Phiên bản Android/ColorOS, API level máy ảo, JDK/Gradle/SDK và thư viện phải ghi trong SEM-11/12/13. Không suy ra thông số thiết bị từ tên model. Không chuyển stack nếu chưa có lý do và cập nhật quyết định trong repo.

## 3. Phân biệt khái niệm và API

Background Fetch trong đề tài là khái niệm lấy dữ liệu nền; demo ánh xạ sang periodic WorkManager. Silent Push trong demo là tín hiệu FCM data-only, không tạo thông báo hiển thị. Đây không phải một API chung cho mọi nền tảng. Nguồn được quản lý tại [research/README.md](../research/README.md).

Chọn baseline triển khai **AndroidConfig v1 + data-only + normal priority**, SDK ổn định và phiên bản được khóa sau kiểm tra build. Không dùng high priority để làm silent demo có vẻ tức thì. Tài liệu Firebase hiện đã có AndroidConfigV2/BackgroundSync ở hướng EAP; ghi rõ demo dùng v1, đưa thay đổi này vào phụ lục, không trộn callback/payload giữa hai API. Tham chiếu [hướng dẫn chuyển đổi](https://firebase.google.com/docs/cloud-messaging/send/v2-api).

Người trình bày cần phân biệt notification, data và notification+data; app background, process chết, vuốt recent và force-stop; màn hình tắt và Doze. Chỉ mô tả hành vi quan sát trên cấu hình đã ghi.

## 4. Demo tối thiểu

Luồng chung: server đổi snapshot → một trigger yêu cầu đồng bộ → SyncWorker → GET snapshot → transaction cập nhật Room nếu version mới → timeline.

- **Periodic:** đăng ký một periodic work; không gửi push. Ghi thời điểm đăng ký và các lần chạy thật.
- **Push:** tắt periodic, server gửi data-only qua FCM; callback ghi sự kiện rồi enqueue công việc.
- **Hybrid:** cả hai trigger dùng cùng hàm sync, khóa/transaction và quy tắc version; dùng để minh họa phục hồi khi cố ý không gửi một push.

Chuyển chế độ phải hủy lịch không cần, đợi worker đang chạy kết thúc hoặc đánh dấu ca bị nhiễu, rồi mới bắt đầu run mới. Màn hình mở lại chỉ đọc cache; auto-refresh khi mở app tắt trong chế độ thí nghiệm. Nút sync thủ công có nhãn riêng và không tính là background result.

UI chỉ cần: snapshot/version cache, mode hiện tại, lần sync cuối và timeline có lọc run_id. Backend có health, đọc snapshot, cập nhật snapshot, gửi hoặc bỏ qua push có chủ ý; token được lưu qua cấu hình local hoặc cơ chế đăng ký tối thiểu có xử lý refresh.

Trước code, SEM-26 (Tâm) chốt docs/API.md và docs/EVENT_SCHEMA.md. SEM-25 (Trung) bàn giao core/enqueue sau scaffold SEM-23; SEM-28 (Trí) chốt manual end-to-end. SEM-30 (Trung) và SEM-32 (Trang) triển khai hai trigger sau đầu vào riêng; không chờ toàn bộ nhóm cơ chế tổng hợp. Event tối thiểu: run_id, event_id, source, mode, device_alias, data_version, UTC timestamp, monotonic time phía Android, request_id/work_id/message_id nếu có, outcome/reason. Server accepted, push_received, work_started và snapshot_applied là các event riêng.

## 5. Tối ưu cần chứng minh

| Thay đổi | Bằng chứng cần có |
|---|---|
| Unique periodic work | Đăng ký lặp không tạo thêm lịch |
| Đồng bộ idempotent | Trigger trùng không tạo bản dữ liệu trùng, version không giảm |
| Chỉ ghi khi version mới | Đọc snapshot không đổi không ghi lại bản tin |
| Network constraint và retry hữu hạn | Ca mất mạng phục hồi; lỗi vĩnh viễn không tạo vòng retry vô hạn |
| Coalesce tín hiệu phù hợp | Không mất cập nhật mới đến lúc worker đang kết thúc; có ca race |
| Push + periodic phục hồi | Bỏ gửi push có chủ ý, dữ liệu vẫn được cập nhật bởi periodic khi đủ điều kiện |

Giảm số request/ghi DB là chỉ số công việc; chưa đủ để kết luận tiết kiệm pin. Không cần tự viết scheduler, foreground service hoặc alarm để né hạn chế nền.

## 6. Lịch mục tiêu ban đầu và điều kiện bàn giao

Các task thực hiện là SEM-11…SEM-55, tra dependency đầy đủ tại [task board](../tasks/README.md). SEM-01…10 chỉ giữ mapping lịch sử, không giao nhiều người trên cùng một task.

| Mốc | Task đầu ra | Hạn |
|---|---|---|
| Môi trường độc lập | SEM-11 Trí; SEM-12 Vinh; SEM-13 Tâm | 30/10, 12:00 UTC+7 |
| Cơ chế từng phần và bản tổng hợp | SEM-14…19, từng task một người | 30/10 |
| Contract và runtime tối thiểu | SEM-26 contract; SEM-23 scaffold; SEM-25 core; SEM-27 server; SEM-24 exporter; SEM-28 M1 | 30–31/10 |
| Nghiên cứu | SEM-20 Tuấn; SEM-21 Tâm; SEM-22 Trang | 01/11 |
| Periodic | SEM-30/31 Trung; pilot SEM-29 Vinh | 01–02/11 |
| Silent push | SEM-35 Tâm; SEM-32/33 Trang; pilot SEM-34 Vinh | 01–03/11 |
| Robustness và hybrid | SEM-38 Trang; SEM-39 Trung; SEM-40 Tâm; SEM-36 Trung | 04–05/11 |
| Chốt candidate | SEM-37 Trung | Cuối 05/11 |
| Tập main | SEM-41 Vinh (emulator); SEM-42 Trí (OPPO), từng ca/build/thiết bị riêng | 06–07/11 |
| CSV/audit/SUMMARY | SEM-45 Tuấn → SEM-44 Tâm → SEM-43 Vinh | 07/11 |
| Nội dung bài nói | SEM-46 Tuấn; SEM-47 Trang; SEM-48 Vinh; SEM-49 Tâm | 08/11 |
| Report LaTeX/PDF và deck PPTX | SEM-50/51 Tuấn | 09–10/11 |
| APK/runbook → video demo trên Drive → diễn tập → manifest và ZIP nộp | SEM-52 Trung → SEM-53 Trí → SEM-54 Tuấn → SEM-55 Tuấn | 11–12/11 |
| Dự phòng | Sửa lỗi cuối, không thêm tính năng | 13/11 |

Deadline chi tiết từng task, gồm giờ UTC+7 và phân theo người, ở [tasks/DEADLINES.md](../tasks/DEADLINES.md). Ba task môi trường chuyển sang trưa 30/10 vì lần chốt giờ diễn ra gần hết 29/10 khi cả ba vẫn Todo; các ngày hạn còn lại giữ theo lịch hiện có. Candidate SEM-37 chốt 05/11 22:00; bản cuối SEM-55 chốt 12/11 22:00, dành 13/11 đến 22:00 dự phòng.

Gate hoàn tất không chặn chuyển Done (cập nhật 12/11/2026); task nhận đầu ra ghi artifact/version đã nhận. Mỗi người tự thực hiện và ghi CHECKS của task mình, không có cột Phối hợp/Reviewer. Task kiểm độc lập SEM-44 và tái lập SEM-53 có owner riêng.

Điều chỉnh gate ngày 12/11/2026 để các nhánh không đứng chờ nhau sát hạn: SEM-36 bỏ phụ thuộc SEM-34 (pilot push vướng B1 Firebase; trạng thái push được ghi trong HYBRID_PILOT); SEM-37 chuyển từ gate bắt đầu sang gate hoàn tất của SEM-41/42/52; dữ liệu SEM-41/42/44/45 thành gate hoàn tất của SEM-43/44; SEM-52/53/54 và các đầu vào của SEM-55 cũng thành gate hoàn tất. Nghĩa là được chuẩn bị ngay (preflight thiết bị, khung runbook, khung SUMMARY/audit, kịch bản video, lịch diễn tập, cấu trúc ZIP), nhưng lần đo chính vẫn phải chạy trên bản ứng viên SEM-37. Cập nhật tối 12/11/2026: theo quyết định của nhóm, gate hoàn tất không còn chặn chuyển Done; mỗi task Done khi đầu ra và CHECKS của chính nó có thật, đầu vào chưa có thì ghi Not run/giới hạn. SEM-37 cũng không còn chờ SEM-36 để bắt đầu.

Nếu 31/10 chưa có M1, báo blocker và ưu tiên thông luồng. Nếu 03/11 thiếu trigger, cắt UI/ca mở rộng; không bỏ hai cơ chế chính. Code/config ảnh hưởng đổi sau candidate phải chạy lại ca liên quan, không gộp log khác build. Thiếu số liệu ghi NOT_RUN, không dùng log giả; video chỉ thay thao tác live.

## 7. Phân bổ công sức

Giữ nguyên 100 đơn vị, cơ chế/thực hành 80 và nghiên cứu/lập luận 20. Chi tiết từng task tại tasks/catalog.json; tổng theo người sau các lần chuyển task: Trí 14, Trang 16, Vinh 12, Trung 22, Tâm 17, Tuấn 19. Phân công 11/11: Trung chủ lực code, Tuấn chủ lực slide và báo cáo, Trang phụ slide, Tâm và Vinh phụ trách nghiên cứu và kiểm dữ liệu, giảm tải Trí và Trang. Không chia đều số thẻ vì mỗi thẻ có quy mô khác nhau (1–5 đơn vị). Đây là ước lượng công sức, không phải giờ hoặc điểm đánh giá.

## 8. Nghiệm thu chung

- M1: clone/setup, app/server hoạt động, version và log đối chiếu được.
- M2: hai trigger hoạt động độc lập; không có sync ngầm khi mở app làm sai chứng cứ.
- M3: protocol cốt lõi có run thực tế, kể cả timeout/negative results, metadata và giới hạn.
- M4: demo 4 phút, toàn bài 15 phút, có câu trả lời vì sao các ca trễ/không chạy.
- M5: manifest nối được APK/server đã kiểm chứng (commit và checksum) với dữ liệu đo, hướng dẫn, báo cáo và slide. Commit tài liệu có thể mới hơn code đã đo; mọi thay đổi code phải được kiểm tra ảnh hưởng trước bàn giao.
- M6: gói nộp đúng [yêu cầu giảng viên](SUBMISSION_REQUIREMENTS.md): báo cáo LaTeX và PDF đủ 3 chương cùng phụ lục phân công, PPTX, mã nguồn code + LaTeX, demo và video trên Drive, nén thành `IE307.R11_Seminar_Nhom<X>.ZIP`.

Theo [task board](../tasks/README.md). Không đánh dấu task done chỉ vì đã tạo tài liệu yêu cầu. Một CHECKS.md cho mỗi task một người chứa cả kiểm chứng và bàn giao; không bắt buộc thêm HANDOFF.md trùng nội dung.

## 9. Thông tin còn phải đo hoặc cung cấp

Emulator đã có pilot Android 17 và máy build đã tạo được APK debug. Để chốt bản nộp, nhóm còn cần cấu hình Firebase dùng được cho app và sender, hồ sơ thực tế của OPPO, template LaTeX của môn và số nhóm để đặt tên ZIP. [Yêu cầu nộp](SUBMISSION_REQUIREMENTS.md)

## 10. Thứ tự hoàn thiện sau rà soát 19/11

**Ưu tiên của buổi làm việc kế tiếp là thu một lượt E02 trên emulator và viết báo cáo từ các log hiện có.** Giữ phân bổ 80/20. Hai bài nghiên cứu đã có ghi chú và đối chiếu API. Dành thời gian nghiên cứu còn lại cho việc nối từng kết luận với nguồn. [Đối chiếu hai bài nghiên cứu](../research/notes/API_CROSSCHECK.md)

| Người | Việc có thể bắt đầu | Dấu hiệu có thể bàn giao |
|---|---|---|
| Trang | Kiểm và sửa việc callback FCM trả về trước khi WorkManager nhận việc (SEM-32). | Bản sửa đã kiểm có thể truy tới commit. Callback chỉ xử lý đầu vào và bàn giao việc tải snapshot cho worker. |
| Tâm | Kiểm cấu hình sender với quyền gửi của project Firebase (SEM-13/35). Khi có CSV mới từ Tuấn, kiểm độc lập theo SEM-44. | Có kết quả gửi thật kèm run, update và signal ID. Báo cáo audit ghi đúng nguồn CSV và số lượt main đã nhận. |
| Trung | Chuẩn bị APK demo (SEM-37/52). Cho phép app chọn endpoint dùng được qua USB trên OPPO và sửa test UI cuộn danh sách khi dùng chữ lớn. | Build và test lại bản sửa. Manifest ghi revision, cấu hình và SHA-256 APK được cài. |
| Vinh | Khi nhận APK và sender đã cấu hình, chạy E02 trên emulator (SEM-34). Đối chiếu lại hình SEM-48 với nguồn của bảng kết quả. | Log cùng run nối update, gửi, nhận, enqueue, worker và apply đúng version trước mở UI. Ghi riêng timeout/lỗi. Bàn giao hình cùng revision tái tạo được. |
| Trí | Chuẩn bị OPPO cho SEM-42. Khi app truy cập được server, chạy E01/E02 theo protocol. Dùng bản đã kiểm để quay SEM-53. | Có model/OS, endpoint, run ID, manifest và log của từng ca. Video có link Drive và quyền xem theo yêu cầu môn. |
| Tuấn | Sửa hai ca E02/E03 trong PR #30 (SEM-45). Trong nhánh SEM-50, chuyển bản nháp Markdown sang template LaTeX của môn. Dùng SUMMARY và hai ghi chú nghiên cứu để hoàn thiện SEM-50/51 trong lúc chờ log E02. | Parser loại được hai lượt sai điều kiện và giữ được ca đối chứng. Báo cáo đúng template gồm giới thiệu, hiện thực, kết luận và phụ lục phân công. Deck có PPTX, PDF, speaker notes và nguồn của hình. |

Lượt E02 đầu tiên phục vụ kiểm tra và quay demo. Tập đo chính tiếp tục theo [protocol và số lượt từng ca](../experiments/PROTOCOL.md) trên bản ứng viên đã chốt. Ở bản SEM-48 đã kiểm (`c1e62a8`), sáu file CSV/SVG/PNG tái tạo khớp checksum. Để dùng nguồn mới trên main, Vinh cần đối chiếu thay đổi ở `experiments/AUDIT.md` và các nguồn được ghim trong `INPUTS.json`, sau đó chạy lại verifier. Khi báo cáo, ghi **8 pilot hợp lệ trong 20 lần thử SEM-41** và **0 lượt đo chính trên 33 lượt kế hoạch**. Với tập chính, tỷ lệ hoàn thành và độ trễ trung vị hiện là N/A. CSV của PR #30 ở `0faf74d` chỉ chứa 12 pilot lịch sử bị loại. [SUMMARY](../experiments/SUMMARY.md) · [Nhận xét PR #30](https://github.com/ThanhTris/Seminar-IE307/pull/30#issuecomment-6998533668)

Khi đã có deck và video, Tuấn ghi thời lượng hai lượt diễn tập SEM-54, tính cả demo và đổi người. Mỗi lượt tối đa 15 phút. Sau đó chèn link video vào báo cáo, biên dịch PDF lần cuối và lập manifest SEM-55 cho `IE307.R11_Seminar_NhomX.ZIP` với số nhóm thực tế. [Danh mục nộp](SUBMISSION_REQUIREMENTS.md)
