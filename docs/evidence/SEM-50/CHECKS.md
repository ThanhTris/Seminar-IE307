# SEM-50 — Kiểm chứng và bàn giao báo cáo LaTeX

Tuấn (`mtuan2491`), 17/12/2026. Bản cập nhật review dùng `main` tại `0e30546`. Nguồn biên dịch tại `309f0e1676223243a32f8804578f3b46d7187b8c`. Trạng thái bàn giao là bản review.

[Yêu cầu SEM-50](../../../tasks/backlog/SEM-50.md) · [Yêu cầu giảng viên](../../SUBMISSION_REQUIREMENTS.md) · [Nguồn LaTeX và hướng dẫn build](../../../report/latex/README.md) · [PDF](../../../report/seminar-ie307.pdf) · [Bibliography](../../../research/references.bib) · [CLAIMS](../../CLAIMS.md)

## Kiểm chứng

| Kiểm tra | Mong đợi | Thực tế | Kết quả |
|---|---|---|---|
| Bố cục và hiển thị | Bìa, mục lục, danh sách hình, danh sách bảng, tóm tắt, ba chương và phụ lục | PDF A4 30 trang. Đã render và xem đủ 30 trang. Chương Hiện thực có đủ chín mục. Kiểm tiếng Việt, danh sách tự sinh, số trang, 12 hình và bốn bảng nội dung. Bìa tính là trang 1 và ẩn số. Trang nhận xét là trang 2. Đã kiểm tra các số trang 2–30, viền bảng và nội dung chính Times New Roman 13 pt | Pass |
| Phụ lục phân công | Hai cột, đủ sáu thành viên | Đã kiểm tra 6 MSSV, giữ mô tả nhiệm vụ theo thành viên, bỏ mã công việc và vai trò trong bảng | Pass |
| Trích dẫn và truy vết | Hai paper có DOI, nội dung nằm trong phạm vi nguồn. Citation và link evidence dùng được | Hai DOI có trong bibliography và là link trong PDF. Các đích mã nguồn và bằng chứng ghim theo 0e30546 và 78539fa (OPPO). CLAIMS ghi case, vị trí, evidence và trạng thái | Pass |
| Biên dịch lại | Nguồn đã commit tạo PDF với mục lục và citation đầy đủ | Tectonic `0.17.0+20260731`, Windows, Times New Roman, Consolas, BibTeX và `SOURCE_DATE_EPOCH=1795651200`. Hai lượt build ra thư mục riêng cho PDF khớp từng byte. SHA-256 `507f975773b88e931ac099ae2f53ef1737a0d7c86507790156326b48873b0efb` | Pass |
| Tái lập dữ liệu | CSV và summary khớp bộ đã merge | Analyzer v0.7.0 chạy `--dataset pilot --source-index docs/evidence/SEM-45/INPUTS.json` với output riêng. `results.csv` và `summary.json` khớp từng byte | Pass |
| Phạm vi mẫu | Giữ riêng pilot, nhóm route/build và mẫu số main | 23 pilot, 10 nhóm, 10 VALID/COMPLETED, 13 INVALID; outcome nguồn 15 SUCCESS / 5 TIMEOUT / 2 FAILURE / 1 UNKNOWN. Tất cả `eligible=false`. Kế hoạch main có 33 slot, số lượt main hợp lệ bằng 0, latency main N/A | Pass |
| E01 ngày 20/11 | Số chu kỳ theo elapsed, target và route khớp với log/manifest | OPPO run-03 có 5 request PERIODIC riêng, attempt 0, trong cửa sổ. Apply v5 tại 930021 ms tính từ đầu cửa sổ, với bốn HTTP 304 tiếp theo trong cửa sổ. Run-02 ABORTED/INVALID, thiếu mốc mở, count null. Emulator gateway có 2 chu kỳ và thuộc nhóm khác host HTTP. Cả ba dùng APK `814347F…` | Pass |
| Lược đồ Room | Tên bảng, khóa chính và các cột minh họa khớp source | Đối chiếu `bulletin_items`/`id`, `sync_metadata`/`key`, `timeline_events`/`eventId` với entity Room v2. Hình mô tả schema từ source | Pass |
| Timeline OPPO | Vị trí năm mốc và kết quả từng request khớp log | Phút 15,500 / 31,346 / 46,717 / 63,875 / 78,877. Nối theo request ID và work ID. Lần đầu HTTP 200 và apply v5, bốn lần sau HTTP 304 và giữ v5 | Pass |
| Ảnh app | Có ảnh giao diện với chú thích theo lượt chụp | §2.7.2 dùng ảnh bảng tin và tab Nhật ký của lượt Bấm tay trên emulator API 37 theo [APP_GUIDE](../../../slides/inputs/APP_GUIDE.md) | Pass cho minh họa giao diện |
| Ảnh Database Inspector | Đủ ba bảng Room | §2.7.1 dùng [ảnh 18–21](https://github.com/ThanhTris/Seminar-IE307/blob/78539fa73d4a72e18eee04ae3f2f3ef681408ae0/docs/evidence/SEM-53/images/README.md) từ OPPO, mã đăng ký đã che. Loại dòng 28–44 khỏi diễn giải demo | Pass |
| Minh họa §2.9 | Phân biệt demo và phép đo | [Ảnh 10–17 và nhật ký](https://github.com/ThanhTris/Seminar-IE307/blob/78539fa73d4a72e18eee04ae3f2f3ef681408ae0/docs/evidence/SEM-53/OPPO_2026-12-17.md) xác nhận FCM thật, PUSH v2, PERIODIC v3 và HYBRID v4 qua lịch. 12 ảnh 10–21 trùng bản gốc PR #42. E02 vẫn NOT_RUN | Pass |
| Quyền Drive | Giảng viên truy cập được thư mục | Phụ lục B (trang 30) có liên kết GitHub và thư mục Drive. Đã đối chiếu đích URL trong PDF. Tuấn xác nhận quyền truy cập. Chưa kiểm tra độc lập tệp video mới | Theo xác nhận của nhóm |
| Candidate/main | Có dữ liệu main và clock kiểm soát cho kết luận về latency; có evidence E02 FCM đầu cuối và E05 race | Bản review dùng evidence đã bàn giao, gồm pilot và kiểm logic đã có. Chưa chạy bổ sung trên thiết bị trong SEM-50. [CHECKS SEM-45](../SEM-45/CHECKS.md) | Not run |

Tectonic báo hai dòng giãn chữ (underfull), cảnh báo đường dẫn font Windows và thay thế cỡ font LaTeX tối đa 1 pt. Build hoàn tất, log không báo thiếu glyph, citation chưa giải quyết hoặc hộp tràn lề. Tái lập từng byte được kiểm trên cùng phiên bản công cụ và font.

## Đã hoàn thành

- Chuẩn hóa trang bìa, tiêu đề chương I–III, mục lục đến đề mục cấp ba và kiểu chú thích hình/bảng. Đã kiểm tra nhóm 4 và 6/6 cặp họ tên, MSSV trên bìa PDF theo danh sách nhóm cung cấp.
- Chuyển mẫu Word sang LaTeX, biên dịch PDF theo bố cục yêu cầu và bàn giao nguồn, phụ lục phân công, bibliography, CLAIMS và hướng dẫn build.
- Bổ sung sơ đồ kiến trúc, lược đồ ba bảng Room theo source và timeline OPPO run-03 từ JSONL. Bảng protocol phân biệt điều kiện, cửa sổ và tiêu chí quan sát cho E01–E06.
- Dùng đầu ra SEM-19/20/21/22 cho mô hình và nghiên cứu. Dùng [SUMMARY SEM-43](../../../experiments/SUMMARY.md) ở `007a1aa` cho loạt SEM-41 và kế hoạch main. Đối chiếu ba pilot E01 ngày 20/11 từ [CSV SEM-45](../../../experiments/results.csv), [CHECKS SEM-42](../SEM-42/CHECKS.md) và [build manifest](../../../release/BUILD_MANIFEST.json). SEM-43 có thể cập nhật SUMMARY riêng theo CSV mới.

## Chưa hoàn thành và bàn giao còn thiếu

| Hạng mục | Cần nhận | Phần còn lại |
|---|---|---|
| Video demo | Nhóm chưa chốt bản quay để nộp | Chưa dẫn trực tiếp tới tệp video. §2.9 trình bày các lượt chạy trên OPPO qua hình và nhật ký. Khi có bản cuối, kiểm tra tệp và đường dẫn trước khi đóng gói |
| Dữ liệu main | Candidate của SEM-37, run main và dữ liệu clock đủ căn cứ; SEM-44 nếu có kiểm độc lập | Mục 2.6 hiện dùng pilot, giữ main N/A cho tới khi có dữ liệu đủ điều kiện |

Bản review và CLAIMS có thể dùng cho SEM-51 và SEM-52 theo phạm vi pilot đã ghi. SEM-55 dùng PDF biên dịch lại sau khi bổ sung link video.
