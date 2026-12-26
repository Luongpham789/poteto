# poteto

App theo dõi sức khỏe và thói quen trên điện thoại theo chu kỳ 30 ngày. Lần đầu mở, bạn trả lời 8 câu để nhận lộ trình riêng, hoặc tự chọn mục muốn theo dõi: nước, tập luyện, bữa ăn, thuốc lá, giấc ngủ, cơ thể, checklist.

Mốc nước, năng lượng, bài tập và lời khuyên tính theo quy tắc có sẵn trong app (không gọi A.I, không gửi dữ liệu đi), chỉ để tham khảo và không thay lời khuyên bác sĩ. Đau hoặc có bệnh nền thì hỏi bác sĩ.

<p><img src="docs/chao.png" width="240" alt="Màn chào"> <img src="docs/hom-nay.png" width="240" alt="Màn Hôm nay"> <img src="docs/lo-trinh.png" width="240" alt="Lộ trình riêng"></p>

## Cài đặt

| Máy | Cách lấy |
|---|---|
| iPhone | Mở https://luongpham789.github.io/poteto/ bằng Safari > Chia sẻ > Thêm vào MH chính |
| Android 8+ | [Tải poteto.apk](https://github.com/Luongpham789/poteto/releases/latest/download/poteto.apk) |

Chi tiết: [HUONG-DAN-CAI-DAT.md](HUONG-DAN-CAI-DAT.md)

## Tính năng

- Phỏng vấn mục tiêu (giảm cân, tăng cơ, khỏe hơn, bỏ thuốc), tuổi, chiều cao, cân nặng, tình trạng sức khỏe, chỗ đau, thời gian tập, dụng cụ, ăn chay
- Lịch tập 30 ngày theo hồ sơ, tránh chỗ đau, có khởi động, hình minh họa và số phút ước theo bài; chấm Dễ / Vừa / Quá sức để chỉnh số hiệp
- BMI theo mốc người châu Á, mốc nước, năng lượng ước tính, giấc ngủ; ghi cân nặng, vòng eo (có mốc béo bụng), số bước và xem biểu đồ cân nặng
- Lịch dạng tháng; theo dõi thêm thuốc lá, rượu bia
- Nhận xét theo số liệu 7 ngày
- Tự chọn mục theo dõi, ngày bắt đầu, mốc nước; thêm mục checklist riêng; tập theo lịch mẫu hoặc tự tập
- Ghi một chạm, có hoàn tác, xem tiến độ và lịch 30 ngày
- Dùng được khi mất mạng
- Dữ liệu chỉ nằm trên điện thoại; sao lưu, khôi phục, xuất bảng Excel
- Tự cập nhật: bản web lấy bản mới khi mở lại, bản Android hỏi để tải và cài đè
- Tuỳ chọn: gửi số liệu một ngày sang bot Telegram của riêng bạn (bot không kèm trong repo)

## An toàn

- Đau ngực, khó thở khi vận động hoặc bác sĩ dặn hạn chế: app chưa đưa bài tập, khuyên đi khám trước
- Có bệnh nền hoặc đang mang thai: chỉ bài nhẹ, không đặt mốc nước, năng lượng, không gợi ý món ăn
- Người mang thai không bị xếp loại BMI; dưới 18 tuổi hoặc BMI bình thường thì không đặt mục tiêu giảm cân
- Quy tắc này chưa được bác sĩ thẩm định

## Căn cứ

BMI: Bộ Y tế, QĐ 2892/QĐ-BYT (2022). Vận động: WHO 2020. Nước: Viện Dinh dưỡng 2012. Giấc ngủ: AASM. Năng lượng: công thức Mifflin-St Jeor. Vòng eo: QĐ 2892/QĐ-BYT. Rượu bia: [WHO/Europe 2023](https://www.who.int/europe/news/item/04-01-2023-no-level-of-alcohol-consumption-is-safe-for-our-health).

## Chưa có

- Không đọc được Apple Health / Google Fit, không tự đếm bước (nhập tay)
- Không tự nhắc theo giờ
- Không tính calo từng món ăn

## Mã nguồn

- `index.html`, `sw.js`, `manifest.webmanifest`: bản web, dùng chung cho Android
- `android/`: vỏ app Android
- `.github/workflows/android.yml`: tự dựng, chạy thử trên máy ảo và phát hành APK

Đăng bản mới: tăng `VER` trong `index.html` và tên cache trong `sw.js`.
