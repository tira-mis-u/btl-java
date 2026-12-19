---
name: PhongMay Light Academic
version: 1.1.0
description: Quy chuẩn giao diện sáng, dịu mắt, hiện đại và dễ đọc cho mọi lứa tuổi (đặc biệt giảng viên/người lớn) trên Java Swing + FlatLaf Light + NetBeans GUI Builder (.form XML).
colors:
  primary: "#1D4ED8"
  primary-hover: "#1E40AF"
  on-primary: "#FFFFFF"
  bg-canvas: "#F4F6F9"
  bg-surface: "#FFFFFF"
  bg-sidebar: "#EEF2F7"
  bg-table-stripe: "#F8FAFC"
  bg-selection: "#DBEAFE"
  border-subtle: "#D8E0EA"
  border-control: "#94A3B8"
  border-button: "#CBD5E1"
  text-primary: "#111827"
  text-secondary: "#475569"
  text-muted: "#526071"
  status-trong-bg: "#ECFDF5"
  status-trong-fg: "#15803D"
  status-dung-bg: "#EFF6FF"
  status-dung-fg: "#1D4ED8"
  status-baotri-bg: "#FFFBEB"
  status-baotri-fg: "#B45309"
  status-hotro-bg: "#ECFEFF"
  status-hotro-fg: "#0F766E"
  status-khoa-bg: "#FEF2F2"
  status-khoa-fg: "#B91C1C"
  status-khoa-border: "#FECACA"
typography:
  headline-lg:
    fontFamily: Segoe UI
    fontSize: 20pt
    fontStyle: BOLD
  headline-md:
    fontFamily: Segoe UI
    fontSize: 16pt
    fontStyle: BOLD
  body-md:
    fontFamily: Segoe UI
    fontSize: 13pt
    fontStyle: PLAIN
  body-lg:
    fontFamily: Segoe UI
    fontSize: 14pt
    fontStyle: PLAIN
  label-md:
    fontFamily: Segoe UI
    fontSize: 13pt
    fontStyle: BOLD
  button-md:
    fontFamily: Segoe UI
    fontSize: 13pt
    fontStyle: BOLD
  table-cell:
    fontFamily: Segoe UI
    fontSize: 13pt
    fontStyle: PLAIN
rounded:
  none: 0px
  sm: 4px
  md: 6px
spacing:
  xs: 4px
  sm: 8px
  md: 12px
  lg: 16px
  xl: 24px
  2xl: 32px
components:
  button-primary:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.on-primary}"
    rounded: "{rounded.md}"
    height: 36px
    padding: 12px
  button-secondary:
    backgroundColor: "{colors.bg-surface}"
    borderColor: "{colors.border-button}"
    textColor: "{colors.text-primary}"
    rounded: "{rounded.md}"
    height: 36px
    padding: 12px
  button-danger:
    backgroundColor: "{colors.status-khoa-bg}"
    borderColor: "{colors.status-khoa-border}"
    textColor: "{colors.status-khoa-fg}"
    rounded: "{rounded.md}"
    height: 36px
    padding: 12px
  input-field:
    backgroundColor: "{colors.bg-surface}"
    borderColor: "{colors.border-control}"
    textColor: "{colors.text-primary}"
    rounded: "{rounded.md}"
    height: 34px
    padding: 8px
  table-row:
    height: 30px
---

# DESIGN.md — Quy chuẩn Giao diện Java Swing (`btl-java`)

## Overview
Ứng dụng **Phần mềm Quản lý Phòng máy** hướng tới nhiều tệp người dùng thực tế trong cùng một giao diện: **quản lý / nhân viên phụ trách phòng** (dùng cho nhân viên trực quầy, giáo viên tin học hướng dẫn thực hành, kỹ thuật viên... với thao tác rõ ràng, dịu mắt) và **người dùng máy trạm** như học sinh, sinh viên hay khách ngồi máy (giao diện gọn nhẹ, nhìn phát hiểu ngay nút gọi hỗ trợ và thông báo).
- **Look & Feel:** Dùng duy nhất 1 tệp JAR **`flatlaf-3.8.jar`** (`FlatLightLaf.setup()`).
- **Nguyên tắc cốt lõi:** Sáng sủa — Dịu mắt — Rõ phân cấp — Đạt chuẩn tương phản cho người lớn tuổi — **Không AI Slop — Không bị "nhựa"**.

## Colors
- **Nền 3 cấp dịu mắt (không chói trắng toàn màn hình):**
  - `bg-canvas` (`#F4F6F9`): nền tổng của cửa sổ và vùng đệm.
  - `bg-sidebar` (`#EEF2F7`): thanh điều hướng bên trái.
  - `bg-surface` (`#FFFFFF`): nền form nhập liệu, bảng `JTable` và thẻ máy trên sơ đồ.
- **Màu chữ tương phản chuẩn WCAG AA (`>= 4.5:1` trên mọi nền sáng):**
  - `text-primary` (`#111827`): tiêu đề và dữ liệu chính (`15.7–17.7:1`).
  - `text-secondary` (`#475569`): nhãn trường nhập liệu (`6.7–7.5:1`).
  - `text-muted` (`#526071`): chú thích phụ và thanh trạng thái đáy (`>= 5.7:1` trên cả `#F4F6F9` lẫn `#EEF2F7`).
- **Màu nhấn duy nhất:** `primary` (`#1D4ED8`) chỉ dùng cho **1 nút hành động chính** trên mỗi màn hình, mục menu đang chọn và focus ring.
- **5 Trạng thái máy tách biệt rõ ràng (dịu nhẹ, luôn đi kèm nhãn chữ):**
  - **Trống / Sẵn sàng (`TRONG`):** nền `#ECFDF5`, chữ & viền `#15803D`.
  - **Đang sử dụng / Đang học (`DANG_SU_DUNG`):** nền `#EFF6FF`, chữ & viền `#1D4ED8`.
  - **Bảo trì (`BAO_TRI`):** nền `#FFFBEB`, chữ & viền `#B45309`.
  - **Cần hỗ trợ / Giơ tay (`CanHoTro = 1`):** nền `#ECFEFF`, chữ & viền `#0F766E` *(tách riêng hoàn toàn khỏi màu vàng Bảo trì)*.
  - **Đang khóa (`BI_KHOA`):** nền `#FEF2F2`, chữ & viền `#B91C1C`.
  - **Quy tắc kết hợp trên thẻ máy (`SoDoLuoiMay`):** Không hiển thị máy `NGUNG_HOAT_DONG`; nếu máy đang `DANG_SU_DUNG` đồng thời `CanHoTro = 1`, ưu tiên màu `Cần hỗ trợ` (`#ECFEFF`/`#0F766E`) kèm chữ `"Đang sử dụng • Cần hỗ trợ"`.

## Typography
- **Font mặc định:** `Segoe UI` (chuẩn sẵn trên Windows, dự phòng `SansSerif`). Java Swing chỉ dùng `Font.PLAIN` và `Font.BOLD` với đơn vị `pt`.
- **Cỡ chữ thân thiện giảng viên & người lớn tuổi:**
  - Tiêu đề màn hình: `20pt Bold`.
  - Tiêu đề vùng/nhóm: `16pt Bold` (tách nhóm bằng khoảng trống `16–24px`, **không dùng `TitledBorder`**).
  - Nhãn nhập liệu, chữ trong ô nhập và ô `JTable`: `13pt–14pt` (`PLAIN` cho dữ liệu, `BOLD` cho nhãn/header bảng).
  - Cột tiền tệ và số lượng trong bảng luôn căn phải (`SwingConstants.RIGHT`) kèm định dạng hàng nghìn (`15.000 đ`).

## Layout
- **Khung cửa sổ chính (`ManHinhChinhForm` — `JFrame`):**
  - **Với `QUAN_LY` và `NHAN_VIEN`:** Thanh bên trái (`220–240px`, nền `#EEF2F7`) chứa danh sách nút chuyển màn hình đặt trong **`JScrollPane`** (không viền, cuộn dọc mượt) để hiển thị đủ 15 mục cho `QUAN_LY` trên laptop `1366x768` không bị tràn.
  - **Với `NGUOI_DUNG` (chỉ có 1–3 màn hình):** Ẩn thanh bên trái để không bỏ trống 20% chiều ngang; dùng thanh tiêu đề gọn trên đầu gồm tên người dùng, nút chuyển nhanh (*Màn hình trạm*, *Gọi dịch vụ / Mượn đồ*, *Xem bảng giá*) và *Đăng xuất*.
  - **Vùng nội dung (`CardLayout`, nền `#F4F6F9`, padding `16–24px`):** Nạp 15 màn hình CRUD dạng **`JPanel` Form** hoặc **`ManHinhNguoiDungForm`** (gồm `cboMayTram` chọn máy khi chưa gắn phiên, thẻ trạng thái phiên đang ngồi, banner cảnh báo khóa máy nền `#FEF2F2` viền `#B91C1C` chữ `#B91C1C`, bảng thông báo mới, nút chính *"Giơ tay / Cần hỗ trợ"* và nút *"Làm mới"* — phần gọi món/mượn đồ chuyển sang card `GoiDichVuPhien` để không trùng lặp code; khi máy bị `BI_KHOA` thì vô hiệu hóa nút mở `GoiDichVuPhien` nhưng vẫn giữ *Làm mới* và *Giơ tay / Cần hỗ trợ*).
  - Thanh trạng thái đáy (`28–32px`): hiển thị tên người đăng nhập, vai trò và trạng thái CSDL bằng màu `text-muted` (`#526071`).
- **Bố cục chuẩn cho 15 màn hình CRUD UI (`JPanel`):**
  1. **Header màn hình:** Tên chức năng (`20pt Bold`) bên trái + ô tìm kiếm/lọc bên phải (không dùng nhãn eyebrow thừa phía trên tiêu đề).
  2. **Khu vực Nhập liệu (Form):** Nền `#FFFFFF`, viền mảnh `1px` `#D8E0EA`; sắp tối đa **2 cặp Nhãn + Ô nhập trên mỗi hàng** (2 cột gọn gàng để không làm form cao quá mức, nhường đủ chiều cao cho `JTable` ở màn hình `1366x768`).
  3. **Hàng nút thao tác:** Cách nhau `8px`; chỉ 1 nút chính (`#1D4ED8`), nút phụ dùng `#FFFFFF` viền `#CBD5E1`, nút xóa/hủy dùng `#FEF2F2` viền `#FECACA` chữ `#B91C1C`.
  4. **Khu vực Bảng (`JTable` trong `JScrollPane`):** Chiếm phần không gian lớn nhất, chiều cao hàng `30px`, nền xen kẽ `#F8FAFC`.
- **Thang khoảng cách cố định:** `4, 8, 12, 16, 24, 32` px.

## Elevation & Depth
- **Phẳng sạch, không đổ bóng giả:** Phân tách khu vực bằng 3 sắc độ sáng (`#F4F6F9` / `#EEF2F7` / `#FFFFFF`) và viền mảnh `1px` (`#D8E0EA` cho khung, `#94A3B8` cho ô nhập liệu dễ nhận diện).
- Tuyệt đối không dùng `DropShadowBorder`, `EtchedBorder` hay `TitledBorder` lồng nhiều lớp.

## Shapes
- **Chống giao diện bị "nhựa":** Bo góc gọn đồng nhất `6px` (`Component.arc = 6`, `Button.arc = 6`, `TextComponent.arc = 6`). Không bo tròn kiểu viên thuốc (`>= 14px`) cho panel hay cụm nút.

## Components
- **Thiết lập FlatLaf Light chuẩn trong `Main.java` (gọi trước khi khởi tạo bất kỳ Form nào):**
  ```java
  FlatLaf.setGlobalExtraDefaults(java.util.Map.of("@accentColor", "#1D4ED8"));
  FlatLightLaf.setup();
  UIManager.put("Panel.background", Color.decode("#F4F6F9"));
  UIManager.put("Component.borderColor", Color.decode("#94A3B8"));
  UIManager.put("Component.focusColor", Color.decode("#1D4ED8"));
  UIManager.put("Component.arc", 6);
  UIManager.put("Button.arc", 6);
  UIManager.put("TextComponent.arc", 6);
  UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
  UIManager.put("Table.rowHeight", 30);
  UIManager.put("Table.alternateRowColor", Color.decode("#F8FAFC"));
  UIManager.put("Table.selectionBackground", Color.decode("#DBEAFE"));
  UIManager.put("Table.selectionForeground", Color.decode("#111827"));
  UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 13));
  ```
- **Tùy chỉnh trong `*Form.java`:** Mọi thuộc tính hiển thị riêng của form/bảng đặt trong `private void tuyChinhGiaoDien()` gọi sau `initComponents()` (tuyệt đối không sửa tay bên trong `//GEN-BEGIN:initComponents`).
- **Nút bấm & Hộp thoại:** Cao `34–36px`, không khóa cứng `PREFERRED_SIZE` quá chật làm cắt dấu tiếng Việt khi Windows scale `125%–150%`. Luôn hỏi xác nhận `JOptionPane` trước khi Xóa / Khóa phòng / Hủy hóa đơn.

## Do's and Don'ts
- **Nên làm:** Kiểm tra hiển thị ở `1366x768` và scaling `125%`; giữ thống nhất thứ tự nút Thêm / Sửa / Xóa / Làm mới ở cả 15 màn hình; hiển thị thông báo rỗng rõ ràng khi bảng chưa có dữ liệu.
- **Không được làm (No AI Slop & Anti-Plastic):** Không Dark Mode, không màu neon, không gradient tím–xanh, không Emoji làm icon hệ thống, không tô màu cầu vồng cả hàng nút, không dùng `FlatSVGIcon` (`flatlaf-extras`).
