# AMS authentication — source snapshot
Snapshot 2026-10-01. Source nguyên bản theo đường dẫn. Schema chỉ trích hai bảng auth; application.properties là mẫu thay thế, không phải cấu hình thật. AssignmentEvaluationService chỉ để tham khảo format, không kèm dependency chấm bài.

## pom.xml

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">

    <modelVersion>4.0.0</modelVersion>

    <groupId>com.example</groupId>
    <artifactId>ams</artifactId>
    <version>1.0.0</version>
    <packaging>war</packaging>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>

        <!-- Servlet -->
        <dependency>
            <groupId>jakarta.servlet</groupId>
            <artifactId>jakarta.servlet-api</artifactId>
            <version>6.0.0</version>
            <scope>provided</scope>
        </dependency>

        <!-- PostgreSQL -->
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <version>42.7.4</version>
        </dependency>

        <!-- BCrypt -->
        <dependency>
            <groupId>org.mindrot</groupId>
            <artifactId>jbcrypt</artifactId>
            <version>0.4</version>
        </dependency>

        <!-- Apache POI -->
        <dependency>
            <groupId>org.apache.poi</groupId>
            <artifactId>poi-ooxml</artifactId>
            <version>5.3.0</version>
        </dependency>

        <!-- Jackson -->
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
            <version>2.17.2</version>
        </dependency>

        <!-- Jakarta Mail -->
        <dependency>
            <groupId>com.sun.mail</groupId>
            <artifactId>jakarta.mail</artifactId>
            <version>2.0.1</version>
        </dependency>

        <!-- JSTL API -->
        <dependency>
            <groupId>jakarta.servlet.jsp.jstl</groupId>
            <artifactId>jakarta.servlet.jsp.jstl-api</artifactId>
            <version>3.0.2</version>
        </dependency>

        <!-- JSTL Implementation -->
        <dependency>
            <groupId>org.glassfish.web</groupId>
            <artifactId>jakarta.servlet.jsp.jstl</artifactId>
            <version>3.0.1</version>
        </dependency>

        <!-- JUnit -->
        <dependency>
            <groupId>junit</groupId>
            <artifactId>junit</artifactId>
            <version>4.13.2</version>
            <scope>test</scope>
        </dependency>

    </dependencies>

    <build>

        <finalName>ams</finalName>

        <!--
            application.properties đang nằm trong:
            src/main/database/

            Maven mặc định chỉ đọc:
            src/main/resources/

            Vì vậy khai báo database là resource directory.
        -->
        <resources>
            <resource>
                <directory>src/main/database</directory>
            </resource>
        </resources>

        <plugins>

            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-war-plugin</artifactId>
                <version>3.4.0</version>
            </plugin>

        </plugins>

    </build>

</project>
```

## src/main/java/com/example/ams/controller/AuthController.java

```java
package com.example.ams.controller;

import com.example.ams.dto.*;
import com.example.ams.service.AuthService;
import com.example.ams.util.CaptchaUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet(urlPatterns = {
    "/auth/login", "/auth/register", "/auth/verify", "/auth/forgot",
    "/auth/verify-reset", "/auth/reset", "/auth/change", "/auth/logout",
    "/auth/google", "/auth/google/callback"
})
public class AuthController extends HttpServlet {

    private final AuthService service = AuthService.INSTANCE;

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String p = req.getServletPath();
        if ("/auth/register".equals(p)) {
            req.setAttribute("captcha", CaptchaUtil.generate());
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
        } else if ("/auth/login".equals(p)) {
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
        } else if ("/auth/forgot".equals(p)) {
            req.getRequestDispatcher("/WEB-INF/views/auth/forgot.jsp").forward(req, resp);
        } else if ("/auth/change".equals(p)) {
            req.getRequestDispatcher("/WEB-INF/views/auth/change-password.jsp").forward(req, resp);
        } else if ("/auth/google".equals(p)) {
            resp.sendRedirect(new com.example.ams.util.GoogleOAuthUtil()
                    .getAuthUrl(java.util.UUID.randomUUID().toString()));
        } else if ("/auth/verify".equals(p)) {
            try {
                req.setAttribute("verified", service.verifyEmail(req.getParameter("token")));
            } catch (Exception e) {
                req.setAttribute("error", e.getMessage());
            }
            req.getRequestDispatcher("/WEB-INF/views/auth/verify-result.jsp").forward(req, resp);
        } else {
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
        }
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String p = req.getServletPath();
        try {
            switch (p) {
                case "/auth/register" -> {
                    String captcha = (String) req.getSession().getAttribute("captcha");
                    RegisterRequestDTO r = new RegisterRequestDTO(
                            req.getParameter("username"),
                            req.getParameter("email"),
                            req.getParameter("password"),
                            req.getParameter("confirmPassword"),
                            req.getParameter("captcha"),
                            captcha,
                            req.getParameter("terms") != null
                    );
                    String token = service.signUp(r);
                    req.getSession().setAttribute("verifyToken", token);
                    req.getRequestDispatcher("/WEB-INF/views/auth/verify-pending.jsp").forward(req, resp);
                }
                case "/auth/google/callback" -> {
                    throw new UnsupportedOperationException(
                            "Google OAuth callback requires configured Google client credentials");
                }
                case "/auth/login" -> {
                    SessionDTO s = service.login(new LoginRequestDTO(
                            req.getParameter("usernameOrEmail"),
                            req.getParameter("password")
                    ));
                    com.example.ams.dao.UserDAO userDAO = new com.example.ams.dao.UserDAO();
                    com.example.ams.entity.User user = userDAO.findById(s.userId());
                    req.getSession().setAttribute("sessionToken", s.token());
                    req.getSession().setAttribute("user", user);
                    req.getSession().setAttribute("userId", s.userId());
                    req.getSession().setAttribute("userRole", user != null ? user.getRole() : null);
                    resp.sendRedirect(req.getContextPath() + "/dashboard");
                }
                case "/auth/forgot" -> {
                    service.forgotPassword(req.getParameter("usernameOrEmail"));
                    req.getRequestDispatcher("/WEB-INF/views/auth/verify-code.jsp").forward(req, resp);
                }
                case "/auth/verify-reset" -> {
                    boolean ok = service.verifyResetCode(req.getParameter("code"));
                    if (ok) req.getSession().setAttribute("resetCode", req.getParameter("code"));
                    req.setAttribute("verified", ok);
                    req.getRequestDispatcher("/WEB-INF/views/auth/reset-password.jsp").forward(req, resp);
                }
                case "/auth/reset" -> {
                    String code = (String) req.getSession().getAttribute("resetCode");
                    service.resetPassword(code, req.getParameter("newPassword"), req.getParameter("confirmPassword"));
                    resp.sendRedirect(req.getContextPath() + "/auth/login");
                }
                case "/auth/change" -> {
                    int uid = (Integer) req.getSession().getAttribute("userId");
                    service.changePassword(uid,
                            req.getParameter("currentPassword"),
                            req.getParameter("newPassword"),
                            req.getParameter("confirmPassword"));
                    req.getSession().invalidate();
                    resp.sendRedirect(req.getContextPath() + "/auth/login");
                }
                case "/auth/logout" -> {
                    String t = (String) req.getSession().getAttribute("sessionToken");
                    service.logout(t);
                    req.getSession().invalidate();
                    resp.sendRedirect(req.getContextPath() + "/auth/login");
                }
                default -> resp.sendError(404);
            }
        } catch (Exception e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
        }
    }
}


```

## src/main/java/com/example/ams/service/AuthService.java

```java
package com.example.ams.service;

import com.example.ams.dao.UserDAO;
import com.example.ams.dto.*;
import com.example.ams.entity.User;
import com.example.ams.util.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class AuthService {

    public static final AuthService INSTANCE = new AuthService();

    private final UserDAO userDAO = new UserDAO();
    private final SessionUtil sessionUtil = new SessionUtil();
    private final Map<String, EmailVerificationDTO> verifications = new ConcurrentHashMap<>();
    private final Map<String, PasswordResetRequestDTO> resets = new ConcurrentHashMap<>();

    public String signUp(RegisterRequestDTO r) throws Exception {
        if (!ValidationUtil.username(r.username()))
            throw new IllegalArgumentException("Invalid username");
        if (!ValidationUtil.gmail(r.email()))
            throw new IllegalArgumentException("Invalid Gmail address");
        if (!ValidationUtil.password(r.password()))
            throw new IllegalArgumentException("Password does not satisfy the security rules");
        if (!Objects.equals(r.password(), r.confirmPassword()))
            throw new IllegalArgumentException("Passwords do not match");
        if (!r.termsAccepted())
            throw new IllegalArgumentException("Terms of Service must be accepted");
        if (!CaptchaUtil.validate(r.expectedCaptcha(), r.captcha()))
            throw new IllegalArgumentException("CAPTCHA is incorrect");
        if (userDAO.existsUsername(r.username()) || userDAO.existsEmail(r.email()))
            throw new IllegalArgumentException("Username or email is already used");

        User u = new User();
        u.setUsername(r.username());
        u.setEmail(r.email());
        u.setPassword(PasswordUtil.hash(r.password()));
        u.setFullName(r.username());
        u.setRole("STUDENT");
        u.setStatus("PENDING");

        int id = userDAO.save(u);
        String token = UUID.randomUUID().toString();
        verifications.put(token, new EmailVerificationDTO(
                id, token, LocalDateTime.now().plusHours(24), "PENDING"));
        MailUtil.send(u.getEmail(), "AMS account activation",
                "Verify your account with token: " + token);
        return token;
    }

    public boolean verifyEmail(String token) throws Exception {
        EmailVerificationDTO v = verifications.get(token);
        if (v == null || v.expiresAt().isBefore(LocalDateTime.now()) || !"PENDING".equals(v.status())) {
            return false;
        }
        userDAO.updateStatus(v.userId(), "ACTIVE");
        verifications.put(token, new EmailVerificationDTO(
                v.userId(), token, v.expiresAt(), "USED"));
        return true;
    }

    public SessionDTO login(LoginRequestDTO r) throws Exception {
        User u = userDAO.findByUsernameOrEmail(r.usernameOrEmail());
        if (u == null || !PasswordUtil.matches(r.password(), u.getPassword())
                || !"ACTIVE".equals(u.getStatus())) {
            throw new IllegalArgumentException("Incorrect username or password");
        }
        return sessionUtil.create(u.getId());
    }

    public SessionDTO loginWithGoogle(GoogleAccountDTO profile) throws Exception {
        User u = userDAO.findByUsernameOrEmail(profile.email());
        if (u == null) {
            u = new User();
            u.setUsername(profile.email()
                    .replaceAll("[^a-zA-Z0-9_]", "_")
                    .substring(0, Math.min(40, profile.email().length())));
            u.setEmail(profile.email());
            u.setPassword(PasswordUtil.hash(UUID.randomUUID().toString()));
            u.setFullName(profile.name());
            u.setRole("STUDENT");
            u.setStatus("ACTIVE");
            u.setId(userDAO.save(u));
        }
        return sessionUtil.create(u.getId());
    }

    public void forgotPassword(String usernameOrEmail) throws Exception {
        User u = userDAO.findByUsernameOrEmail(usernameOrEmail);
        if (u == null) return;
        String code = String.format("%06d", new Random().nextInt(1_000_000));
        resets.put(code, new PasswordResetRequestDTO(
                u.getId(), code, LocalDateTime.now().plusMinutes(10), "PENDING"));
        MailUtil.send(u.getEmail(), "AMS password reset code",
                "Your reset code is: " + code);
    }

    public boolean verifyResetCode(String code) {
        PasswordResetRequestDTO r = resets.get(code);
        return r != null
                && r.expiresAt().isAfter(LocalDateTime.now())
                && "PENDING".equals(r.status());
    }

    public void resetPassword(String code, String newPassword, String confirm) throws Exception {
        PasswordResetRequestDTO r = resets.get(code);
        if (!verifyResetCode(code))
            throw new IllegalArgumentException("Invalid or expired reset code");
        if (!Objects.equals(newPassword, confirm) || !ValidationUtil.password(newPassword))
            throw new IllegalArgumentException("Invalid password");
        userDAO.updatePassword(r.userId(), PasswordUtil.hash(newPassword));
        resets.put(code, new PasswordResetRequestDTO(
                r.userId(), code, r.expiresAt(), "USED"));
        sessionUtil.revokeAll(r.userId());
    }

    public void changePassword(int userId, String current, String newPassword, String confirm)
            throws Exception {
        User u = userDAO.findById(userId);
        if (u == null || !PasswordUtil.matches(current, u.getPassword()))
            throw new IllegalArgumentException("Current password is incorrect");
        if (!Objects.equals(newPassword, confirm) || !ValidationUtil.password(newPassword))
            throw new IllegalArgumentException("Invalid new password");
        userDAO.updatePassword(userId, PasswordUtil.hash(newPassword));
        sessionUtil.revokeAll(userId);
    }

    public void logout(String token) {
        sessionUtil.revoke(token);
    }

    public SessionDTO getSession(String token) {
        return sessionUtil.find(token);
    }

    public void refresh(String token) {
        sessionUtil.refresh(token);
    }

    public void resendVerification(String token) throws Exception {
        EmailVerificationDTO v = verifications.get(token);
        if (v != null) {
            MailUtil.send(userDAO.findById(v.userId()).getEmail(),
                    "AMS account activation",
                    "Verify your account with token: " + token);
        }
    }
}

```

## src/main/java/com/example/ams/filter/AuthenticationFilter.java

```java
package com.example.ams.filter;

import com.example.ams.dto.SessionDTO;
import com.example.ams.dao.UserDAO;
import com.example.ams.entity.User;
import com.example.ams.service.AuthService;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Set;

@WebFilter("/*")
public class AuthenticationFilter implements Filter {

    private final AuthService authService = AuthService.INSTANCE;
    private final UserDAO userDAO = new UserDAO();
    private final Set<String> publicPaths = Set.of(
            "/auth/login", "/auth/register", "/auth/verify", "/auth/forgot",
            "/auth/verify-reset", "/auth/reset", "/auth/google", "/auth/google/callback",
            "/index.jsp"
    );

    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest r = (HttpServletRequest) req;
        HttpServletResponse p = (HttpServletResponse) res;
        String path = r.getRequestURI().substring(r.getContextPath().length());

        if (path.equals("") || path.equals("/") || path.startsWith("/static/") || publicPaths.contains(path)) {
            chain.doFilter(req, res);
            return;
        }

        String token = (String) r.getSession().getAttribute("sessionToken");
        SessionDTO s = authService.getSession(token);
        if (s == null) {
            p.sendRedirect(r.getContextPath() + "/auth/login");
            return;
        }

        try {
            User u = (User) r.getSession().getAttribute("user");
            if (u == null) {
                u = userDAO.findById(s.userId());
                r.getSession().setAttribute("user", u);
                r.getSession().setAttribute("userId", u != null ? u.getId() : null);
                r.getSession().setAttribute("userRole", u != null ? u.getRole() : null);
            }
            r.setAttribute("currentUser", u);
            r.setAttribute("currentSession", s);

            String role = u != null ? u.getRole() : "";

            // Check role-based route access
            if ((path.startsWith("/teacher/") || path.startsWith("/classes") || path.startsWith("/students")
                    || path.startsWith("/groups") || path.startsWith("/evaluations"))
                    && !"TEACHER".equalsIgnoreCase(role) && !"ADMIN".equalsIgnoreCase(role)) {
                p.sendRedirect(r.getContextPath() + "/dashboard?error=access-denied");
                return;
            }

            if (path.startsWith("/admin/") && !"ADMIN".equalsIgnoreCase(role)) {
                p.sendRedirect(r.getContextPath() + "/dashboard?error=access-denied");
                return;
            }

            chain.doFilter(req, res);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}

```

## src/main/java/com/example/ams/dao/BaseDAO.java

```java
package com.example.ams.dao;

import com.example.ams.util.AppConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public abstract class BaseDAO {

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    /**
     * Connect to PostgreSQL using configuration from application.properties.
     */
    protected Connection getDbConn() throws SQLException {
        return DriverManager.getConnection(
                AppConfig.get("db.url"),
                AppConfig.get("db.username"),
                AppConfig.get("db.password")
        );
    }

    /**
     * Execute INSERT statement and return generated ID.
     */
    protected int insertData(PreparedStatement ps) throws SQLException {
        ps.executeUpdate();

        try (ResultSet keys = ps.getGeneratedKeys()) {
            return keys.next() ? keys.getInt(1) : 0;
        }
    }

    /**
     * Safely close resources.
     */
    protected void close(AutoCloseable... xs) {
        for (AutoCloseable x : xs) {
            try {
                if (x != null) {
                    x.close();
                }
            } catch (Exception ignored) {
            }
        }
    }
}
```

## src/main/java/com/example/ams/dao/UserDAO.java

```java
package com.example.ams.dao;

import com.example.ams.entity.User;
import java.sql.*;

public class UserDAO extends BaseDAO {

    public User findByUsernameOrEmail(String key) throws SQLException {
        String q = "SELECT * FROM users WHERE username=? OR email=?";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(q)) {
            p.setString(1, key);
            p.setString(2, key);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? map(r) : null;
            }
        }
    }

    public User findById(int id) throws SQLException {
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(
                     "SELECT * FROM users WHERE user_id=?")) {
            p.setInt(1, id);
            try (ResultSet r = p.executeQuery()) {
                return r.next() ? map(r) : null;
            }
        }
    }

    public boolean existsUsername(String u) throws SQLException {
        return exists("SELECT 1 FROM users WHERE username=?", u);
    }

    public boolean existsEmail(String e) throws SQLException {
        return exists("SELECT 1 FROM users WHERE email=?", e);
    }

    private boolean exists(String q, String v) throws SQLException {
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(q)) {
            p.setString(1, v);
            try (ResultSet r = p.executeQuery()) {
                return r.next();
            }
        }
    }

    public int save(User u) throws SQLException {
        String q = "INSERT INTO users(username,email,password,full_name,role,status,created_at,updated_at) VALUES(?,?,?,?,?,?,?,?)";
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(q, Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, u.getUsername());
            p.setString(2, u.getEmail());
            p.setString(3, u.getPassword());
            p.setString(4, u.getFullName());
            p.setString(5, u.getRole());
            p.setString(6, u.getStatus());
            p.setTimestamp(7, u.getCreatedAt());
            p.setTimestamp(8, u.getUpdatedAt());
            return insertData(p);
        }
    }

    public void updatePassword(int id, String hash) throws SQLException {
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(
                     "UPDATE users SET password=? WHERE user_id=?")) {
            p.setString(1, hash);
            p.setInt(2, id);
            p.executeUpdate();
        }
    }

    public void updateStatus(int id, String status) throws SQLException {
        try (Connection c = getDbConn();
             PreparedStatement p = c.prepareStatement(
                     "UPDATE users SET status=? WHERE user_id=?")) {
            p.setString(1, status);
            p.setInt(2, id);
            p.executeUpdate();
        }
    }

    private User map(ResultSet r) throws SQLException {
        User u = new User();
        u.setId(r.getInt("user_id"));
        u.setUsername(r.getString("username"));
        u.setEmail(r.getString("email"));
        u.setPassword(r.getString("password"));
        u.setFullName(r.getString("full_name"));
        u.setRole(r.getString("role"));
        u.setStatus(r.getString("status"));
        u.setCreatedAt(r.getTimestamp("created_at"));
        u.setUpdatedAt(r.getTimestamp("updated_at"));
        return u;
    }
}

```

## src/main/java/com/example/ams/dao/VerificationCodeDAO.java

```java
package com.example.ams.dao;

import com.example.ams.entity.VerificationCode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class VerificationCodeDAO extends BaseDAO {
    public int save(VerificationCode code) throws SQLException {
        String query = "INSERT INTO verification_code (user_id, code, purpose, expires_at, is_used, created_at) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getDbConn();
             PreparedStatement ps = conn.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, code.getUserId());
            ps.setString(2, code.getCode());
            ps.setString(3, code.getPurpose());
            ps.setTimestamp(4, code.getExpiresAt());
            ps.setBoolean(5, code.getIsUsed() != null ? code.getIsUsed() : false);
            ps.setTimestamp(6, code.getCreatedAt());
            return insertData(ps);
        }
    }
}

```

## src/main/java/com/example/ams/entity/User.java

```java
package com.example.ams.entity;


/** Maps one-to-one to the SRS entity/table USER. */
public class User {
    private Integer id;
    private String username;
    private String email;
    private String password;
    private String fullName;
    private String role;
    private String status;
    private java.sql.Timestamp createdAt;
    private java.sql.Timestamp updatedAt;

    public User() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public java.sql.Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.sql.Timestamp createdAt) { this.createdAt = createdAt; }
    public java.sql.Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(java.sql.Timestamp updatedAt) { this.updatedAt = updatedAt; }
}

```

## src/main/java/com/example/ams/entity/AccountStatus.java

```java
package com.example.ams.entity;
public enum AccountStatus { PENDING, ACTIVE, LOCKED, INACTIVE }

```

## src/main/java/com/example/ams/entity/VerificationCode.java

```java
package com.example.ams.entity;

public class VerificationCode {
    private Integer verificationCodeId;
    private Integer userId;
    private String code;
    private String purpose;
    private java.sql.Timestamp expiresAt;
    private Boolean isUsed;
    private java.sql.Timestamp createdAt;

    public VerificationCode() {}

    public Integer getVerificationCodeId() { return verificationCodeId; }
    public void setVerificationCodeId(Integer verificationCodeId) { this.verificationCodeId = verificationCodeId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public java.sql.Timestamp getExpiresAt() { return expiresAt; }
    public void setExpiresAt(java.sql.Timestamp expiresAt) { this.expiresAt = expiresAt; }
    public Boolean getIsUsed() { return isUsed; }
    public void setIsUsed(Boolean isUsed) { this.isUsed = isUsed; }
    public java.sql.Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.sql.Timestamp createdAt) { this.createdAt = createdAt; }
}

```

## src/main/java/com/example/ams/dto/LoginRequestDTO.java

```java
package com.example.ams.dto;
public record LoginRequestDTO(String usernameOrEmail, String password) {}

```

## src/main/java/com/example/ams/dto/RegisterRequestDTO.java

```java
package com.example.ams.dto;
public record RegisterRequestDTO(String username, String email, String password, String confirmPassword, 
                                 String captcha, String expectedCaptcha, boolean termsAccepted) {}

```

## src/main/java/com/example/ams/dto/SessionDTO.java

```java
package com.example.ams.dto;
import java.time.LocalDateTime;
public record SessionDTO(String token, Integer userId, LocalDateTime createdAt, LocalDateTime expiresAt, String status) {
    public boolean isValid() { return "ACTIVE".equals(status) && expiresAt != null && expiresAt.isAfter(LocalDateTime.now()); }
}

```

## src/main/java/com/example/ams/dto/EmailVerificationDTO.java

```java
package com.example.ams.dto;
import java.time.LocalDateTime;
public record EmailVerificationDTO(Integer userId, String token, LocalDateTime expiresAt, String status) {}

```

## src/main/java/com/example/ams/dto/PasswordResetRequestDTO.java

```java
package com.example.ams.dto;
import java.time.LocalDateTime;
public record PasswordResetRequestDTO(Integer userId, String code, LocalDateTime expiresAt, String status) {}

```

## src/main/java/com/example/ams/dto/GoogleAccountDTO.java

```java
package com.example.ams.dto;
public record GoogleAccountDTO(String googleId, String email, String name) {}

```

## src/main/java/com/example/ams/dto/CaptchaDTO.java

```java
package com.example.ams.dto;
import java.time.LocalDateTime;
public record CaptchaDTO(String code, LocalDateTime createdAt) {}

```

## src/main/java/com/example/ams/util/AppConfig.java

```java
package com.example.ams.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class AppConfig {

    private static final Properties P = new Properties();

    static {
        try (InputStream in = AppConfig.class.getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (in == null) {
                throw new IllegalStateException(
                        "Cannot find application.properties"
                );
            }

            P.load(in);

        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private AppConfig() {
    }

    public static String get(String key) {
        return P.getProperty(key);
    }

    public static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(P.getProperty(key));
        } catch (Exception e) {
            return defaultValue;
        }
    }
}
```

## src/main/java/com/example/ams/util/PasswordUtil.java

```java
package com.example.ams.util;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hash(String raw) {
        return BCrypt.hashpw(raw, BCrypt.gensalt(12));
    }

    public static boolean matches(String raw, String hash) {
        return raw != null && hash != null && BCrypt.checkpw(raw, hash);
    }
}

```

## src/main/java/com/example/ams/util/ValidationUtil.java

```java
package com.example.ams.util;

import java.util.regex.Pattern;

public final class ValidationUtil {

    private static final Pattern USER = Pattern.compile("^[a-zA-Z0-9_]{3,50}$");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@gmail\\.com$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern PW = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*]).{8,32}$");

    private ValidationUtil() {
    }

    public static boolean username(String s) {
        return s != null && USER.matcher(s).matches();
    }

    public static boolean gmail(String s) {
        return s != null && EMAIL.matcher(s).matches();
    }

    public static boolean password(String s) {
        return s != null && PW.matcher(s).matches();
    }

    public static boolean required(String s) {
        return s != null && !s.isBlank();
    }
}

```

## src/main/java/com/example/ams/util/CaptchaUtil.java

```java
package com.example.ams.util;
import java.security.SecureRandom;
public final class CaptchaUtil { 
  private static final String CH="ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789"; 
  private static final SecureRandom R=new SecureRandom(); 
  private CaptchaUtil(){
    
  } 
  public static String generate(){
    StringBuilder b=new StringBuilder(6); 
      for(int i=0;i<6;i++)b.append(CH.charAt(R.nextInt(CH.length()))); 
      return b.toString();
    } 
  public static boolean validate(String expected,String input){
    return expected!=null&&expected.equals(input);} 
}

```

## src/main/java/com/example/ams/util/SessionUtil.java

```java
package com.example.ams.util;

import com.example.ams.dto.SessionDTO;
import java.time.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SessionUtil {

    private final Map<String, SessionDTO> sessions = new ConcurrentHashMap<>();

    public SessionDTO create(Integer userId) {
        String token = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();
        SessionDTO s = new SessionDTO(
                token,
                userId,
                now,
                now.plusMinutes(AppConfig.getInt("app.session.timeout.minutes", 30)),
                "ACTIVE"
        );
        sessions.put(token, s);
        return s;
    }

    public SessionDTO find(String token) {
        SessionDTO s = sessions.get(token);
        if (s == null) return null;
        if (!s.isValid()) {
            sessions.remove(token);
            return null;
        }
        return s;
    }

    public void revoke(String token) {
        if (token != null) {
            SessionDTO s = sessions.get(token);
            if (s != null) {
                sessions.put(token, new SessionDTO(
                        s.token(), s.userId(), s.createdAt(), s.expiresAt(), "REVOKED"));
            }
        }
    }

    public void revokeAll(Integer userId) {
        sessions.entrySet().removeIf(e -> Objects.equals(e.getValue().userId(), userId));
    }

    public SessionDTO refresh(String token) {
        SessionDTO s = find(token);
        if (s == null) return null;
        SessionDTO n = new SessionDTO(
                s.token(),
                s.userId(),
                s.createdAt(),
                LocalDateTime.now().plusMinutes(AppConfig.getInt("app.session.timeout.minutes", 30)),
                "ACTIVE"
        );
        sessions.put(token, n);
        return n;
    }
}

```

## src/main/java/com/example/ams/util/MailUtil.java

```java
package com.example.ams.util;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;

public final class MailUtil {

    private MailUtil() {
    }

    public static void send(String to, String subject, String body) throws MessagingException {
        String user = AppConfig.get("mail.username");
        String pass = AppConfig.get("mail.password");

        if (user == null || user.isBlank()) {
            System.out.printf("[MAIL DEV] to=%s subject=%s body=%s%n", to, subject, body);
            return;
        }

        Properties p = new Properties();
        p.put("mail.smtp.auth", "true");
        p.put("mail.smtp.starttls.enable", "true");
        p.put("mail.smtp.host", AppConfig.get("mail.host"));
        p.put("mail.smtp.port", AppConfig.get("mail.port"));

        Session s = Session.getInstance(p, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(user, pass);
            }
        });

        Message m = new MimeMessage(s);
        m.setFrom(new InternetAddress(user));
        m.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
        m.setSubject(subject);
        m.setText(body);
        Transport.send(m);
    }
}

```

## src/main/java/com/example/ams/util/GoogleOAuthUtil.java

```java
package com.example.ams.util;
import com.example.ams.dto.GoogleAccountDTO;
/** Adapter boundary for Google OAuth. Configure client credentials before production use. */
public class GoogleOAuthUtil { 
  public String getAuthUrl(String state){ 
    return "https://accounts.google.com/o/oauth2/v2/auth?response_type=code&scope=openid%20email%20profile&state="+state; 
  } 
  public String exchangeToken(String code){ 
    return code; 
  } 
  public GoogleAccountDTO getUserProfile(String accessToken){ 
    throw new UnsupportedOperationException("Configure Google OAuth provider credentials and HTTP client before enabling Google Sign-In"); 
  } 
}

```

## src/main/java/com/example/ams/controller/DashboardController.java

```java
package com.example.ams.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.*;
import java.io.*;

@WebServlet("/dashboard")
public class DashboardController extends HttpServlet {

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}


```

## src/main/java/com/example/ams/service/AssignmentEvaluationService.java

```java
package com.example.ams.service;

import com.example.ams.dao.*;
import com.example.ams.dto.*;
import com.example.ams.entity.*;
import com.example.ams.util.RubricUtil;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.*;

public class AssignmentEvaluationService {

    private final SubmissionDAO submissionDAO = new SubmissionDAO();
    private final EvaluationDAO evaluationDAO = new EvaluationDAO();
    private final AssignmentDAO assignmentDAO = new AssignmentDAO();
    private final AssignmentTemplateDAO templateDAO = new AssignmentTemplateDAO();

    public List<Submission> listSubmissions(int assignmentId) throws SQLException {
        return submissionDAO.findByAssignment(assignmentId);
    }

    public Submission getSubmission(int id) throws SQLException {
        return submissionDAO.findById(id);
    }

    public List<RubricCriterionDTO> getRubricCriteria(int assignmentId) throws SQLException {
        return RubricUtil.parse(templateDAO.findRubricByAssignment(assignmentId));
    }

    public Evaluation evaluate(EvaluationRequestDTO req, int teacherId) throws SQLException {
        Submission s = submissionDAO.findById(req.submissionId());
        if (s == null) throw new IllegalArgumentException("Submission not found");

        Assignment a = assignmentDAO.findById(s.getAssignmentId());
        if (a == null) throw new IllegalArgumentException("Assignment not found");

        List<RubricCriterionDTO> criteria = getRubricCriteria(a.getAssignmentId());
        double total = 0;
        Map<String, Double> scores = req.criteriaScores() == null ? Map.of() : req.criteriaScores();

        for (RubricCriterionDTO c : criteria) {
            Double score = scores.get(c.criterionId());
            if (score == null)
                throw new IllegalArgumentException("Missing score for " + c.criterionName());
            if (score < 0 || score > c.maxPoints())
                throw new IllegalArgumentException("Score out of range for " + c.criterionName());
            total += score;
        }

        double max = RubricUtil.max(criteria);
        String result = total >= passThreshold(max) ? "PASSED" : "FAILED";

        Evaluation e = new Evaluation();
        e.setSubmissionId(s.getSubmissionId());
        e.setTeacherId(teacherId);
        e.setScore(BigDecimal.valueOf(total));
        e.setFeedback(req.feedback());
        e.setResult(result);
        e.setEvaluatedAt(LocalDateTime.now());
        evaluationDAO.save(e);
        submissionDAO.updateEvaluation(s.getSubmissionId(), "EVALUATED");
        return evaluationDAO.findBySubmission(s.getSubmissionId());
    }

    private double passThreshold(double max) {
        return max * 0.5;
    }
}

```

## src/main/webapp/WEB-INF/web.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns="https://jakarta.ee/xml/ns/jakartaee" version="6.0">
  <display-name>AMS</display-name>
  <session-config><session-timeout>30</session-timeout></session-config>
  <error-page><error-code>403</error-code><location>/error/access-denied</location></error-page>
</web-app>

```

## src/main/webapp/index.jsp

```jsp
<% response.sendRedirect(request.getContextPath()+"/auth/login"); %>

```

## src/main/webapp/WEB-INF/views/dashboard.jsp

```jsp
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard - AMS</title>
    <style>
        body { font-family: 'Inter', sans-serif; background-color: #f8f9fa; margin: 0; padding: 20px; }
        .container { max-width: 1200px; margin: auto; background: #fff; padding: 30px; border-radius: 8px; box-shadow: 0 4px 6px rgba(0,0,0,0.1); }
        h1 { color: #333; margin-bottom: 8px; }
        .nav { display: flex; gap: 12px; align-items: center; margin-top: 24px; flex-wrap: wrap; }
        .btn { padding: 8px 16px; text-decoration: none; border-radius: 4px; font-size: 14px; cursor: pointer; border: none; }
        .btn-primary { background: #007bff; color: #fff; }
        .btn-primary:hover { background: #0056b3; }
        .btn-secondary { background: #6c757d; color: #fff; }
        .btn-secondary:hover { background: #545b62; }
        .btn-danger { background: #dc3545; color: #fff; }
        .btn-danger:hover { background: #c82333; }
    </style>
</head>
<body>

<div class="container">
    <h1>AMS Dashboard</h1>
    <p>Welcome back, <strong><c:out value="${sessionScope.user.fullName != null ? sessionScope.user.fullName : sessionScope.user.username}"/></strong>! 
       <span style="display:inline-block; padding: 2px 8px; border-radius: 12px; background: #e2e8f0; font-size: 12px; font-weight: bold; margin-left: 6px;">
           <c:out value="${sessionScope.userRole}"/>
       </span>
    </p>

    <c:if test="${param.error == 'access-denied'}">
        <div style="background-color: #f8d7da; color: #721c24; padding: 10px; border-radius: 4px; margin-bottom: 15px;">
            Bạn không có quyền truy cập trang này!
        </div>
    </c:if>

    <nav class="nav">
        <c:if test="${sessionScope.userRole == 'TEACHER' || sessionScope.userRole == 'ADMIN'}">
            <a href="${pageContext.request.contextPath}/teacher/classes" class="btn btn-primary">My Classes</a>
        </c:if>
        <a href="${pageContext.request.contextPath}/auth/change" class="btn btn-secondary">Change Password</a>
        <form method="post" action="${pageContext.request.contextPath}/auth/logout" style="margin:0;">
            <button type="submit" class="btn btn-danger">Log Out</button>
        </form>
    </nav>
</div>

</body>
</html>

```

## src/main/webapp/WEB-INF/views/error.jsp

```jsp
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
  <head>
    <title>Title</title>
  </head>
  <body>
  
  </body>
</html>

```

## src/main/webapp/static/css/app.css

```css
body {
    font-family: Arial, sans-serif;
    background: #f6f7fb;
    margin: 0;
    color: #222;
}

.container {
    max-width: 1000px;
    margin: 30px auto;
    padding: 24px;
    background: #fff;
    border-radius: 10px;
    box-shadow: 0 2px 12px #0001;
}

.nav {
    display: flex;
    gap: 15px;
    margin-bottom: 20px;
}

input,
select,
textarea {
    width: 100%;
    padding: 9px;
    margin: 5px 0 12px;
    box-sizing: border-box;
}

button {
    padding: 9px 16px;
    cursor: pointer;
}

.error {
    color: #b00020;
}

.success {
    color: #087f23;
}

table {
    width: 100%;
    border-collapse: collapse;
}

th,
td {
    border: 1px solid #ddd;
    padding: 8px;
    text-align: left;
}

```

## src/test/java/com/example/ams/ValidationUtilTest.java

```java
package com.example.ams;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import com.example.ams.util.ValidationUtil;

public class ValidationUtilTest {

    @Test
    public void validatesUsername() {
        assertTrue(
            ValidationUtil.username("student_01")
        );

        assertFalse(
            ValidationUtil.username("a-b")
        );
    }

    @Test
    public void validatesPassword() {
        assertTrue(
            ValidationUtil.password("Password1!")
        );

        assertFalse(
            ValidationUtil.password("password")
        );
    }
}

```

## src/main/webapp/WEB-INF/views/auth/change-password.jsp

```jsp
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
  <head>
    <title>Title</title>
  </head>
  <body>
  
  </body>
</html>

```

## src/main/webapp/WEB-INF/views/auth/forgot.jsp

```jsp
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
  <head>
    <title>Title</title>
  </head>
  <body>
  
  </body>
</html>

```

## src/main/webapp/WEB-INF/views/auth/login.jsp

```jsp
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>

<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, initial-scale=1, viewport-fit=cover">

<title>AMS – Đăng nhập</title>

<style>
    :root {
        --bg: #f4f6fb;
        --card: #ffffff;
        --fg: #1e293b;
        --mut: #64748b;
        --bd: #e2e8f0;
        --pri: #3b7ddd;
        --side: #222e3c;
        --danger: #dc2626;

        box-sizing: border-box;
    }

    @media (prefers-color-scheme: dark) {
        :root:not([data-theme="light"]) {
            --bg: #0f172a;
            --card: #1e293b;
            --fg: #e2e8f0;
            --mut: #94a3b8;
            --bd: #334155;
        }
    }

    :root[data-theme="dark"] {
        --bg: #0f172a;
        --card: #1e293b;
        --fg: #e2e8f0;
        --mut: #94a3b8;
        --bd: #334155;
    }

    * {
        box-sizing: border-box;
    }

    html {
        scroll-padding-top: env(safe-area-inset-top, 0px);
    }

    body {
        margin: 0;
        min-height: 100vh;
        background: var(--bg);
        color: var(--fg);
        font-family: Inter, system-ui, -apple-system, BlinkMacSystemFont,
                     "Segoe UI", sans-serif;

        display: flex;
        align-items: center;
        justify-content: center;

        padding: 24px;
    }

    .login-container {
        width: 100%;
        max-width: 400px;
    }

    .login-card {
        background: var(--card);
        border: 1px solid var(--bd);
        border-radius: 12px;
        padding: 32px;
        box-shadow: 0 10px 30px rgba(15, 23, 42, 0.08);
    }

    .logo {
        width: 56px;
        height: 56px;
        margin: 0 auto 16px;

        display: flex;
        align-items: center;
        justify-content: center;

        border-radius: 12px;
        background: var(--pri);
        color: #ffffff;

        font-size: 28px;
    }

    h1 {
        margin: 0;
        text-align: center;
        font-size: 24px;
        font-weight: 700;
    }

    .subtitle {
        margin: 8px 0 28px;
        text-align: center;
        color: var(--mut);
        font-size: 14px;
    }

    .form-group {
        margin-bottom: 16px;
    }

    .form-label {
        display: block;
        margin-bottom: 6px;
        font-size: 14px;
        font-weight: 500;
    }

    .inp {
        width: 100%;
        padding: 11px 13px;

        background: var(--bg);
        color: var(--fg);

        border: 1px solid var(--bd);
        border-radius: 6px;

        font-size: 14px;
        outline: none;

        transition:
            border-color 0.2s,
            box-shadow 0.2s;
    }

    .inp:focus {
        border-color: var(--pri);
        box-shadow: 0 0 0 3px rgba(59, 125, 221, 0.15);
    }

    .inp::placeholder {
        color: var(--mut);
    }

    .btn {
        width: 100%;
        border: none;
        border-radius: 6px;
        padding: 11px 14px;

        font-size: 14px;
        font-weight: 500;

        cursor: pointer;
        transition: opacity 0.2s, transform 0.1s;
    }

    .btn:hover {
        opacity: 0.92;
    }

    .btn:active {
        transform: translateY(1px);
    }

    .btn-primary {
        background: var(--pri);
        color: #ffffff;
    }

    .btn-google {
        margin-top: 10px;

        background: var(--card);
        color: var(--fg);

        border: 1px solid var(--bd);
    }

    .btn-google:hover {
        background: var(--bg);
    }

    .divider {
        display: flex;
        align-items: center;
        gap: 12px;

        margin: 20px 0;

        color: var(--mut);
        font-size: 12px;
    }

    .divider::before,
    .divider::after {
        content: "";
        flex: 1;
        height: 1px;
        background: var(--bd);
    }

    .links {
        margin-top: 20px;

        display: flex;
        justify-content: center;
        align-items: center;
        gap: 8px;

        color: var(--mut);
        font-size: 13px;
    }

    .links a {
        color: var(--pri);
        text-decoration: none;
    }

    .links a:hover {
        text-decoration: underline;
    }

    .error-message {
        margin-bottom: 16px;
        padding: 10px 12px;

        border-radius: 6px;

        background: #fee2e2;
        color: #991b1b;

        font-size: 14px;
    }

    @media (max-width: 480px) {
        body {
            padding: 16px;
        }

        .login-card {
            padding: 24px 20px;
        }
    }
</style>

</head>

<body>

<div class="login-container">

<div class="login-card">

    <div class="logo">
        📚
    </div>

    <h1>AMS</h1>

    <p class="subtitle">
        Hệ thống quản lý bài tập
    </p>

    <%-- Hiển thị lỗi từ AuthController nếu đăng nhập thất bại --%>
    <% if (request.getAttribute("error") != null) { %>
        <div class="error-message">
            <%= request.getAttribute("error") %>
        </div>
    <% } %>

    <%-- Form này kết nối thật với AuthController --%>
    <form method="post"
          action="<%= request.getContextPath() %>/auth/login">

        <div class="form-group">
            <label class="form-label" for="usernameOrEmail">
                Email hoặc Username
            </label>

            <input
                id="usernameOrEmail"
                name="usernameOrEmail"
                class="inp"
                type="text"
                placeholder="Nhập email hoặc username"
                autocomplete="username"
                required
            >
        </div>

        <div class="form-group">
            <label class="form-label" for="password">
                Mật khẩu
            </label>

            <input
                id="password"
                name="password"
                class="inp"
                type="password"
                placeholder="Nhập mật khẩu"
                autocomplete="current-password"
                required
            >
        </div>

        <button type="submit" class="btn btn-primary">
            Đăng nhập
        </button>

    </form>

    <div class="divider">
        hoặc
    </div>

    <%-- Google OAuth route đã có trong AuthController.
         Hiện callback vẫn cần cấu hình Google credentials. --%>
    <a
        href="<%= request.getContextPath() %>/auth/google"
        class="btn btn-google"
        style="display:block; text-align:center; text-decoration:none;"
    >
        Đăng nhập bằng Google
    </a>

    <div class="links">
        <a href="<%= request.getContextPath() %>/auth/forgot">
            Quên mật khẩu?
        </a>

        <span>·</span>

        <a href="<%= request.getContextPath() %>/auth/register">
            Đăng ký
        </a>
    </div>

</div>

</div>

</body>
</html>

```

## src/main/webapp/WEB-INF/views/auth/register.jsp

```jsp
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
  <head>
    <title>Title</title>
  </head>
  <body>
  
  </body>
</html>

```

## src/main/webapp/WEB-INF/views/auth/reset-password.jsp

```jsp
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
  <head>
    <title>Title</title>
  </head>
  <body>
  
  </body>
</html>

```

## src/main/webapp/WEB-INF/views/auth/verify-code.jsp

```jsp
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
  <head>
    <title>Title</title>
  </head>
  <body>
  
  </body>
</html>

```

## src/main/webapp/WEB-INF/views/auth/verify-pending.jsp

```jsp
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
  <head>
    <title>Title</title>
  </head>
  <body>
  
  </body>
</html>

```

## src/main/webapp/WEB-INF/views/auth/verify-result.jsp

```jsp
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
  <head>
    <title>Title</title>
  </head>
  <body>
  
  </body>
</html>

```

## src/main/database/schema.sql (trích nguyên văn hai bảng auth)
```sql
CREATE TABLE IF NOT EXISTS users (
  user_id SERIAL PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  email VARCHAR(100) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  full_name VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN','EXPERT','TEACHER','STUDENT')),
  status VARCHAR(20) NOT NULL CHECK (status IN ('PENDING','ACTIVE','LOCKED','INACTIVE')),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS verification_codes (
  verification_code_id SERIAL PRIMARY KEY,
  user_id INT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
  code VARCHAR(20) NOT NULL,
  purpose VARCHAR(50) NOT NULL,
  expires_at TIMESTAMP NOT NULL,
  is_used BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

## src/main/database/application.properties (MẪU — thay toàn bộ giá trị thật)
```properties
db.url=jdbc:postgresql://<DB_HOST>:<DB_PORT>/<DB_NAME>
db.username=<DB_USERNAME>
db.password=<DB_PASSWORD>
app.session.timeout.minutes=30
app.base.url=http://localhost:8080/ams
mail.host=<SMTP_HOST>
mail.port=<SMTP_PORT>
mail.username=<SMTP_USERNAME>
mail.password=<SMTP_PASSWORD>
```
