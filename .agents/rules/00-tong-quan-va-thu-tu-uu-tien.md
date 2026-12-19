---
name: 00-tong-quan-va-thu-tu-uu-tien
trigger: always_on
description: Quy tắc nền tảng của đồ án Quản lý Phòng máy (btl-java): 3 vai trò tổng quát, thứ tự ưu tiên chống mâu thuẫn, Microsoft SQL Server, Ponytail và nguyên tắc xóa mềm.
---

# Quy tắc Nền tảng & Thứ tự Ưu tiên (`btl-java`)

## 1. Bối cảnh & 3 Vai trò Tổng quát (Linh hoạt cho mọi tệp khách hàng)
Ứng dụng **Phần mềm Quản lý Phòng máy** chạy trên **Microsoft SQL Server**, thiết kế theo nghiệp vụ phòng máy tổng quát để dùng được cho nhiều mô hình khác nhau (phòng dịch vụ/quán net, phòng thực hành tin học kiểu NetSupport School, trung tâm đào tạo, phòng thi, thư viện...) mà **không tách vai trò lẻ theo từng nghề**:
- **`QUAN_LY`:** Toàn quyền cấu hình phòng, bảng giá, tài khoản, thiết bị và báo cáo tổng hợp.
- **`NHAN_VIEN`:** Người trực tiếp quản lý/điều hành phòng máy (dùng chung cho nhân viên trực quầy, giáo viên hướng dẫn thực hành, kỹ thuật viên, giám thị...) — quản lý máy, lưới máy, mở/đóng ca & phiên (`CO_TINH_PHI` hoặc `MIEN_PHI`), khóa/mở máy, gửi thông báo, xử lý yêu cầu hỗ trợ, dịch vụ/mượn thiết bị, hóa đơn, bảo trì, chốt ca.
- **`NGUOI_DUNG`:** Người dùng máy trạm (học sinh, sinh viên, khách ngồi máy...) — mở `ManHinhNguoiDung` gọn nhẹ trong `app/chung/` để xem phiên đang ngồi, đọc thông báo, nhận cảnh báo khi bị khóa, bấm nút **Giơ tay / Cần hỗ trợ**, xem bảng giá và gọi dịch vụ/mượn đồ cho phiên của mình.
- **Giả định kết nối:** Các máy trạm đồng bộ trạng thái qua **Microsoft SQL Server**. **Không** viết Socket LAN hay truyền màn hình thời gian thực.

## 2. Thứ tự Ưu tiên Giải quyết Mâu thuẫn (Precedence Matrix)
Nếu có xung đột giữa các tài liệu hoặc skill tải từ bên ngoài, bắt buộc ưu tiên từ cao xuống thấp:
1. **`AGENTS.md` và `.agents/rules/*.md`** *(Ưu tiên cao nhất — luôn thắng)*.
2. **`DESIGN.md`** *(Nguồn chân lý duy nhất cho giao diện sáng dịu mắt Java Swing)*.
3. **`plans/*.md`** *(Thiết kế 14 bảng T-SQL, lộ trình 5 giai đoạn, bảng 5 nhóm × 3 CRUD UI)*.
4. **`@ponytail` & `@no-ai-design-slop`** *(Code tối giản, logic cơ bản, chặn AI Slop phù hợp Swing)*.
5. **Các Swing skill tải từ GitHub** (`java-swing`, `swing-flatlaf-principles`, `swing-intellij-dialog-style`):
   - **Chỉ lấy:** An toàn EDT (`SwingUtilities.invokeLater`, `SwingWorker`), HiDPI scaling, khoảng cách `4–32px`, focus ring không bị cắt, bố cục hộp thoại sạch, căn phải số liệu `JTable`.
   - **CẤM TUYỆT ĐỐI (Ghi đè hoàn toàn):**
     - Không sao chép hay tham chiếu `.agents/skills/java-swing/templates/desktop-app/` (Gradle, Dark mode, `FlatMac*Laf`, `arc=8`, `#3B6FE0`, không `.form` XML) hay `examples/LiveColor.java`.
     - Không dùng `MigLayout`, `GridBagLayout` viết tay, `FlatSVGIcon` (`flatlaf-extras`), `AbstractTableModel`, `JUnit`/`xvfb-run`.
     - Không tạo/gọi các class nội bộ của `easy-postman` (`ToolWindowSurfaceStyle`, `ModernColors`, `ModernButtonFactory`, `EasyJSpinner`, `ConnectionToolbarUi`, `FontsUtil`).
     - Không bỏ hộp thoại xác nhận `JOptionPane` trước khi Xóa / Khóa phòng / Hủy hóa đơn.

## 3. Chuẩn Code Cơ bản, Ponytail & An toàn Dữ liệu
- Mọi logic áp dụng **`@ponytail`** (mức `full`): ngắn gọn, dễ hiểu cho sinh viên, dùng cấu trúc JDK 17 chuẩn (`javac.source/target=17`).
- **Giới hạn cứng thư viện ngoài:** Chỉ dùng 2 tệp JAR trong `lib/` là **`mssql-jdbc-13.6.3.jre11.jar`** và **`flatlaf-3.8.jar`**.
- **CSDL Microsoft SQL Server (T-SQL):** Dùng `PreparedStatement` + `try-with-resources`; dùng `DECIMAL(18,0)` cho tiền tệ; dùng **Transaction (`setAutoCommit(false)`)** trên cùng 1 `Connection` cho tác vụ sửa nhiều bảng (Mở/Kết thúc phiên + cập nhật `MayTinh`; Gọi/Hủy dịch vụ + cập nhật `DichVu.SoLuongTon`; Lập `HoaDon` + đóng `PhienSuDung` + trả `MayTinh` + trừ `NguoiDung.SoDu`).
- **Xóa an toàn (Soft Delete):** Với bảng danh mục (`TaiKhoan`, `PhongMay`, `BangGia`, `MayTinh`, `NguoiDung`, `DichVu`), nếu chưa có giao dịch liên quan → `DELETE`; nếu đã phát sinh khóa ngoại → chuyển `TrangThai = 'NGUNG_HOAT_DONG'` và thông báo rõ cho người dùng. Màn hình tài chính/log chỉ thực hiện cập nhật nghiệp vụ (*Hủy hóa đơn*, *Ghi chú bàn giao*, *Đánh dấu đã xử lý*).
- **Mật khẩu:** `TaiKhoan.MatKhau` lưu chữ thường đơn giản cho dễ kiểm thử đồ án (chỉ kiểm tra hoạt động `TrangThai = 'HOAT_DONG'` khi đăng nhập).
- **Bảo vệ máy đang chạy & Tiền giờ:** Cấm chuyển `MayTinh` sang `BAO_TRI` hoặc `NGUNG_HOAT_DONG` khi máy còn phiên `DANG_CHAY`. `PhienSuDung.MaGia` bắt buộc `NOT NULL` (tự đồng bộ `LoaiPhien` với `BangGia.LoaiApDung`). Tiền giờ `CO_TINH_PHI` theo bảng giá `THEO_GIO` tính `(Số phút / 60.0) * DonGiaApDung` làm tròn lên bội `1.000 đ`; gói `TRON_GOI` tính trọn gói `GiaTronGoi` cho tối đa `SoGioTronGoi` giờ (phút vượt tính thêm theo `DonGiaGio`); phiên `MIEN_PHI` hoặc `DA_HUY` có `TienMay = 0`. Khi kết thúc phiên (nhất là phiên `MIEN_PHI`), kiểm tra cảnh báo nếu còn thiết bị ở trạng thái `DA_MUON`.
- **Phân quyền an toàn & Nạp số dư (`THE_NAP`):**
  - `QuanLyBangGiaController`: nếu `VaiTro != QUAN_LY`, ẩn/vô hiệu hóa form nhập và nút Thêm/Sửa/Xóa (chỉ cho xem/tìm).
  - `GoiDichVuPhienController`: nếu `VaiTro == NGUOI_DUNG`, khóa chặt chỉ thêm món/mượn thiết bị vào đúng `PhienDangNhap.getMaPhienDangChon()` (khi máy không `BI_KHOA`), ẩn lịch sử phiên khác, hóa đơn quầy, `THE_NAP` và không cho tự sửa/xóa hay bấm `DA_TRA`.
  - Chỉ `QUAN_LY`/`NHAN_VIEN` được bán `THE_NAP` (bắt buộc chọn `MaND != NULL`, không được thanh toán bằng `SO_DU_TAI_KHOAN`, và chỉ cộng `NguoiDung.SoDu` khi `HoaDon` đạt `DA_THANH_TOAN`). Hủy `HoaDon` (`DA_HUY`) đã trả bằng `SO_DU_TAI_KHOAN` phải hoàn lại `NguoiDung.SoDu` trong cùng Transaction.

## 4. Trình tự Làm việc Bắt buộc trên Mọi Máy
1. Đọc `.agents/memory/MEMORY.md` và `plans/01-lo-trinh-va-tien-do.md`.
2. Nếu đụng UI: đọc `DESIGN.md` và `.agents/rules/02-giao-dien-sang-chong-slop.md`.
3. Kiểm tra phạm vi nhóm chức năng trong `plans/02-phan-cong-5-nhom-crud.md` để không sửa chéo file của nhóm khác.
