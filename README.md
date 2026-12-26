# poteto

App theo dõi thói quen 30 ngày trên điện thoại: nước, bữa ăn, tập/nghỉ, giấc ngủ, thuốc lá và checklist hằng ngày.

<p><img src="docs/hom-nay.png" width="240" alt="Màn Hôm nay"> <img src="docs/du-lieu.png" width="240" alt="Màn Dữ liệu"></p>

## Cài đặt

| Máy | Cách lấy |
|---|---|
| iPhone | Mở https://luongpham789.github.io/poteto/ bằng Safari > Chia sẻ > Thêm vào MH chính |
| Android 8+ | [Tải poteto.apk](https://github.com/Luongpham789/poteto/releases/latest/download/poteto.apk) |

Chi tiết: [HUONG-DAN-CAI-DAT.md](HUONG-DAN-CAI-DAT.md)

## Tính năng

- Ghi một chạm, có hoàn tác, xem tiến độ và lịch 30 ngày
- Dùng được khi mất mạng
- Dữ liệu chỉ nằm trên điện thoại; sao lưu, khôi phục, xuất bảng Excel
- Tự cập nhật: bản web lấy bản mới khi mở lại, bản Android hỏi để tải và cài đè
- Gửi số liệu một ngày sang bot Telegram riêng (chỉ chủ bot dùng được)

## Mã nguồn

- `index.html`, `sw.js`, `manifest.webmanifest`: bản web, dùng chung cho Android
- `android/`: vỏ app Android
- `.github/workflows/android.yml`: tự dựng, chạy thử trên máy ảo và phát hành APK

Đăng bản mới: tăng `VER` trong `index.html` và tên cache trong `sw.js`.
