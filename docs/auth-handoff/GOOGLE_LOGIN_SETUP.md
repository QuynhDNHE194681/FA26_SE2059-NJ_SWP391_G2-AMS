# Thiết lập đăng nhập Google

Code đã có luồng chuyển sang Google, kiểm tra callback, đổi authorization code phía server và xác minh ID token. Đăng nhập thật cần cấu hình OAuth và cập nhật database bên dưới. Không dùng Client ID hoặc Client Secret giả.

## 1 Cập nhật database hiện có

Chạy nội dung `src/main/database/migrations/20261028_google_login.sql` bằng công cụ SQL đang dùng cho database AMS. File thêm cột `users.google_subject` và unique index. Không đổi mật khẩu hoặc dữ liệu đăng ký cũ. Code không tự thay đổi schema khi ứng dụng khởi động.

Nếu tạo database hoàn toàn mới, `schema.sql` đã có cột này.

## 2 Tạo OAuth Client trên Google Cloud

1. Tạo hoặc chọn một Google Cloud project. Trong Google Auth Platform, cấu hình Branding và Audience.
2. Khi ứng dụng ở chế độ Testing, thêm Gmail sẽ dùng thử vào danh sách Test users.
3. Tạo OAuth Client với loại **Web application**.
4. Thêm Authorized redirect URI trùng chính xác URL ứng dụng cộng `/auth/google/callback`.

Ví dụ chỉ khi ứng dụng thực sự chạy tại `http://localhost:8080/ams`, callback là:

```text
http://localhost:8080/ams/auth/google/callback
```

Port, context path, HTTP/HTTPS và chữ hoa thường phải khớp URL thực tế. Không lấy callback URL từ dữ liệu người dùng gửi lên. Production phải dùng HTTPS.

## 3 Cấu hình môi trường chạy Tomcat

Trong IntelliJ: **Run → Edit Configurations → Tomcat 10.1.60 → Server → Environment variables**.
Nếu chưa thấy Environment variables, tìm trong phần Startup/Connection hoặc mở các tùy chọn bổ sung của Run Configuration.
Mở bảng chỉnh biến môi trường, thêm ba dòng (tên bên trái, giá trị bên phải):

| Name | Value |
| --- | --- |
| GOOGLE_CLIENT_ID | Client ID vừa tạo trên Google Cloud, thường kết thúc bằng `.apps.googleusercontent.com` |
| GOOGLE_CLIENT_SECRET | Client Secret của cùng OAuth Client |
| GOOGLE_REDIRECT_URI | `http://localhost:8080/ams/auth/google/callback` |

Không thêm dấu ngoặc kép vào giá trị trong bảng. Bấm **Apply → OK**, dừng hẳn Tomcat rồi chạy lại.
Đây là cấu hình của tiến trình Tomcat; không nhập ID/secret vào JSP hoặc JavaScript.

Trong Run Configuration của Tomcat/IntelliJ, thêm các biến môi trường:

```text
GOOGLE_CLIENT_ID=<Client ID của Web application>
GOOGLE_CLIENT_SECRET=<Client Secret của Web application>
GOOGLE_REDIRECT_URI=<callback URL đã đăng ký>
```

Khởi động lại ứng dụng sau khi thay cấu hình. Không đưa Client Secret vào Git, ảnh chụp màn hình hoặc chat. Nếu không dùng biến môi trường, AppConfig cũng hỗ trợ các khóa `google.client.id`, `google.client.secret`, `google.redirect.uri` trong cấu hình local; biến môi trường được ưu tiên.

Thiếu cấu hình sẽ hiển thị thông báo và nút quay lại Login, không tự cấp phiên và không báo đăng nhập thành công giả.

## 4 Hai cách đăng nhập cùng tài khoản

Ví dụ tài khoản đã có username `aa`, email `aa@gmail.com`, mật khẩu do người dùng tự đặt và trạng thái ACTIVE:

1. Bấm Sign in with Google rồi chọn đúng `aa@gmail.com`.
2. Sau khi chữ ký, issuer, audience, thời hạn, nonce và email_verified của ID token đều hợp lệ, server tìm tài khoản bằng Google subject hoặc email đã xác minh.
3. Lần đầu email trùng sẽ lưu Google subject vào cùng tài khoản. Giữ nguyên userId, username, mật khẩu và vai trò.
4. Các lần sau nhận diện bằng Google subject. Người dùng vẫn có thể đăng nhập bằng username và mật khẩu cũ.

Không dùng username để dò email Google. Không lấy role từ Google. PENDING phải tiếp tục xác minh email theo luồng hiện có; LOCKED và INACTIVE không được cấp phiên dù đăng nhập Google thành công.

Email Google chưa có tài khoản sẽ tạo STUDENT ACTIVE với username ngẫu nhiên bắt đầu bằng `google` và mật khẩu ngẫu nhiên đã băm, không đưa mật khẩu này ra giao diện. Có thể dùng Forgot Password để tự đặt mật khẩu nếu sau này muốn đăng nhập thường. Hồ sơ Google không tự cấp quyền quản trị viên.

Chỉ tự liên kết email Gmail hoặc email Google Workspace có claim hd đúng tên miền; không tự liên kết email của nhà cung cấp khác chỉ vì một Google account sử dụng email đó.

## 5 Kiểm thử trước khi sử dụng

- Tài khoản ACTIVE đã đăng ký: đăng nhập bằng mật khẩu, đăng xuất, đăng nhập Google cùng Gmail; phải giữ nguyên tài khoản và dữ liệu.
- Email Google mới: chỉ tạo một tài khoản STUDENT, kể cả bấm lại.
- PENDING, LOCKED và INACTIVE: không được bỏ qua trạng thái tài khoản.
- Từ chối consent, callback thiếu/sai state, hết hạn hoặc gửi lại callback: hiện lỗi và không cấp phiên.
- Token giả, chữ ký sai, sai client, sai nonce, hết hạn hoặc email chưa xác minh: không cấp phiên.
- Thử lại mật khẩu cũ sau khi liên kết: vẫn đăng nhập được.

Unit test dùng RSA key thử nghiệm, OAuth client giả và DAO giả, không gọi Google hoặc ghi database thật. Chúng không thay thế thử nghiệm consent/callback thật sau khi thiết lập OAuth và chạy migration.

## 6 Kiểm tra bản ứng dụng đang triển khai

Nếu Deployment dùng External Source là file WAR, sửa source không tự cập nhật WAR đã tạo trước đó.
Build lại và chọn đúng file WAR mới trong **Tomcat → Deployment**, Application context `/ams`.
Nếu dùng artifact `ams:war exploded`, Rebuild artifact đó trước khi chạy.

Khi kiểm tra lần đầu, mở `http://localhost:8080/ams/auth/login`, bấm Google và chọn tài khoản thử nghiệm.
Lỗi `redirect_uri_mismatch`: đối chiếu callback trên Google Cloud với GOOGLE_REDIRECT_URI, gồm cả cổng và `/ams`.
Lỗi thiếu `google_subject`: chạy migration ở mục 1 trên đúng database đang dùng.
Lỗi thiếu cấu hình: kiểm tra ba biến ở mục 3 được đặt trong đúng Run Configuration đang chạy.

Tài liệu nguồn: https://developers.google.com/identity/openid-connect/openid-connect
