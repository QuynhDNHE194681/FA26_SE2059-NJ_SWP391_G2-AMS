/**
 * Kiem soat quyen truy cap cac duong dan bang phien dang nhap hien tai
 * <p>
 * Tổng quan: các hàm khởNi tạo nhận dịch vụ tra cứu; doFilter cho qua đường dẫn công khai,
 * kiem tra token va trang thai tai khoan, cap nhat phien roi kiem tra vai tro truy cap
 */
package com.example.ams.filter;

import com.example.ams.dao.UserDAO;
import com.example.ams.dto.SessionDTO;
import com.example.ams.dto.SessionUserDTO;
import com.example.ams.entity.User;
import com.example.ams.service.AuthService;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Set;

@WebFilter("/*")
public class AuthenticationFilter implements Filter {

    private final AuthService authService;
    private final UserDAO userDAO;

    // Khoi tao bo loc voi dich vu xac thuc va DAO mac dinh
    public AuthenticationFilter() {
        this(AuthService.INSTANCE, new UserDAO());
    }

    // Nhan dich vu va DAO tu ben ngoai de kiem thu viec tra cuu tai khoan, phien
    AuthenticationFilter(AuthService authService, UserDAO userDAO) {
        this.authService = authService;
        this.userDAO = userDAO;
    }

    private final Set<String> publicPaths = Set.of(
        "/auth/login",
        "/auth/register",
        "/auth/verify",
        "/auth/forgot",
        "/auth/verify-reset",
        "/auth/reset",
        "/auth/google",
        "/auth/google/callback",
        // Cho phep truy cap trang dang ky va xac minh truoc khi dang nhap
        "/index.jsp",
        "/auth/pending",
        "/auth/resend",
        "/auth/captcha",
        "/auth/recover"
    );

    // Kiem tra token, trang thai ACTIVE va vai tro truoc khi cho truy cap duong dan bao ve
    @Override

    /**
     * Kiem tra phien va quyen truy cap truoc khi request di toi Controller
     *
     * Cac phan xu ly trong ham
     * - Lay path; cho qua duong dan cong khai va tai nguyen tinh
     * - Doc sessionToken va tra cuu phien; thieu phien thi chuyen ve Login
     * - Doc lai tai khoan tu database; khong ACTIVE thi dang xuat va huy session
     * - Cap nhat du lieu user an toan trong request/session va gia han phien
     * - Kiem tra quyen ADMIN, TEACHER, EXPERT, STUDENT theo nhom duong dan
     * - Cho request di tiep bang chain.doFilter(); loi he thong thi nem ServletException
     */
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
        throws IOException, ServletException
    {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String requestURI = request.getRequestURI();
        String contextPath = request.getContextPath();
        String path = requestURI.substring(contextPath.length());

        // Bỏ qua kiểm tra đối với các đường dẫn public hoặc file tĩnh (CSS/JS/Images)
        if (path.equals("") || path.equals("/") || path.startsWith("/static/") || publicPaths.contains(path)) {
            chain.doFilter(req, res);
            return;
        }

        HttpSession session = request.getSession(false);
        String token = null;
        if (session != null) {
            token = (String) session.getAttribute("sessionToken");
        }
        SessionDTO loginSession = authService.getSession(token);

        if (loginSession == null) {
            response.sendRedirect(contextPath + "/auth/login");
            return;
        }

        try {
            // Doc lai trang thai va vai tro tu co so du lieu o moi yeu cau duoc bao ve
            User user = userDAO.findById(loginSession.userId());
            if (user == null || !"ACTIVE".equals(user.getStatus())) {
                authService.logout(token);
                if (session != null) {
                    session.invalidate();
                }
                response.sendRedirect(contextPath + "/auth/login");
                return;
            }

            // Ghi đầy đủ thông tin vào Session và Request Attribute để Controller nào cũng dùng được
            SessionUserDTO safeUser = new SessionUserDTO(user);
            session.setAttribute("user", safeUser);
            session.setAttribute("userId", user.getId());
            session.setAttribute("userRole", user.getRole());

            request.setAttribute("currentUser", safeUser);
            authService.refresh(token);
            request.setAttribute("currentSession", authService.getSession(token));

            String role = user.getRole();

            // Đường dẫn ADMIN: chỉ ADMIN
            if (path.startsWith("/admin/") && !"ADMIN".equalsIgnoreCase(role)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            // Quản lý lớp học (Class Management) thuộc về EXPERT, ADMIN không có quyền quản lý lớp
            if (path.startsWith("/expert/class/") && !"EXPERT".equalsIgnoreCase(role)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            // Đường dẫn EXPERT: chỉ EXPERT và ADMIN
            if (path.startsWith("/expert/") && !"EXPERT".equalsIgnoreCase(role) && !"ADMIN".equalsIgnoreCase(role)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            // Cho phép các role (Teacher, Expert, Student) xem danh sách lớp và chi tiết lớp
            boolean isSharedClassRead =
                path.equals("/classes") ||
                path.equals("/class/detail") ||
                path.equals("/teacher/classes") ||
                path.equals("/teacher/class/detail") ||
                path.equals("/expert/classes");

            if (
                (path.equals("/classes") || path.equals("/class/detail") || path.equals("/expert/classes")) &&
                "ADMIN".equalsIgnoreCase(role)
            ) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            // /evaluations cho phép TEACHER, ADMIN và EXPERT xem
            boolean isEvaluationPath = path.startsWith("/evaluations");

            // Đường dẫn TEACHER (quản lý sinh viên và nhóm trong lớp): TEACHER và EXPERT
            boolean isTeacherPath =
                (path.startsWith("/teacher/") && !isSharedClassRead) ||
                path.startsWith("/groups") ||
                path.startsWith("/students");
            if (isTeacherPath && !"TEACHER".equalsIgnoreCase(role) && !"EXPERT".equalsIgnoreCase(role)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            // /evaluations: chỉ TEACHER, ADMIN và EXPERT
            if (
                isEvaluationPath &&
                !"TEACHER".equalsIgnoreCase(role) &&
                !"ADMIN".equalsIgnoreCase(role) &&
                !"EXPERT".equalsIgnoreCase(role)
            ) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            // Task Manager và Assignment Scope chỉ dành cho STUDENT (và ADMIN)
            if (
                (path.equals("/tasks") ||
                    path.startsWith("/student/tasks") ||
                    path.equals("/scopes") ||
                    path.startsWith("/student/scopes")) &&
                !"STUDENT".equalsIgnoreCase(role) &&
                !"ADMIN".equalsIgnoreCase(role)
            ) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            // Đường dẫn STUDENT: chỉ STUDENT (và ADMIN)
            if (path.startsWith("/student/") && !"STUDENT".equalsIgnoreCase(role) && !"ADMIN".equalsIgnoreCase(role)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            // Cho phép đi tiếp tới Controller
            chain.doFilter(req, res);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
