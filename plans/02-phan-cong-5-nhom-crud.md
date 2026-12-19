# Bảng Phân chia 5 Nhóm Chức Năng × 3 CRUD UI (`btl-java`)

- **Quy tắc chung:** Tổng cộng có **5 nhóm chức năng**, tương ứng **5 thư mục riêng** dưới `src/app/`. Mỗi nhóm gồm **3 CRUD UI** dạng **`JPanel` Form** (tổng **15 màn hình**), trong đó mỗi nhóm có **ít nhất 1 màn hình Full CRUD** (đủ 4 thao tác *Thêm – Xem/Tìm – Sửa – Xóa*).
- **Quy ước xóa an toàn (Soft Delete) & Hành động nghiệp vụ:**
  - Trên các bảng danh mục (`TaiKhoan`, `PhongMay`, `BangGia`, `MayTinh`, `NguoiDung`, `DichVu`): nếu bản ghi chưa phát sinh giao dịch → xóa cứng (`DELETE`); nếu đã có dữ liệu liên kết → tự chuyển sang `TrangThai = 'NGUNG_HOAT_DONG'`.
  - Trên màn hình giao dịch/nhật ký (`QuanLyHoaDon`, `QuanLyBaoCaoCa`, `DieuKhienVaThongBaoMay`): Sửa/Xóa thực hiện theo hành động nghiệp vụ chuẩn (*Hủy hóa đơn*, *Cập nhật ghi chú bàn giao / Chốt ca*, *Đánh dấu đã xử lý*), không sửa tay tổng tiền doanh thu.
- **Trạng thái phân công:** Cột **Thành viên phụ trách** hiện để trống để 5 bạn (`Nguyễn Quốc Trung`, `Phạm Trung Hiếu`, `Phạm Văn Đam`, `Trần Quốc Thuận`, `Lê Nguyễn Minh Trí`) tự lựa chọn và điền tên vào đây trước Giai đoạn 2.

---

## Bảng tổng hợp 5 Nhóm Chức Năng

| STT | Nhóm chức năng & Thư mục (`src/app/...`) | Thành viên phụ trách | 3 CRUD UI thuộc nhóm (`*Form.form` + `*Form.java` + `*Controller.java`) | Mức CRUD & Hành động chính | Tiến độ |
|---|---|---|---|---|---|
| 1 | **Nhóm 1: Hệ thống, Phòng máy & Bảng giá**<br>(`src/app/hethong/`) | *(Chưa gán — tự chọn)* | 1. `QuanLyTaiKhoan` (`TaiKhoan`: `QUAN_LY` / `NHAN_VIEN` / `NGUOI_DUNG`, tùy chọn `MaND` qua `NguoiDungDAO`)<br>2. `QuanLyPhongMay` (`PhongMay`: `LoaiPhong` nhập linh hoạt)<br>3. `QuanLyBangGia` (`BangGia`: `THEO_GIO`, `TRON_GOI`, `MIEN_PHI`; khóa C-U-D nếu `VaiTro != QUAN_LY`) | Cả 3 đều đủ **Full C-R-U-D** (kèm xóa mềm khi đã có giao dịch) | `[ ]` 0/3 |
| 2 | **Nhóm 2: Máy tính, Sơ đồ lưới máy & Bảo trì**<br>(`src/app/maytinh/`) | *(Chưa gán — tự chọn)* | 1. `QuanLyMayTinh` (`MayTinh`)<br>2. `SoDoLuoiMay` (`MayTinh` + `PhongMay`: lưới thẻ máy trực quan, lọc phòng, đổi trạng thái nhanh, tiếp nhận & xử lý máy *Giơ tay / Cần hỗ trợ*)<br>3. `QuanLyBaoTri` (`BaoTriMay`) | `QuanLyMayTinh`, `QuanLyBaoTri`: **Full C-R-U-D**; `SoDoLuoiMay`: R-U + thao tác nhanh trạng thái & hỗ trợ | `[ ]` 0/3 |
| 3 | **Nhóm 3: Phiên sử dụng, Ca & Tương tác máy**<br>(`src/app/phienmay/`) | *(Chưa gán — tự chọn)* | 1. `QuanLyPhienSuDung` (`PhienSuDung`: mở phiên `CO_TINH_PHI` hoặc `MIEN_PHI`, tính tiền theo giờ/gói, kết thúc/hủy)<br>2. `QuanLyCaSuDung` (`CaSuDung`: `CA_TRUC` & `CA_NHOM`)<br>3. `DieuKhienVaThongBaoMay` (`TuongTacMay`: Khóa/Mở máy, Gửi thông báo, Xử lý yêu cầu hỗ trợ) | `QuanLyPhienSuDung`, `QuanLyCaSuDung`: **Full C-R-U-D**; `DieuKhienVaThongBaoMay`: C-R-U-D theo trạng thái xử lý | `[ ]` 0/3 |
| 4 | **Nhóm 4: Người dùng & Dịch vụ**<br>(`src/app/nguoidungdichvu/`) | *(Chưa gán — tự chọn)* | 1. `QuanLyNguoiDung` (`NguoiDung`: `PhanLoai` linh hoạt, `DonVi`, `SoDu`)<br>2. `QuanLyDichVu` (`DichVu`: đồ uống, đồ ăn, thẻ nạp, thiết bị mượn, khác + tồn kho)<br>3. `GoiDichVuPhien` (`ChiTietDichVu`: thêm món/mượn thiết bị; với `NGUOI_DUNG` chỉ cho gọi/mượn đúng phiên đang chọn và ẩn `THE_NAP`/sửa/xóa/`DA_TRA`) | Cả 3 đều đủ **Full C-R-U-D** *(có phân quyền `VaiTro` rõ ràng)* | `[ ]` 0/3 |
| 5 | **Nhóm 5: Hóa đơn, Chốt ca & Thu chi / Thống kê**<br>(`src/app/thanhtoanbaocao/`) | *(Chưa gán — tự chọn)* | 1. `QuanLyHoaDon` (`HoaDon`: lập hóa đơn cho phiên đã kết thúc hoặc bán lẻ tại quầy, tra cứu, cập nhật PTTT hoặc hủy hóa đơn `DA_HUY`)<br>2. `QuanLyBaoCaoCa` (`BaoCaoCa`: chốt ca tự tổng hợp doanh thu & số phiên + tab thống kê + sửa ghi chú bàn giao/hủy nháp)<br>3. `QuanLyThuChi` (`PhieuThuChi`: thu phụ & chi phí ngoài phần bảo trì máy) | `QuanLyThuChi`: **Full C-R-U-D**; `QuanLyHoaDon` & `QuanLyBaoCaoCa`: C-R-U-D theo quy tắc tài chính | `[ ]` 0/3 |

---

## Checklist chi tiết cho từng Nhóm (Cập nhật `[x]` khi xong)

### Nhóm 1 — `src/app/hethong/` — Thành viên: `______________________`
- [ ] **CRUD 1:** `QuanLyTaiKhoanForm` (.form + JPanel) & `QuanLyTaiKhoanController` + `TaiKhoan` + `TaiKhoanDAO` *(Full C-R-U-D)*
- [ ] **CRUD 2:** `QuanLyPhongMayForm` (.form + JPanel) & `QuanLyPhongMayController` + `PhongMay` + `PhongMayDAO` *(Full C-R-U-D)*
- [ ] **CRUD 3:** `QuanLyBangGiaForm` (.form + JPanel) & `QuanLyBangGiaController` + `BangGia` + `BangGiaDAO` *(Full C-R-U-D)*

### Nhóm 2 — `src/app/maytinh/` — Thành viên: `______________________`
- [ ] **CRUD 1:** `QuanLyMayTinhForm` (.form + JPanel) & `QuanLyMayTinhController` + `MayTinh` + `MayTinhDAO` *(Full C-R-U-D)*
- [ ] **CRUD 2:** `SoDoLuoiMayForm` (.form + JPanel) & `SoDoLuoiMayController` *(R-U lưới máy + xử lý Giơ tay / Cần hỗ trợ)*
- [ ] **CRUD 3:** `QuanLyBaoTriForm` (.form + JPanel) & `QuanLyBaoTriController` + `BaoTriMay` + `BaoTriMayDAO` *(Full C-R-U-D)*

### Nhóm 3 — `src/app/phienmay/` — Thành viên: `______________________`
- [ ] **CRUD 1:** `QuanLyPhienSuDungForm` (.form + JPanel) & `QuanLyPhienSuDungController` + `PhienSuDung` + `PhienSuDungDAO` *(Full C-R-U-D)*
- [ ] **CRUD 2:** `QuanLyCaSuDungForm` (.form + JPanel) & `QuanLyCaSuDungController` + `CaSuDung` + `CaSuDungDAO` *(Full C-R-U-D)*
- [ ] **CRUD 3:** `DieuKhienVaThongBaoMayForm` (.form + JPanel) & `DieuKhienVaThongBaoMayController` + `TuongTacMay` + `TuongTacMayDAO` *(C-R-U-D nghiệp vụ)*

### Nhóm 4 — `src/app/nguoidungdichvu/` — Thành viên: `______________________`
- [ ] **CRUD 1:** `QuanLyNguoiDungForm` (.form + JPanel) & `QuanLyNguoiDungController` + `NguoiDung` + `NguoiDungDAO` *(Full C-R-U-D)*
- [ ] **CRUD 2:** `QuanLyDichVuForm` (.form + JPanel) & `QuanLyDichVuController` + `DichVu` + `DichVuDAO` *(Full C-R-U-D)*
- [ ] **CRUD 3:** `GoiDichVuPhienForm` (.form + JPanel) & `GoiDichVuPhienController` + `ChiTietDichVu` + `ChiTietDichVuDAO` *(Full C-R-U-D)*

### Nhóm 5 — `src/app/thanhtoanbaocao/` — Thành viên: `______________________`
- [ ] **CRUD 1:** `QuanLyHoaDonForm` (.form + JPanel) & `QuanLyHoaDonController` + `HoaDon` + `HoaDonDAO` *(C-R-U-D nghiệp vụ)*
- [ ] **CRUD 2:** `QuanLyBaoCaoCaForm` (.form + JPanel) & `QuanLyBaoCaoCaController` + `BaoCaoCa` + `BaoCaoCaDAO` *(C-R-U-D chốt ca + thống kê)*
- [ ] **CRUD 3:** `QuanLyThuChiForm` (.form + JPanel) & `QuanLyThuChiController` + `PhieuThuChi` + `PhieuThuChiDAO` *(Full C-R-U-D)*
