package com.example.ams.controller;

import com.example.ams.dto.SessionUserDTO;
import com.example.ams.service.MyClassDetailService;
import com.example.ams.dto.MyClassDetailDTO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/student/class/detail")
public class StudentClassController extends HttpServlet {

    private final MyClassDetailService service = new MyClassDetailService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        SessionUserDTO user = session == null ? null : (SessionUserDTO) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/classes");
            return;
        }
        try {
            int classId = Integer.parseInt(idParam.trim());
            MyClassDetailDTO detail = service.load(classId, user.getId());
            if (!detail.accessible()) {
                session.setAttribute("flashError", detail.accessMessage());
                response.sendRedirect(request.getContextPath() + "/classes");
                return;
            }
            request.setAttribute("classItem", detail.classItem());
            request.setAttribute("assignments", detail.assignments());
            request.setAttribute("readOnlyClass", detail.readOnlyClass());
            moveFlash(request, session);
            request.getRequestDispatcher("/WEB-INF/views/student/my-class-detail.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid class ID.");
        } catch (Exception e) {
            log("Failed to load My Class Detail", e);
            request.setAttribute("error", "Failed to load class details.");
            request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
        }
    }

    private void moveFlash(HttpServletRequest request, HttpSession session) {
        for (String name : new String[] {"flashSuccess", "flashError"}) {
            Object flash = session.getAttribute(name);
            if (flash != null) {
                request.setAttribute(name, flash);
                session.removeAttribute(name);
            }
        }
    }
}
