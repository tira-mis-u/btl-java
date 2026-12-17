# PHẦN MỀM QUẢN LÝ PHÒNG MÁY

## 1. GIỚI THIỆU DỰ ÁN
Phần Mềm Quản Lý Phòng Máy là ứng dụng desktop được xây dựng bằng Java nhằm hỗ trợ quản lý hoạt động của phòng máy, thường dùng tại quán net hoặc phòng máy tính. Ứng dụng giúp nhân viên theo dõi tình trạng máy, ghi nhận thời gian khách sử dụng, tính tiền, quản lý dịch vụ và tra cứu doanh thu.

Dự án được phát triển bằng NetBeans. Giao diện dự kiến sử dụng Java Swing, dữ liệu được lưu trong MySQL và ứng dụng kết nối với cơ sở dữ liệu qua JDBC.
## 2. MỤC TIÊU
Quản lý tập trung danh sách máy và tình trạng hoạt động.

Theo dõi khách đang sử dụng máy và thời gian sử dụng.

Tính tiền sử dụng máy theo đơn giá và thời gian chơi.

Ghi nhận đồ ăn, thức uống hoặc dịch vụ khách sử dụng.

Lập hóa đơn và lưu lịch sử giao dịch.

Hỗ trợ tra cứu, thống kê doanh thu và hoạt động của phòng máy.
## 3. ĐỐI TƯỢNG SỬ DỤNG
Nhân viên: quản lý máy, bắt đầu hoặc kết thúc phiên, gọi dịch vụ và thanh toán.

Quản lý: quản lý dữ liệu, xem hóa đơn và theo dõi báo cáo doanh thu.
## 4. CHỨC NĂNG CỦA PHẦN MỀM
## 4.1. ĐĂNG NHẬP VÀ PHÂN QUYỀN
Đăng nhập bằng tên tài khoản và mật khẩu.

Phân quyền cơ bản giữa quản lý và nhân viên.

Cho phép đổi mật khẩu hoặc đăng xuất.
## 4.2. QUẢN LÝ MÁY TÍNH
Thêm, sửa, xóa và tìm kiếm thông tin máy.

Lưu mã máy, tên máy, cấu hình và đơn giá theo giờ.

Theo dõi trạng thái máy:

Trống: có thể bắt đầu phiên mới.

Đang sử dụng: đang có khách sử dụng.

Bảo trì: tạm ngưng phục vụ.

Không cho bắt đầu phiên trên máy đang sử dụng hoặc đang bảo trì.
## 4.3. QUẢN LÝ KHÁCH HÀNG
Thêm, sửa, xóa và tìm kiếm khách hàng.

Lưu mã khách hàng, họ tên và số điện thoại.

Tra cứu lịch sử phiên sử dụng và hóa đơn của khách hàng.
## 4.4. QUẢN LÝ PHIÊN SỬ DỤNG
Chọn máy và khách hàng để bắt đầu phiên.

Ghi nhận ngày giờ bắt đầu.

Kết thúc phiên và ghi nhận ngày giờ kết thúc.

Tính thời gian sử dụng và tiền máy dựa trên thời lượng cùng đơn giá.

Cập nhật trạng thái máy sau khi bắt đầu hoặc kết thúc phiên.
## 4.5. QUẢN LÝ DỊCH VỤ
Quản lý các mặt hàng như nước uống, đồ ăn và dịch vụ khác.

Lưu mã dịch vụ, tên, đơn giá và số lượng tồn.

Thêm dịch vụ khách gọi vào phiên đang hoạt động.

Tính tiền dịch vụ và cập nhật số lượng tồn kho.
## 4.6. HÓA ĐƠN VÀ THANH TOÁN
Tạo hóa đơn khi khách kết thúc phiên.

Hiển thị thông tin khách hàng, máy, thời gian sử dụng, tiền máy và tiền dịch vụ.

Tính tổng thanh toán.

Lưu thời gian thanh toán, nhân viên lập hóa đơn và phương thức thanh toán.

Cho phép tra cứu hóa đơn theo mã, ngày hoặc khách hàng.
## 4.7. THỐNG KÊ VÀ BÁO CÁO
Thống kê doanh thu theo ngày hoặc tháng.

Tra cứu số phiên sử dụng trong khoảng thời gian.

Xem các máy được sử dụng nhiều.

Theo dõi các dịch vụ đã bán và số lượng tồn kho.
## 5. QUY TRÌNH SỬ DỤNG CƠ BẢN
Nhân viên đăng nhập vào phần mềm.

Chọn một máy đang ở trạng thái Trống.

Chọn khách hàng hoặc nhập thông tin khách mới.

Bắt đầu phiên; phần mềm ghi nhận thời gian và đổi trạng thái máy thành Đang sử dụng.

Trong thời gian sử dụng, nhân viên có thể thêm dịch vụ khách gọi.

Khi khách sử dụng xong, nhân viên kết thúc phiên.

Phần mềm tính tiền máy, tiền dịch vụ và tổng thanh toán.

Nhân viên xác nhận thanh toán; phần mềm lưu hóa đơn và chuyển máy về trạng thái Trống.
## 6. CÔNG NGHỆ SỬ DỤNG
Ngôn ngữ: Java

IDE: NetBeans

Giao diện: Java Swing

Cơ sở dữ liệu: MySQL

Kết nối cơ sở dữ liệu: JDBC
## 7. CƠ SỞ DỮ LIỆU DỰ KIẾN
Các bảng chính:

TaiKhoan: tài khoản, mật khẩu và vai trò người dùng.

MayTinh: thông tin máy, đơn giá và trạng thái.

KhachHang: thông tin khách hàng.

PhienSuDung: máy, khách hàng, thời gian bắt đầu và kết thúc.

DichVu: tên dịch vụ, đơn giá và số lượng tồn.

ChiTietDichVu: dịch vụ và số lượng được gọi trong mỗi phiên.

HoaDon: thông tin thanh toán và tổng tiền.
## 8. PHÂN CÔNG CÔNG VIỆC
| Thành viên | Nhiệm vụ chính | Các mục cần hoàn thiện |
|---|---|---|
| **Nguyễn Quốc Trung** | Quản lý máy tính và giao diện máy | Thiết kế màn hình danh sách máy; làm chức năng thêm, sửa, xóa và tìm kiếm máy; hiển thị cấu hình, đơn giá và trạng thái; xử lý trạng thái máy gồm Trống, Đang sử dụng và Bảo trì. |
| **Phạm Trung Hiếu** | Phiên sử dụng và tính tiền máy | Làm chức năng bắt đầu và kết thúc phiên; ghi nhận thời gian sử dụng; tính tiền máy theo thời lượng và đơn giá; kiểm tra điều kiện máy trước khi bắt đầu phiên; cập nhật trạng thái máy khi phiên thay đổi. |
| **Phạm Văn Đam** | Cơ sở dữ liệu và kết nối JDBC | Thiết kế cơ sở dữ liệu MySQL và các bảng; tạo khóa chính, khóa ngoại; cấu hình JDBC; xây dựng chức năng kết nối và thao tác dữ liệu; hỗ trợ tích hợp dữ liệu cho các chức năng của nhóm. |
| **Trần Quốc Thuận** | Quản lý khách hàng và dịch vụ | Làm chức năng thêm, sửa, xóa và tìm kiếm khách hàng; quản lý danh sách đồ ăn, thức uống và giá bán; ghi nhận dịch vụ khách gọi; cập nhật số lượng tồn kho. |
| **Lê Nguyễn Minh Trí** | Hóa đơn, thống kê và kiểm tra | Thiết kế màn hình hóa đơn; tính tổng tiền máy và dịch vụ; làm chức năng tra cứu hóa đơn và thống kê doanh thu; kiểm tra các chức năng đã tích hợp và ghi nhận lỗi cần sửa. |
## 9. HƯỚNG DẪN CÀI ĐẶT VÀ CHẠY
Cài đặt JDK, NetBeans và MySQL.

Tạo cơ sở dữ liệu theo cấu trúc của dự án.

Cập nhật tên cơ sở dữ liệu, tài khoản và mật khẩu MySQL trong phần cấu hình kết nối.

Thêm thư viện MySQL Connector/J vào dự án nếu cần.

Mở dự án trong NetBeans.

Chạy lớp chính có phương thức main.
## 10. PHẠM VI PHIÊN BẢN ĐẦU
Phiên bản đầu tập trung vào đăng nhập cơ bản, quản lý máy, bắt đầu và kết thúc phiên, quản lý dịch vụ và lập hóa đơn. Các chức năng nâng cao như quản lý tài khoản trả trước, in hóa đơn hoặc báo cáo chi tiết có thể được bổ sung sau.
