# Lời dẫn 10 phút (bài nói của Trí, app "Tin tức")

Một người nói, khoảng 7:30 cho phần trình bày, còn lại dành cho hỏi đáp. Lời dẫn là bài nói do Trí soạn; ở chỗ demo, giờ thật của lần quay 18/12/2026 đã được điền vào. Các ghi chú trong ngoặc vuông là điều cần nói thật hoặc lưu ý, không phải lời đọc.

| Slide | Mốc | Nội dung |
|---:|---|---|
| 1 | 0:00–0:50 | Đọc tin lúc mất mạng, không reo chuông |
| 2 | 0:50–1:40 | Mất mạng vẫn đọc được: nhờ cuốn sổ trong máy |
| 3 | 1:40–3:00 | Cách 1: tự hẹn giờ đi hỏi + Demo A |
| 4 | 3:00–4:25 | Cách 2: tín hiệu ngầm, không chuông + Demo B |
| 5 | 4:25–4:55 | Cách 3: kết hợp cả hai, tín hiệu đến bình thường + Demo C phần 1 |
| 6 | 4:55–5:35 | Cách 3: nếu tín hiệu không đến, lịch hẹn giờ lấy bù + Demo C phần 2 |
| 7 | 5:35–6:40 | So sánh ưu và nhược điểm |
| 8 | 6:40–7:30 | Làm app thì chọn cách nào? |
| Phụ lục | khi có câu hỏi | Hỏi đáp |

## Slide 1. Đọc tin lúc mất mạng, không reo chuông (0:00–0:50)

Chào thầy và các bạn. Hôm nay mình đại diện nhóm trình bày phần thuyết trình của nhóm.
Hãy thử tưởng tượng khi chúng ta đang ở trong thang máy, hoặc một nơi nào đó mạng rất yếu. Chúng ta muốn mở app tin tức lên đọc để giết thời gian, và điều chúng ta mong muốn là thấy ngay những bài báo mới vừa đăng sáng nay — chứ không phải màn hình quay vòng tròn báo "Không có mạng" hay tin cũ từ hôm qua.
Nhưng mặt khác, tin tức được đăng liên tục cả ngày. Chúng ta không muốn cứ mỗi lần có bài mới là điện thoại lại kêu ting ting, hiện thông báo làm phiền liên tục — và cũng không ai mở app đó suốt cả ngày chỉ để chờ cập nhật tin mới.
Vậy bài toán đặt ra là: khi app Tin tức đang đóng trên màn hình, làm sao âm thầm tải sẵn bài mới về máy, không reo chuông làm phiền, để lúc mất mạng mở ra vẫn đọc được ngay? Hôm nay mình sẽ giới thiệu đến thầy và các bạn chủ đề Tìm nạp nền và thông báo đẩy im lặng trên Android.

## Slide 2. Mất mạng vẫn đọc được: nhờ cuốn sổ trong máy (0:50–1:40)

Đầu tiên, mình nhìn nhanh xem app Tin tức làm sao để mất mạng vẫn đọc được.
Các bạn cứ tưởng tượng trong điện thoại có sẵn một cuốn sổ lưu tin. Mỗi lần chúng ta bấm mở app, app không đợi lên mạng tải bài — mà lật ngay cuốn sổ trong máy ra cho chúng ta đọc. Nhờ vậy, kể cả khi ở nơi mất sóng thì bài báo vẫn nằm sẵn ở đó.
Để cuốn sổ đó luôn có bài mới khi app đang đóng, mỗi lần được Android cho phép chạy ở phía sau, app chỉ làm đúng 3 việc rất gọn:
1. Hỏi server: "Có bài nào mới hơn bản tôi đang giữ không?" Nếu chưa có thì dừng lại ngay; nếu có rồi thì mới sang bước 2.
2. Kiểm tra số phiên bản: chỉ chép vào sổ nếu bài mới hơn bản đang có, để tin cũ đến trễ không bao giờ đè lên tin mới.
3. Lưu xong vào cuốn sổ trong máy.
Cái khó trên Android là: hệ điều hành không cho app đang đóng muốn chạy lúc nào thì chạy vì rất tốn pin. App chỉ được xin chạy, còn chạy lúc nào là hệ điều hành quyết định. Và để đánh thức app xin hệ điều hành cho chạy, chúng ta có 3 cách sau.

## Slide 3. Cách 1: tự hẹn giờ đi hỏi + Demo A (1:40–3:00)

Cách 1 là tìm nạp định kỳ — nói đơn giản là tự hẹn giờ đi hỏi.
Cách này giống như cứ cách một khoảng thời gian, app tự chạy và hỏi server xem có bài mới chưa; nếu có thì sẽ cập nhật. Trên Android, app có thể đặt lịch hẹn này, nhưng khoảng cách ngắn nhất hệ điều hành cho phép là 15 phút một lần.
Nhưng thực tế cách này gặp hai vấn đề:
* Một là hẹn 15 phút không có nghĩa cứ đúng 15 phút là được chạy. Hệ điều hành có quyền gom việc lại hoặc lùi giờ để tiết kiệm pin. Nên nếu server có bài mới mà chưa tới lượt chạy, mình đành phải chờ và chưa được cập nhật ngay.
* Hai là tốn công đi hỏi uổng: Có khi suốt vài tiếng server không đăng gì nhưng app vẫn phải thức dậy đi hỏi. Một nghiên cứu năm 2017 trên ứng dụng Mendeley cho thấy trong 100.000 lần tự đi hỏi thì có tới 96.792 lần chẳng có gì mới. Trên chiếc điện thoại thật của nhóm chạy thử 90 phút, app được cho đi hỏi 5 lần: chỉ lần đầu có bài mới, còn 4 lần sau đều về tay không.
[Lời dẫn demo]
"Như hình/đoạn demo ở đây: lúc 20:40, máy đang ở Bản 1 và mình thoát app ra ngoài, sau đó server đăng Bản 2. Mình không đụng vào máy, đến 20:56 Android tự cho chạy và tải sẵn Bản 2 — lúc bật chế độ máy bay mở lại app, bài mới đã nằm sẵn trong máy."
[Giờ thật: đăng ký lịch 20:40:49, Android tự chạy 20:56:01, tức cách khoảng 15 phút 12 giây.]

## Slide 4. Cách 2: tín hiệu ngầm, không chuông + Demo B (3:00–4:25)

Để khắc phục tình trạng đi hỏi uổng công như vậy, chúng ta sang Cách 2: thông báo đẩy im lặng.
Lần này ta làm ngược lại: ngay khi server đăng bài mới, server sẽ gửi một tín hiệu ngầm xuống điện thoại để báo cho app biết mà đi cập nhật bài mới.
Chỗ này rất dễ nhầm: đây không phải thông báo bình thường như thông báo Facebook hay Messenger. Thông báo bình thường sẽ hiện ra màn hình và kêu chuông; còn đây là tín hiệu ngầm, hoàn toàn không hiện gì ra màn hình của chúng ta, chỉ âm thầm báo hiệu cho app biết để chạy nền cập nhật tin mới.
Và một điều rất quan trọng: khi có tín hiệu từ server thì không có nghĩa trong app của chúng ta đã có tin mới ngay. Để bài mới thật sự nằm trong máy, vẫn phải đi qua đủ 4 bước:
1. Bên chuyển tin đồng ý gửi tín hiệu.
2. Điện thoại nhận được tín hiệu.
3. Android cho phép app chạy.
4. App tải và lưu xong bài mới vào cuốn sổ.
Vì vậy, trong 4 bước này nếu một bước nào đó không thực hiện được — chẳng hạn tín hiệu bị thất lạc hoặc bị hoãn — thì app sẽ chưa cập nhật được tin mới.
[Lời dẫn demo]
"Ở demo Cách 2: máy đang ở Bản 2 và thoát ra màn hình chính. Khi server đăng Bản 3 và gửi tín hiệu ngầm, các bạn thấy thanh thông báo phía trên không có thông báo nào từ app. Nhưng mở app lên là có ngay Bản 3 cùng 4 bước đã hoàn tất. Mình lưu ý nhỏ: đoạn này quay lúc máy đang cắm sạc nên chỉ để minh họa cách hoạt động, không phải khẳng định cách này lúc nào cũng nhanh."
[Giờ thật: server đăng Bản 3 lúc 23:34:47 giờ laptop; máy ghi nhận tín hiệu và lưu Bản 3 lúc 23:34:50 giờ máy; trước đó ô "Có tín hiệu" còn xám. Hai đồng hồ chưa đồng bộ nên không nói độ trễ.]

## Slide 5. Cách 3: kết hợp cả hai, tín hiệu đến bình thường + Demo C phần 1 (4:25–4:55)

Để giải quyết nhược điểm của cả hai cách trên, chúng ta dùng Cách 3: kết hợp cả hai lại — bật song song tín hiệu ngầm và lịch hẹn giờ định kỳ. Bình thường có tín hiệu ngầm thì app lấy bài sớm.
[Lời dẫn demo]
"Ở demo Cách 3, phần đầu: máy bật chế độ kết hợp ở Bản 3. Lúc 23:36:52, server đăng Bản 4 và gửi tín hiệu ngầm, máy nhận tín hiệu và lưu Bản 4 lúc 23:36:54."
[Giờ thật: đăng ký lịch 23:35:27 (lượt đầu giữ Bản 3); Bản 4: laptop 23:36:52, máy lưu 23:36:54. Hai đồng hồ chưa đồng bộ nên không nói độ trễ.]

## Slide 6. Cách 3: nếu tín hiệu không đến, lịch hẹn giờ lấy bù + Demo C phần 2 (4:55–5:35)

Còn nếu tín hiệu bị sót hoặc thất lạc, lịch hẹn giờ sẽ đứng phía sau làm lưới an toàn, tự đi lấy bài về bù lại.
[Lời dẫn demo]
"Bây giờ giả lập tín hiệu bị mất: lúc 23:37:28, server đăng Bản 5 nhưng nhóm cố tình KHÔNG gửi tín hiệu ngầm, bằng một công tắc trên server, để giả lập tín hiệu bị mất hoặc thất lạc. Máy không hề biết có Bản 5 nên chưa đổi, nhưng đến 23:50:27, lịch hẹn giờ tự chạy và kéo được Bản 5 về bù lại."
Tuy nhiên, kết hợp không phải phép màu: nếu điện thoại đang ngủ sâu ở chế độ tiết kiệm pin, hoặc chúng ta tự tay bấm buộc dừng ứng dụng trong phần Cài đặt, thì cả hai cách đều phải chờ. Kết hợp chỉ giúp tăng cơ hội đồng bộ khi một đường gặp sự cố và Android cho phép chạy.
[Giờ thật: Bản 5 đăng 23:37:28 không gửi tín hiệu, Android tự chạy và lưu 23:50:27, khoảng 15 phút sau khi đăng ký lịch 23:35:27.]

## Slide 7. So sánh ưu và nhược điểm (5:35–6:40)

Nhìn lại cả 3 cách vừa xem, mỗi cách đều có ưu và nhược điểm rõ ràng:
* Cách 1 — Tự hẹn giờ đi hỏi:
* Ưu điểm: Đơn giản, dễ làm, tự chạy đều mà không cần hệ thống gửi tín hiệu từ máy chủ.
* Nhược điểm: Phải chờ tới lượt Android cho chạy nên dễ chậm, và đi hỏi uổng công rất nhiều khi chưa có bài mới.
* Cách 2 — Tín hiệu ngầm không chuông:
* Ưu điểm: Giảm hẳn những lần đi hỏi uổng công, cập nhật sớm hơn khi điều kiện thuận lợi và không làm phiền người dùng bằng chuông.
* Nhược điểm: Phụ thuộc hoàn toàn vào tín hiệu gửi xuống — nếu tín hiệu bị lỗi gửi, bị trễ hoặc thất lạc thì máy đứng yên ở bản cũ.
* Cách 3 — Kết hợp cả hai:
* Ưu điểm: Vừa có cơ hội cập nhật sớm nhờ tín hiệu ngầm, vừa có lịch hẹn giờ làm lưới an toàn phòng khi tín hiệu bị sót.
* Nhược điểm: Hệ thống phức tạp hơn để quản lý cả hai đường, và vẫn phải tuân theo quy định tiết kiệm pin của Android — không tự vượt qua được chế độ ngủ sâu hay khi người dùng buộc dừng app.
[Lưu ý: 'giảm số lần đi hỏi uổng' của Cách 2 là đặc điểm thiết kế, nhóm chưa đo.]

## Slide 8. Làm app thì chọn cách nào? (6:40–7:30)

Vậy sau này khi chúng ta tự làm một ứng dụng trên Android cần tải sẵn dữ liệu âm thầm lúc đang đóng, nên chọn cách nào?
* Chọn Tự hẹn giờ định kỳ khi dữ liệu ít thay đổi, người dùng chờ chậm một chút cũng không sao và mình muốn hệ thống gọn nhẹ nhất — ví dụ như tải danh mục sản phẩm mới hay cập nhật dữ liệu mỗi ngày một lần.
* Chọn Tín hiệu ngầm không chuông khi dữ liệu đổi bất chợt, muốn lấy sớm mà không làm phiền người dùng — ví dụ như app ghi chú đồng bộ giữa máy tính và điện thoại (bạn vừa sửa ghi chú trên máy tính thì điện thoại tự cập nhật ngầm theo), hoặc app nghe nhạc tự cập nhật danh sách phát bạn vừa thêm trên máy tính.
* Chọn Kết hợp cả hai khi muốn an toàn nhất, vừa cập nhật sớm lúc thuận lợi vừa không sợ bị sót dữ liệu nếu tín hiệu gặp trục trặc — ví dụ như app đọc tin tức ngoại tuyến, app dự báo thời tiết hay app cập nhật tỷ giá, giá vàng.

## Phụ lục. Hỏi đáp hỏi đáp (khi có câu hỏi)

Chỉ mở khi có câu hỏi. Nói đúng số đo ở khung trái, không nói độ trễ.

## Nguồn số liệu

- Demo A/B/C: `docs/evidence/SEM-56/DEMO_2026-12-18.md` (PR app "Tin tức") và ảnh trong `docs/evidence/SEM-56/images/`.
- Mendeley 96.792/100.000: Simon và cộng sự (2017). OPPO 90 phút: log run-03 (SEM-45).
- Số đo của nhóm ở phụ lục: `experiments/results.csv`, `experiments/SUMMARY.md`, `docs/TEST_GUIDE.md`.
