package com.example.ams.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(urlPatterns = {"", "/home", "/student"})
/** Điều hướng trang gốc, /home và /student tới trang tương ứng. */
public class HomeController extends HttpServlet {

    /** Hiển thị trang chủ của ứng dụng hoặc trang chào mừng sinh viên. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        if ("/student".equals(path)) {
            request.getRequestDispatcher("/WEB-INF/views/student.jsp").forward(request, response);
            return;
        }
        request.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(request, response);
    }
}
