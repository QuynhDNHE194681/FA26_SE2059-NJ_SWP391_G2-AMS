/**
 * Xu ly nghiep vu dang ky, xac minh, dang nhap va quan ly mat khau
 * <p>
 * Tong quan: signUp va cac ham xac minh quan ly tai khoan cho; login xac thuc
 * tai khoan; cac ham mat khau xu ly dat lai, thay doi; cac ham phien quan ly token
 */
package com.example.ams.service;

import com.example.ams.dao.PasswordResetDAO;
import com.example.ams.dao.UserDAO;
import com.example.ams.dao.VerificationCodeDAO;
import com.example.ams.dto.*;
import com.example.ams.entity.User;
import com.example.ams.util.*;
import com.example.ams.util.RegisterValidationUtil;
import com.example.ams.util.VerificationTokenUtil;
import java.sql.SQLException;
import java.util.*;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

public class AuthService {

    public static final AuthService INSTANCE = new AuthService();

    private final UserDAO userDAO;
    private final SessionUtil sessionUtil;
    private final PasswordResetDAO resetDAO;
    private final MailSender mailSender;
    private final VerificationCodeDAO verificationDAO = new VerificationCodeDAO();
    private final Map<String, LoginAttemptState> loginAttempts = new ConcurrentHashMap<>();

    // Khoi tao dich vu voi DAO va bo quan ly phien mac dinh

    public AuthService() {
        this(new UserDAO(), new SessionUtil());
    }

    // Nhan DAO va bo quan ly phien tu ben ngoai de kiem thu dang nhap

    AuthService(UserDAO userDAO, SessionUtil sessionUtil) {
        this(userDAO, sessionUtil, new PasswordResetDAO());
    }

    AuthService(UserDAO userDAO, SessionUtil sessionUtil, PasswordResetDAO resetDAO) {
        // Mac dinh dung MailUtil.send de gui email xac minh va reset; cho phep thay the bo gui thu qua ham khoi tao ben duoi
        this(
            userDAO,
            sessionUtil,
            resetDAO,
            new MailSender() {
                @Override
                // author: HuyLQ
                public void send(String to, String subject, String body) throws Exception {
                    MailUtil.send(to, subject, body);
                }
            }
        );
    }

    @FunctionalInterface
    interface MailSender {
        // Nhan nguoi nhan, tieu de va noi dung tu signUp/resendVerification/forgotPassword; viec gui thuc te do MailUtil hoac bo gui duoc truyen vao thuc hien
        void send(String to, String subject, String body) throws Exception;
    }

    AuthService(UserDAO userDAO, SessionUtil sessionUtil, PasswordResetDAO resetDAO, MailSender mailSender) {
        // Giu cac lop truy cap tai khoan, ma reset, quan ly phien va gui email de su dung trong nghiep vu
        this.userDAO = userDAO;
        this.sessionUtil = sessionUtil;
        this.resetDAO = resetDAO;
        this.mailSender = mailSender;
    }

    // Bieu dien trang thai tai khoan sau khi kiem tra dang nhap

    public enum LoginStatus {
        ACTIVE,
        PENDING,
        LOCKED,
        INACTIVE,
    }

    // Chua trang thai, phien va thong tin nguoi dung sau khi dang nhap

    // Chua trang thai dang nhap, phien va du lieu tai khoan tra ve Controller
    // author: HuyLQ
    public record LoginResult(LoginStatus status, SessionDTO session, SessionUserDTO user) {}

    // Theo doi so lan dang nhap sai va thoi diem khoa tam cua mot ten dang nhap

    private static final class LoginAttemptState {

        private int failures;
        private long blockedUntil;
        private long lastTouched;
    }

    /**
     * Tao tai khoan sinh vien va gui email xac minh
     *
     * Cac phan xu ly trong ham
     * - Chuan hoa ho ten/email; khoi validate day du hien dang bi comment nen khong chay
     * - Kiem tra CAPTCHA dang tam comment de bat lai sau
     * - Tao User, bam mat khau BCrypt, gan STUDENT va PENDING
     * - Tao ma, bam ma, goi DAO luu tai khoan va ma trong cung giao dich
     * - Chuyen loi trung du lieu thanh loi nghiep vu
     * - Gui email sau khi luu va tra ID, email, ket qua gui thu
     */
    // author: HuyLQ
    public RegistrationResult signUp(RegisterRequestDTO request) throws Exception {
        // Chuan hoa ho ten: bo khoang trang dau/cuoi; email duoc bo khoang trang va chuyen thanh chu thuong
        String name = "";
        if (request.fullName() != null) {
            name = request.fullName().strip();
        }

        String email = "";
        if (request.email() != null) {
            email = request.email().trim();
            email = email.toLowerCase(Locale.ROOT);
        }
        // Khoi validate ho ten, username, Gmail, mat khau, xac nhan mat khau va dieu khoan
        // Goi ham fullName, username, gmail, password tu src/main/java/com/example/ams/util/RegisterValidationUtil.java
        if (!RegisterValidationUtil.fullName(name)) throw new IllegalArgumentException(
            "Full name is required and must be at most 100 characters."
        );
        if (!RegisterValidationUtil.username(request.username())) throw new IllegalArgumentException(
            "Username must be 3–50 English letters or digits."
        );
        if (!RegisterValidationUtil.gmail(email)) throw new IllegalArgumentException(
            "Enter a valid Gmail address, at most 100 characters."
        );
        if (!RegisterValidationUtil.password(request.password())) throw new IllegalArgumentException(
            "Password must be 8–32 characters, include uppercase, lowercase and a number, and be at most 72 UTF-8 bytes."
        );
        if (!Objects.equals(request.password(), request.confirmPassword())) throw new IllegalArgumentException(
            "Passwords do not match."
        );
        if (!request.termsAccepted()) throw new IllegalArgumentException(
            "Accept the Terms of Service and Privacy Policy."
        );
        // Goi ham validate tu src/main/java/com/example/ams/util/CaptchaUtil.java
        // CAPTCHA nguoi dung phai khop CAPTCHA may chu do Controller lay tu session; thieu hoac het han se bi tu choi
        // CAPTCHA TAM TAT: bo comment khoi duoi khi bat lai giao dien va validate JS
        // boolean captchaValid = CaptchaUtil.validate(request.expectedCaptcha(), request.captcha());
        // if (!captchaValid) {
        //     throw new IllegalArgumentException("CAPTCHA is incorrect or expired. Enter the new code.");
        // }

        // Dong goi du lieu tai khoan vao Entity de chuyen sang DAO luu database
        User user = new User();
        user.setUsername(request.username());
        user.setEmail(email);
        user.setFullName(name);
        // Bam mat khau truoc khi chuyen cho DAO; database chi luu BCrypt
        String passwordHash = PasswordUtil.hash(request.password());
        user.setPassword(passwordHash);
        // Vai tro duoc server gan la STUDENT, khong lay tu du lieu do nguoi dung gui
        user.setRole("STUDENT");
        // Chua xac minh email nen tai khoan moi chi o trang thai PENDING, chua duoc tao phien dang nhap
        user.setStatus("PENDING");
        // Goi ham generate, hash tu src/main/java/com/example/ams/util/VerificationTokenUtil.java
        String token = VerificationTokenUtil.generate();
        int userId;
        // DAO luu tai khoan va ma da bam trong cung transaction; nhan lai ID khi luu thanh cong
        try {
            // Goi ham registerStudent tu src/main/java/com/example/ams/dao/UserDAO.java
            String tokenHash = VerificationTokenUtil.hash(token);
            int minutes = verificationMinutes();
            userId = userDAO.registerStudent(user, tokenHash, minutes);
        } catch (SQLException e) {
            // PostgreSQL tra SQLState 23505 khi du lieu bi trung; chuyen thanh loi nghiep vu de Controller hien thi
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException("Username or email is already registered.");
            }
            throw e;
        }
        // Chi gui ma goc qua email sau khi DAO commit; ket qua gui thu duoc tra cung ID va email cho Controller
        boolean emailSent = sendVerification(email, token);
        RegistrationResult result = new RegistrationResult(userId, email, emailSent);
        return result;
    }

    /**
     * Kiem tra ma xac minh email
     *
     * Cac phan xu ly trong ham
     * - Chi bam ma neu dung dinh dang sau chu so; sai dinh dang dung hash null
     * - Goi VerificationCodeDAO va tra ket qua xac minh cho Controller
     */
    // author: HuyLQ
    public VerificationCodeDAO.VerifyResult verifyEmail(int userId, String code) throws SQLException {
        // Ma phai co dung sau chu so truoc khi bam; ma sai dinh dang duoc chuyen thanh hash null de DAO xu ly nhu lan nhap sai
        // Chuyen ma hop le va gia tri bam sang DAO de doi chieu
        String codeHash = null;
        if (VerificationTokenUtil.valid(code)) {
            codeHash = VerificationTokenUtil.hash(code);
        }
        VerificationCodeDAO.VerifyResult result = verificationDAO.verifyCode(userId, code, codeHash);
        return result;
    }

    /**
     * Thay ma va gui lai email xac minh
     *
     * Cac phan xu ly trong ham
     * - Sinh ma moi, bam ma va doc thoi han cau hinh
     * - DAO kiem tra tai khoan, cooldown va thay ma cu
     * - Gui thu va tra ket qua cho Controller
     */
    // author: HuyLQ
    public RegistrationResult resendVerification(int userId) throws Exception {
        // Tao ma ngau nhien moi; DAO kiem tra PENDING va thoi gian cho, vo hieu hoa ma cu roi luu ma da bam
        String token = VerificationTokenUtil.generate();
        // Goi ham replaceEmailToken tu src/main/java/com/example/ams/dao/VerificationCodeDAO.java
        String tokenHash = VerificationTokenUtil.hash(token);
        int minutes = verificationMinutes();
        String email = verificationDAO.replaceEmailToken(userId, tokenHash, minutes);
        boolean emailSent = sendVerification(email, token);
        return new RegistrationResult(userId, email, emailSent);
    }

    /**
     * Khoi phuc phien xac minh cua tai khoan PENDING
     *
     * Cac phan xu ly trong ham
     * - Kiem tra du username/email va mat khau; chuan hoa email
     * - Tim tai khoan, doi chieu dinh danh va mat khau
     * - Chi chap nhan STUDENT dang PENDING; nang cap mat khau cu neu can
     * - Tra du lieu phien cho; khong gui email moi o buoc nay
     */
    // author: HuyLQ
    public RegistrationResult recoverPending(String username, String password) throws Exception {
        // Yeu cau du username/email va mat khau truoc khi truy van tai khoan
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Enter your username or email and password.");
        }
        // Chi chuan hoa email; username duoc giu nguyen de doi chieu dung gia tri da dang ky
        String key = username;
        if (username.contains("@")) {
            key = username.trim();
            key = key.toLowerCase(Locale.ROOT);
        }
        // Goi ham findByUsernameOrEmail tu src/main/java/com/example/ams/dao/UserDAO.java
        User user = userDAO.findByUsernameOrEmail(key);
        // Goi ham matches tu src/main/java/com/example/ams/util/PasswordUtil.java
        if (user == null) {
            throw new IllegalArgumentException("Username, email or password is incorrect.");
        }
        boolean usernameMatches = key.equals(user.getUsername());
        boolean emailMatches = key.equals(user.getEmail());
        boolean passwordMatches = PasswordUtil.matches(password, user.getPassword());
        if ((!usernameMatches && !emailMatches) || !passwordMatches) {
            throw new IllegalArgumentException("Username, email or password is incorrect.");
        }
        if (!"PENDING".equals(user.getStatus()) || !"STUDENT".equals(user.getRole())) {
            throw new IllegalArgumentException("This account is not awaiting verification.");
        }
        upgradeLegacyPassword(user, password);
        // Chi sinh vien PENDING vuot qua dieu kien tren moi duoc khoi phuc phien xac minh; buoc nay khong gui email moi
        return new RegistrationResult(user.getId(), user.getEmail(), false);
    }

    /**
     * Doc thoi han ma xac minh email
     *
     * Cac phan xu ly trong ham
     * - Lay cau hinh, mac dinh 10 phut
     * - Gioi han thap nhat mot phut roi tra ket qua
     */
    // author: HuyLQ
    private int verificationMinutes() {
        // Doc thoi han ma tu cau hinh; mac dinh 10 phut va khong cho phep gia tri nho hon 1 phut
        int minutes = AppConfig.getInt("app.verification.ttl.minutes", 10);
        if (minutes < 1) {
            minutes = 1;
        }
        return minutes;
    }

    /**
     * Gui email chua ma xac minh tai khoan
     *
     * Cac phan xu ly trong ham
     * - Tao tieu de va noi dung gom ma goc, thoi han
     * - Gui qua mailSender; thanh cong tra true
     * - Neu gui loi, ghi loai loi va tra false, khong xoa tai khoan da luu
     */
    private boolean sendVerification(String email, String token) {
        // Thu gui ma den email cua tai khoan; thanh cong tra true de Controller hien thi thong bao da gui
        try {
            // Gui email chua ma va thoi han xac minh
            int minutes = verificationMinutes();
            String subject = "AMS account verification";
            String body = "Your AMS verification code is: " + token;
            body = body + "\nEnter it on the Verify Email page. It expires in ";
            body = body + minutes + " minutes.";
            mailSender.send(email, subject, body);
            return true;
        } catch (Exception e) {
            // Gui email loi khong huy tai khoan da luu; tra false de giao dien huong dan dung Resend
            // author: HuyLQ
            //* HUYLQ THEM *//
            // Chi ghi loai loi, khong ghi thong tin dang nhap hoac ma xac minh
            String errorMessage = "Verification email failed: " + e.getClass().getSimpleName();
            if (e.getCause() != null) {
                errorMessage = errorMessage + " (cause: " + e.getCause().getClass().getSimpleName() + ")";
            }
            System.err.println(errorMessage);
            //* KET THUC HUYLQ *//
            return false;
        }
    }

    // Tra ve thong tin tai khoan va ket qua gui email ma khong lo ma xac minh

    // Chua ket qua dang ky, khoi phuc hoac gui lai ma de Controller cap nhat session
    // author: HuyLQ
    public record RegistrationResult(int userId, String email, boolean emailSent) {}

    /**
     * Xac thuc dang nhap va tra ket qua theo trang thai tai khoan
     *
     * Cac phan xu ly trong ham
     * - Doc DTO va kiem tra username/password bat buoc
     * - Tao hoac lay bo dem theo username; kiem tra thoi gian khoa tam
     * - Tim tai khoan, doi chieu mat khau; sai thi tang bo dem va bao loi
     * - Dung thi xoa bo dem sai, kiem tra trang thai tai khoan
     * - ACTIVE: nang cap mat khau cu neu can va tao phien dang nhap
     * - PENDING: nang cap mat khau cu neu can, tra du lieu xac minh nhung khong tao phien
     * - LOCKED/INACTIVE: chi tra trang thai; trang thai la hoac null thi bao loi
     */
    // author: HuyLQ
    public LoginResult login(LoginRequestDTO request) throws Exception {
        // Kiem tra du lieu dau vao cua yeu cau dang nhap
        String username = null;
        String password = null;
        if (request != null) {
            username = request.username();
            password = request.password();
        }
        // Khong chap nhan username trong/chi co khoang trang hoac mat khau rong; Login khong ap lai quy tac tao mat khau
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Username and password are required.");
        }
        // Lay bo dem rieng theo username; tao moi neu chua co. Bo dem duoc luu trong bo nho cua ung dung
        LoginAttemptState attempt = loginAttempts.get(username);
        if (attempt == null) {
            LoginAttemptState newAttempt = new LoginAttemptState();
            // Giu thao tac them nguyen tu de hai yeu cau dong thoi dung chung mot bo dem
            LoginAttemptState existingAttempt = loginAttempts.putIfAbsent(username, newAttempt);
            if (existingAttempt == null) {
                attempt = newAttempt;
            } else {
                attempt = existingAttempt;
            }
        }
        // Khoa bo dem cua username nay de cac yeu cau dong thoi khong lam sai so lan nhap sai
        synchronized (attempt) {
            long now = System.currentTimeMillis();
            long minutes = Math.max(1, AppConfig.getInt("app.login.lockout.minutes", 15));
            // Neu username khong co hoat dong trong du thoi gian cau hinh thi dat lai so lan sai truoc do
            if (attempt.lastTouched > 0 && now - attempt.lastTouched >= minutes * 60_000L) {
                attempt.failures = 0;
            }
            attempt.lastTouched = now;
            // Username con trong thoi gian chan tam thi dung truoc khi truy van va doi chieu mat khau
            if (attempt.blockedUntil > now) {
                throw new IllegalStateException("Too many sign-in attempts. Please try again later.");
            }

            // Tim dung ten dang nhap trong co so du lieu
            User user = userDAO.findByUsername(username);
            // Doi chieu mat khau gui len voi gia tri bam da luu
            // PasswordUtil ho tro ca BCrypt va mat khau nguyen van; khong tim thay tai khoan cung tra cung thong bao sai
            if (user == null || !PasswordUtil.matches(password, user.getPassword())) {
                attempt.failures++;
                int maxFailures = Math.max(1, AppConfig.getInt("app.login.max.attempts", 5));
                // Dat so lan sai cho phep thi thiet lap thoi diem het chan tam; khong thay doi status tai khoan trong database
                if (attempt.failures >= maxFailures) {
                    attempt.blockedUntil = now + minutes * 60_000L;
                    attempt.failures = 0;
                }
                cleanupLoginAttempts(now);
                throw new IllegalArgumentException("Invalid username or password.");
            }
            // Username/password dung: xoa bo dem sai va thoi diem chan tam truoc khi xet trang thai tai khoan
            attempt.failures = 0;
            attempt.blockedUntil = 0;
            cleanupLoginAttempts(now);

            // Chi tao phien da xac thuc cho tai khoan ACTIVE
            String status = user.getStatus();
            // Khong tiep tuc dang nhap neu ban ghi tai khoan bi thieu trang thai
            if (status == null) {
                throw new NullPointerException("Account status is missing.");
            }
            // ACTIVE: cap phien dang nhap va tra du lieu nguoi dung khong chua mat khau cho Controller
            if ("ACTIVE".equals(status)) {
                upgradeLegacyPassword(user, password);
                SessionDTO loginSession = sessionUtil.create(user.getId());
                SessionUserDTO sessionUser = new SessionUserDTO(user);
                return new LoginResult(LoginStatus.ACTIVE, loginSession, sessionUser);
            } else if ("PENDING".equals(status)) {
                upgradeLegacyPassword(user, password);
                // PENDING: khong cap phien dang nhap; van tra ID/email de Controller chuyen sang Verify Email
                SessionUserDTO sessionUser = new SessionUserDTO(user);
                return new LoginResult(LoginStatus.PENDING, null, sessionUser);
            } else if ("LOCKED".equals(status)) {
                // LOCKED: tai khoan bi khoa; khong cap phien va khong tra du lieu nguoi dung
                return new LoginResult(LoginStatus.LOCKED, null, null);
            } else if ("INACTIVE".equals(status)) {
                // INACTIVE: tai khoan khong hoat dong; Controller nhan trang thai de hien thi loi tai Login
                return new LoginResult(LoginStatus.INACTIVE, null, null);
            } else {
                // Trang thai khac khong duoc xu ly dang nhap; bao loi de tranh cap phien ngoai cac trang thai cho phep
                throw new IllegalStateException("Account status is not supported.");
            }
        }
    }

    /**
     * Don bo dem dang nhap khong con hoat dong
     *
     * Cac phan xu ly trong ham
     * - Chi don khi so username duoc theo doi vuot 1.000
     * - Xoa cac bo dem khong duoc dung trong 24 gio
     */
    // author: HuyLQ
    private void cleanupLoginAttempts(long now) {
        // Khi bo dem tang lon, xoa cac username khong duoc dung trong 24 gio de giam du lieu luu trong bo nho
        if (loginAttempts.size() > 1_000) {
            long oldestAllowedTime = now - 86_400_000L;
            for (Map.Entry<String, LoginAttemptState> entry : loginAttempts.entrySet()) {
                if (entry.getValue().lastTouched < oldestAllowedTime) {
                    loginAttempts.remove(entry.getKey(), entry.getValue());
                }
            }
        }
    }

    /**
     * Dang nhap hoac lien ket tai khoan Google da xac thuc
     *
     * Cac phan xu ly trong ham
     * - Yeu cau email da xac minh thuoc Gmail hoac Google Workspace dung ten mien
     * - DAO tim theo Google subject; Gmail trung thi dung tai khoan cu, khong doi mat khau
     * - Chi ACTIVE duoc cap phien; PENDING, LOCKED, INACTIVE tra trang thai tuong ung
     * - Email moi duoc tao STUDENT, khong lay quyen tu ho so Google
     */
    // author: HuyLQ
    public LoginResult loginWithGoogle(GoogleAccountDTO profile) throws Exception {
        if (
            profile == null ||
            !profile.emailVerified() ||
            profile.googleId() == null ||
            profile.googleId().isBlank() ||
            profile.email() == null ||
            !profile.email().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") ||
            profile.email().length() > 100
        ) {
            throw new IllegalArgumentException("A verified Google email is required.");
        }
        String email = profile.email().toLowerCase(Locale.ROOT);
        String domain = email.substring(email.lastIndexOf('@') + 1);
        boolean gmail = "gmail.com".equals(domain);
        boolean workspace =
            profile.hostedDomain() != null &&
            !profile.hostedDomain().isBlank() &&
            domain.equalsIgnoreCase(profile.hostedDomain());
        if (!gmail && !workspace) {
            throw new IllegalArgumentException(
                "Use a Gmail or verified Google Workspace account to sign in with Google."
            );
        }
        String randomPasswordHash = PasswordUtil.hash(UUID.randomUUID().toString());
        User user = userDAO.resolveGoogleUser(profile, randomPasswordHash);
        if ("ACTIVE".equals(user.getStatus())) {
            SessionDTO session = sessionUtil.create(user.getId());
            return new LoginResult(LoginStatus.ACTIVE, session, new SessionUserDTO(user));
        } else if ("PENDING".equals(user.getStatus())) {
            return new LoginResult(LoginStatus.PENDING, null, new SessionUserDTO(user));
        } else if ("LOCKED".equals(user.getStatus())) {
            return new LoginResult(LoginStatus.LOCKED, null, null);
        } else if ("INACTIVE".equals(user.getStatus())) {
            return new LoginResult(LoginStatus.INACTIVE, null, null);
        }
        throw new IllegalStateException("Account status is not supported.");
    }

    /**
     * Tao va gui ma dat lai mat khau
     *
     * Cac phan xu ly trong ham
     * - Kiem tra dau vao, chuan hoa username/email va tim tai khoan
     * - Thu tao ma khong trung toi da 10 lan, luu ma da bam voi han 10 phut
     * - DAO kiem tra han muc 24 gio va cooldown; chua het cooldown thi khong gui ma moi
     * - Gui ma den email trong database; neu gui loi thi huy ma vua tao va phat lai loi
     */
    public void forgotPassword(String usernameOrEmail) throws Exception {
        // Kiem tra bat buoc nhap username/email; loi tra ve Controller de hien thi ngay duoi o nhap
        if (usernameOrEmail == null || usernameOrEmail.isBlank()) {
            throw new IllegalArgumentException("Enter your username or email address.");
        }
        String key = usernameOrEmail.trim();
        // Bo khoang trang dau/cuoi va chuyen email sang chu thuong; username van giu phan biet chu hoa/chu thuong
        if (key.contains("@")) {
            key = key.toLowerCase(Locale.ROOT);
        }
        // Gioi han chieu dai du lieu truoc khi truy van database
        if (key.length() > 100) {
            throw new IllegalArgumentException("Username or email address is too long.");
        }
        // Tim tai khoan theo username hoac email; neu khong ton tai thi chua duoc tao ma hay chuyen sang Verify Code
        User user = userDAO.findByUsernameOrEmail(key);
        if (user == null) {
            throw new IllegalArgumentException("Username or email address is not registered.");
        }
        String code = null;
        int codeId = 0;
        // Thu toi da 10 lan de tao ma khong trung voi ma reset con hieu luc cua tai khoan khac
        for (int attempt = 0; attempt < 10 && codeId == 0; attempt++) {
            code = VerificationTokenUtil.generate();
            // Chi luu ma da bam; ma goc giu lai de gui email. Han ma reset la 10 phut
            String codeHash = VerificationTokenUtil.hash(code);
            codeId = resetDAO.replaceCode(user.getId(), codeHash, 10);
        }
        // DAO tra -1 khi tai khoan dang cho du 60 giay: khong gui thu moi, nguoi dung dung ma da gui truoc do
        if (codeId == -1) {
            return;
        }
        // Sau cac lan thu van nhan 0 thi chua tao duoc ma; bao loi he thong thay vi gui mot ma chua duoc luu
        if (codeId == 0) {
            throw new IllegalStateException("Could not create a reset code.");
        }
        // Ma da luu thanh cong: gui ma goc den email lay tu database, khong gui den dia chi tuy y tu form
        try {
            String subject = "AMS password reset code";
            String body = "Your reset code is: " + code;
            body = body + "\nThis code expires in 10 minutes.";
            mailSender.send(user.getEmail(), subject, body);
        } catch (Exception e) {
            // Gui thu that bai: huy ma vua tao de khong giu ma reset chua gui duoc cho nguoi dung
            try {
                resetDAO.cancelCode(codeId);
            } catch (SQLException cancelError) {
                // Neu huy ma cung loi, dinh kem loi do nhung giu nguyen loi gui thu ban dau de Controller ghi log
                e.addSuppressed(cancelError);
            }
            throw e;
        }
    }

    /**
     * Kiem tra hieu luc ma reset mat khau
     *
     * Cac phan xu ly trong ham
     * - Sai dinh dang sau chu so thi tra false ngay
     * - Bam ma, nho DAO kiem tra purpose, trang thai chua dung va thoi han
     */
    // author: HuyLQ
    public boolean verifyResetCode(String code) throws SQLException {
        // Ma khong dung sau chu so thi tra false ngay, khong can truy van DAO
        // DAO doi chieu gia tri bam, purpose PASSWORD_RESET, trang thai chua dung va han ma theo dong ho PostgreSQL
        if (!VerificationTokenUtil.valid(code)) {
            return false;
        }
        String codeHash = VerificationTokenUtil.hash(code);
        boolean valid = resetDAO.isValid(codeHash);
        return valid;
    }

    /**
     * Doi mat khau bang ma reset da xac minh
     *
     * Cac phan xu ly trong ham
     * - Kiem tra dinh dang ma, xac nhan mat khau va quy tac mat khau moi
     * - Bam ma va mat khau moi; goi DAO cap nhat, danh dau ma da dung trong cung giao dich
     * - Bao loi neu DAO tra null; thanh cong thu hoi toan bo phien cu cua tai khoan
     */
    public void resetPassword(String code, String newPassword, String confirm) throws Exception {
        // Kiem tra dinh dang ma duoc Controller lay tu session truoc khi xu ly mat khau
        if (!VerificationTokenUtil.valid(code)) {
            throw new IllegalArgumentException("Invalid or expired reset code");
        }
        // Mat khau moi va xac nhan phai trung nhau; loi se duoc Controller hien thi tren reset-password.jsp
        if (!Objects.equals(newPassword, confirm)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
        // Ap dung quy tac 8–32 ky tu, co chu hoa/chu thuong/chu so va toi da 72 byte UTF-8
        if (!RegisterValidationUtil.password(newPassword)) {
            throw new IllegalArgumentException(
                "Password must be 8–32 characters and include uppercase, lowercase and a number."
            );
        }
        // Bam mat khau moi bang BCrypt; DAO kiem tra lai ma, doi mat khau va danh dau ma da dung trong cung transaction
        String codeHash = VerificationTokenUtil.hash(code);
        String passwordHash = PasswordUtil.hash(newPassword);
        Integer userId = resetDAO.consumeCode(codeHash, passwordHash);
        // DAO tra null neu ma mat hieu luc hoac tai khoan khong con ton tai trong luc xu ly
        if (userId == null) {
            throw new IllegalArgumentException("Invalid or expired reset code");
        }
        // Chi sau khi doi mat khau thanh cong moi thu hoi cac phien cu; Controller se chuyen ve Login
        sessionUtil.revokeAll(userId);
    }

    /**
     * Doi mat khau cua tai khoan dang dang nhap
     *
     * Cac phan xu ly trong ham
     * - Kiem tra tai khoan ACTIVE va doi chieu mat khau hien tai
     * - Kiem tra mat khau moi 8–32 ky tu, chu hoa/chu thuong/so va o xac nhan
     * - Khong cho dung lai mat khau hien tai; khong ghi de mot lan doi mat khau dong thoi
     * - Bam BCrypt, luu thanh cong roi thu hoi tat ca phien dang nhap cua tai khoan
     */
    public void changePassword(int userId, String current, String newPassword, String confirm) throws Exception {
        // ID lay tu session; khong lay userId do trinh duyet gui len
        if (current == null || current.isEmpty()) {
            throw new AccountValidationException("currentPassword", "Please enter your current password.");
        }
        User u = userDAO.findById(userId);
        if (u == null || !"ACTIVE".equals(u.getStatus())) {
            throw new IllegalStateException("Account is no longer active.");
        }
        if (!PasswordUtil.matches(current, u.getPassword())) {
            throw new AccountValidationException("currentPassword", "Current password is incorrect.");
        }
        if (!RegisterValidationUtil.password(newPassword)) {
            throw new AccountValidationException(
                "newPassword",
                "Password must be 8–32 characters, with uppercase, lowercase and digits; maximum 72 UTF-8 bytes."
            );
        }
        if (PasswordUtil.matches(newPassword, u.getPassword())) {
            throw new AccountValidationException(
                "newPassword",
                "New password must be different from current password."
            );
        }
        if (confirm == null || confirm.isEmpty()) {
            throw new AccountValidationException("confirmPassword", "Please re-enter your new password.");
        }
        if (!newPassword.equals(confirm)) {
            throw new AccountValidationException("confirmPassword", "Confirm password does not match.");
        }
        String passwordHash = PasswordUtil.hash(newPassword);
        if (!userDAO.updatePasswordIfCurrent(userId, u.getPassword(), passwordHash)) {
            throw new AccountValidationException(
                "currentPassword",
                "Account or password has changed. Please sign in again."
            );
        }
        // Chi thu hoi phien khi database xac nhan da luu dung mot tai khoan
        sessionUtil.revokeAll(userId);
    }

    /**
     * Nang cap mat khau nguyen van cu sau khi xac thuc dung
     *
     * Cac phan xu ly trong ham
     * - Neu da la BCrypt thi ket thuc ngay
     * - Bam mat khau va cap nhat co dieu kien theo gia tri cu de tranh ghi de
     * - Neu khong cap nhat duoc thi bao loi; thanh cong cap nhat doi tuong User
     */
    // author: HuyLQ
    private void upgradeLegacyPassword(User user, String rawPassword) throws SQLException {
        String storedPassword = user.getPassword();
        if (PasswordUtil.isBcryptHash(storedPassword)) {
            return;
        }
        String passwordHash = PasswordUtil.hash(rawPassword);
        boolean updated = userDAO.upgradeLegacyPassword(user.getId(), storedPassword, passwordHash);
        // Khong ghi de neu mot yeu cau khac vua thay mat khau trong database
        if (!updated) {
            throw new IllegalArgumentException("Account password changed. Please sign in again.");
        }
        user.setPassword(passwordHash);
    }

    /**
     * Dang xuat theo token
     *
     * Cac phan xu ly trong ham
     * - Goi SessionUtil thu hoi phien tuong ung
     */
    public void logout(String token) {
        sessionUtil.revoke(token);
    }

    /**
     * Tra cuu phien dang nhap con hop le
     *
     * Cac phan xu ly trong ham
     * - Chuyen token cho SessionUtil.find() va tra ket qua
     */
    public SessionDTO getSession(String token) {
        return sessionUtil.find(token);
    }

    /**
     * Gia han phien dang dang nhap
     *
     * Cac phan xu ly trong ham
     * - Chuyen token cho SessionUtil.refresh()
     */
    public void refresh(String token) {
        sessionUtil.refresh(token);
    }
}
