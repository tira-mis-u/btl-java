---
name: 03-quy-uoc-dat-ten-va-lam-viec
trigger: always_on
description: Quy ước đặt tên UpperCamelCase tiếng Việt không dấu, hằng số trạng thái tổng quát, hàm tự viết tiếng Việt tránh đụng độ Swing event, và quy trình Git chống xung đột.
---

# Quy ước Đặt tên & Quy trình Làm việc Nhóm

## 1. Quy ước Đặt tên Thống nhất (Tiếng Việt Không dấu)
| Thành phần | Quy ước | Ví dụ chuẩn |
|---|---|---|
| **Thư mục / Package** | `lowercase` tiếng Việt không dấu | `app.hethong.ui`, `app.maytinh.controller`, `app.phienmay.dao`, `app.nguoidungdichvu.model` |
| **Tên Class** | `UpperCamelCase` tiếng Việt không dấu | `MayTinh`, `NguoiDung`, `MayTinhDAO`, `QuanLyMayTinhForm`, `QuanLyMayTinhController`, `PhienDangNhap` |
| **Tên Biến / Thuộc tính** | `camelCase` tiếng Việt không dấu | `maMay`, `maND`, `tenMay`, `donGiaGio`, `trangThai`, `canHoTro` |
| **Getter kiểu `boolean`** | Tiền tố `is` + `UpperCamelCase` | `isCanHoTro()`, `setCanHoTro(boolean)` |
| **Hàm nghiệp vụ tự viết (`Controller` / `DAO`)** | `camelCase` **tiếng Việt không dấu** | `xuLyThem()`, `xuLyCapNhat()`, `xuLyXoa()`, `taiBangDuLieu()`, `timKiemTheoTuKhoa()`, `kiemTraHopLe()`, `lamMoiForm()`, `tuyChinhGiaoDien()` |
| **Chữ ký DAO CRUD chuẩn** | Thống nhất kiểu trả về | `layTatCa()`, `timTheoMa(int ma)`, `timKiem(String tuKhoa)`, `them(...)` (`boolean` hoặc `int` mã mới), `capNhat(...)`, `xoaHoacNgungHoatDong(int ma)` |
| **Tiền tố Component Swing** | Tiền tố chuẩn + `UpperCamelCase` | `lbl`, `pnl`, `scr`, `txt`, `txa`, `cbo`, `chk`, `rad`, `spn`, `btn`, `tbl` (`pnlLuoiMay`, `tblMayTinh`, `btnThem`) |
| **Tên Bảng & Cột SQL Server** | `UpperCamelCase` tiếng Việt không dấu | Bảng `MayTinh`, `NguoiDung`, cột `MaMay`, `MaND`, `TenMay`, `TrangThai`, `CanHoTro` |

### Hằng số Trạng thái Chuẩn (Tổng quát, khớp giữa Java và `qlpm.sql`)
- `TaiKhoan.VaiTro`: `QUAN_LY`, `NHAN_VIEN`, `NGUOI_DUNG`
- `TaiKhoan.TrangThai`: `HOAT_DONG`, `NGUNG_HOAT_DONG`
- `PhongMay.LoaiPhong`: `NVARCHAR(50)` linh hoạt (gợi ý sẵn trong `JComboBox` editable: `Phòng thường`, `Phòng cấu hình cao`, `Phòng thực hành`, `Phòng thi`, `Phòng chung`...; **không khóa `CHECK`** trong SQL)
- `PhongMay.TrangThai` / `BangGia.TrangThai` / `NguoiDung.TrangThai` / `DichVu.TrangThai`: `HOAT_DONG`, `NGUNG_HOAT_DONG`
- `BangGia.LoaiApDung`: `THEO_GIO`, `TRON_GOI`, `MIEN_PHI`
- `MayTinh.TrangThai`: `TRONG`, `DANG_SU_DUNG`, `BI_KHOA`, `BAO_TRI`, `NGUNG_HOAT_DONG` *(kèm cờ `CanHoTro`: `0`/`1`)*
- `BaoTriMay.TrangThai`: `CHO_XU_LY`, `DANG_SUA`, `DA_XONG`
- `NguoiDung.PhanLoai`: `NVARCHAR(50)` linh hoạt (gợi ý sẵn trong `JComboBox` editable: `Khách vãng lai`, `Thành viên`, `Học viên`, `Thí sinh`, `Nhân sự`...; **không khóa `CHECK`**, phân biệt quyền nạp/trừ số dư chỉ dựa vào `SoDu >= 0`)
- `CaSuDung.LoaiCa`: `CA_TRUC`, `CA_NHOM`; `TrangThai`: `SAP_DIEN_RA`, `DANG_HOAT_DONG`, `DA_KET_THUC`, `DA_HUY`
- `PhienSuDung.LoaiPhien`: `CO_TINH_PHI`, `MIEN_PHI`; `TrangThai`: `DANG_CHAY`, `DA_KET_THUC`, `DA_HUY`
- `TuongTacMay.LoaiTuongTac`: `THONG_BAO`, `KHOA_MAY`, `MO_MAY`, `HO_TRO`; `TrangThai`: `CHO_XU_LY`, `DA_XU_LY`
- `DichVu.LoaiDV`: `DO_UONG`, `DO_AN`, `THE_NAP`, `THIET_BI`, `KHAC`
- `ChiTietDichVu.TrangThai`: `DA_GOI`, `DA_MUON`, `DA_TRA`, `DA_HUY`
- `HoaDon.PhuongThucTT`: `TIEN_MAT`, `CHUYEN_KHOAN`, `SO_DU_TAI_KHOAN`; `TrangThai`: `DA_THANH_TOAN`, `DA_HUY`
- `BaoCaoCa.TrangThai`: `NHAP`, `DA_CHOT`, `DA_HUY`
- `PhieuThuChi.LoaiPhieu`: `THU_PHU`, `CHI_PHI`

## 2. Quy tắc Git & Chống Xung đột trên 5 Máy
1. **Cô lập cấu hình DB cục bộ:** `DBConnect.java` đọc file `db.local.properties` (đã có trong `.gitignore`) trước khi dùng giá trị mặc định, tránh 5 máy sửa đè chuỗi SQL Server/mật khẩu của nhau.
2. **Mốc Merge Giai đoạn 2 bắt buộc:** Cả 5 nhóm hoàn thành `Model` + `DAO` và merge về `main` trước khi sang Giai đoạn 3 (vì UI nhóm 2, 3, 4, 5 cần gọi DAO của nhau).
3. **Một đầu mối ghép Menu:** Không để cả 5 nhánh tự sửa `ManHinhChinhForm` / `ManHinhChinhController`; chỉ **1 thành viên đại diện** gắn nút menu các màn hình đã hoàn thiện vào khung chính (hoặc dùng các slot chờ dựng sẵn từ Giai đoạn 1).
4. **Ranh giới file & `.gitignore`:** Chỉ sửa folder nhóm mình nhận (`hethong`, `maytinh`, `phienmay`, `nguoidungdichvu`, `thanhtoanbaocao`); luôn dùng đường dẫn tương đối `lib/...`; không commit `nbproject/private/`, `build/`, `dist/`, file `.class`.
5. **Cập nhật tiến độ:** Hoàn thành màn hình nào đánh dấu `[x]` vào `plans/02-phan-cong-5-nhom-crud.md` và chạy rà soát nhanh bằng `@ponytail-review`.
