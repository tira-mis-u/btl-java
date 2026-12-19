# Project Memory (`btl-java` — Quản lý Phòng máy)

File ghi nhớ toàn bộ quyết định đã chốt của nhóm để mọi thành viên và AI agent trên mọi máy áp dụng thống nhất.

## Quyết định đã chốt (Kiến trúc & Công nghệ)
- **Định vị ứng dụng:** **Phần mềm Quản lý Phòng máy** thiết kế tổng quát theo nghiệp vụ phòng máy để linh hoạt cho nhiều tệp khách hàng (quán net/phòng dịch vụ, phòng học tin học kiểu NetSupport School, trung tâm đào tạo, phòng thi, thư viện...). Không chia nhiều app, không dùng Socket LAN phức tạp (giả định máy trạm đồng bộ trạng thái qua CSDL).
- **3 vai trò tổng quát (`TaiKhoan.VaiTro` — KHÔNG tách vai trò theo từng nghề):**
  - `QUAN_LY` (toàn quyền cấu hình, phòng, bảng giá, tài khoản, báo cáo).
  - `NHAN_VIEN` (người trực tiếp quản lý/điều hành phòng máy: dùng chung cho nhân viên quầy, giáo viên hướng dẫn, kỹ thuật viên, giám thị — phân biệt tính tiền hay miễn phí bằng `BangGia`/`LoaiPhien`).
  - `NGUOI_DUNG` (người dùng máy trạm: học sinh, sinh viên, thí sinh, khách ngồi máy — dùng `ManHinhNguoiDung` gọn nhẹ trong `app/chung/` để chọn máy/xem phiên đang ngồi, đọc thông báo, thấy trạng thái khóa máy, bấm *Giơ tay / Cần hỗ trợ*, hoặc chuyển sang `GoiDichVuPhien` gọi dịch vụ/mượn đồ cho đúng phiên mình).
- **Môi trường chuẩn:** **JDK 17** (`javac.source/target=17`), Apache NetBeans Ant (`.form` XML), Java Swing + **1 JAR giao diện duy nhất `flatlaf-3.8.jar`** (`FlatLightLaf`) + **Microsoft SQL Server** (`mssql-jdbc-13.6.3.jre11.jar`).
- **Kiến trúc:** **MVC** phân thư mục theo **5 nhóm chức năng** (`hethong/`, `maytinh/`, `phienmay/`, `nguoidungdichvu/`, `thanhtoanbaocao/`) cùng `db/`, `chung/`, `demo/` và `qlpm.sql` (**14 bảng** T-SQL tổng quát, dùng `NguoiDung` với `MaND` thay cho `KhachHang`).
- **Tách Designer & Logic:** 15 màn hình CRUD và `ManHinhNguoiDung` là **`JPanel` Form** (`.form` XML + `*Form.java` thuần View, tuyệt đối không sửa tay `initComponents()`); toàn bộ event & logic nằm ở `*Controller.java` với hàm tự viết **tiếng Việt không dấu**.
- **Style Code & UI:** Luôn bật **`@ponytail`** và **`@no-ai-design-slop`**; UI sáng dịu mắt 3 lớp (`#F4F6F9`/`#EEF2F7`/`#FFFFFF`), chữ tối rõ (`#111827`, muted `#526071`), tách riêng 5 màu trạng thái (gồm `Cần hỗ trợ` độc lập với `Bảo trì`), bo góc `6px` chống "nhựa".

## Quyết định Nghiệp vụ đã chốt (Chống lỗi & Dễ code)
- **Xóa dữ liệu an toàn (Soft Delete):** Bản ghi chưa phát sinh giao dịch → `DELETE`; đã phát sinh dữ liệu liên kết → chuyển `TrangThai = NGUNG_HOAT_DONG` (áp dụng cho `TaiKhoan`, `PhongMay`, `BangGia`, `MayTinh`, `NguoiDung`, `DichVu`). Màn hình tài chính/log (`HoaDon`, `BaoCaoCa`, `TuongTacMay`) chỉ dùng hành động nghiệp vụ (*Hủy hóa đơn*, *Ghi chú bàn giao*, *Đánh dấu đã xử lý*).
- **Mật khẩu:** `TaiKhoan.MatKhau` lưu chữ thường đơn giản cho dễ kiểm thử/demo bài tập lớn.
- **Linh hoạt theo mọi tệp khách hàng:** `PhongMay.LoaiPhong` và `NguoiDung.PhanLoai` là chuỗi linh hoạt (`NVARCHAR(50)` + `JComboBox` editable, không khóa `CHECK`), phù hợp mọi mô hình (phòng thi, thư viện, lab công ty, trường học, dịch vụ...).
- **Phân quyền an toàn & Thứ tự biên dịch:** `QuanLyBangGiaController` khóa C-U-D khi `VaiTro != QUAN_LY`; `GoiDichVuPhienController` khóa chặt `NGUOI_DUNG` vào đúng phiên `DANG_CHAY` của máy đang chọn (cấm xem phiên khác, sửa/xóa, `DA_TRA`, gọi khi `BI_KHOA` hay bán `THE_NAP`). Chỉ `QUAN_LY`/`NHAN_VIEN` bán `THE_NAP` (cần `MaND != NULL`, cộng `SoDu` khi `HoaDon = DA_THANH_TOAN`). `ManHinhNguoiDungController` và `DangNhapController` ghép DAO sau Mốc Merge Giai đoạn 2.
- **Linh hoạt mở phiên & bán lẻ:** `PhienSuDung.MaND` cho phép `NULL`, `PhienSuDung.MaGia` bắt buộc `NOT NULL`; `HoaDon.MaPhien` cho phép `NULL` + `UNIQUE`; tiền giờ làm tròn lên `1.000 đ`; phiên `MIEN_PHI` áp giá `0 đ`; đóng phiên phải kiểm tra không còn thiết bị `DA_MUON`.
- **Tương tác 2 cửa sổ qua SQL Server:** `PhienDangNhap` giữ thêm `maMayDangChon` / `maPhienDangChon`; `ManHinhNguoiDung` có ô chọn máy `cboMayTram` khi `MaND` trống, nút *Làm mới* và cảnh báo khóa máy nổi bật (ẩn Sidebar thừa cho `NGUOI_DUNG`).
- **Trạng thái hiện tại:** Đã hoàn tất `README.md`, `plans/`, `DESIGN.md`, `.gitignore`, `.agents/` — **chưa tạo code Java/SQL**.
