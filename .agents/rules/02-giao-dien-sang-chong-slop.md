---
name: 02-giao-dien-sang-chong-slop
trigger: always_on
description: Quy chuẩn giao diện sáng sủa, đẹp hiện đại, dịu mắt cho giảng viên và người lớn tuổi; quy tắc chống AI Slop và chống UI bị "nhựa" cho Java Swing.
---

# Quy chuẩn Giao diện Sáng, Dịu mắt & Chống AI Slop

Trước khi thiết kế hoặc chỉnh sửa bất kỳ `*Form.form` / `*Form.java` nào, **BẮT BUỘC** đọc `DESIGN.md` tại gốc dự án và kiểm tra bằng skill `no-ai-design-slop`.

## 1. Nguyên tắc Thị giác Cốt lõi (Phục vụ mọi lứa tuổi, đặc biệt thầy cô giáo)
- **Giao diện Sáng, Dịu mắt (Light Mode):** Dùng **1 tệp JAR `flatlaf-3.8.jar` (`FlatLightLaf.setup()`)**. Phân lớp bằng 3 sắc độ sáng nhẹ:
  - Nền tổng cửa sổ (`bg-canvas`): `#F4F6F9`
  - Thanh điều hướng trái (`bg-sidebar`): `#EEF2F7` (đặt trong `JScrollPane` để không bị tràn ở độ phân giải laptop `1366x768`)
  - Vùng nhập liệu / Bảng `JTable` (`bg-surface`): `#FFFFFF` kèm viền mảnh `#D8E0EA`
- **Độ tương phản & Cỡ chữ chuẩn WCAG AA (`>= 4.5:1`):**
  - Chữ chính: `#111827`, chữ phụ: `#475569`, chữ chú thích dịu: `#526071` *(tất cả đều đạt >= 5.7:1 trên mọi màu nền sáng của app)*.
  - Font chuẩn: `Segoe UI` (`SansSerif` fallback), dùng đơn vị Java Swing **`pt`** với `Font.PLAIN` và `Font.BOLD` (không dùng semi-bold hay CSS `line-height`).
  - Cỡ chữ nội dung, ô nhập, nút bấm và bảng tối thiểu **`13pt–14pt`**; tiêu đề màn hình `20pt Bold`; chiều cao hàng `JTable` tối thiểu **`30px`** có sọc xen kẽ `#F8FAFC`; ô nhập liệu và nút cao **`34px–36px`**.
  - Cột tiền tệ, số lượng trong `JTable` luôn căn phải và định dạng rõ hàng nghìn (`15.000 đ`).
- **5 Trạng thái máy tách biệt rõ ràng (cả màu sắc lẫn nhãn chữ tiếng Việt):**
  1. `TRONG` (*Trống / Sẵn sàng*): nền `#ECFDF5`, chữ/viền `#15803D`.
  2. `DANG_SU_DUNG` (*Đang sử dụng / Đang học*): nền `#EFF6FF`, chữ/viền `#1D4ED8`.
  3. `BAO_TRI` (*Bảo trì*): nền `#FFFBEB`, chữ/viền `#B45309`.
  4. `CAN_HO_TRO` (*Cần hỗ trợ / Giơ tay* — cờ `CanHoTro = 1`): nền `#ECFEFF`, chữ/viền `#0F766E` *(tách riêng hoàn toàn khỏi màu vàng Bảo trì)*.
  5. `BI_KHOA` (*Đang khóa*): nền `#FEF2F2`, chữ/viền `#B91C1C`.
  - **Ưu tiên hiển thị trên `SoDoLuoiMay`:** Máy `NGUNG_HOAT_DONG` không hiển thị trên lưới; nếu máy vừa `DANG_SU_DUNG` vừa `CanHoTro = 1`, thẻ máy dùng màu nhấn `CAN_HO_TRO` (`#ECFEFF`/`#0F766E`) kèm nhãn `"Đang sử dụng • Cần hỗ trợ"` để nhận biết ngay lập tức.

## 2. Luật Chống UI bị "Nhựa" (Anti-Plastic Swing Rules)
1. **Bo góc tiết chế:** Giới hạn `Component.arc = 6`, `Button.arc = 6`, `TextComponent.arc = 6`. Cấm bo tròn kiểu viên thuốc (`>= 14px`) cho panel/nút vuông.
2. **Phân cấp nút nhất quán (đồng bộ `DESIGN.md`):**
   - Chỉ **1 nút hành động chính** trên màn hình dùng nền `#1D4ED8` chữ `#FFFFFF` (*Thêm*, *Bắt đầu phiên*, *Thanh toán*).
   - Nút phụ (*Sửa*, *Làm mới*, *Tìm*) dùng nền `#FFFFFF`, viền `#CBD5E1`, chữ `#111827`.
   - Nút xóa/khóa dùng nền `#FEF2F2`, viền `#FECACA`, chữ `#B91C1C` (luôn hỏi xác nhận `JOptionPane`). Cấm xếp hàng loạt nút xanh-đỏ-tím-vàng cầu vồng cạnh nhau.
3. **Phẳng sạch:** Cấm đổ bóng giả, cấm `TitledBorder` / `EtchedBorder` lồng nhiều lớp, cấm tô gradient nền.

## 3. Danh sách Cấm (No AI Slop)
- Cấm Dark Mode neon, cấm gradient tím-xanh mặc định.
- Cấm dùng Emoji (`🖥️`, `🔥`, `✅`) thay cho icon hoặc nút chức năng trên Java Swing.
- Cấm đặt nhãn nhỏ kiểu "eyebrow" phía trên tiêu đề màn hình.
- Cấm để text tiếng Việt bị cắt thành `...` ở bất kỳ độ phân giải `1366x768` hay Windows scaling 125%–150% nào.
