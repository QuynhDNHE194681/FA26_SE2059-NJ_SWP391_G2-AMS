<%--
  Hien thi trang nhap ma xac minh email cua tai khoan vua dang ky

  Trang hien email da che, nhan ma sau chu so va cho gui lai ma sau thoi gian cho
--%>
<%--
// Hien thi du lieu tu Controller: maskedEmail, message, error, csrfToken va resendAfter
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Verify Email | AMS</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/register.css?v=20261005-1">
        <script defer src="${pageContext.request.contextPath}/static/js/register.js"></script>
    </head>
    <body>
        <%@ include file="/WEB-INF/views/common/header.jspf" %>
        <main class="card verify-card">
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
            <div class="tabs signup-tabs">
                <a href="${pageContext.request.contextPath}/auth/login">Sign In</a>
                <a href="${pageContext.request.contextPath}/auth/register">Sign Up</a>
            </div>
            <div class="content verify-content">
                <h1>Verify Email</h1>
                <p class="intro">Enter the 6-digit code sent to your Gmail address.</p>
                <c:if test="${not empty error}">
                    <p class="alert error" role="alert"><c:out value="${error}"/></p>
                </c:if>
                <c:choose>
                    <c:when test="${not empty message}">
                        <p class="alert verify-message" role="status"><c:out
                    value="${message}"/></p>
                    </c:when>
                    <c:when test="${empty error}">
                        <p class="alert verify-message" role="status">Verification code sent. Check
                            your inbox and spam folder.</p>
                    </c:when>
                </c:choose>
                <p class="verify-address">Code sent to <strong><c:out value="${maskedEmail}"/></strong></p>
                <%--
        // Gui gia tri cac input theo thuoc tinh name bang HTTP POST
        --%>
                <form method="post" action="${pageContext.request.contextPath}/auth/verify">
                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                    <label for="code">Six-digit verification code</label>
                    <input id="code" name="code" type="text" inputmode="numeric" autocomplete="one-time-code"
                        pattern="[0-9]{6}" minlength="6" maxlength="6" placeholder="000000" required>
                    <button class="primary verify-submit" type="submit">Verify</button>
                </form>
                <%--
        // Gui gia tri cac input theo thuoc tinh name bang HTTP POST
        --%>
                <form class="verify-resend-form" method="post" action="${pageContext.request.contextPath}/auth/resend">
                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                    <button id="resend" class="verify-resend" type="submit" data-until="<c:out value='${sessionScope.resendAfter}'/>">
                        Resend Code
                    </button>
                </form>
                <p class="verify-note">You can request a new code after 60 seconds. Only the latest code will work.</p>
                <a class="verify-back" href="${pageContext.request.contextPath}/auth/login">Back to Sign In</a>
            </div>
        </main>
    </body>
</html>
