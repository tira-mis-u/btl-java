---
name: 01-kien-truc-mvc-va-tach-file
trigger: always_on
description: Quy tắc kiến trúc MVC phân thư mục theo 5 nhóm chức năng và tách riêng File Designer NetBeans (.form XML + JPanel View) khỏi File Logic/Event (Controller).
---

# Kiến trúc MVC & Quy tắc Tách File Designer / Controller

## 1. Cấu trúc Thư mục theo Nhóm Chức Năng + MVC
Dự án sử dụng cấu trúc NetBeans Ant chuẩn (`lib/`, `src/app/db/`, `src/app/demo/`, `qlpm.sql`), phân tách 5 nhóm chức năng thành 5 thư mục riêng:

```text
src/app/
├── db/                  # DBConnect.java (đọc db.local.properties nếu có, fallback cấu hình mặc định)
├── chung/               # Main, PhienDangNhap (TaiKhoan + maMayDangChon + maPhienDangChon), DangNhap, ManHinhChinh, ManHinhNguoiDung
├── hethong/             # Nhóm 1: Tài khoản, Phòng máy, Bảng giá
├── maytinh/             # Nhóm 2: Máy tính, Sơ đồ lưới máy, Bảo trì
├── phienmay/            # Nhóm 3: Phiên sử dụng, Ca sử dụng, Điều khiển & Thông báo máy
├── nguoidungdichvu/     # Nhóm 4: Người dùng (khách, hội viên, học viên), Dịch vụ, Gọi dịch vụ theo phiên
├── thanhtoanbaocao/     # Nhóm 5: Hóa đơn, Báo cáo chốt ca, Phiếu thu chi
└── demo/                # Chương trình console test JDBC / DAO / assert logic cơ bản
```

Trong **mỗi** thư mục nhóm chức năng có đúng 4 tầng con **MVC**:
- `model/` — **[Model]** Lớp POJO thuần (`constructor`, `getter`/`setter`, dùng `isCanHoTro()` cho kiểu `boolean`). Không import `java.sql.*` hay `javax.swing.*`.
- `dao/` — **[Model / Data]** `*DAO.java` chạy truy vấn T-SQL qua `PreparedStatement`. Hỗ trợ truyền `Connection` dùng chung khi tham gia Transaction nhiều bảng. Không chứa code Swing.
- `ui/` — **[View]** Cặp tệp NetBeans GUI Builder **`*Form.form` (XML)** + **`*Form.java`**.
- `controller/` — **[Controller]** **`*Controller.java`** xử lý toàn bộ event, validate, gọi DAO và cập nhật View.

## 2. Quy tắc Cứng Tách Designer (XML) & Logic / Event

### Loại Form & Quy tắc bảo vệ `initComponents()`
- **15 màn hình CRUD UI và `ManHinhNguoiDung` BẮT BUỘC là NetBeans `JPanel` Form (`extends javax.swing.JPanel`)** để nhúng vào `CardLayout` của `ManHinhChinhForm` (chỉ `DangNhapForm` và `ManHinhChinhForm` là `JFrame` Form; nếu cần form phụ bật lên thì dùng `JDialog`).
- **CẤM TUYỆT ĐỐI sửa code bằng tay bên trong hai khối bảo vệ của NetBeans:**
  - `//GEN-BEGIN:initComponents` … `//GEN-END:initComponents`
  - `//GEN-BEGIN:variables` … `//GEN-END:variables`
  *(Sửa tay trong vùng này sẽ bị NetBeans ghi đè mất trắng hoặc làm hỏng tab Design!)*
- Mọi tùy chỉnh FlatLaf/bảng/tính năng UI tĩnh (như chiều cao dòng bảng, placeholder, style nút chính, độ rộng cột) phải viết trong hàm riêng **`private void tuyChinhGiaoDien()`** gọi ngay sau `initComponents()` trong constructor.
- **Lưu ý độ rộng chữ tiếng Việt (`PREFERRED_SIZE`):** Trong `.form`, tránh khóa chặt kích thước pixel cố định quá nhỏ cho `JLabel`/`JButton` vì khi chạy ở Windows scaling 125%–150% với font `13–14pt` chữ tiếng Việt có dấu sẽ bị cắt thành `...`.
- Nếu tạo màn hình mới bằng XML `.form`, phải bảo đảm XML hợp lệ chuẩn NetBeans Form Editor (`<Form version="1.3" ...>`) và đồng bộ khớp 100% với `initComponents()`.

### Hợp đồng giữa `*Form.java` (View) và `*Controller.java` (Controller)
- Trong `*Form.java` chỉ được phép có:
  1. Khai báo biến component Swing và `initComponents()`.
  2. Thuộc tính `private *Controller controller;` cùng hàm `public void setController(*Controller controller)` (nếu dùng fallback event của NetBeans).
  3. Hàm `tuyChinhGiaoDien()` cho phần hiển thị tĩnh thuần túy.
  4. Các getter đơn giản (`getBtnThem()`, `getTxtTenMay()`, `getTblMayTinh()`, `getCboPhongMay()`, `getPnlLuoiMay()`...).
- **NGHIÊM CẤM trong `*Form.java`:** viết SQL, gọi `*DAO`, tính tiền giờ, trừ tồn kho, kiểm tra rỗng/số âm, hay tự ý xử lý `DefaultTableModel`.
- **Cách gắn Event linh hoạt:**
  - **Ưu tiên 1 (Sạch nhất):** Controller tự gắn toàn bộ listener trong constructor/hàm khởi tạo qua getter của View:
    - Nút bấm: `view.getBtnThem().addActionListener(e -> xuLyThem());`
    - Chọn dòng `JTable`: `view.getTblDanhSach().getSelectionModel().addListSelectionListener(...)` (luôn kiểm tra `if (!e.getValueIsAdjusting())`).
    - Tìm kiếm nhanh: `DocumentListener` trên `view.getTxtTimKiem().getDocument()` hoặc nút Tìm + phím Enter.
    - `JComboBox<POJO>`: thiết lập Model kiểu đối tượng (`PhongMay`, `BangGia`) có `toString()` trả về tên hiển thị tiếng Việt, hoặc đồng bộ model qua Controller.
  - **Ưu tiên 2 (Nếu kéo thả Event trên NetBeans Design tab):** Stub `btnThemActionPerformed` trong `*Form.java` chỉ được chứa đúng 1 dòng: `if (controller != null) { controller.xuLyThem(); }`.
- **Lưới máy động (`SoDoLuoiMayForm`):** Trong `.form` đặt sẵn một `JScrollPane` chứa `JPanel pnlLuoiMay` trống; `SoDoLuoiMayController` sẽ tạo các thẻ máy (`JPanel`) nạp vào `pnlLuoiMay` theo `GridLayout` hoặc dòng tự động, rồi gọi `revalidate()` và `repaint()` trên EDT (`SwingUtilities.invokeLater`).
