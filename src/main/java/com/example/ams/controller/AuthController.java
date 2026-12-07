/**
 * Tiep nhan cac yeu cau dang nhap, dang ky, xac minh email va quan ly mat khau
 * <p>
 * Tong quan: doGet hien thi bieu mau; doPost xu ly yeu cau xac thuc; cac ham ho tro
 * chuan bi CAPTCHA/CSRF, quan ly phien cho xac minh va phien dang nhap
 *
 * author :
 */
package com.example.ams.controller;

import com.example.ams.dao.AuditLogDAO;
import com.example.ams.dao.VerificationCodeDAO;
import com.example.ams.dto.*;
import com.example.ams.entity.AuditLog;
import com.example.ams.service.AuthService;
import com.example.ams.util.AuthFormUtil;
import com.example.ams.util.GoogleLoginStateUtil;
import com.example.ams.util.GoogleOAuthUtil;
import com.example.ams.util.PasswordResetRateLimiter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(
    urlPatterns = {
        "/auth/login",
        "/auth/register",
        "/auth/verify",
        "/auth/forgot",
        "/auth/verify-reset",
        "/auth/reset",
        "/auth/change",
        "/auth/logout",
        "/logout",
        "/auth/google",
        "/auth/google/callback",
        "/auth/pending",
        "/auth/resend",
        "/auth/captcha",
        "/auth/recover",
    }
)
public class AuthController extends HttpServlet {

    private static final String RESET_NOTICE =
        "Check your account email for a reset code. " + "Please wait 60 seconds before requesting another.";
    private final AuthService service;
    private final PasswordResetRateLimiter resetLimiter;
    private final AuditLogDAO auditLogDAO;
    private final GoogleOAuthUtil googleOAuth;

    /** Khởi tạo controller bằng dịch vụ xác thực mặc định của ứng dụng. */
    public AuthController() {
        this(AuthService.INSTANCE);
    }

    /** Cho phép truyền service vào để kiểm thử controller mà không phụ thuộc cơ sở dữ liệu. */
    AuthController(AuthService service) {
        this(service, new PasswordResetRateLimiter());
    }

    AuthController(AuthService service, PasswordResetRateLimiter resetLimiter) {
        this(service, resetLimiter, new AuditLogDAO());
    }

    // Cho phep kiem thu bang DAO gia; khi chay ung dung van dung AuditLogDAO that
    AuthController(AuthService service, PasswordResetRateLimiter resetLimiter, AuditLogDAO auditLogDAO) {
        this(service, resetLimiter, auditLogDAO, new GoogleOAuthUtil());
    }

    // Nhan OAuth client rieng de test callback ma khong goi Google that
    AuthController(
        AuthService service,
        PasswordResetRateLimiter resetLimiter,
        AuditLogDAO auditLogDAO,
        GoogleOAuthUtil googleOAuth
    ) {
        // Giu cac doi tuong dung de xu ly nghiep vu xac thuc va gioi han yeu cau reset mat khau
        this.service = service;
        this.resetLimiter = resetLimiter;
        this.auditLogDAO = auditLogDAO;
        this.googleOAuth = googleOAuth;
    }

    /**
     * Hien thi cac trang xac thuc theo yeu cau GET
     *
     * Cac phan xu ly trong ham
     * - /auth/register: chuan bi CSRF, CAPTCHA va mo trang dang ky
     * - /auth/login: mo dang nhap va hien thi thong bao xac minh/reset neu co
     * - /auth/forgot: xoa ma reset cu, dien lai username/email va mo form
     * - /auth/verify-reset: mo trang nhap ma reset
     * - /auth/reset: kiem tra lai ma trong session truoc khi mo form mat khau moi
     * - /auth/change: mo trang doi mat khau
     * - /auth/google: tao luot OAuth va chuyen sang Google neu da cau hinh
     * - /auth/google/callback: kiem tra state/token, goi Service va hoan tat dang nhap
     * - /logout va /auth/logout: dieu huong va mo trang xac nhan dang xuat
     * - /auth/pending: kiem tra phien cho, che email va mo trang xac minh
     * - /auth/recover: mo form khoi phuc phien xac minh; /auth/verify: chuyen ve pending
     * - Duong dan con lai: hien thi trang dang nhap
     */
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        // Chuan bi CAPTCHA va CSRF truoc khi hien thi trang dang ky
        if ("/auth/register".equals(path)) {
            // author: HuyLQ
            prepareRegister(req, resp);
            showRegister(req, resp);
        } else if ("/auth/login".equals(path)) {
            // author: HuyLQ
            if ("success".equals(req.getParameter("changed"))) {
                resp.setHeader("Cache-Control", "no-store");
                req.getRequestDispatcher("/WEB-INF/views/auth/change-password-success.jsp").forward(req, resp);
                return;
            }
            // Mo trang dang nhap: tao CSRF token va khong cho trinh duyet luu trang vao bo nho dem
            resp.setHeader("Cache-Control", "no-store");
            AuthFormUtil.csrf(req.getSession());
            //* Bắt đầu phần xử lý bổ sung. *//
            if (Boolean.TRUE.equals(req.getSession().getAttribute("verificationSuccess"))) {
                // Sau khi xac minh email thanh cong, hien thong bao mot lan roi xoa co trong session
                req.getSession().removeAttribute("verificationSuccess");
                req.setAttribute("notice", "Email verified successfully. Please sign in.");
            } else if ("success".equals(req.getParameter("reset"))) {
                // Request quay ve tu luong doi mat khau thanh cong; hien thi thong bao tren trang Login
                req.setAttribute("notice", "Password reset successfully. Please sign in.");
            } else if ("pending".equals(req.getParameter("verification"))) {
                // Phien cho xac minh da het han; huong dan dang nhap lai de tiep tuc xac minh
                req.setAttribute(
                    "notice",
                    "Your verification session expired. Sign in with your pending account to continue."
                );
            }
            //* Kết thúc phần xử lý bổ sung. *//
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
        } else if ("/auth/forgot".equals(path)) {
            // author: HuyLQ
            // Mo trang quen mat khau va dien lai username/email da luu trong session neu co
            prepareRegister(req, resp);
            req.getSession().removeAttribute("resetCode");
            req.setAttribute("usernameOrEmail", req.getSession().getAttribute("resetIdentifier"));
            req.getRequestDispatcher("/WEB-INF/views/auth/forgot.jsp").forward(req, resp);
        } else if ("/auth/verify-reset".equals(path)) {
            // author: HuyLQ
            // Mo form nhap ma reset; o buoc GET nay chua xac minh ma hay thay doi mat khau
            prepareRegister(req, resp);
            req.getRequestDispatcher("/WEB-INF/views/auth/verify-code.jsp").forward(req, resp);
        } else if ("/auth/reset".equals(path)) {
            // author: HuyLQ
            // Chi mo form mat khau moi khi ma da xac minh trong session van con hieu luc
            prepareRegister(req, resp);
            HttpSession session = req.getSession(false);
            String code = null;
            if (session != null) {
                code = (String) session.getAttribute("resetCode");
            }
            boolean valid;
            // Nho Service kiem tra ma voi database; neu database loi thi bao loi xu ly Servlet
            try {
                valid = service.verifyResetCode(code);
            } catch (java.sql.SQLException e) {
                throw new ServletException("Password reset is temporarily unavailable", e);
            }
            if (!valid) {
                // Ma thieu, het han hoac da dung: xoa ma trong session va yeu cau nhap ma lai
                if (session != null) {
                    session.removeAttribute("resetCode");
                }
                resp.sendRedirect(req.getContextPath() + "/auth/verify-reset");
                return;
            }
            req.getRequestDispatcher("/WEB-INF/views/auth/reset-password.jsp").forward(req, resp);
        } else if ("/auth/change".equals(path)) {
            // author: HuyLQ
            if (preparePasswordChange(req, resp)) {
                req.getRequestDispatcher("/WEB-INF/views/auth/change-password.jsp").forward(req, resp);
            }
        } else if ("/auth/google".equals(path)) {
            // author: HuyLQ
            startGoogleLogin(req, resp);
        } else if ("/auth/google/callback".equals(path)) {
            // author: HuyLQ
            handleGoogleCallback(req, resp);
        } else if ("/logout".equals(path)) {
            // Giữ tương thích cho các link cũ /logout trong UI và redirect tới route xử lý logout chuẩn.
            resp.sendRedirect(req.getContextPath() + "/auth/logout");
        } else if ("/auth/logout".equals(path)) {
            // author: HuyLQ
            // Hiển thị trang xác nhận đăng xuất nhưng chưa kết thúc phiên tại bước này.
            resp.setHeader("Cache-Control", "no-store");
            AuthFormUtil.csrf(req.getSession());
            req.getRequestDispatcher("/WEB-INF/views/auth/logout.jsp").forward(req, resp);
        } else if ("/auth/pending".equals(path)) {
            // author: HuyLQ
            // Mo trang xac minh email cho tai khoan cho; ID tai khoan phai duoc luu trong session con han
            prepareRegister(req, resp);
            if (pendingId(req) == null) {
                // Khong co phien cho hop le thi quay ve Login de xac thuc lai tai khoan
                resp.sendRedirect(req.getContextPath() + "/auth/login?verification=pending");
                return;
            }
            req.setAttribute("message", req.getSession().getAttribute("deliveryMessage"));
            // Che email truoc khi dua sang giao dien; thong bao gui thu duoc lay tu session
            req.setAttribute("maskedEmail", maskEmail((String) req.getSession().getAttribute("pendingEmail")));
            req.getSession().removeAttribute("deliveryMessage");
            req.getRequestDispatcher("/WEB-INF/views/auth/verify-pending.jsp").forward(req, resp);
        } else if ("/auth/recover".equals(path)) {
            // author: HuyLQ
            // Hien thi form username/password de khoi phuc phien xac minh email da het han
            prepareRegister(req, resp);
            req.getRequestDispatcher("/WEB-INF/views/auth/verify-recover.jsp").forward(req, resp);
        } else if ("/auth/verify".equals(path)) {
            // author: HuyLQ
            prepareRegister(req, resp);
            resp.sendRedirect(req.getContextPath() + "/auth/pending");
        } else {
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
        }
    }

    /**
     * Xu ly POST cho dang ky, xac minh, dang nhap va cac luong mat khau
     *
     * Cac phan xu ly trong ham
     * - Dat header khong luu bo nho dem va khong gui thong tin tham chieu cho luong reset
     * - /auth/google: kiem tra CSRF roi bat dau luot Google OAuth
     * - /auth/captcha: kiem tra CSRF va tra CAPTCHA moi
     * - /auth/register: lay du lieu, tao DTO, goi dang ky va luu thong tin cho xac minh
     * - /auth/resend: kiem tra phien cho, gui lai ma va cap nhat thong bao gui thu
     * - /auth/recover: kiem tra thong tin de khoi phuc phien cho xac minh
     * - /auth/verify: doi chieu ma email va chuyen ve dang nhap neu thanh cong
     * - /auth/google/callback: tu choi callback POST chua duoc ho tro
     * - /auth/login: kiem tra CSRF, goi Service va xu ly tung trang thai tai khoan
     * - /auth/forgot: xoa resetCode cu, gioi han yeu cau, tao ma va mo trang nhap ma
     * - /auth/verify-reset: gioi han lan thu, kiem tra ma va luu ma hop le vao session
     * - /auth/reset: kiem tra lai ma, doi mat khau va xoa du lieu reset sau thanh cong
     * - /auth/change: doi mat khau cua tai khoan dang dang nhap va ket thuc phien
     * - /auth/logout: kiem tra xac nhan va CSRF, thu hoi token va huy session
     * - Bat loi de tra dung JSP; duong dan POST khong ho tro tra 404
     */
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        // Cac trang reset khong duoc luu vao bo nho dem hoac gui URL lam thong tin tham chieu
        if ("/auth/forgot".equals(path) || "/auth/verify-reset".equals(path) || "/auth/reset".equals(path)) {
            resp.setHeader("Cache-Control", "no-store");
            resp.setHeader("Referrer-Policy", "no-referrer");
        }
        // Chon nhanh xu ly theo URL POST; loi he thong chua bat o tung nhanh duoc xu ly o catch cuoi
        try {
            // Nut chuan bi ket noi dung POST va CSRF; chi luu state, khong cap phien dang nhap
            if ("/auth/google".equals(path)) {
                // author: HuyLQ
                if (!checkLoginCsrf(req, resp)) {
                    return;
                }
                startGoogleLogin(req, resp);
                return;
            }
            // Luong POST /auth/captcha
            if ("/auth/captcha".equals(path)) {
                if (!checkRegisterCsrf(req, resp)) {
                    return;
                }
                resp.setContentType("text/plain;charset=UTF-8");
                // Tao CAPTCHA moi trong phien va tra ve cho bieu mau
                resp.getWriter().write(AuthFormUtil.newCaptcha(req.getSession()));
            }
            // Luong POST /auth/register
            else if ("/auth/register".equals(path)) {
                // author: HuyLQ
                req.setCharacterEncoding("UTF-8");
                // Chan bieu mau co CSRF token gia hoac khong con khop voi session
                if (!checkRegisterCsrf(req, resp)) {
                    return;
                }
                // Lay CAPTCHA phia may chu va xoa de khong the dung lai
                String captcha = AuthFormUtil.consumeCaptcha(req.getSession());
                // Lay du lieu theo name cua input; gom ca CAPTCHA may chu va CAPTCHA nguoi dung vao DTO
                String fullName = req.getParameter("fullName");
                String username = req.getParameter("username");
                String email = req.getParameter("email");
                String password = req.getParameter("password");
                String confirmPassword = req.getParameter("confirmPassword");
                String enteredCaptcha = req.getParameter("captcha");
                boolean agreeTerms = req.getParameter("agreeTerms") != null;
                RegisterRequestDTO registerRequest = new RegisterRequestDTO(
                    fullName,
                    username,
                    email,
                    password,
                    confirmPassword,
                    enteredCaptcha,
                    captcha,
                    agreeTerms
                );
                // Goi Service dang ky; khi hoan tat, luu ket qua vao session roi chuyen sang xac minh email
                try {
                    // Dang ky tai khoan va luu thong tin cho xac minh vao phien
                    AuthService.RegistrationResult result = service.signUp(registerRequest);
                    setPending(req, result);
                    setDelivery(req, result.emailSent());
                    resp.sendRedirect(req.getContextPath() + "/auth/pending");
                } catch (IllegalArgumentException e) {
                    // Loi du lieu hoac trung username/email: giu ho ten, username, email va tao CAPTCHA moi
                    req.setAttribute("error", e.getMessage());
                    req.setAttribute("fullName", req.getParameter("fullName"));
                    req.setAttribute("username", req.getParameter("username"));
                    req.setAttribute("email", req.getParameter("email"));
                    showRegister(req, resp);
                }
            }
            // Luong POST /auth/resend
            else if ("/auth/resend".equals(path)) {
                // author: HuyLQ
                // Kiem tra CSRF va ID tai khoan cho; khong lay ID tai khoan tuy y tu bieu mau
                if (!checkRegisterCsrf(req, resp)) {
                    return;
                }
                Integer id = pendingId(req);
                if (id == null) {
                    resp.sendRedirect(req.getContextPath() + "/auth/login?verification=pending");
                    return;
                }
                try {
                    // Gui lai ma xac minh cho tai khoan dang cho
                    AuthService.RegistrationResult result = service.resendVerification(id);
                    boolean emailSent = result.emailSent();
                    setDelivery(req, emailSent);
                    resp.sendRedirect(req.getContextPath() + "/auth/pending");
                } catch (IllegalArgumentException e) {
                    // Chua du thoi gian cho hoac tai khoan khong con PENDING: hien thi loi ngay tren trang xac minh
                    req.setAttribute("error", e.getMessage());
                    req.setAttribute("maskedEmail", maskEmail((String) req.getSession().getAttribute("pendingEmail")));
                    req.getRequestDispatcher("/WEB-INF/views/auth/verify-pending.jsp").forward(req, resp);
                }
            }
            // Luong POST /auth/recover
            else if ("/auth/recover".equals(path)) {
                // author: HuyLQ
                req.setCharacterEncoding("UTF-8");
                if (!checkRegisterCsrf(req, resp)) {
                    return;
                }
                try {
                    // Khoi phuc phien xac minh bang ten dang nhap va mat khau
                    AuthService.RegistrationResult result = service.recoverPending(
                        req.getParameter("username"),
                        req.getParameter("password")
                    );
                    setPending(req, result);
                    resp.sendRedirect(req.getContextPath() + "/auth/pending");
                } catch (IllegalArgumentException e) {
                    // Sai thong tin hoac tai khoan khong con cho xac minh: giu username va hien loi
                    req.setAttribute("error", e.getMessage());
                    req.setAttribute("username", req.getParameter("username"));
                    req.getRequestDispatcher("/WEB-INF/views/auth/verify-recover.jsp").forward(req, resp);
                }
            }
            // Luong POST /auth/verify
            else if ("/auth/verify".equals(path)) {
                // author: HuyLQ
                // Kiem tra CSRF va phien cho xac minh truoc khi doi chieu ma email
                if (!checkRegisterCsrf(req, resp)) {
                    return;
                }
                Integer id = pendingId(req);
                if (id == null) {
                    resp.sendRedirect(req.getContextPath() + "/auth/login?verification=pending");
                    return;
                }
                // Doi chieu ma xac minh voi tai khoan dang cho
                VerificationCodeDAO.VerifyResult result = service.verifyEmail(id, req.getParameter("code"));
                if (result == VerificationCodeDAO.VerifyResult.VERIFIED) {
                    // Ma dung: DAO da kich hoat tai khoan; xoa phien cho va chuyen ve Login voi co thong bao
                    clearPending(req.getSession());
                    req.getSession().setAttribute("verificationSuccess", true);
                    resp.sendRedirect(req.getContextPath() + "/auth/login");
                    return;
                }
                // Chuyen ket qua ma sai, het han, bi khoa hoac da dung thanh thong bao de JSP hien thi
                String errorMessage;
                if (result == VerificationCodeDAO.VerifyResult.INVALID) {
                    errorMessage = "Invalid verification code. Please try again.";
                } else if (result == VerificationCodeDAO.VerifyResult.LOCKED) {
                    errorMessage = "Too many incorrect attempts. Request a new code after the cooldown.";
                } else if (result == VerificationCodeDAO.VerifyResult.EXPIRED) {
                    errorMessage = "The code has expired or has already been used. Request a new code.";
                } else if (result == VerificationCodeDAO.VerifyResult.NOT_PENDING) {
                    errorMessage = "This account is no longer pending verification.";
                } else {
                    errorMessage = "Verification failed.";
                }
                req.setAttribute("error", errorMessage);
                req.setAttribute("maskedEmail", maskEmail((String) req.getSession().getAttribute("pendingEmail")));
                req.getRequestDispatcher("/WEB-INF/views/auth/verify-pending.jsp").forward(req, resp);
            } else if ("/auth/google/callback".equals(path)) {
                // author: HuyLQ
                //* Bat dau phan xu ly bo sung. *//
                // Tu choi callback Google khi chua co luong OAuth duoc xac thuc
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                //* Ket thuc phan xu ly bo sung. *//
            }
            // Luong POST /auth/login
            else if ("/auth/login".equals(path)) {
                // author: HuyLQ
                req.setCharacterEncoding("UTF-8");
                // Kiem tra CSRF truoc khi doc va xac thuc thong tin dang nhap
                if (!checkLoginCsrf(req, resp)) {
                    return;
                }
                // Doc username theo name cua o nhap; password duoc dua vao LoginRequestDTO o buoc ke tiep
                String username = req.getParameter("username");
                // Service kiem tra du lieu, gioi han lan sai, doi chieu mat khau va tra trang thai tai khoan
                try {
                    // Xac thuc thong tin dang nhap va xu ly theo trang thai tai khoan
                    String password = req.getParameter("password");
                    LoginRequestDTO loginRequest = new LoginRequestDTO(username, password);
                    AuthService.LoginResult result = service.login(loginRequest);
                    completeLogin(req, resp, result, username);
                } catch (IllegalArgumentException | IllegalStateException e) {
                    // Thieu du lieu, sai thong tin hoac bi chan tam: giu username, khong dien lai password va hien loi
                    showLogin(req, resp, username, e.getMessage());
                }
            }
            // Luong POST /auth/forgot. xoa resetCode cu trong session
            else if ("/auth/forgot".equals(path)) {
                // author: HuyLQ
                // Doc du lieu bieu mau bang UTF-8 de xu ly dung ky tu nguoi dung nhap
                req.setCharacterEncoding("UTF-8");
                // Kiem tra CSRF token; neu khong khop voi session thi tra loi 403 va dung xu ly
                if (!checkRegisterCsrf(req, resp)) {
                    return;
                }
                // Xoa ma da xac minh cua lan truoc de bat dau mot yeu cau dat lai mat khau moi
                req.getSession().removeAttribute("resetCode");
                // Kiem tra gioi han yeu cau theo dia chi ket noi; vuot gioi han thi giu lai o nhap va bao loi
                if (!resetLimiter.allowRequest(req.getRemoteAddr())) {
                    req.setAttribute("error", "Too many reset requests. Please try again in 10 minutes.");
                    req.setAttribute("usernameOrEmail", req.getParameter("usernameOrEmail"));
                    req.getRequestDispatcher("/WEB-INF/views/auth/forgot.jsp").forward(req, resp);
                    return;
                }
                // Goi Service kiem tra tai khoan, tao ma va gui email; xu ly xong thi mo trang nhap ma
                try {
                    service.forgotPassword(req.getParameter("usernameOrEmail"));
                    // Luu username/email vao session de dien lai khi nguoi dung yeu cau ma khac
                    req.getSession().setAttribute("resetIdentifier", req.getParameter("usernameOrEmail"));
                    req.setAttribute("notice", RESET_NOTICE);
                    req.getRequestDispatcher("/WEB-INF/views/auth/verify-code.jsp").forward(req, resp);
                } catch (IllegalArgumentException e) {
                    // Bat loi du lieu dau vao hoac tai khoan khong ton tai; hien thi loi do duoi o nhap
                    req.setAttribute("fieldError", e.getMessage());
                    req.setAttribute("usernameOrEmail", req.getParameter("usernameOrEmail"));
                    req.getRequestDispatcher("/WEB-INF/views/auth/forgot.jsp").forward(req, resp);
                } catch (Exception e) {
                    // Bat loi he thong nhu ket noi database hoac gui email; ghi log va tra thong bao chung
                    getServletContext().log("Password reset email could not be sent", e);
                    req.setAttribute("error", "Password reset is temporarily unavailable. Please try again later.");
                    req.setAttribute("usernameOrEmail", req.getParameter("usernameOrEmail"));
                    req.getRequestDispatcher("/WEB-INF/views/auth/forgot.jsp").forward(req, resp);
                }
            }
            // Luong POST /auth/verify-reset
            else if ("/auth/verify-reset".equals(path)) {
                // author: HuyLQ
                // Kiem tra CSRF; chi tiep tuc khi form nhap ma thuoc session hien tai
                if (!checkRegisterCsrf(req, resp)) {
                    return;
                }
                // Chan thu ma qua nhieu lan theo dia chi ket noi de han che doan ma
                if (!resetLimiter.allowCodeAttempt(req.getRemoteAddr())) {
                    req.getSession().removeAttribute("resetCode");
                    req.setAttribute("error", "Too many code attempts. Please try again in 10 minutes.");
                    req.getRequestDispatcher("/WEB-INF/views/auth/verify-code.jsp").forward(req, resp);
                    return;
                }
                // Lay ma tu form; Service kiem tra dinh dang, gia tri bam, thoi han va trang thai da dung
                boolean ok = service.verifyResetCode(req.getParameter("code"));
                if (ok) {
                    // Ma hop le: luu vao session, chua doi mat khau; mo trang dat mat khau moi bang GET
                    req.getSession().setAttribute("resetCode", req.getParameter("code"));
                    resp.sendRedirect(req.getContextPath() + "/auth/reset");
                } else {
                    // Ma khong hop le: xoa ma da xac minh cu va giu nguoi dung o form nhap ma
                    req.getSession().removeAttribute("resetCode");
                    req.setAttribute("error", "Invalid or expired reset code.");
                    req.getRequestDispatcher("/WEB-INF/views/auth/verify-code.jsp").forward(req, resp);
                }
            }
            // Luong POST /auth/reset
            else if ("/auth/reset".equals(path)) {
                // author: HuyLQ
                // Kiem tra CSRF va lay ma da xac minh tu session, khong lay ma tuy y tu form mat khau
                if (!checkRegisterCsrf(req, resp)) {
                    return;
                }
                HttpSession session = req.getSession(false);
                String code = null;
                if (session != null) {
                    code = (String) session.getAttribute("resetCode");
                }
                if (!service.verifyResetCode(code)) {
                    // Kiem tra lai vi ma co the het han hoac bi dung sau khi trang mat khau duoc mo
                    if (session != null) {
                        session.removeAttribute("resetCode");
                    }
                    req.setAttribute("error", "Invalid or expired reset code.");
                    req.getRequestDispatcher("/WEB-INF/views/auth/verify-code.jsp").forward(req, resp);
                    return;
                }
                // Service validate mat khau, bam BCrypt, cap nhat database va thu hoi cac phien dang nhap cu
                try {
                    service.resetPassword(code, req.getParameter("newPassword"), req.getParameter("confirmPassword"));
                    // Thanh cong: xoa du lieu reset khoi session va chuyen ve Login de dung mat khau moi
                    session.removeAttribute("resetCode");
                    session.removeAttribute("resetIdentifier");
                    resp.sendRedirect(req.getContextPath() + "/auth/login?reset=success");
                } catch (IllegalArgumentException e) {
                    // Mat khau khong hop le, khong trung hoac ma da mat hieu luc: hien thi loi de nguoi dung xu ly lai
                    req.setAttribute("error", e.getMessage());
                    req.getRequestDispatcher("/WEB-INF/views/auth/reset-password.jsp").forward(req, resp);
                }
            } else if ("/auth/change".equals(path)) {
                // author: HuyLQ
                req.setCharacterEncoding("UTF-8");
                if (!preparePasswordChange(req, resp)) {
                    return;
                }
                HttpSession changeSession = req.getSession(false);
                if (!AuthFormUtil.validCsrf(changeSession, req.getParameter("csrfToken"))) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Form has expired. Please refresh the page.");
                    return;
                }
                int uid = ((Number) changeSession.getAttribute("userId")).intValue();
                try {
                    service.changePassword(
                        uid,
                        req.getParameter("currentPassword"),
                        req.getParameter("newPassword"),
                        req.getParameter("confirmPassword")
                    );
                    changeSession.invalidate();
                    resp.sendRedirect(req.getContextPath() + "/auth/login?changed=success");
                } catch (com.example.ams.service.AccountValidationException e) {
                    // Chi tra thong bao, khong dua lai bat ky mat khau nao vao request/session/JSP
                    req.setAttribute(e.getField() + "Error", e.getMessage());
                    req.getRequestDispatcher("/WEB-INF/views/auth/change-password.jsp").forward(req, resp);
                } catch (Exception e) {
                    getServletContext().log("Could not change the current user's password", e);
                    req.setAttribute("error", "Unable to change password. Please try again later.");
                    req.getRequestDispatcher("/WEB-INF/views/auth/change-password.jsp").forward(req, resp);
                }
            } else if ("/auth/logout".equals(path)) {
                // author: HuyLQ
                // Chi ket thuc phien sau khi nguoi dung xac nhan bang bieu mau hop le
                if (!"yes".equals(req.getParameter("confirmLogout"))) {
                    resp.sendRedirect(req.getContextPath() + "/auth/logout");
                    return;
                }
                HttpSession logoutSession = req.getSession(false);
                if (!AuthFormUtil.validCsrf(logoutSession, req.getParameter("csrfToken"))) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Logout form expired. Reload the page.");
                    return;
                }
                String t = (String) logoutSession.getAttribute("sessionToken");
                service.logout(t);
                logoutSession.invalidate();
                resp.sendRedirect(req.getContextPath() + "/auth/login");
            } else {
                resp.sendError(404);
            }
        } catch (Exception e) {
            // Bat loi he thong chua xu ly o tung nhanh; chon thong bao va JSP theo URL hien tai
            if (
                "/auth/register".equals(path) ||
                "/auth/resend".equals(path) ||
                "/auth/verify".equals(path) ||
                "/auth/recover".equals(path)
            ) {
                // Loi database hoac dich vu dang ky/xac minh: hien thi thong bao tam thoi thay vi chi tiet ky thuat
                req.setAttribute("error", "Registration is temporarily unavailable. Please try again later.");
                if ("/auth/register".equals(path)) {
                    // author: HuyLQ
                    req.setAttribute("fullName", req.getParameter("fullName"));
                    req.setAttribute("username", req.getParameter("username"));
                    req.setAttribute("email", req.getParameter("email"));
                    showRegister(req, resp);
                } else if ("/auth/recover".equals(path)) {
                    // author: HuyLQ
                    req.getRequestDispatcher("/WEB-INF/views/auth/verify-recover.jsp").forward(req, resp);
                } else {
                    String page;
                    if ("/auth/resend".equals(path)) {
                        // author: HuyLQ
                        page = "/WEB-INF/views/auth/verify-pending.jsp";
                    } else {
                        page = "/WEB-INF/views/auth/verify-result.jsp";
                    }
                    req.getRequestDispatcher(page).forward(req, resp);
                }
            } else if ("/auth/login".equals(path)) {
                // author: HuyLQ
                // Loi he thong khi dang nhap: ghi chi tiet vao log may chu, tra thong bao chung cho nguoi dung
                getServletContext().log("Sign-in failed because the authentication service was unavailable", e);
                showLogin(
                    req,
                    resp,
                    req.getParameter("username"),
                    "Sign-in is temporarily unavailable. Please try again later."
                );
            } else if ("/auth/verify-reset".equals(path) || "/auth/reset".equals(path)) {
                // Loi he thong khi reset: chon form nhap ma hoac form mat khau de hien thi thong bao
                getServletContext().log("Password reset failed because the authentication service was unavailable", e);
                req.setAttribute("error", "Password reset is temporarily unavailable. Please try again later.");
                String page;
                if ("/auth/reset".equals(path)) {
                    // author: HuyLQ
                    page = "/WEB-INF/views/auth/reset-password.jsp";
                } else {
                    page = "/WEB-INF/views/auth/verify-code.jsp";
                }
                req.getRequestDispatcher(page).forward(req, resp);
            } else {
                req.setAttribute("error", e.getMessage());
                req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
            }
        }
    }

    /**
     * Hien thi thong bao khi chua the hoan tat Google Login
     *
     * Cac phan xu ly trong ham
     * - Dat header chong luu cache va ro ri URL
     * - Chuan bi CSRF, forward toi google-login.jsp; chua cap phien dang nhap
     */
    // author: HuyLQ
    private void showGoogleLogin(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException
    {
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("Referrer-Policy", "no-referrer");
        AuthFormUtil.csrf(req.getSession());
        // Trang loi khong tu cap phien; callback hop le di qua Service va completeLogin()
        req.getRequestDispatcher("/WEB-INF/views/auth/google-login.jsp").forward(req, resp);
    }

    /**
     * Bat dau luot dang nhap Google
     * Cac phan xu ly trong ham
     * - Thieu cau hinh thi hien thi huong dan, khong gay loi 500
     * - Tao state, nonce, PKCE verifier trong cung session roi chuyen sang Google
     */
    // author: HuyLQ
    private void startGoogleLogin(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException
    {
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("Referrer-Policy", "no-referrer");
        if (!googleOAuth.isConfigured()) {
            req.setAttribute("error", "Google Sign-In is not configured. Please contact the administrator.");
            showGoogleLogin(req, resp);
            return;
        }
        try {
            HttpSession session = req.getSession();
            String url;
            synchronized (session) {
                //Kiểm tra phản hồi Google thuộc đúng lượt đăng nhập đã bắt đầu trong session
                String state = GoogleLoginStateUtil.prepare(session);
                //Đối chiếu thông tin xác thực Google với lượt đăng nhập này
                String nonce = (String) session.getAttribute("googleLoginNonce");
                //Dùng khi server đổi mã Google để chứng minh đang hoàn tất đúng yêu cầu ban đầu
                String verifier = (String) session.getAttribute("googleLoginVerifier");
                url = googleOAuth.getAuthUrl(state, nonce, verifier);
            }
            resp.sendRedirect(url);
        } catch (Exception e) {
            req.setAttribute("error", "Google Sign-In is temporarily unavailable. Please try again later.");
            showGoogleLogin(req, resp);
        }
    }

    /**
     * Hoan tat callback sau khi Google tra ve
     * Cac phan xu ly trong ham
     * - Kiem tra state mot lan, han luot dang nhap, loi tu choi va code
     * - Doi code phia server, xac minh ID token va lien ket tai khoan trong Service
     * - Dung cung completeLogin() voi dang nhap mat khau de giu nguyen trang thai va quyen
     * - Khong dua token, secret hoac loi ky thuat len giao dien
     */
    // author: HuyLQ
    private void handleGoogleCallback(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException
    {
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("Referrer-Policy", "no-referrer");
        GoogleLoginStateUtil.PendingLogin pending = GoogleLoginStateUtil.consumeContext(
            req.getSession(false),
            req.getParameter("state")
        );
        if (pending == null) {
            req.setAttribute("error", "Google connection expired or is invalid. Please try again.");
        } else if (req.getParameter("error") != null) {
            req.setAttribute("error", "Google sign-in was cancelled or declined. You can try again.");
        } else if (req.getParameter("code") == null || req.getParameter("code").isBlank()) {
            req.setAttribute("error", "Google did not return an authorization code. Please try again.");
        } else {
            String googleStage = "verify_google_identity";
            try {
                GoogleAccountDTO profile = googleOAuth.authenticate(
                    req.getParameter("code"),
                    pending.verifier(),
                    pending.nonce()
                );
                googleStage = "resolve_account";
                AuthService.LoginResult result = service.loginWithGoogle(profile);
                googleStage = "create_session";
                completeLogin(req, resp, result, "");
                return;
            } catch (IllegalArgumentException e) {
                // Khong ghi noi dung exception tuy y vi co the chua du lieu nhay cam
                String reason = "invalid_input_or_account_link";
                if (e instanceof GoogleOAuthUtil.IdentityValidationException) {
                    reason = ((GoogleOAuthUtil.IdentityValidationException) e).getReason();
                }
                if (getServletContext() != null) {
                    getServletContext().log("Google sign-in rejected: stage=" + googleStage + ", reason=" + reason);
                }
                req.setAttribute("error", "Google sign-in could not be completed. Check your account or try again.");
            } catch (Exception e) {
                if (e instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                }
                // Chi ghi loai loi, khong ghi token, secret hoac code Google
                if (getServletContext() != null) {
                    getServletContext().log("Google sign-in failed: " + e.getClass().getSimpleName());
                }
                req.setAttribute("error", "Google Sign-In is temporarily unavailable. Please try again later.");
            }
        }
        showGoogleLogin(req, resp);
    }

    /**
     * Hoan tat dang nhap bang mat khau hoac Google theo cung quy tac
     * Cac phan xu ly trong ham
     * - PENDING: tao phien cho xac minh; LOCKED/INACTIVE: hien thi loi
     * - ACTIVE: don du lieu cu, doi ID session va luu token cung user an toan
     * - Ghi lich su dang nhap, chuyen den trang theo vai tro da luu trong database
     */
    // author: HuyLQ
    private void completeLogin(
        HttpServletRequest req,
        HttpServletResponse resp,
        AuthService.LoginResult result,
        String username
    ) throws ServletException, IOException {
        // Chon huong xu ly theo trang thai lay tu database qua Service, khong tin trang thai do trinh duyet gui
        AuthService.LoginStatus loginStatus = result.status();
        if (loginStatus == AuthService.LoginStatus.PENDING) {
            // Chua xac minh email: xoa phien dang nhap cu, luu phien cho va mo Verify Email
            clearAuthenticated(req.getSession());
            int userId = result.user().getId();
            String email = result.user().getEmail();
            AuthService.RegistrationResult pendingResult = new AuthService.RegistrationResult(userId, email, false);
            setPending(req, pendingResult);
            resp.sendRedirect(req.getContextPath() + "/auth/pending");
        }
        // Tai khoan bi khoa: giu o Login va yeu cau lien he quan tri vien
        else if (loginStatus == AuthService.LoginStatus.LOCKED) {
            String errorMessage = "Your account is locked. Please contact the administrator.";
            showLogin(req, resp, username, errorMessage);
        }
        // Tai khoan khong hoat dong: khong luu phien dang nhap, chi hien thong bao
        else if (loginStatus == AuthService.LoginStatus.INACTIVE) {
            String errorMessage = "Your account is inactive. Please contact the administrator.";
            showLogin(req, resp, username, errorMessage);
        } else if (loginStatus == AuthService.LoginStatus.ACTIVE) {
            // Dang nhap hop le: don phien cu va cac du lieu xac minh/CAPTCHA/reset con sot
            HttpSession session = req.getSession();
            clearAuthenticated(session);
            clearPending(session);
            session.removeAttribute("captcha");
            session.removeAttribute("captchaExpires");
            session.removeAttribute("resetCode");
            // Doi ID session sau dang nhap de tranh dung lai ID phien truoc khi xac thuc
            req.changeSessionId();
            // Dat thoi gian khong hoat dong toi da theo cau hinh; mac dinh 30 phut, doi sang giay
            int timeoutMinutes = com.example.ams.util.AppConfig.getInt("app.session.timeout.minutes", 30);
            if (timeoutMinutes < 1) {
                timeoutMinutes = 1;
            }
            int timeoutSeconds = timeoutMinutes * 60;
            session.setMaxInactiveInterval(timeoutSeconds);
            // Luu token va thong tin nguoi dung vao phien da dang nhap
            session.setAttribute("sessionToken", result.session().token());
            session.setAttribute("user", result.user());
            session.setAttribute("userId", result.user().getId());
            session.setAttribute("userRole", result.user().getRole());
            // Ghi hoat dong dang nhap thanh cong theo thay doi moi tu GitHub
            recordLoginActivity(result.user().getId());
            // Chon trang dich theo phan quyen cua tai khoan
            // Chon trang dich sau dang nhap dua tren vai tro cua tai khoan
            String role = result.user().getRole();
            String landingPage;
            if ("ADMIN".equalsIgnoreCase(role)) {
                landingPage = "/admin/dashboard";
            } else if ("TEACHER".equalsIgnoreCase(role)) {
                landingPage = "/dashboard";
            } else if ("STUDENT".equalsIgnoreCase(role)) {
                landingPage = "/dashboard";
            } else if ("EXPERT".equalsIgnoreCase(role)) {
                landingPage = "/classes";
            } else {
                landingPage = "/auth/login";
            }
            // author: HuyLQ
            //HuyLQ them. Khong sua
            // Expert dang nhap thanh cong se mo dashboard moi, cac vai tro khac giu luong hien co
            if ("EXPERT".equalsIgnoreCase(role)) {
                landingPage = "/expert/dashboard";
            }
            //Het phan HuyLQ
            resp.sendRedirect(req.getContextPath() + landingPage);
        }
    }

    /**
     * Ghi lich su dang nhap thanh cong
     * Cac phan xu ly trong ham
     * - Tao AuditLog chua tai khoan, hanh dong va doi tuong lien quan
     * - Goi AuditLogDAO luu; ghi log neu SQL loi
     */
    private void recordLoginActivity(int userId) {
        try {
            AuditLog log = new AuditLog();
            log.setUserId(userId);
            log.setAction("User signed in");
            log.setTargetEntity("USER");
            log.setTargetId(userId);
            log.setDetail("Successful sign-in.");
            auditLogDAO.save(log);
        } catch (java.sql.SQLException e) {
            getServletContext().log("Could not record sign-in activity", e);
        }
    }

    /**
     * Chuan bi bao ve cho bieu mau xac thuc
     *
     * Cac phan xu ly trong ham
     * - Dat Cache-Control va Referrer-Policy
     * - Lay hoac tao CSRF token trong session
     */
    // author: HuyLQ
    private void prepareRegister(HttpServletRequest req, HttpServletResponse resp) {
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("Referrer-Policy", "no-referrer");
        // Bao dam phien co ma CSRF truoc khi hien thi bieu mau
        AuthFormUtil.csrf(req.getSession());
    }

    /**
     * Kiem tra phien, tao CSRF va chuan bi duong quay lai cho trang doi mat khau
     * account-menu.jsp / profile.jsp --> GET/POST /auth/change --> change-password.jsp.
     */
    // author: HuyLQ
    private boolean preparePasswordChange(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("Referrer-Policy", "no-referrer");
        HttpSession session = req.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Number userId) || userId.intValue() <= 0) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return false;
        }
        req.setAttribute("csrfToken", AuthFormUtil.csrf(session));
        if ("EXPERT".equals(session.getAttribute("userRole"))) {
            req.setAttribute("dashboardPath", "/expert/dashboard");
        } else {
            req.setAttribute("dashboardPath", "/dashboard");
        }
        return true;
    }

    /**
     * Hien thi bieu mau dang ky voi CAPTCHA moi
     *
     * Cac phan xu ly trong ham
     * - Tao CAPTCHA, gan vao request
     * - Forward toi register.jsp
     */
    // author: HuyLQ
    private void showRegister(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Gan CAPTCHA cua phien vao du lieu hien thi
        req.setAttribute("captcha", AuthFormUtil.newCaptcha(req.getSession()));
        req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
    }

    /**
     * Kiem tra CSRF cua bieu mau xac thuc
     *
     * Cac phan xu ly trong ham
     * - Doc token tu request va doi chieu session bang AuthFormUtil
     * - Hop le tra true; sai tra HTTP 403 va false
     */
    // author: HuyLQ
    private boolean checkRegisterCsrf(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // So sanh ma gui len voi ma da luu trong phien
        if (AuthFormUtil.validCsrf(req.getSession(false), req.getParameter("csrfToken"))) {
            return true;
        }
        resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Registration form expired. Reload the page.");
        return false;
    }

    /**
     * Lay ID tai khoan trong phien cho xac minh
     *
     * Cac phan xu ly trong ham
     * - Kiem tra session va thoi han pendingExpires
     * - Tra null neu thieu/het han; con han tra pendingUserId
     */
    // author: HuyLQ
    private Integer pendingId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Long expires = (Long) session.getAttribute("pendingExpires");
        if (expires == null) {
            return null;
        }
        if (expires <= System.currentTimeMillis()) {
            return null;
        }
        Integer userId = (Integer) session.getAttribute("pendingUserId");
        return userId;
    }

    /**
     * Luu trang thai gui email xac minh
     *
     * Cac phan xu ly trong ham
     * - Dat resendAfter bang thoi diem hien tai cong 60 giay
     * - Chon thong bao theo ket qua gui thu va luu vao session
     */
    // author: HuyLQ
    private void setDelivery(HttpServletRequest req, boolean sent) {
        req.getSession().setAttribute("resendAfter", System.currentTimeMillis() + 60_000L);
        String message;
        if (sent) {
            message = "Verification email sent. Check your inbox and spam folder.";
        } else {
            message =
                "Your account was saved, but the code could not be emailed. Try Resend after 60 seconds. You do not need to register again.";
        }
        req.getSession().setAttribute("deliveryMessage", message);
    }

    /**
     * Luu phien cho xac minh email
     *
     * Cac phan xu ly trong ham
     * - Ghi ID va email tu ket qua Service
     * - Dat thoi han phien cho 30 phut
     */
    // author: HuyLQ
    private void setPending(HttpServletRequest req, AuthService.RegistrationResult result) {
        req.getSession().setAttribute("pendingUserId", result.userId());
        req.getSession().setAttribute("pendingEmail", result.email());
        req.getSession().setAttribute("pendingExpires", System.currentTimeMillis() + 1_800_000L);
    }

    /**
     * Don thong tin cho xac minh khoi session
     *
     * Cac phan xu ly trong ham
     * - Xoa ID, email va thoi han phien cho
     * - Xoa thoi diem Resend va thong bao gui thu
     */
    // author: HuyLQ
    private void clearPending(HttpSession session) {
        session.removeAttribute("pendingUserId");
        session.removeAttribute("pendingEmail");
        session.removeAttribute("pendingExpires");
        session.removeAttribute("resendAfter");
        session.removeAttribute("deliveryMessage");
    }

    /**
     * Che mot phan email truoc khi hien thi
     *
     * Cac phan xu ly trong ham
     * - Email thieu hoac khong co @ thi tra loi nhac chung
     * - Giu toi da hai ky tu dau va phan ten mien, them dau ***.
     */
    // author: HuyLQ
    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "your email address";
        }
        int at = email.indexOf('@');
        return email.substring(0, Math.min(2, at)) + "***" + email.substring(at);
    }

    /**
     * Kiem tra CSRF cua form dang nhap hoac chuan bi Google
     *
     * Cac phan xu ly trong ham
     * - Doi chieu token gui len voi session
     * - Hop le tra true; sai gui HTTP 403 va tra false
     */
    // author: HuyLQ
    private boolean checkLoginCsrf(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (AuthFormUtil.validCsrf(req.getSession(false), req.getParameter("csrfToken"))) {
            return true;
        }
        resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Sign-in form expired. Reload the page.");
        return false;
    }

    /**
     * Hien thi lai dang nhap khi co loi
     *
     * Cac phan xu ly trong ham
     * - Dat header khong cache
     * - Gan username va error vao request roi forward toi login.jsp
     */
    // author: HuyLQ
    private void showLogin(HttpServletRequest req, HttpServletResponse resp, String username, String error)
        throws ServletException, IOException
    {
        resp.setHeader("Cache-Control", "no-store");
        req.setAttribute("username", username);
        req.setAttribute("error", error);
        req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
    }

    /**
     * Thu hoi trang thai dang nhap hien tai
     *
     * Cac phan xu ly trong ham
     * - Neu co token cu thi goi Service dang xuat
     * - Xoa token, doi tuong user, userId va userRole trong session
     */
    // author: HuyLQ
    private void clearAuthenticated(HttpSession session) {
        String oldToken = (String) session.getAttribute("sessionToken");
        if (oldToken != null) {
            service.logout(oldToken);
        }
        session.removeAttribute("sessionToken");
        session.removeAttribute("user");
        session.removeAttribute("userId");
        session.removeAttribute("userRole");
    }
}
