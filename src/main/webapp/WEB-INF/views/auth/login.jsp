<%--
  Hien thi bieu mau dang nhap vao AMS

  Trang nhan ten dang nhap, mat khau va hien thi thong bao cung lien ket khoi phuc, dang ky
--%>
<%--
// Hien thi du lieu tu Controller: username, csrfToken, notice va error
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="en">
    <head>
        <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">

        <title>Sign In | AMS</title>

        <!-- CSS mới từ master -->
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/register.css?v=20261005-1">

        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/login.css?v=20261005-1">

        <!-- JavaScript xử lý Login -->
        <script defer
            src="${pageContext.request.contextPath}/static/js/login.js">
    </script>
    </head>

    <body>

        <%@ include file="/WEB-INF/views/common/header.jspf" %>

        <main class="card login-card">
            <div class="signup-brand">
                <span class="signup-brand-icon" aria-hidden="true">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                        stroke-linejoin="round">
                        <path
                            d="M12 5.5c-2.3-1.4-4.8-1.5-8-1v13c3.2-.5 5.7-.4 8 1 2.3-1.4 4.8-1.5 8-1v-13c-3.2-.5-5.7-.4-8 1Z" />
                        <path d="M12 5.5v13" />
                    </svg>
                </span>
                <span class="signup-brand-text"><strong>AMS</strong><small>Assignment Management System</small></span>
            </div>

            <%--
    // Lien ket Sign Up tren thanh chon mo bieu mau dang ky bang yeu cau GET
    --%>
            <div class="tabs signup-tabs">
                <span class="active">Sign In</span>

                <a href="${pageContext.request.contextPath}/auth/register">
                    Sign Up
                </a>
            </div>

            <div class="content login-content">

                <!-- Thông báo -->
                <c:if test="${not empty notice}">
                    <p class="alert" role="status">
                        <c:out value="${notice}"/>
                    </p>
                </c:if>

                <!-- Lỗi đăng nhập -->
                <c:if test="${not empty error}">
                    <p class="alert error" role="alert">
                        <c:out value="${error}"/>
                    </p>
                </c:if>

                <%-- Chỉ gửi username, password và CSRF token do server cấp. --%>
                <%--
        // Gui gia tri cac input theo thuoc tinh name bang HTTP POST
        --%>
                <form method="post" action="${pageContext.request.contextPath}/auth/login">

                    <!-- CSRF token -->
                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">

                    <!-- Username -->
                    <label for="username">
                        Username
                    </label>

                    <input id="username" name="username" type="text" autocomplete="username" required
                        placeholder="Enter username" value="<c:out value='${username}'/>">

                    <!-- Password -->
                    <label for="password">
                        Password
                    </label>

                    <div class="password">

                        <input id="password" name="password" type="password" autocomplete="current-password"
                            placeholder="Enter password" required>

                        <button id="toggle-password" type="button" aria-controls="password" aria-label="Show password"
                            aria-pressed="false">
                            ◉
                        </button>

                    </div>

                    <!-- Login -->
                    <button class="primary" type="submit">
                        Sign In
                    </button>

                </form>

                <!-- Divider -->
                <div class="auth-divider">
                    <span>or</span>
                </div>

                <%--
        // Mo buoc dau cua chuc nang dang nhap Google
        --%>
                <form method="get" action="${pageContext.request.contextPath}/auth/google">
                    <button class="google-button" type="submit">

                        <span class="google-mark" aria-hidden="true">
                            G
                        </span>

                        Sign in with Google

                    </button>
                </form>

                <!-- Account links -->
                <nav class="login-links" aria-label="Account links">

                    <%--
            // Mo bieu mau quen mat khau bang yeu cau GET
            --%>
                    <a href="${pageContext.request.contextPath}/auth/forgot">
                        Forgot Password?
                    </a>

                    <%--
            // Mo bieu mau dang ky bang yeu cau GET
            --%>
                    <a href="${pageContext.request.contextPath}/auth/register">Sign Up</a>

                </nav>

            </div>

        </main>

    </body>
</html>
