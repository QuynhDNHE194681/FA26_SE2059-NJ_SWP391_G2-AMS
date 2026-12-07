package com.example.ams.controller;

import com.example.ams.dto.SessionUserDTO;
import com.example.ams.util.AuthFormUtil;
import jakarta.servlet.http.*;
import java.io.IOException;

// Dùng chung kiểm tra vai trò và dữ liệu header cho các trang Expert mới.
public abstract class AbstractExpertController extends HttpServlet {

    protected SessionUserDTO requireExpert(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws IOException {
        Object currentUser = request.getAttribute("currentUser");
        HttpSession session = request.getSession(false);
        if (!(currentUser instanceof SessionUserDTO) && session != null) {
            currentUser = session.getAttribute("user");
        }
        if (!(currentUser instanceof SessionUserDTO)) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return null;
        }
        SessionUserDTO expert = (SessionUserDTO) currentUser;
        if (!"EXPERT".equalsIgnoreCase(expert.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }
        return expert;
    }

    //SessionUserDTO.java --> headerexpert.jsp và lời chào trong expertdashboard.jsp
    protected void prepareExpertView(HttpServletRequest request, SessionUserDTO expert) {
        String name = expert.getFullName();
        if (name == null || name.isBlank()) {
            name = expert.getUsername();
        }
        if (name == null || name.isBlank()) {
            name = "Expert";
        }
        request.setAttribute("expertName", name);
        request.setAttribute("expertInitial", name.substring(0, 1).toUpperCase(java.util.Locale.ROOT));
        AuthFormUtil.csrf(request.getSession());
        request.setAttribute(
            "expertToday",
            java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        );
    }
}
