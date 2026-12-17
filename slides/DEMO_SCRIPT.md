# Kịch bản demo bằng video — Slide 5

Buổi trình bày 10 phút gồm cả hỏi đáp, một người nói. Demo là video đã quay trên OPPO Find X9 (Android 17) ngày 17/12/2026, không thao tác trực tiếp trên lớp. Ghi chép lượt quay `docs/evidence/SEM-53/OPPO_2026-12-17.md` nằm trong [PR #42](https://github.com/ThanhTris/Seminar-IE307/pull/42).

## File video

- Tên: `sem53-demo-10min.mp4`, 88 giây, H.264.
- SHA-256: `709f88c2ef739fe6aea0489bd8c23bbb5e498dc3cce0bac2d0c76bf898c7b131`.
- Không nằm trong Git. Người trình bày chép sẵn vào máy chiếu, phát được khi không có mạng.

## Trình tự (khoảng 2 phút)

1. Nói câu dẫn của slide 5 trong [SPEAKER_NOTES](SPEAKER_NOTES.md), khoảng 30 giây; nói câu "Sau video" khi video hết.
2. Phát video, không nói đè. Nếu cần chỉ tay thì chỉ số phiên bản ở góc trên:
   - Chỉ push: v1 → v2, app ở nền, không hiện thông báo.
   - Chỉ định kỳ: v2 → v3, đã cắt thời gian chờ.
   - Kết hợp: server cố ý bỏ gửi push, lịch định kỳ vẫn đưa v4 về.
3. Sang slide 6.

## Khi video không phát được

Ở lại slide 5 và chỉ ba ảnh từ trái sang phải, đọc lại ba dòng ở mục 2. Không mở app hay server trên lớp.

## Điều được nói và không được nói

- Đây là mỗi chế độ một lượt, máy đang sạc và nối USB: minh họa, không phải số đo.
- Không nêu độ trễ từ server đến máy, vì hai đồng hồ chưa được đối chiếu.
- Thí nghiệm E02 vẫn chưa chạy.
- `push_send_accepted` chỉ cho biết FCM đã nhận yêu cầu gửi. Máy nhận tín hiệu (`push_received`) và lưu bản tin (`snapshot_applied`) là hai mốc khác.
