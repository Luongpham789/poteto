# poteto

App theo dõi thói quen trên điện thoại theo chu kỳ 30 ngày. Lần đầu mở, bạn tự chọn mục muốn theo dõi: nước, tập luyện, bữa ăn, thuốc lá, giấc ngủ, checklist.

Mốc nước và lịch tập mẫu chỉ để tham khảo. Đau hoặc có bệnh nền thì hỏi bác sĩ.

<p><img src="docs/chao.png" width="240" alt="Màn chào"> <img src="docs/hom-nay.png" width="240" alt="Màn Hôm nay"> <img src="docs/du-lieu.png" width="240" alt="Màn Dữ liệu"></p>

## Cài đặt

| Máy | Cách lấy |
|---|---|
| iPhone | Mở https://luongpham789.github.io/poteto/ bằng Safari > Chia sẻ > Thêm vào MH chính |
| Android 8+ | [Tải poteto.apk](https://github.com/Luongpham789/poteto/releases/latest/download/poteto.apk) |

Chi tiết: [HUONG-DAN-CAI-DAT.md](HUONG-DAN-CAI-DAT.md)

## Tính năng

- Tự chọn mục theo dõi, ngày bắt đầu, mốc nước; thêm mục checklist riêng
- Tập theo lịch mẫu cho người mới hoặc tự tập và đánh dấu
- Ghi một chạm, có hoàn tác, xem tiến độ và lịch 30 ngày
- Dùng được khi mất mạng
- Dữ liệu chỉ nằm trên điện thoại; sao lưu, khôi phục, xuất bảng Excel
- Tự cập nhật: bản web lấy bản mới khi mở lại, bản Android hỏi để tải và cài đè
- Tuỳ chọn: gửi số liệu một ngày sang bot Telegram của riêng bạn (bot không kèm trong repo)

## Mã nguồn

- `index.html`, `sw.js`, `manifest.webmanifest`: bản web, dùng chung cho Android
- `android/`: vỏ app Android
- `.github/workflows/android.yml`: tự dựng, chạy thử trên máy ảo và phát hành APK

Đăng bản mới: tăng `VER` trong `index.html` và tên cache trong `sw.js`.
