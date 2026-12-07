<%--
// Hien thi du lieu tu Controller: error va csrfToken
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Reset Password | AMS</title>
        <link rel="stylesheet"
            href="${pageContext.request.contextPath}/static/css/forgot.css?v=20261029-password-toggle">
        <script defer src="${pageContext.request.contextPath}/static/js/reset-password.js?v=20261029-1"></script>
    </head>
    <body>
        <main class="forgot-card">
            <h1>Reset Password</h1>
            <p class="forgot-intro">Choose a password of 8–32 characters with uppercase and lowercase letters and a
                number.</p>
            <c:if test="${not empty error}">
                <p class="forgot-error" role="alert"><c:out value="${error}"/></p>
            </c:if>
            <%--
    // Gui gia tri cac input theo thuoc tinh name bang HTTP POST
    --%>
            <form method="post" action="${pageContext.request.contextPath}/auth/reset">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                <label for="newPassword">New password</label>
                <%-- Nut type="button" chi doi cach hien thi, khong gui bieu mau
        --%>
                <div class="reset-password-field">
                    <input id="newPassword" name="newPassword" type="password" autocomplete="new-password" required>
                    <button class="reset-password-toggle" type="button" data-password-target="newPassword"
                        aria-controls="newPassword" aria-label="Show new password" aria-pressed="false"
                        data-password-label="new password" hidden>Show
                    </button>
                </div>
                <label for="confirmPassword">Confirm new password</label>
                <div class="reset-password-field">
                    <input id="confirmPassword" name="confirmPassword" type="password" autocomplete="new-password"
                        required>
                    <button class="reset-password-toggle" type="button" data-password-target="confirmPassword"
                        aria-controls="confirmPassword" aria-label="Show confirmed password" aria-pressed="false"
                        data-password-label="confirmed password" hidden>Show
                    </button>
                </div>
                <button type="submit">Reset Password</button>
            </form>
            <a class="forgot-back" href="${pageContext.request.contextPath}/auth/login">Back to Sign In</a>
        </main>
    </body>
</html>
