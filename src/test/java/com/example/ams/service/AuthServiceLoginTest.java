/**
 * Kiểm thử đăng nhập bằng tên đăng nhập mà không thay đổi cơ sở dữ liệu.
 *
 * Tổng quan: các hàm test kiểm tra dữ liệu đầu vào, trạng thái tài khoản và giới hạn
 * số lần nhập sai; các hàm hỗ trợ dựng tài khoản và DAO giả.
 */
package com.example.ams.service;

import static org.junit.Assert.*;

import com.example.ams.dao.UserDAO;
import com.example.ams.dto.LoginRequestDTO;
import com.example.ams.entity.User;
import com.example.ams.util.PasswordUtil;
import com.example.ams.util.SessionUtil;
import java.sql.SQLException;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

// Kiểm tra thông tin đăng nhập, trạng thái tài khoản và bộ quản lý phiên.

public class AuthServiceLoginTest {

    private AuthService service;
    private SessionUtil sessions;
    private User active;

    // Chuẩn bị mật khẩu đã băm và DAO giả lưu trong bộ nhớ.

    @Before
    public void setUp() {
        active = user("ExactName", "ACTIVE", PasswordUtil.hash("Password1"));
        sessions = new SessionUtil();
        service = new AuthService(new StubUserDAO(Map.of("ExactName", active)), sessions);
    }

    // Tên đăng nhập không tồn tại và mật khẩu sai nhận cùng một thông báo.

    @Test
    public void rejectsInvalidCredentialsAndEmailLogin() throws Exception {
        assertLoginError("Unknown", "Password1", "Invalid username or password.");
        assertLoginError("ExactName", "wrong", "Invalid username or password.");
        assertLoginError("exactname", "Password1", "Invalid username or password.");
        assertLoginError("exactname@gmail.com", "Password1", "Invalid username or password.");
    }

    // Yêu cầu đủ hai trường nhưng không áp quy tắc mật khẩu của bước đăng ký.

    @Test
    public void requiresFields() throws Exception {
        assertLoginError("", "Password1", "Username and password are required.");
        assertLoginError("ExactName", "", "Username and password are required.");
    }

    // Mật khẩu tài khoản cũ không phải kiểm tra lại quy tắc đăng ký.

    @Test
    public void acceptsExistingPasswordWithoutRegistrationPolicy() throws Exception {
        User legacy = user("LegacyUser", "ACTIVE", PasswordUtil.hash("abc"));
        AuthService instance = new AuthService(new StubUserDAO(Map.of("LegacyUser", legacy)), sessions);
        assertEquals(AuthService.LoginStatus.ACTIVE, instance.login(new LoginRequestDTO("LegacyUser", "abc")).status());
    }

    // Chỉ tạo phiên trong bộ quản lý cho tài khoản ACTIVE.

    @Test
    public void createsOnlyActiveSessionsWithoutPasswordHash() throws Exception {
        AuthService.LoginResult result = service.login(new LoginRequestDTO("ExactName", "Password1"));
        assertEquals(AuthService.LoginStatus.ACTIVE, result.status());
        assertNotNull(sessions.find(result.session().token()));
        assertEquals(active.getId(), Integer.valueOf(result.user().getId()));
        assertFalse(
            java.util.Arrays.stream(result.user().getClass().getDeclaredFields()).anyMatch(field ->
                field.getName().equals("password")
            )
        );
    }

    // Trả trạng thái không hoạt động mà không cấp token phiên.

    @Test
    public void doesNotAuthenticateNonActiveAccounts() throws Exception {
        for (String status : new String[] { "PENDING", "LOCKED", "INACTIVE" }) {
            User user = user("ExactName", status, active.getPassword());
            AuthService instance = new AuthService(new StubUserDAO(Map.of("ExactName", user)), sessions);
            AuthService.LoginResult result = instance.login(new LoginRequestDTO("ExactName", "Password1"));
            assertEquals(status, result.status().name());
            assertNull(result.session());
        }
    }

    // Khóa tạm tên đăng nhập sau năm lần nhập sai.

    @Test
    public void limitsRepeatedFailures() throws Exception {
        for (int i = 0; i < 5; i++) {
            assertLoginError("ExactName", "wrong", "Invalid username or password.");
        }
        try {
            service.login(new LoginRequestDTO("ExactName", "Password1"));
            fail("Expected temporary sign-in limit");
        } catch (IllegalStateException expected) {
            assertEquals("Too many sign-in attempts. Please try again later.", expected.getMessage());
        }
    }

    // Đối chiếu lỗi đăng nhập thực tế với lỗi mong đợi.

    private void assertLoginError(String username, String password, String message) throws Exception {
        try {
            service.login(new LoginRequestDTO(username, password));
            fail("Expected login rejection");
        } catch (IllegalArgumentException expected) {
            assertEquals(message, expected.getMessage());
        }
    }

    // Dựng tài khoản với trạng thái cần kiểm thử.

    private User user(String username, String status, String hash) {
        User user = new User();
        user.setId(7);
        user.setUsername(username);
        user.setEmail("exactname@gmail.com");
        user.setFullName("Example Student");
        user.setRole("STUDENT");
        user.setStatus(status);
        user.setPassword(hash);
        return user;
    }

    // Chỉ trả về tài khoản có tên đăng nhập khớp chính xác.

    private static final class StubUserDAO extends UserDAO {

        private final Map<String, User> users;

        // Giữ bản ghi tài khoản giả trong bộ nhớ.

        private StubUserDAO(Map<String, User> users) {
            this.users = users;
        }

        // Mô phỏng thao tác tìm tài khoản theo đúng tên đăng nhập.
        @Override
        public User findByUsername(String username) throws SQLException {
            return users.get(username);
        }
    }
}
