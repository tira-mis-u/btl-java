# AGENTS.md — Hướng dẫn Chung cho AI Agent (`btl-java`)

Tài liệu gốc cho mọi AI coding agent (Antigravity, Codex, Cursor, Claude Code, Copilot...) khi mở dự án trên bất kỳ máy nào. **BẮT BUỘC** đọc trước khi phản hồi hoặc chỉnh sửa mã nguồn.

## 1. Bản chất dự án
- **Đề tài:** **Phần mềm Quản lý Phòng máy** (Java Swing desktop, kiến trúc **MVC**) trên **Microsoft SQL Server (T-SQL)**, thiết kế tổng quát theo nghiệp vụ phòng máy để phục vụ linh hoạt nhiều tệp khách hàng (quán net/phòng dịch vụ máy tính, phòng thực hành tin học kiểu NetSupport School, trung tâm đào tạo, phòng thi, thư viện...).
- **3 vai trò tổng quát (không tách vai trò lẻ theo từng nghề):**
  1. **`QUAN_LY`:** Toàn quyền cấu hình hệ thống, phòng máy, bảng giá, tài khoản, thiết bị và báo cáo tổng hợp.
  2. **`NHAN_VIEN`:** Người trực tiếp quản lý/điều hành phòng máy (dùng chung cho nhân viên trực quầy, giáo viên hướng dẫn thực hành, kỹ thuật viên, giám thị...) — quản lý máy, lưới máy, mở/đóng ca & phiên (`CO_TINH_PHI` hoặc `MIEN_PHI`), khóa/mở máy, gửi thông báo, xử lý yêu cầu hỗ trợ, dịch vụ/mượn thiết bị, hóa đơn, bảo trì, chốt ca.
  3. **`NGUOI_DUNG`:** Người sử dụng máy trạm (học sinh, sinh viên, khách ngồi máy...) — mở `ManHinhNguoiDung` gọn nhẹ trong `app/chung/` để xem phiên đang dùng, đọc thông báo, biết khi bị khóa máy, bấm **Giơ tay / Cần hỗ trợ**, xem bảng giá và gọi dịch vụ/mượn đồ cho phiên của mình.
- **Công nghệ cố định:** Java **JDK 17** (`javac.source`/`target = 17`), Apache NetBeans Ant + GUI Builder kéo thả **`.form` XML**, Java Swing (`flatlaf-3.8.jar` — Light Mode duy nhất), và **`mssql-jdbc-13.6.3.jre11.jar`** (đồng bộ trạng thái qua CSDL, không viết Socket LAN).

## 2. Bộ quy tắc & Kỹ năng bắt buộc trong `.agents/`
1. `.agents/memory/MEMORY.md` — Các quyết định đã chốt của cả nhóm.
2. `.agents/rules/00-tong-quan-va-thu-tu-uu-tien.md` — Ma trận ưu tiên, Ponytail, Microsoft SQL Server, giao dịch & xóa mềm.
3. `.agents/rules/01-kien-truc-mvc-va-tach-file.md` — MVC theo 5 nhóm chức năng, `JPanel` Form, cấm sửa tay `initComponents()`, tách `Controller`.
4. `.agents/rules/02-giao-dien-sang-chong-slop.md` + `DESIGN.md` — Giao diện sáng dịu mắt cho mọi lứa tuổi, chống "nhựa" và No AI Slop.
5. `.agents/rules/03-quy-uoc-dat-ten-va-lam-viec.md` — Đặt tên `UpperCamelCase` tiếng Việt không dấu, hàm tự tạo tiếng Việt, quy trình Git tránh xung đột.
6. Skills tại `.agents/skills/`: `ponytail`, `ponytail-review`, `no-ai-design-slop`, `java-swing`, `swing-flatlaf-principles`, `swing-intellij-dialog-style`.

## 3. CẢNH BÁO CẤM (Chống bẫy từ các Skill tải ngoài)
Khi sử dụng các skill từ GitHub trong `.agents/skills/`, **NGHIÊM CẤM**:
- **KHÔNG** sao chép hoặc tham chiếu `.agents/skills/java-swing/templates/desktop-app/` (Gradle, Dark mode, `FlatMac*Laf`, `arc=8`, `#3B6FE0`, không `.form` XML) hoặc `examples/LiveColor.java`.
- **KHÔNG** thêm `flatlaf-extras` (`FlatSVGIcon`), `MigLayout`, `GridBagLayout`, `JUnit`/`xvfb-run`, `AbstractTableModel`, hay bỏ hộp thoại xác nhận `JOptionPane` trước khi Xóa/Khóa.
- **KHÔNG** tạo hoặc gọi các class nội bộ của `easy-postman` (`ToolWindowSurfaceStyle`, `ModernColors`, `ModernButtonFactory`, `EasyJSpinner`, `ConnectionToolbarUi`, `FontsUtil`).
- Với `no-ai-design-slop`, chỉ áp dụng các nguyên tắc bố cục/tương phản/chống rác UI phù hợp cho Java Swing (bỏ qua phần CSS/Web).

## 4. Trình tự & Phân vùng Code (Chống xung đột 5 máy)
- Luôn làm theo thứ tự trong `plans/01-lo-trinh-va-tien-do.md` (không nhảy cóc sang Giai đoạn 3 trước khi Giai đoạn 2 merge xong về `main`).
- Mỗi nhóm chức năng có folder riêng dưới `src/app/` (`hethong/`, `maytinh/`, `phienmay/`, `nguoidungdichvu/`, `thanhtoanbaocao/`), bên trong có đủ `model/`, `dao/`, `ui/`, `controller/`.
- Thành viên làm nhóm nào **chỉ sửa trong folder nhóm đó**; ghép menu vào `ManHinhChinhController` do **1 đầu mối** thực hiện theo danh sách đã chốt.
