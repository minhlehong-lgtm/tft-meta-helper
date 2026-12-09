# TFT Meta Helper

> **Ứng dụng hỗ trợ Đấu Trường Chân Lý (Teamfight Tactics) trên Android** — Tra cứu xu hướng Meta, xây dựng bàn cờ lục giác, phân tích chọn lõi công nghệ và bảng ghép trang bị nhanh dành riêng cho **Mùa 19: Nhạc Hội Muôn Màu (Patch 19.1c)**.

---

## Tác giả & Liên hệ

- **Tác giả:** LêMinhTFT
- **Riot ID:** `Ayminh #yasuo`
- **Facebook:** [minh99812002](https://www.facebook.com/minh99812002/)
- **Góp ý & Báo lỗi:** `minhdz9981@gmail.com`

> *Sản phẩm nhằm mục đích giải trí, phi lợi nhuận và không có giá trị thương mại.*

---

## Tính năng chính

1. **Xu hướng Meta (Tier List):**
   - Tổng hợp **42 đội hình Meta Mùa 19** theo bậc (`S`, `A`, `B`), kèm các chỉ số thực chiến: *Vị trí trung bình, Tỉ lệ chọn, Tỉ lệ thắng, Top 4, Tổng số trận*.
   - Xem chi tiết từng bài với **4 mục trực quan**: *Tổng quát (bàn cờ xếp vị trí, biến thể đội hình, tạo tác)*, *Lộ trình xây dựng & tướng giữ đồ*, *Độ ưu tiên trang bị*, và *Mẹo xoay bài (Flex) & Khắc chế*.
   - Nút **Làm mới** ngay trong app để tải dữ liệu Meta mới nhất.
2. **Xây dựng đội hình (Team Builder):**
   - Bàn cờ lục giác `4×7` chuẩn TFT, hỗ trợ **nhấn giữ kéo-thả** để di chuyển/hoán đổi vị trí tướng.
   - **Kho trang bị kéo-thả trực tiếp** lên đầu tướng (tối đa 3 món/tướng), hỗ trợ **Ấn Tộc/Hệ** và chỉnh cấp sao (`1★ / 2★ / 3★`).
   - Tự động tính mốc kích hoạt Tộc/Hệ, gợi ý tướng bổ sung kích hệ, lưu bài tủ lâu dài trên máy và **chia sẻ/nhập mã đội hình**.
3. **Chọn Lõi Công Nghệ:**
   - **So sánh 3 lõi:** Chọn tối đa 3 lõi xuất hiện trong ván theo vòng (`2-1`, `3-2`, `4-2`) để xếp hạng gợi ý theo khung bài đang xây dựng và xem chiến thuật *Nên lấy / Nên đổi*.
   - **Danh sách Lõi:** Lọc nhanh theo bậc (**Bạc**, **Vàng**, **Kim Cương**) và tìm kiếm theo hiệu ứng.
4. **Tra cứu nhanh (Trang bị • Tướng & Hệ • Roll & Bể):**
   - **Trang bị:** Lưới icon toàn bộ trang bị Mùa 19, lọc theo 9 mảnh cơ bản; chạm vào từng món để xem chỉ số, công thức 2 mảnh ghép và mô tả chi tiết.
   - **Tướng & Hệ:** Đầy đủ **94 tướng** (bao gồm 4 tướng 7 vàng và **32 tướng Mở Khóa**), lọc theo giá vàng (`1–7`), lọc theo **Tộc/Hệ**, lọc riêng **Mở khóa**, bật/tắt mô tả kỹ năng & năng lượng.
   - **Roll & Bể:** Thanh trượt mô phỏng tỉ lệ Roll tướng từ cấp `3–10` và số bản sao tối đa trong bể tướng.

---

## Điểm mạnh

- **Gọn nhẹ & Mở nhanh trong trận:** Tối ưu cho màn hình dọc điện thoại, cache offline bằng `DataStore` nên mở lên dùng tức thì kể cả khi mạng yếu.
- **Tối ưu hiệu năng cao:** Giao diện Dark Mode dịu mắt, tối ưu tải & cuộn ảnh mượt mà cho các dòng máy Android màn hình 120Hz (OPPO ColorOS, Xiaomi HyperOS...).
- **Thao tác trực quan:** Kéo-thả trực tiếp trang bị và vị trí tướng trên bàn cờ lục giác, nạp thẳng bài Meta sang Builder chỉ với 1 chạm.
- **Cập nhật tự động:** Dữ liệu Meta và mùa giải được đồng bộ định kỳ từ GitHub mà không cần cài lại file APK.

## Hạn chế hiện tại

- **Chưa hỗ trợ Overlay nổi trên game:** Ứng dụng chạy độc lập (cần chuyển qua lại giữa game TFT và app hoặc dùng chế độ chia đôi màn hình / cửa sổ nổi của điện thoại).
- **Dữ liệu thống kê Meta theo chu kỳ:** Chỉ số đội hình cập nhật theo chu kỳ đồng bộ trên GitHub chứ chưa kết nối trực tiếp lịch sử đấu cá nhân qua Riot Account API.
- **Phạm vi dữ liệu:** Hiện đang tối ưu cho **Mùa 19 (Patch 19.1c)**; một vài tướng ít xuất hiện có thể chưa đầy đủ toàn bộ biến thể nâng cao.

## Lộ trình cập nhật sắp tới

- [ ] **Xuất ảnh đội hình (Share Image):** Chụp nhanh bàn cờ lục giác thành ảnh đẹp để chia sẻ lên Facebook/Zalo.
- [ ] **Chế độ Cửa sổ nổi (Floating Overlay):** Hỗ trợ tra cứu nhanh ngay khi đang ở trong màn hình trận đấu TFT.
- [ ] **Tự động cập nhật Patch mới:** Nâng cấp đồng bộ đầy đủ dữ liệu trang bị tạo tác (Artifacts), trang bị Ánh Sáng và tự động thích ứng khi Riot ra mắt Mùa 20.
- [ ] **Gợi ý ghép đồ từ mảnh đang có:** Nhập các mảnh đồ nhặt được ở vòng đánh quái để app đề xuất luôn các bài Meta phù hợp nhất.

---

## Hướng dẫn cài đặt lên điện thoại Android

1. Mở mục **[Actions](../../actions)** của dự án trên GitHub.
2. Chọn lần chạy **Build Android APK** mới nhất có dấu tích xanh.
3. Cuộn xuống mục **Artifacts** ở cuối trang và tải về **`TFT-Meta-Helper-debug-apk`**.
4. Giải nén file `.zip` vừa tải để lấy file `app-debug.apk`.
5. Chép `app-debug.apk` sang điện thoại Android và mở để cài đặt *(bật tùy chọn cho phép cài ứng dụng từ nguồn không xác định nếu Android yêu cầu)*.

---

## Bản quyền

Copyright © 2026 **LêMinhTFT**. Phát hành theo giấy phép [MIT License](LICENSE) cho mục đích cộng đồng và phi thương mại.
