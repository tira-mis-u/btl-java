# Kế hoạch Tổng thể Dự án Quản lý Phòng máy (`btl-java`)

## 1. Mục tiêu & Phạm vi Sử dụng Tổng quát
Ứng dụng desktop **Phần mềm Quản lý Phòng máy** xây dựng bằng **Java Swing (Apache NetBeans Ant, JDK 17)** theo kiến trúc **MVC**, kết nối **Microsoft SQL Server (JDBC)**, thiết kế tổng quát theo nghiệp vụ phòng máy để đáp ứng linh hoạt nhiều mô hình khác nhau (phòng dịch vụ/quán net, phòng thực hành tin học kiểu NetSupport School, trung tâm đào tạo, phòng thi, thư viện...).

Thay vì tách lẻ nhiều vai trò theo từng nghề, hệ thống gom gọn về **đúng 3 vai trò tổng quát**:
1. **`QUAN_LY` (Quản lý):** Toàn quyền cấu hình hệ thống, phòng máy, bảng giá, tài khoản, theo dõi hóa đơn, thu chi và báo cáo tổng hợp.
2. **`NHAN_VIEN` (Nhân viên / Người phụ trách phòng):** Dùng chung cho mọi người trực tiếp điều hành phòng máy (nhân viên trực quầy, giáo viên hướng dẫn thực hành, kỹ thuật viên, giám thị...) — quản lý máy, lưới máy (`Trống`, `Đang sử dụng`, `Bảo trì`, `Cần hỗ trợ`, `Đang khóa`), mở/đóng ca & phiên (`CO_TINH_PHI` hoặc `MIEN_PHI`), khóa/mở máy, gửi thông báo, tiếp nhận yêu cầu hỗ trợ, bán dịch vụ/cho mượn thiết bị, lập hóa đơn, bảo trì và chốt ca.
3. **`NGUOI_DUNG` (Người dùng máy):** Dùng cho học sinh, sinh viên, thí sinh, khách ngồi máy — mở `ManHinhNguoiDungForm` gọn nhẹ trong `app/chung/` để xem phiên đang ngồi, nhận thông báo, nhận cảnh báo khi bị khóa máy, bấm nút **Giơ tay / Cần hỗ trợ**, xem bảng giá và gọi dịch vụ/mượn thiết bị cho phiên của mình.

> **Nguyên tắc phạm vi (Ponytail):** Giả định các máy trạm đã kết nối sẵn và đồng bộ trạng thái qua **Microsoft SQL Server**. Khi demo trên 1 máy có thể mở 2 cửa sổ ứng dụng (1 cửa sổ `NHAN_VIEN`/`QUAN_LY`, 1 cửa sổ `NGUOI_DUNG`) cùng đọc/ghi 1 CSDL để thấy tương tác thật mà **không** cần viết Socket LAN hay truyền màn hình phức tạp.

---

## 2. Kiến trúc Phần mềm (MVC + Phân nhóm Chức năng)

```text
btl-java/
├── .agents/                    # Bộ não AI: rules, memory, ponytail, no-ai-design-slop, swing skills
├── plans/                      # Kế hoạch tổng thể, lộ trình & phân công 5 nhóm chức năng
├── .gitignore                  # Bỏ qua nbproject/private, build, dist, .class, db.local.properties
├── AGENTS.md / GEMINI.md / CLAUDE.md
├── DESIGN.md                   # Đặc tả giao diện sáng dịu mắt, chống "nhựa", No AI Slop
├── README.md                   # Tài liệu chính thức của đồ án
├── lib/                        # (Khi code) mssql-jdbc-13.6.3.jre11.jar + flatlaf-3.8.jar
├── qlpm.sql                    # (Khi code) Script T-SQL 14 bảng trên SQL Server
└── src/app/
    ├── db/                     # DBConnect.java (đọc db.local.properties nếu có + hỗ trợ Transaction)
    ├── chung/                  # Main, PhienDangNhap, DangNhap, ManHinhChinh, ManHinhNguoiDung (cho NGUOI_DUNG)
    ├── hethong/                # Nhóm 1: model/, dao/, ui/ (*Form.form + JPanel), controller/
    ├── maytinh/                # Nhóm 2: model/, dao/, ui/ (*Form.form + JPanel), controller/
    ├── phienmay/               # Nhóm 3: model/, dao/, ui/ (*Form.form + JPanel), controller/
    ├── nguoidungdichvu/        # Nhóm 4: model/, dao/, ui/ (*Form.form + JPanel), controller/
    ├── thanhtoanbaocao/        # Nhóm 5: model/, dao/, ui/ (*Form.form + JPanel), controller/
    └── demo/                   # Các lớp console test JDBC / DAO / assert logic cơ bản
```

### Tách tầng MVC trong mỗi nhóm chức năng
| Tầng MVC | Gói chứa | Vai trò & Ràng buộc |
|---|---|---|
| **Model** | `model/` & `dao/` | `model/`: POJO ánh xạ bảng DB (`isCanHoTro()` cho `boolean`). `dao/`: JDBC `PreparedStatement`, hỗ trợ nhận `Connection` dùng chung cho Transaction. Không chứa code Swing. |
| **View (Designer)** | `ui/` | Cặp **`*Form.form` (XML)** + **`*Form.java` (`extends JPanel`)**. Không sửa tay trong `//GEN-BEGIN:initComponents`, dùng `tuyChinhGiaoDien()` cho phần hiển thị tĩnh, expose getter cho Controller. Không viết SQL/logic. |
| **Controller** | `controller/` | `*Controller.java`: gắn listener (`ActionListener`, `ListSelectionListener`, `DocumentListener`), validate, gọi DAO, cập nhật `JTable`/`JOptionPane`. Hàm tự viết đặt bằng **tiếng Việt không dấu**. |

---

## 3. Thiết kế Cơ sở dữ liệu Microsoft SQL Server (`qlpm.sql` — Đúng 14 bảng)

Cơ sở dữ liệu **`QuanLyPhongMay`** gồm **14 bảng T-SQL**, dùng `DECIMAL(18,0)` cho mọi cột tiền tệ và hỗ trợ xóa mềm (`TrangThai = 'NGUNG_HOAT_DONG'`) khi bản ghi đã phát sinh dữ liệu liên kết:

| STT | Tên bảng | Cột chính & Kiểu dữ liệu / Ràng buộc | Vai trò & Quy tắc Nghiệp vụ |
|---|---|---|---|
| 1 | `TaiKhoan` | `MaTK` (PK IDENTITY), `TenDangNhap` (UNIQUE), `MatKhau` (chữ thường đơn giản), `HoTen`, `VaiTro` (`QUAN_LY`/`NHAN_VIEN`/`NGUOI_DUNG`), `MaND` (`INT FK NULL`), `TrangThai` (`HOAT_DONG`/`NGUNG_HOAT_DONG`) | Đăng nhập & phân quyền theo 3 vai trò tổng quát; `MaND NULL` tùy chọn gắn với hồ sơ trong `NguoiDung`; kiểm tra `TrangThai = 'HOAT_DONG'` khi đăng nhập. |
| 2 | `PhongMay` | `MaPhong` (PK), `TenPhong`, `LoaiPhong` (`NVARCHAR(50)`, gợi ý *Phòng thường / Phòng cấu hình cao / Phòng thực hành / Phòng thi / Phòng chung*, không khóa `CHECK`), `SoMayToiDa`, `MoTa`, `TrangThai` (`HOAT_DONG`/`NGUNG_HOAT_DONG`) | Phân loại phòng tự do theo mọi mô hình sử dụng; kiểm tra `COUNT(MayTinh) <= SoMayToiDa` khi thêm/chuyển máy. |
| 3 | `BangGia` | `MaGia` (PK), `TenGoiGia`, `LoaiApDung` (`THEO_GIO`/`TRON_GOI`/`MIEN_PHI`), `DonGiaGio` (`DECIMAL(18,0)`), `SoGioTronGoi` (`INT NULL`), `GiaTronGoi` (`DECIMAL(18,0) NULL`), `GhiChu`, `TrangThai` | Áp giá theo giờ, gói cố định (yêu cầu `DonGiaGio >= 0` làm đơn giá vượt giờ) hoặc `0 đ` (`MIEN_PHI`); hỗ trợ xóa mềm. |
| 4 | `MayTinh` | `MaMay` (PK), `TenMay`, `MaPhong` (FK), `MaGia` (FK), `CauHinh`, `TrangThai` (`TRONG`/`DANG_SU_DUNG`/`BI_KHOA`/`BAO_TRI`/`NGUNG_HOAT_DONG`), `CanHoTro` (`BIT DEFAULT 0`) | Lưu trạng thái máy; cấm chuyển sang `BAO_TRI` hoặc `NGUNG_HOAT_DONG` khi có phiên `DANG_CHAY`. `SoDoLuoiMay` ẩn máy `NGUNG_HOAT_DONG` và ưu tiên hiển thị `CanHoTro = 1`. |
| 5 | `BaoTriMay` | `MaBT` (PK), `MaMay` (FK), `MaTK` (FK), `NgayBao`, `MoTaSuCo`, `ChiPhi` (`DECIMAL(18,0)`), `TrangThai` (`CHO_XU_LY`/`DANG_SUA`/`DA_XONG`) | Nguồn duy nhất ghi nhận chi phí sửa máy; chỉ cho chuyển `DANG_SUA` (máy sang `BAO_TRI`) khi máy không có phiên `DANG_CHAY`; khi `DA_XONG` trả máy về `TRONG`. |
| 6 | `NguoiDung` | `MaND` (PK), `HoTen`, `SoDienThoai`, `PhanLoai` (`NVARCHAR(50)`, gợi ý *Khách vãng lai / Thành viên / Học viên / Thí sinh / Nhân sự*, không khóa `CHECK`), `DonVi` (Lớp/Nhóm/Đơn vị/Hạng thẻ), `SoDu` (`DECIMAL(18,0) CHECK (SoDu >= 0)`), `TrangThai` | Lưu chung mọi đối tượng sử dụng máy; dùng `SoDu` để nạp/trừ số dư linh hoạt không phụ thuộc tên phân loại. |
| 7 | `CaSuDung` | `MaCa` (PK), `TenCa`, `LoaiCa` (`CA_TRUC`/`CA_NHOM`), `MaPhong` (FK), `MaTK` (FK), `BatDauDuKien`, `KetThucDuKien`, `GhiChu`, `TrangThai` (`SAP_DIEN_RA`/`DANG_HOAT_DONG`/`DA_KET_THUC`/`DA_HUY`) | Dùng chung cho ca trực/phục vụ theo giờ và ca theo nhóm/lớp/buổi thi. |
| 8 | `PhienSuDung` | `MaPhien` (PK), `MaMay` (FK), `MaND` (`INT FK NULL`), `MaCa` (`INT FK NULL`), `MaGia` (`INT FK NOT NULL`), `MaTK` (FK), `LoaiPhien` (`CO_TINH_PHI`/`MIEN_PHI`), `ThoiGianBatDau`, `ThoiGianKetThuc`, `DonGiaApDung` (`DECIMAL(18,0)`), `TienMay` (`DECIMAL(18,0)`), `TrangThai` (`DANG_CHAY`/`DA_KET_THUC`/`DA_HUY`) | `MaND NULL` cho người vãng lai/ca nhóm; `MaGia NOT NULL` lấy mặc định từ `MayTinh.MaGia` và tự đồng bộ `LoaiPhien` (`MIEN_PHI` ↔ `MIEN_PHI`). Filtered unique index `(MaMay) WHERE TrangThai = 'DANG_CHAY'`. Đóng phiên: kiểm tra không còn `ChiTietDichVu` `DA_MUON`, trả `MayTinh` về `TRONG`. Tính tiền: `THEO_GIO` dùng `(Số phút / 60.0) * DonGiaApDung` làm tròn lên `1.000 đ`; `TRON_GOI` dùng `GiaTronGoi` cho tối đa `SoGioTronGoi` giờ (vượt giờ cộng `(phút vượt / 60.0) * BangGia.DonGiaGio`); `MIEN_PHI`/`DA_HUY` có `TienMay = 0`. |
| 9 | `TuongTacMay` | `MaTT` (PK), `MaMay` (`INT FK NULL`), `MaPhong` (`INT FK NULL`), `MaTK` (FK), `LoaiTuongTac` (`THONG_BAO`/`KHOA_MAY`/`MO_MAY`/`HO_TRO`), `NoiDung`, `ThoiGianGui`, `TrangThai` (`CHO_XU_LY`/`DA_XU_LY`) | Lệnh tức thời (`THONG_BAO`/`KHOA_MAY`/`MO_MAY`) lưu `DA_XU_LY`; `HO_TRO` khởi tạo `CHO_XU_LY` và chuyển `DA_XU_LY` (kèm `CanHoTro = 0`) khi xử lý xong. Thông báo phía máy trạm khớp theo `(MaMay = ? OR (MaMay IS NULL AND MaPhong = ?) OR (MaMay IS NULL AND MaPhong IS NULL))`. `KHOA_MAY`/`MO_MAY` giữ nguyên `BAO_TRI`, mở khóa trả `DANG_SU_DUNG` nếu còn phiên `DANG_CHAY` ngược lại `TRONG`. |
| 10 | `DichVu` | `MaDV` (PK), `TenDV`, `LoaiDV` (`DO_UONG`/`DO_AN`/`THE_NAP`/`THIET_BI`/`KHAC`), `DonGia` (`DECIMAL(18,0)`), `SoLuongTon` (`INT CHECK (SoLuongTon >= 0)`), `TrangThai` | Danh mục mặt hàng, thẻ nạp, thiết bị cho mượn và dịch vụ khác kèm tồn kho an toàn. |
| 11 | `ChiTietDichVu` | `MaCTDV` (PK), `MaPhien` (`INT FK NULL`), `MaHD` (`INT FK NULL`), `MaDV` (FK), `SoLuong`, `DonGiaLucBan` (`DECIMAL(18,0)`), `ThanhTien` (`DECIMAL(18,0)`), `TrangThai` (`DA_GOI`/`DA_MUON`/`DA_TRA`/`DA_HUY`) | `CHECK (MaPhien IS NOT NULL OR MaHD IS NOT NULL)`. Trừ/hoàn `SoLuongTon` nguyên tử; khóa sửa/xóa sau khi `HoaDon` thanh toán; `DA_TRA` hoàn tồn cho `THIET_BI`. `THE_NAP` chỉ do `QUAN_LY`/`NHAN_VIEN` bán cho `MaND != NULL` và **chỉ cộng `NguoiDung.SoDu` khi `HoaDon = DA_THANH_TOAN`**. |
| 12 | `HoaDon` | `MaHD` (PK), `MaPhien` (`INT FK NULL`), `MaND` (`INT FK NULL`), `MaTK` (FK), `NgayLap`, `TienMay`, `TienDichVu`, `TongTien`, `PhuongThucTT` (`TIEN_MAT`/`CHUYEN_KHOAN`/`SO_DU_TAI_KHOAN`), `TrangThai` (`DA_THANH_TOAN`/`DA_HUY`) | `MaPhien NULL` cho phép bán lẻ/nạp `THE_NAP` tại quầy; filtered unique index `(MaPhien) WHERE MaPhien IS NOT NULL AND TrangThai = 'DA_THANH_TOAN'`. Cấm dùng `SO_DU_TAI_KHOAN` để mua `THE_NAP`. Nếu thanh toán `SO_DU_TAI_KHOAN`, trừ `NguoiDung.SoDu` (và hoàn `SoDu` khi chuyển `DA_HUY`). |
| 13 | `BaoCaoCa` | `MaBC` (PK), `MaCa` (`INT FK NULL`), `MaTK` (FK), `MaPhong` (`INT FK NULL`), `NgayCa`, `TongDoanhThu` (`DECIMAL(18,0)`), `SoPhien`, `GhiChuBanGiao`, `TrangThai` (`NHAP`/`DA_CHOT`/`DA_HUY`) | Unique bản ghi chưa hủy (`TrangThai <> 'DA_HUY'`) cho mỗi `MaCa` khi `MaCa IS NOT NULL`; nếu `MaCa IS NULL` tổng hợp theo `NgayCa` + `MaTK`. Tự cộng `PhienSuDung = 'DA_KET_THUC'` và `HoaDon = 'DA_THANH_TOAN'` (gồm `MaPhien IS NULL`); lợi nhuận ròng trên tab thống kê tính thêm `ThuPhu - ChiPhi (PhieuThuChi) - BaoTriMay(ChiPhi, DA_XONG theo NgayBao)`. |
| 14 | `PhieuThuChi` | `MaPhieu` (PK), `LoaiPhieu` (`THU_PHU`/`CHI_PHI`), `SoTien` (`DECIMAL(18,0)`), `NgayLap`, `NoiDung`, `MaTK` (FK) | Ghi nhận thu phụ hoặc chi phí khác (nhập nước/điện/vật tư). **Không** ghi trùng chi phí sửa máy vốn đã nằm ở `BaoTriMay`. |

---

## 4. Ma trận Phân quyền theo 3 Vai trò Tổng quát (`ManHinhChinhForm`)

| Màn hình / Chức năng UI | `QUAN_LY` | `NHAN_VIEN` (Người phụ trách / Trực phòng) | `NGUOI_DUNG` (Người sử dụng máy trạm) |
|---|:---:|:---:|:---:|
| 0. `ManHinhNguoiDung` *(trong `app/chung/`)* | — | — | Có *(chọn máy `cboMayTram`, xem phiên, đọc thông báo, cảnh báo khóa, bấm Giơ tay, Làm mới)* |
| 1. `QuanLyTaiKhoan` | Có | — | — |
| 2. `QuanLyPhongMay` | Có | — | — |
| 3. `QuanLyBangGia` | Có *(Full CRUD)* | Chỉ xem / Tìm | Chỉ xem / Tìm |
| 4. `QuanLyMayTinh` | Có | Có | — |
| 5. `SoDoLuoiMay` | Có | Có | — |
| 6. `QuanLyBaoTri` | Có | Có | — |
| 7. `QuanLyPhienSuDung` | Có | Có | — *(chỉ xem phiên mình ở `ManHinhNguoiDung`)* |
| 8. `QuanLyCaSuDung` | Có | Có | — |
| 9. `DieuKhienVaThongBaoMay` | Có | Có | — |
| 10. `QuanLyNguoiDung` | Có | Có | — |
| 11. `QuanLyDichVu` | Có | Có | — |
| 12. `GoiDichVuPhien` | Có | Có | Chỉ thêm món / mượn đồ cho đúng phiên máy đang chọn *(khi không `BI_KHOA`, ẩn `THE_NAP`, không sửa/xóa/`DA_TRA`)* |
| 13. `QuanLyHoaDon` | Có | Có | — |
| 14. `QuanLyBaoCaoCa` | Có | Có | — |
| 15. `QuanLyThuChi` | Có | Có | — |
