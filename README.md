# Seminar IE307 — Chủ đề 12

**Xử lý việc tìm nạp nền và thông báo đẩy im lặng**, minh họa trên Android.

- [Kế hoạch hiện hành](docs/PLAN.md)
- [Kết quả rà soát ngày 28/10/2026](docs/REVIEW-2026-10-28.md)
- [45 task: mỗi task một người, việc làm và đầu ra](tasks/README.md)
- [GitHub Project và dependency](https://github.com/users/ThanhTris/projects/3/views/1)
- [Project nhóm task theo từng người](https://github.com/users/ThanhTris/projects/3/views/2)
- [Deadline ngày giờ cho từng task, theo người](tasks/DEADLINES.md)
- [Phân công 6 thành viên](docs/TEAM_ASSIGNMENTS.md)
- [Kịch bản thuyết trình 10 phút](docs/PRESENTATION_PLAN.md)
- [Thiết kế kiểm thử](docs/EXPERIMENT_PROTOCOL.md)
- [Yêu cầu báo cáo và gói nộp của giảng viên](docs/SUBMISSION_REQUIREMENTS.md)
- [Tài liệu tham khảo](research/README.md)

## Đã chốt

- Thuyết trình **10 phút, gồm demo và hỏi đáp**.
- Không bắt buộc framework; chọn Kotlin native để quan sát cơ chế Android trực tiếp.
- Thiết bị: **OPPO Find X9 và máy ảo Android**. Đã có pilot trên emulator Android 17/API 37. SEM-42 còn chờ đối chiếu trên OPPO.
- 80% công sức cho cơ chế, demo và thực nghiệm; 20% cho nghiên cứu, lập luận và đối chiếu tài liệu.
- Ngày **13/11/2026** là mốc trong kế hoạch ba tuần ban đầu. Hạn nộp đã được dời, ngày mới chưa được ghi trong repo.
- Repo public: [ThanhTris/Seminar-IE307](https://github.com/ThanhTris/Seminar-IE307).

## Tiến độ ngày 19/11/2026

**Seminar đang đi đúng hướng về cơ chế.** GitHub Project ghi 37/45 task Done, 2 In Progress, 1 Review và 5 Todo. Build debug, server và pilot periodic trên emulator đã chạy được. Trong 20 lượt pilot SEM-41 có 8 lượt hợp lệ và 12 lượt bị loại. Cả 27 lượt đo chính trên emulator và 6 lượt trên OPPO đều chưa chạy. [Tổng hợp thực nghiệm](experiments/SUMMARY.md)

Phần còn thiếu để chứng minh đủ chủ đề là một lượt FCM data-only thật có log từ server tới lúc app cập nhật Room ở nền. Trước mắt nhóm có thể diễn tập bằng lệnh kiểm payload và bản ghi periodic. Các đầu ra nộp còn thiếu gồm báo cáo LaTeX/PDF, PPTX, APK bàn giao có checksum, video Drive và manifest gói ZIP. [Kế hoạch hoàn thiện](docs/PLAN.md#10-thứ-tự-hoàn-thiện-sau-rà-soát-1911) · [Kịch bản demo](slides/DEMO_SCRIPT.md)
