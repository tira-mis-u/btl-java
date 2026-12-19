# GEMINI.md — Chỉ dẫn Hệ thống Antigravity (`btl-java`)

Tệp này đồng bộ trực tiếp với [AGENTS.md](AGENTS.md) và [CLAUDE.md](CLAUDE.md) cho Antigravity / Gemini agents.

## Quy trình bắt buộc cho MỌI prompt trong dự án này
1. **Nạp ngữ cảnh:** Đọc `.agents/memory/MEMORY.md` và tuân thủ 4 tệp luật (`trigger: always_on`) trong `.agents/rules/`.
2. **Áp dụng `@ponytail`:** Dùng logic cơ bản, code gọn nhất giải quyết trọn vẹn bài toán; chỉ dùng tối đa 2 JAR trong `lib/` (`mssql-jdbc-13.6.3.jre11.jar` và `flatlaf-3.8.jar`), chốt target **JDK 17**.
3. **Kiến trúc MVC + NetBeans `.form` XML:**
   - Chia gói theo 5 nhóm chức năng (`hethong`, `maytinh`, `phienmay`, `nguoidungdichvu`, `thanhtoanbaocao`).
   - 15 màn hình CRUD UI và `ManHinhNguoiDung` là **`JPanel` Form** kéo thả trên NetBeans (`.form` XML + `*Form.java` thuần View). **Cấm sửa tay trong `//GEN-BEGIN:initComponents` và `//GEN-BEGIN:variables`**.
   - Toàn bộ event và logic nằm ở `*Controller.java`; hàm nghiệp vụ đặt tên tiếng Việt không dấu.
4. **Giao diện Sáng, Không "Nhựa", No AI Slop:** Đọc `DESIGN.md` và đối chiếu `.agents/skills/no-ai-design-slop/SKILL.md`.
5. **Chặn bẫy Skill tải ngoài:** Tuyệt đối **KHÔNG** dùng `templates/desktop-app/` (Gradle/Dark mode), `FlatSVGIcon`, `MigLayout`, hay các class giả của `easy-postman` trong `java-swing`, `swing-flatlaf-principles`, `swing-intellij-dialog-style`.
6. **Theo dõi tiến độ:** Đối chiếu và cập nhật đúng trình tự trong `plans/`.
