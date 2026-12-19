# PHẦN MỀM QUẢN LÝ PHÒNG MÁY (`btl-java`)

Ứng dụng desktop xây dựng bằng **Java Swing (Apache NetBeans Ant, JDK 17)** theo kiến trúc **MVC**, kết nối **Microsoft SQL Server (JDBC)**, thiết kế tổng quát theo nghiệp vụ phòng máy để sử dụng linh hoạt cho nhiều mô hình khác nhau (phòng dịch vụ/quán net, phòng thực hành tin học kiểu NetSupport School, trung tâm đào tạo, phòng thi, thư viện...).

> **Trạng thái hiện tại:** Đã hoàn thiện tài liệu thiết kế, lộ trình trong [plans/](plans/00-ke-hoach-tong-the.md), quy chuẩn giao diện sáng [DESIGN.md](DESIGN.md), `.gitignore` và bộ não AI [.agents/](.agents/memory/MEMORY.md). Dự án sẵn sàng cho 5 thành viên chọn nhóm chức năng và triển khai từ Giai đoạn 0.

---

## 1. Mục tiêu & 3 Vai trò Tổng quát

### Mục tiêu
- Quản lý tập trung phòng máy, máy trạm, cấu hình và 5 trạng thái hoạt động (`Trống`, `Đang sử dụng`, `Bảo trì`, `Cần hỗ trợ`, `Đang khóa`).
- Dùng chung một cấu trúc bảng và luồng xử lý tổng quát: linh hoạt bật/tắt tính phí (`CO_TINH_PHI` / `MIEN_PHI`), quản lý người dùng, ca sử dụng, dịch vụ/mượn trả thiết bị và điều khiển/thông báo tới máy trạm mà không phải tách app hay tách vai trò lẻ theo từng nghề.
- Giao diện **sáng sủa, dịu mắt, chữ rõ dễ đọc cho mọi lứa tuổi** (nhất là người phụ trách phòng, giảng viên, người lớn tuổi), tránh lỗi thời, không bị "nhựa" và không AI Slop.

### 3 Vai trò tổng quát (`TaiKhoan.VaiTro`)
| Vai trò | Mô tả quyền hạn chính trên `ManHinhChinhForm` |
|---|---|
| **`QUAN_LY`** *(Quản lý)* | Toàn quyền cấu hình hệ thống, tài khoản, phòng máy, bảng giá và toàn bộ 15 màn hình nghiệp vụ. |
| **`NHAN_VIEN`** *(Nhân viên / Người phụ trách phòng)* | Dùng chung cho người trực tiếp điều hành phòng máy (nhân viên trực quầy, giáo viên hướng dẫn thực hành, kỹ thuật viên, giám thị...): lưới máy, máy tính, phiên, ca sử dụng, khóa/mở & thông báo máy, người dùng, dịch vụ/mượn đồ, hóa đơn, bảo trì, thu chi, chốt ca, xem bảng giá. |
| **`NGUOI_DUNG`** *(Người dùng máy)* | Học sinh, sinh viên, thí sinh, khách ngồi máy: giao diện không sidebar trống — chỉ có `ManHinhNguoiDung` (chọn máy trạm nếu chưa gắn `MaND`, xem phiên, đọc thông báo, nhận cảnh báo khóa máy, bấm *Giơ tay / Cần hỗ trợ*, *Làm mới*), *Xem bảng giá* (`QuanLyBangGia` chế độ chỉ đọc) và *Gọi món/Mượn đồ* (`GoiDichVuPhien` khóa chặt vào phiên của chính mình). |

---

## 2. Phạm vi Chức năng theo 5 Nhóm Chức năng

Toàn bộ chức năng chia đều vào **5 thư mục nhóm chức năng**, mỗi nhóm gồm **3 màn hình CRUD UI** (dạng `JPanel` Form, trong đó mỗi nhóm có ít nhất 1 màn hình đủ bộ *Create – Read – Update – Delete*):

1. **Nhóm Hệ thống, Phòng máy & Bảng giá (`app.hethong`):**
   - Quản lý tài khoản đăng nhập (`QUAN_LY`, `NHAN_VIEN`, `NGUOI_DUNG`).
   - Quản lý danh sách phòng/khu vực máy (`PhongMay`, trường `LoaiPhong` nhập linh hoạt như *Phòng thường / Phòng cấu hình cao / Phòng thực hành / Phòng thi...*), kiểm soát sức chứa `SoMayToiDa`.
   - Quản lý bảng giá tổng quát (`THEO_GIO`, `TRON_GOI` với `SoGioTronGoi`/`GiaTronGoi`, `MIEN_PHI` `0 đ`; chỉ `QUAN_LY` được Thêm/Sửa/Xóa).
2. **Nhóm Máy tính, Sơ đồ lưới máy & Bảo trì (`app.maytinh`):**
   - Quản lý thông tin chi tiết từng máy trạm (`MayTinh`).
   - Sơ đồ lưới máy trực quan (`SoDoLuoiMay`): lọc theo phòng, xem đủ 5 trạng thái có nhãn chữ rõ ràng, đổi trạng thái nhanh và tiếp nhận máy đang bật *"Giơ tay / Cần hỗ trợ"* (`CanHoTro = 1`) từ người dùng.
   - Quản lý phiếu bảo trì, báo hỏng và chi phí sửa chữa máy (`BaoTriMay`).
3. **Nhóm Phiên sử dụng, Ca & Tương tác máy (`app.phienmay`):**
   - Quản lý phiên sử dụng (`CO_TINH_PHI` tính theo phút thực tế làm tròn lên bội `1.000 đ` hoặc gói `TRON_GOI`; `MIEN_PHI` `0 đ`); `MaGia` bắt buộc `NOT NULL` (tự lấy từ `MayTinh.MaGia`), hỗ trợ `MaND` trống (`NULL`) cho người vãng lai/ca nhóm; trước khi kết thúc phiên cảnh báo trả hết thiết bị `DA_MUON`, rồi trả `MayTinh` về `TRONG`.
   - Quản lý ca sử dụng (`CA_TRUC` theo khung giờ trực và `CA_NHOM` theo lớp/buổi học/buổi thi).
   - Điều khiển & tương tác máy qua trạng thái DB (`TuongTacMay`): khóa/mở máy (không ghi đè máy `BAO_TRI`, mở khóa trả về `DANG_SU_DUNG` nếu còn phiên đang chạy), gửi thông báo, xử lý yêu cầu hỗ trợ. *(Không dùng Socket LAN phức tạp.)*
4. **Nhóm Người dùng & Dịch vụ (`app.nguoidungdichvu`):**
   - Quản lý người sử dụng (`NguoiDung`: trường `PhanLoai` nhập linh hoạt như *Khách vãng lai / Thành viên / Học viên / Thí sinh...*, kèm `DonVi` và `SoDu >= 0`).
   - Quản lý danh mục dịch vụ (`DO_UONG`, `DO_AN`, `THE_NAP`, `THIET_BI`, `KHAC`) và tồn kho.
   - Gọi dịch vụ theo phiên hoặc hóa đơn bán lẻ (`ChiTietDichVu` gắn `MaPhien` hoặc `MaHD`), trừ/hoàn tồn kho nguyên tử; chỉ `QUAN_LY`/`NHAN_VIEN` bán `THE_NAP` (cộng `SoDu` khi `HoaDon = DA_THANH_TOAN`); hỗ trợ `DA_MUON` / `DA_TRA` cho `THIET_BI`.
5. **Nhóm Hóa đơn, Chốt ca & Thu chi / Thống kê (`app.thanhtoanbaocao`):**
   - Lập và tra cứu hóa đơn (`HoaDon`): gắn 1-1 với phiên (`MaPhien UNIQUE` khi khác `NULL`) hoặc bán lẻ tại quầy (`MaPhien = NULL`), thanh toán bằng tiền mặt, chuyển khoản hoặc trừ `SoDu` thành viên (hoàn `SoDu` nếu hủy hóa đơn `DA_HUY`).
   - Quản lý phiếu báo cáo chốt ca (`BaoCaoCa` gắn `MaCa`, tự động tổng hợp `TongDoanhThu`/`SoPhien` từ các phiên `DA_KET_THUC` và hóa đơn `DA_THANH_TOAN` kể cả hóa đơn bán lẻ + tab thống kê + cập nhật `GhiChuBanGiao`).
   - Quản lý phiếu thu phụ & chi phí khác (`PhieuThuChi` — không nhập trùng chi phí sửa máy vốn đã quản lý ở `BaoTriMay`).

### Quy trình sử dụng cơ bản
- **Luồng có tính phí:** Người phụ trách (`NHAN_VIEN`) → Chọn máy `TRONG` trên lưới máy → Chọn `NguoiDung` (hoặc để trống vãng lai) & mở `PhienSuDung` (`CO_TINH_PHI`) → Thêm dịch vụ vào `ChiTietDichVu` → Kết thúc phiên, tính tiền máy + dịch vụ → Lập `HoaDon` thanh toán và đưa máy về `TRONG`.
- **Luồng phòng thực hành / tương tác 2 cửa sổ (NetSupport School):** Người phụ trách (`NHAN_VIEN`) mở `CaSuDung` (`CA_NHOM`) và các phiên `MIEN_PHI` → Học sinh/người dùng (`NGUOI_DUNG`) đăng nhập tại cửa sổ máy trạm thấy phiên đang chạy, đọc `THONG_BAO` hoặc bấm **Giơ tay / Cần hỗ trợ** → Người phụ trách thấy ngay trạng thái `CanHoTro` trên `SoDoLuoiMay`, xử lý hoặc gửi lệnh `KHOA_MAY` / `MO_MAY` / `THONG_BAO` qua `TuongTacMay` → Cuối buổi đóng ca và lưu `BaoCaoCa`. *(Khi demo trên 1 máy, chỉ cần mở 2 cửa sổ app đăng nhập `NHAN_VIEN` và `NGUOI_DUNG` cùng trỏ 1 SQL Server.)*

---

## 3. Công nghệ & Thư viện sử dụng

| Thành phần | Công nghệ / Phiên bản chuẩn | Ghi chú |
|---|---|---|
| **Ngôn ngữ** | Java **JDK 17** (`javac.source=17`, `javac.target=17`) | Logic cơ bản, không dùng cú pháp/thư viện nặng |
| **IDE & Giao diện** | Apache NetBeans Ant + Java Swing (kéo thả **`.form` XML**) | 15 màn hình CRUD và `ManHinhNguoiDung` là **`JPanel` Form** |
| **Look & Feel** | **1 tệp JAR duy nhất:** `flatlaf-3.8.jar` (`FlatLightLaf`) | Giao diện sáng dịu mắt, 0 thư viện phụ thuộc |
| **Cơ sở dữ liệu** | **Microsoft SQL Server** (T-SQL) | Tương thích `SQLEXPRESS` & bản tiêu chuẩn |
| **Kết nối DB** | JDBC thuần **`mssql-jdbc-13.6.3.jre11.jar`** | Dùng `PreparedStatement` + Transaction |

---

## 4. Kiến trúc MVC & Cấu trúc Thư mục Dự án

Tham chiếu cấu trúc khung (`lib/`, `src/app/db/`, `src/app/demo/`, `qlpm.sql`) kết hợp phân thư mục theo **5 nhóm chức năng** để chức năng nhóm nào nằm trọn trong thư mục nhóm đó và tuân thủ chặt **MVC**:

```text
btl-java/
├── .agents/                          # Bộ não AI dùng chung qua Git cho mọi máy
│   ├── memory/MEMORY.md              # Ghi nhớ quyết định chung toàn nhóm
│   ├── rules/                        # 4 tệp luật tự động kích hoạt (always_on)
│   └── skills/                       # ponytail, ponytail-review, no-ai-design-slop, java-swing, swing-flatlaf-principles, swing-intellij-dialog-style
├── plans/                            # Kế hoạch tổng thể, lộ trình & phân công 5 nhóm
│   ├── 00-ke-hoach-tong-the.md
│   ├── 01-lo-trinh-va-tien-do.md
│   └── 02-phan-cong-5-nhom-crud.md
├── .gitignore                        # Bỏ qua nbproject/private, build, dist, .class, db.local.properties
├── AGENTS.md                         # Hướng dẫn cho Codex, Cursor, Antigravity...
├── CLAUDE.md                         # Hướng dẫn đồng bộ cho Claude Code
├── GEMINI.md                         # Hướng dẫn đồng bộ cho Antigravity / Gemini
├── DESIGN.md                         # Quy chuẩn giao diện sáng, dịu mắt, chống "nhựa", No AI Slop
├── README.md                         # Tài liệu tổng quan dự án (tệp này)
│
├── lib/                              # (Khởi tạo ở Giai đoạn 0) mssql-jdbc-13.6.3.jre11.jar + flatlaf-3.8.jar
├── qlpm.sql                          # (Khởi tạo ở Giai đoạn 0) Script T-SQL 14 bảng trên SQL Server
└── src/
    └── app/
        ├── db/                       # DBConnect.java (đọc db.local.properties nếu có, hỗ trợ Transaction)
        ├── chung/                    # Main, PhienDangNhap, DangNhap, ManHinhChinh, ManHinhNguoiDung (cho NGUOI_DUNG)
        ├── hethong/                  # Nhóm 1: model/, dao/, ui/ (*Form.form + JPanel), controller/
        ├── maytinh/                  # Nhóm 2: model/, dao/, ui/ (*Form.form + JPanel), controller/
        ├── phienmay/                 # Nhóm 3: model/, dao/, ui/ (*Form.form + JPanel), controller/
        ├── nguoidungdichvu/          # Nhóm 4: model/, dao/, ui/ (*Form.form + JPanel), controller/
        ├── thanhtoanbaocao/          # Nhóm 5: model/, dao/, ui/ (*Form.form + JPanel), controller/
        └── demo/                     # Các chương trình console kiểm thử JDBC / DAO / logic cơ bản
```

### Quy tắc Tách File Designer (XML) & Logic/Event + Đặt tên
1. **Tách riêng Designer và Controller (Cấm gộp chung vào 1 file):**
   - **Designer (`ui/*Form.form` XML + `*Form.java`):** Tạo dưới dạng **`JPanel` Form** (chỉ `DangNhapForm` và `ManHinhChinhForm` là `JFrame`). Tuyệt đối **không sửa tay** bên trong `//GEN-BEGIN:initComponents` và `//GEN-BEGIN:variables`; mọi tinh chỉnh tĩnh đặt trong `tuyChinhGiaoDien()` gọi sau `initComponents()`. `*Form.java` chỉ chứa getter component — không viết SQL hay logic.
   - **Logic & Event (`controller/*Controller.java`):** Gắn `ActionListener`, `ListSelectionListener`, `DocumentListener` từ Controller vào getter của View (nếu lỡ tạo stub event bằng NetBeans Design tab thì stub đó chỉ gọi đúng 1 dòng sang Controller).
2. **Quy ước Đặt tên (`UpperCamelCase` / `camelCase` tiếng Việt không dấu):**
   - Lớp: `MayTinh`, `NguoiDung`, `MayTinhDAO`, `QuanLyMayTinhForm`, `QuanLyMayTinhController`, `PhienDangNhap`.
   - Biến/thuộc tính: `maMay`, `maND`, `tenMay`, `donGiaGio`, `trangThai`, `isCanHoTro()`.
   - **Hàm tự viết (`Controller`/`DAO`):** Đặt bằng **tiếng Việt không dấu** (`xuLyThem()`, `xuLyCapNhat()`, `xuLyXoa()`, `taiBangDuLieu()`, `timKiemTheoTuKhoa()`, `kiemTraHopLe()`, `lamMoiForm()`) để tránh xung đột với hàm tiếng Anh của Java Swing / NetBeans.
3. **Xóa dữ liệu an toàn:** Bản ghi danh mục chưa phát sinh giao dịch → xóa cứng (`DELETE`); đã phát sinh dữ liệu liên kết → tự chuyển sang **Ngừng hoạt động (`NGUNG_HOAT_DONG`)** để không lỗi khóa ngoại SQL Server. Mật khẩu đăng nhập dùng chữ thường đơn giản cho dễ test đồ án.

---

## 5. Cơ sở dữ liệu Dự kiến (Microsoft SQL Server — Đúng 14 bảng trong `qlpm.sql`)

Chi tiết cột, ràng buộc và enum trạng thái xem tại [plans/00-ke-hoach-tong-the.md](plans/00-ke-hoach-tong-the.md):

| STT | Bảng | Mô tả vai trò |
|---|---|---|
| 1 | `TaiKhoan` | Tài khoản đăng nhập, mật khẩu và 3 vai trò tổng quát (`QUAN_LY`, `NHAN_VIEN`, `NGUOI_DUNG`), `MaND` tùy chọn, `TrangThai`. |
| 2 | `PhongMay` | Danh sách phòng/khu vực máy (`LoaiPhong` linh hoạt không khóa cứng), `SoMayToiDa`. |
| 3 | `BangGia` | Đơn giá theo giờ (`THEO_GIO`), trọn gói (`TRON_GOI` với `SoGioTronGoi`, `GiaTronGoi`) và `MIEN_PHI` (`0 đ`), `TrangThai`. |
| 4 | `MayTinh` | Máy trạm, phòng trực thuộc, cấu hình, `TrangThai` và cờ `CanHoTro` (`BIT`). |
| 5 | `BaoTriMay` | Phiếu báo hỏng, mô tả sự cố và chi phí sửa chữa máy (`ChiPhi`). |
| 6 | `NguoiDung` | Người dùng máy (`PhanLoai` linh hoạt, `DonVi`, `SoDu >= 0`, `TrangThai`). |
| 7 | `CaSuDung` | Ca trực theo giờ (`CA_TRUC`) hoặc ca theo nhóm/lớp/buổi thi (`CA_NHOM`). |
| 8 | `PhienSuDung` | Phiên sử dụng (`CO_TINH_PHI` / `MIEN_PHI`), `MaGia NOT NULL`, cho phép `MaND NULL`. |
| 9 | `TuongTacMay` | Lệnh tương tác (`THONG_BAO`, `KHOA_MAY`, `MO_MAY`, `HO_TRO`) giữa người phụ trách và máy trạm. |
| 10 | `DichVu` | Đồ uống, đồ ăn, thẻ nạp (`THE_NAP`), thiết bị mượn (`THIET_BI`), khác (`KHAC`), `SoLuongTon >= 0`, `TrangThai`. |
| 11 | `ChiTietDichVu` | Chi tiết dịch vụ gắn phiên (`MaPhien`) hoặc bán lẻ (`MaHD`), hỗ trợ `DA_GOI` / `DA_MUON` / `DA_TRA` / `DA_HUY`. |
| 12 | `HoaDon` | Hóa đơn phiên (`MaPhien UNIQUE`) hoặc bán lẻ tại quầy (`MaPhien NULL`), `PhuongThucTT`. |
| 13 | `BaoCaoCa` | Phiếu chốt ca gắn `MaCa`, tự tổng hợp doanh thu & số phiên từ `HoaDon`/`PhienSuDung`. |
| 14 | `PhieuThuChi` | Thu phụ và chi phí khác ngoài phần sửa chữa máy (không trùng `BaoTriMay`). |

---

## 6. Quy chuẩn Giao diện (`DESIGN.md`) & Bộ não `.agents/`

- **Giao diện Sáng, Dịu mắt & Chống "Nhựa" ([DESIGN.md](DESIGN.md) & [.agents/rules/02-giao-dien-sang-chong-slop.md](.agents/rules/02-giao-dien-sang-chong-slop.md)):**
  - Nền 3 lớp (`#F4F6F9` / `#EEF2F7` / `#FFFFFF`), chữ chính `#111827`, chữ phụ `#475569`, chữ chú thích `#526071` *(đạt tương phản WCAG `>= 5.7:1` trên mọi nền)*, thanh bên đặt trong `JScrollPane` vừa màn hình `1366x768`.
  - Font `Segoe UI` cỡ `13–14pt` dễ đọc cho mọi lứa tuổi, hàng `JTable` cao `30px`, bo góc tiết chế `6px`, 1 màu nhấn `#1D4ED8` cho nút chính, tách riêng 5 màu trạng thái máy (`Cần hỗ trợ` dùng `#0F766E` / `#ECFEFF` riêng biệt khỏi `Bảo trì` và ưu tiên hiển thị khi máy đang dùng bấm giơ tay), ẩn máy `NGUNG_HOAT_DONG`, cấm Dark Mode neon, emoji, `TitledBorder` lồng nhau hay gradient tím.
- **Bộ não `.agents/` đồng bộ mọi máy:**
  - `AGENTS.md`, `GEMINI.md`, `CLAUDE.md` và 4 rule `always_on` trong `.agents/rules/`.
  - Skills cài trong `.agents/skills/`: `ponytail`, `ponytail-review`, `no-ai-design-slop`, `java-swing`, `swing-flatlaf-principles`, `swing-intellij-dialog-style` — kèm quy tắc chặn cứng để AI không copy nhầm code mẫu Gradle/Dark Mode/MigLayout của skill tải ngoài.

---

## 7. Phân công theo 5 Nhóm Chức Năng (Bỏ trống Tên Thành viên để tự chọn)

**Danh sách 5 thành viên nhóm:** Nguyễn Quốc Trung · Phạm Trung Hiếu · Phạm Văn Đam · Trần Quốc Thuận · Lê Nguyễn Minh Trí.

Mỗi thành viên chọn **1 nhóm chức năng** dưới đây và tự điền tên vào đây lẫn [plans/02-phan-cong-5-nhom-crud.md](plans/02-phan-cong-5-nhom-crud.md). Mỗi nhóm gồm **3 CRUD UI** (`JPanel` Form) và đều có ít nhất 1 **Full CRUD**:

| STT | Nhóm chức năng (`src/app/<nhom>/`) | Thành viên phụ trách | 3 CRUD UI thuộc nhóm | Mức CRUD & Quy tắc |
|---|---|---|---|---|
| 1 | **Hệ thống, Phòng máy & Bảng giá** (`hethong/`) | *(Thành viên tự điền)* | 1. `QuanLyTaiKhoan`<br>2. `QuanLyPhongMay`<br>3. `QuanLyBangGia` | Đủ **Full C-R-U-D** (xóa mềm khi có dữ liệu liên kết) |
| 2 | **Máy tính, Sơ đồ lưới máy & Bảo trì** (`maytinh/`) | *(Thành viên tự điền)* | 1. `QuanLyMayTinh`<br>2. `SoDoLuoiMay` (lưới máy dùng chung + xử lý máy *Giơ tay / Cần hỗ trợ*)<br>3. `QuanLyBaoTri` | `QuanLyMayTinh`, `QuanLyBaoTri`: **Full C-R-U-D**; `SoDoLuoiMay`: R-U + thao tác nhanh |
| 3 | **Phiên sử dụng, Ca & Tương tác máy** (`phienmay/`) | *(Thành viên tự điền)* | 1. `QuanLyPhienSuDung`<br>2. `QuanLyCaSuDung`<br>3. `DieuKhienVaThongBaoMay` | `QuanLyPhienSuDung`, `QuanLyCaSuDung`: **Full C-R-U-D**; `DieuKhienVaThongBaoMay`: C-R-U-D theo trạng thái xử lý |
| 4 | **Người dùng & Dịch vụ** (`nguoidungdichvu/`) | *(Thành viên tự điền)* | 1. `QuanLyNguoiDung`<br>2. `QuanLyDichVu`<br>3. `GoiDichVuPhien` | Đủ **Full C-R-U-D** (kiểm soát tồn kho & trả đồ mượn) |
| 5 | **Hóa đơn, Chốt ca & Thu chi / Thống kê** (`thanhtoanbaocao/`) | *(Thành viên tự điền)* | 1. `QuanLyHoaDon`<br>2. `QuanLyBaoCaoCa` (+ tab thống kê)<br>3. `QuanLyThuChi` | `QuanLyThuChi`: **Full C-R-U-D**; `QuanLyHoaDon`, `QuanLyBaoCaoCa`: C-R-U-D theo quy tắc tài chính |

---

## 8. Hướng dẫn Cài đặt & Chạy trên Máy Cá nhân

1. **Chuẩn bị công cụ:** Cài **JDK 17**, **Apache NetBeans** và **Microsoft SQL Server** (`SQLEXPRESS` + SSMS).
2. **Cấu hình SQL Server cho JDBC:**
   - Mở **SQL Server Configuration Manager** → bật **TCP/IP** (đặt cổng `1433` ở `IPAll`) → khởi động lại dịch vụ SQL Server.
   - Bật *SQL Server and Windows Authentication mode* và kích hoạt tài khoản đăng nhập SQL.
   - Trong chuỗi kết nối JDBC SQL Server 13.x local, thêm `encrypt=false;trustServerCertificate=true` để tránh lỗi SSL cục bộ.
3. **Khởi tạo dự án & Kết nối (khi làm Giai đoạn 0):**
   - Chạy `qlpm.sql` trong SSMS để tạo CSDL `QuanLyPhongMay` (14 bảng + dữ liệu mẫu cho 3 vai trò).
   - Đặt đúng 2 tệp `mssql-jdbc-13.6.3.jre11.jar` và `flatlaf-3.8.jar` trong `lib/` (khai báo đường dẫn tương đối trong NetBeans, không trỏ `C:\Users\...`).
   - Tạo tệp `db.local.properties` ở gốc dự án (đã có trong `.gitignore`) chứa cấu hình máy cá nhân để không ghi đè `DBConnect.java` của nhau.
   - Chạy `src/app/demo/TestDBConnect.java` kiểm tra kết nối trước khi chạy `Main.java`.

---

## 9. Lộ trình Thực hiện & Quy trình Git nhóm

Xem lộ trình chi tiết tại [plans/01-lo-trinh-va-tien-do.md](plans/01-lo-trinh-va-tien-do.md):
- **Giai đoạn 0:** Dựng khung NetBeans JDK 17, `lib/`, `qlpm.sql` (14 bảng), `DBConnect.java` & test trong `demo/`.
- **Giai đoạn 1:** Dựng vỏ UI trong `app/chung/` (`Main`, `PhienDangNhap`, `DangNhapForm`, `ManHinhChinhForm`, `ManHinhNguoiDungForm`).
- **Giai đoạn 2:** Xây dựng `model/` + `dao/` song song theo 5 nhóm → **Mốc Merge Giai đoạn 2 về `main`** rồi nối các Controller của `app/chung/` vào DAO thực tế để kiểm thử đủ 3 vai trò.
- **Giai đoạn 3:** Thiết kế 15 CRUD UI (`JPanel` Form tách `.form` XML + `Controller`) → **1 đầu mối duy nhất** ghép nút điều hướng vào `ManHinhChinhController`.
- **Giai đoạn 4:** Ghép luồng kiểm thử phiên tính phí & tương tác 2 cửa sổ (`NHAN_VIEN` ↔ `NGUOI_DUNG` bấm Giơ tay trên cửa sổ thứ 2), review bằng `@ponytail-review` và `@no-ai-design-slop`.
