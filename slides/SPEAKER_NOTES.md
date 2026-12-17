# Lời dẫn Seminar IE307

Chủ đề 12 về tìm nạp nền và thông báo đẩy im lặng trên Android. Một người nói, buổi 10 phút gồm cả hỏi đáp: 7 slide trong 8:00, còn lại dành cho câu hỏi. Khung giờ là phân bổ dự kiến, chưa được bấm giờ khi diễn tập. Slide phụ lục không tính giờ.

Video demo `sem53-demo-10min.mp4` (88 giây, H.264) lưu ngoài Git trên máy người trình bày.

| Slide | Khung giờ | Nội dung |
| --- | --- | --- |
| 1 | 00:00–00:40 | Bài toán |
| 2 | 00:40–02:00 | Đưa tin về máy: có hai cách |
| 3 | 02:00–03:10 | Cách 1, tự đi hỏi: không đúng giờ |
| 4 | 03:10–04:20 | Cách 2, được báo: qua bốn mốc mới tới |
| 5 | 04:20–06:05 | App thử ba cách trên điện thoại thật |
| 6 | 06:05–07:20 | App chạy được. Đo được tới đâu? |
| 7 | 07:20–08:00 | Chọn cơ chế |
| 8 | khi có câu hỏi | Phụ lục hỏi đáp |

## 1. Bài toán

Chào thầy cô và các bạn. Em đại diện nhóm trình bày chủ đề 12: tìm nạp nền và thông báo đẩy im lặng trên Android. Thử hình dung lớp vừa dời phòng thi, nhưng bạn đang không mở ứng dụng. Lần sau mở lên, bạn muốn thấy ngay phòng mới, kể cả khi mạng đang yếu. Muốn vậy, dữ liệu phải về máy từ trước, trong lúc ứng dụng ở nền. Đó là câu hỏi xuyên suốt: khi ứng dụng ở nền, bản tin mới đến máy bằng cách nào, và Android cho phép đến đâu? Để trả lời, nhóm làm một ứng dụng bảng tin môn học. Ảnh bên phải chụp trên điện thoại thật: bản tin phiên bản 2 đã được lưu nhờ một tín hiệu push, không hiện thông báo nào.

Nguồn: docs/evidence/SEM-53/OPPO_2026-12-17.md (PR #42)

## 2. Đưa tin về máy: có hai cách

Vậy đưa tin về máy bằng cách nào? Có hai cách để bắt đầu một lần cập nhật. Cách thứ nhất là tìm nạp định kỳ: ứng dụng đăng ký một lịch với WorkManager, đến lượt thì tự hỏi server xem có gì mới. Cách này đơn giản, không cần dịch vụ bên ngoài, nhưng phải hỏi cả khi không có gì thay đổi. Cách thứ hai là push im lặng: khi có tin mới, server nhờ Firebase Cloud Messaging gửi một gói chỉ có dữ liệu. Không có tiêu đề, không chuông, người dùng không thấy gì. Gói này không chở bản tin, nó chỉ báo rằng hãy đi lấy. Ứng dụng nhận trong một khoảng thời gian ngắn, nên nó giao việc tải cho WorkManager. Vì vậy cả hai cách đi chung một đường như sơ đồ. Worker gọi HTTP GET kèm ETag; nếu không đổi, server trả 304 và không gửi lại nội dung. Nếu có bản mới, ứng dụng kiểm tra số phiên bản rồi ghi vào Room trong một giao dịch, nên bản cũ đến muộn không ghi đè được bản mới. Giao diện chỉ đọc từ Room, vì thế mở app lên là thấy ngay. Chế độ Kết hợp bật cả lịch lẫn push.

Nguồn: docs/SYNC_CORE_API.md, docs/PERIODIC.md, docs/PUSH.md

## 3. Cách 1, tự đi hỏi: không đúng giờ

Trước hết xem cách thứ nhất, tự đi hỏi, tốt tới đâu. Điểm dễ hiểu nhầm nhất là 15 phút là khoảng lặp tối thiểu, không phải đồng hồ hẹn giờ. Đây là một lượt chạy thử 90 phút trên OPPO Find X9. Trục ngang là số phút, mỗi chấm là một lần worker thật sự chạy. Có năm lần chạy. Lần đầu server trả 200 và máy lưu phiên bản 5; bốn lần sau server trả 304 nên máy giữ nguyên. Các chấm không nằm đúng vạch 15, 30, 45: thời điểm chạy do Android và WorkManager chọn, ứng dụng chỉ đăng ký được yêu cầu. Hôm quay demo cũng vậy: đăng ký lúc 14 giờ 05, đến 14 giờ 20 worker mới chạy. Bốn lần 304 còn cho thấy cái giá của việc hỏi định kỳ: trong lượt này, bốn trên năm lần hỏi không có gì mới. Nếu dữ liệu cần đến sớm hơn, chỉ chỉnh lịch là không đủ, vì không thể đặt thấp hơn 15 phút.

Nguồn: experiments/pilots/run-sem42-oppo-e01-03, docs/evidence/SEM-45/CHECKS.md

## 4. Cách 2, được báo: qua bốn mốc mới tới

Hỏi theo lịch thì không đúng giờ và hay uổng. Vậy để server chủ động báo thì sao? Nhanh hơn, vì có tin mới server mới báo. Nhưng phải tách bốn mốc. Một, Firebase chấp nhận yêu cầu gửi. Hai, ứng dụng trên máy nhận được tín hiệu. Ba, Android cho worker chạy. Bốn, bản tin được lưu. Khi Firebase trả về mã tin nhắn, ta mới ở mốc một, chưa biết gì về điện thoại. Vì vậy ứng dụng ghi nhật ký riêng cho từng mốc, và khi có lỗi thì biết nó đứt ở đâu. Ở lượt quay trên OPPO, ứng dụng đang ở nền, nhận tín hiệu lúc 14 giờ 02 phút 54 và lưu xong phiên bản 2 trong cùng giây đó, tính theo đồng hồ của điện thoại. Đây là một lượt minh họa, không phải số đo độ trễ. Nhóm dùng ưu tiên thường, nên khi máy ngủ sâu tín hiệu có thể bị hoãn. Và nếu người dùng buộc dừng ứng dụng, cả push lẫn lịch đều không chạy cho đến khi mở lại. Tóm lại, mỗi cách đều có điểm yếu: tự đi hỏi thì chậm, còn chờ được báo thì tin báo có thể trễ hoặc lạc.

Nguồn: docs/evidence/SEM-53/OPPO_2026-12-17.md (PR #42), docs/setup/FCM_SENDER.md

## 5. App thử ba cách trên điện thoại thật

Vì vậy nhóm em làm app bảng tin này để thử cả ba cách trên điện thoại thật: chỉ chờ được báo, chỉ tự đi hỏi, và kết hợp cả hai. Cách kết hợp là đường dự phòng của nhóm: bình thường nhờ push cho nhanh, lỡ tin báo bị lạc thì lịch tự đi hỏi bù lại. Mọi người nhìn số phiên bản ở góc trên. Đoạn cuối, nhóm cố tình không gửi tin báo để xem app có còn lấy được bản mới không. **[PHÁT VIDEO sem53-demo-10min.mp4, 88 giây. Không nói đè. Nếu video lỗi: chỉ ba ảnh trên slide theo thứ tự trái sang phải.]** **[Sau video]** Ở đoạn cuối, không có tin báo mà app vẫn lấy được bản mới, tuy phải đợi.

Nguồn: docs/evidence/SEM-53/OPPO_2026-12-17.md (PR #42)

## 6. App chạy được. Đo được tới đâu?

Video cho thấy app chạy được. Còn nhanh và ổn định tới đâu? Em nói đúng những gì nhóm có. Nhóm có 23 lượt chạy thử, gọi là pilot, trong đó 10 lượt hợp lệ và hoàn tất, 13 lượt không hợp lệ. Bộ đo chính theo kế hoạch gồm 33 lượt, nhưng chưa lượt nào đủ điều kiện, nên nhóm không công bố độ trễ hay tỷ lệ thành công, và thí nghiệm đo push vẫn chưa chạy. Phần đã kiểm chắc là mã nguồn: 52 kiểm thử đơn vị, 7 kiểm thử giao diện và 22 kiểm thử server đều đạt. Video vừa xem là mỗi chế độ một lượt, máy đang sạc và nối USB, nên không suy ra được cho máy khác hay cho lúc chạy pin. Để có một mốc tham chiếu bên ngoài: nghiên cứu của Simon và cộng sự trên ứng dụng Mendeley ghi nhận 96.792 trên 100.000 chu kỳ đồng bộ không có gì mới. Con số đó của ứng dụng khác, nhưng gợi ý rằng nên đếm xem bao nhiêu lần hỏi thật sự đem về dữ liệu.

Nguồn: experiments/results.csv, experiments/SUMMARY.md, docs/TEST_GUIDE.md, Simon và cộng sự (2017)

## 7. Chọn cơ chế

Quay lại câu hỏi đầu bài: làm sao đưa tin mới về máy? Câu trả lời là chọn theo độ mới mà người dùng cần. Dữ liệu chờ được thì dùng định kỳ. Server biết đúng lúc có tin mới thì dùng push im lặng. Cần thêm một đường bù khi push không tới thì dùng kết hợp, nhưng lúc chạy vẫn do Android quyết định. Điều mong mọi người nhớ: tín hiệu đến chưa phải là dữ liệu đã đến; hãy kiểm tra ở mốc dữ liệu được lưu. Em xin cảm ơn, mời thầy cô và các bạn đặt câu hỏi.

Nguồn: docs/PRESENTATION_PLAN.md

## 8. Phụ lục hỏi đáp

Chỉ mở khi có câu hỏi.

Nguồn: docs/PRESENTATION_PLAN.md, docs/SCOPE.md
