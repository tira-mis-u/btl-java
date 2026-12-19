# Lộ trình Thực thi & Kiểm chứng Tiến độ (`btl-java`)

Tài liệu quy định **thứ tự thực hiện bắt buộc** để 5 thành viên ở các máy khác nhau phối hợp trơn tru, không conflict Git và không lỗi phụ thuộc chéo.

## Thứ tự các Giai đoạn

### Giai đoạn 0: Chuẩn bị Môi trường & Cơ sở dữ liệu *(Làm chung trước khi chia nhóm)*
- [ ] Cài **JDK 17** (chốt `javac.source=17` và `javac.target=17`), Apache NetBeans và Microsoft SQL Server (`SQLEXPRESS`).
- [ ] Bật giao thức TCP/IP cổng `1433` trong SQL Server Configuration Manager và khởi động dịch vụ SQL Server.
- [ ] Kiểm tra tệp `.gitignore` tại gốc repo (đã bỏ qua `nbproject/private/`, `build/`, `dist/`, `*.class`, `db.local.properties`).
- [ ] Tạo thư mục `lib/` với đúng 2 tệp JAR: **`mssql-jdbc-13.6.3.jre11.jar`** và **`flatlaf-3.8.jar`**.
- [ ] Dựng khung dự án NetBeans Ant (`nbproject/`, `build.xml`, cấu trúc gói `src/app/...`).
- [ ] Tạo tệp `qlpm.sql` (đủ **14 bảng**, filtered unique index cho `PhienSuDung` và `HoaDon`, dữ liệu mẫu cho 3 vai trò) và chạy thành công trên SSMS để sinh CSDL `QuanLyPhongMay`.
- [ ] Tạo `src/app/db/DBConnect.java` (đọc `db.local.properties` nếu tồn tại, fallback chuỗi mặc định có `encrypt=false;trustServerCertificate=true`, hỗ trợ mở/đóng `Connection` cho Transaction) và kiểm thử bằng `src/app/demo/TestDBConnect.java`.
- **Điều kiện qua Giai đoạn 0:** `TestDBConnect.java` kết nối SQL Server thành công, đếm đủ 14 bảng và dữ liệu mẫu không báo lỗi.

### Giai đoạn 1: Khung Giao diện Chung (`src/app/chung/`) *(Dựng vỏ UI trước, ghép DAO sau Mốc Merge Giai đoạn 2)*
- [ ] Trong `Main.java`, khởi chạy toàn bộ `FlatLightLaf.setup()` và các `UIManager.put(...)` chuẩn theo `DESIGN.md` trên EDT (`SwingUtilities.invokeLater`).
- [ ] Tạo `PhienDangNhap.java` lưu thông tin `TaiKhoan` đang đăng nhập cùng `maMayDangChon` / `maPhienDangChon` (cung cấp `MaTK` và ngữ cảnh máy trạm cho các Controller).
- [ ] Tạo vỏ giao diện `DangNhapForm.form` + `DangNhapForm.java`, `ManHinhChinhForm.form` + `ManHinhChinhForm.java` (Sidebar `#EEF2F7` trong **`JScrollPane`** cho `QUAN_LY`/`NHAN_VIEN`, thanh đầu gọn cho `NGUOI_DUNG`, `CardLayout` `#F4F6F9`), và `ManHinhNguoiDungForm.form` + `ManHinhNguoiDungForm.java` (`cboMayTram`, thẻ phiên, banner khóa máy `#FEF2F2`, bảng thông báo, nút *Giơ tay / Cần hỗ trợ*, nút *Làm mới*).
- **Điều kiện qua Giai đoạn 1:** Mở và xem trước được 3 Form trên NetBeans Design tab không lỗi, biên dịch sạch khung UI; phần gắn `DangNhapController` / `ManHinhChinhController` / `ManHinhNguoiDungController` vào DAO thực tế hoàn tất ngay sau **Mốc Merge Giai đoạn 2**.

### Giai đoạn 2: Xây dựng Model & DAO theo 5 Nhóm Chức Năng *(Song song theo nhóm)*
- [ ] Trong mỗi nhóm (`hethong`, `maytinh`, `phienmay`, `nguoidungdichvu`, `thanhtoanbaocao`), hoàn thiện toàn bộ `model/` (`isCanHoTro()` cho kiểu `boolean`) và `dao/*DAO.java` dùng `PreparedStatement` + `try-with-resources`, hỗ trợ xóa mềm và Transaction.
- [ ] Chạy test console cơ bản hoặc kiểm tra `assert` trong `src/app/demo/` cho từng DAO.
- [ ] **MỐC MERGE BẮT BUỘC (Gate Giai đoạn 2):** Cả 5 nhóm merge `Model` + `DAO` sạch vào `main` và kéo `main` mới nhất về máy trước khi sang Giai đoạn 3; ngay tại mốc này hoàn tất nối `DangNhapController`, `ManHinhChinhController` và `ManHinhNguoiDungController` vào `TaiKhoanDAO` / `MayTinhDAO` / `PhienSuDungDAO` / `TuongTacMayDAO` để kiểm thử đăng nhập đủ 3 vai trò (`QUAN_LY`, `NHAN_VIEN`, `NGUOI_DUNG`).

### Giai đoạn 3: Thiết kế 15 CRUD UI (Tách Designer XML & Controller)
Mỗi màn hình trong `plans/02-phan-cong-5-nhom-crud.md` thực hiện đúng 3 bước:
1. **Designer (`ui/*Form.form` XML + `*Form.java`):** Bắt buộc tạo dạng **NetBeans `JPanel` Form** (`extends javax.swing.JPanel`). Tuân thủ `DESIGN.md` (sáng, dịu mắt, không "nhựa", tối đa 2 trường mỗi hàng, không sửa tay `//GEN-BEGIN:initComponents`, tùy chỉnh giao diện tĩnh trong `tuyChinhGiaoDien()`).
2. **Controller (`controller/*Controller.java`):** Gắn listener qua getter của View, đặt toàn bộ hàm xử lý bằng **tiếng Việt không dấu**.
3. **Ghép vào `ManHinhChinhController`:** Chỉ **1 thành viên đầu mối** thực hiện gắn 15 card `JPanel` và nút điều hướng vào `ManHinhChinhForm`/`ManHinhChinhController` sau khi các nhóm gửi xong form (tránh 5 người đụng chung 1 file).

### Giai đoạn 4: Kiểm tra Chéo, Ghép luồng & Hoàn thiện
- [ ] Kiểm tra luồng phiên tính phí (`CO_TINH_PHI`): Chọn máy `TRONG` (`SoDoLuoiMay`) → Mở phiên (`PhienSuDung`, `MaND` có thể `NULL`) → Gọi món (`ChiTietDichVu`, trừ `SoLuongTon` nguyên tử) → Thanh toán (`HoaDon` + trừ `SoDu` nếu dùng tài khoản + trả `MayTinh` về `TRONG` trong 1 Transaction) → Chốt ca (`BaoCaoCa`).
- [ ] Kiểm tra luồng tương tác 2 cửa sổ (`NHAN_VIEN` ↔ `NGUOI_DUNG`) trên cùng SQL Server:
  - Cửa sổ 1 (`NHAN_VIEN`): mở ca (`CaSuDung`), mở phiên `MIEN_PHI` (`0 đ`) hoặc `CO_TINH_PHI`.
  - Cửa sổ 2 (`NGUOI_DUNG`): chọn máy trên `cboMayTram` (nếu `MaND` trống) hoặc tự nhận phiên trên `ManHinhNguoiDung`, bấm **Giơ tay / Cần hỗ trợ** (`CanHoTro = 1` + `TuongTacMay`).
  - Cửa sổ 1 (`NHAN_VIEN`): làm mới `SoDoLuoiMay` thấy máy đổi màu xanh ngọc *Cần hỗ trợ*, gửi thông báo hoặc Khóa/Mở phòng (bảo toàn máy `BAO_TRI`, trả máy có phiên về `DANG_SU_DUNG`), cuối buổi chốt ca (`BaoCaoCa`).
- [ ] Rà soát mã nguồn bằng `@ponytail-review` và giao diện theo `@no-ai-design-slop` + `DESIGN.md` ở độ phân giải `1366x768` và scaling `125%`.
