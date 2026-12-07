package com.example.ams.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.*;
import java.io.*;

@WebServlet("/error/access-denied")
/** Chuyển yêu cầu bị từ chối quyền truy cập tới trang lỗi 403. */
public class ErrorController extends HttpServlet {

    /** Đặt mã phản hồi 403 và hiển thị nội dung giải thích quyền truy cập. */
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setStatus(403);
        req.getRequestDispatcher("/WEB-INF/views/error403.jsp").forward(req, resp);
    }

    /**
     * Lỗi CSRF từ biểu mẫu POST vẫn phải hiển thị trang 403.
     * Tomcat giữ phương thức POST khi chuyển tới trang lỗi trong web.xml.
     * UserProfileController.java / AuthController.java --> error403.jsp.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        doGet(req, resp);
    }
}
