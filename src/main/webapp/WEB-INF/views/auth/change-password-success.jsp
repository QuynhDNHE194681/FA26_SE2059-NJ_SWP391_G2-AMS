<%@ page contentType="text/html;charset=UTF-8" %>
<%-- AuthController.java --> mật khẩu đã đổi, session cũ đã hủy --> GET /auth/login. --%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Password Changed Successfully | AMS</title>
        <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/account-pages.css?v=20261107-1">
    </head>
    <body class="account-success-page">
        <%@ include file="/WEB-INF/views/common/account-icons.jspf" %>
        <main class="account-panel account-success-panel">
            <div class="account-success-icon">
                <svg class="account-icon" aria-hidden="true">
                    <use href="#account-shield" />
                </svg>
            </div>
            <h1>Password Changed Successfully</h1>
            <p>Your password has been updated.<br>Please sign in again with your new password.</p><a
                class="account-button account-button-primary" href="${pageContext.request.contextPath}/auth/login">Sign
                In
                Again</a>
        </main>
    </body>
</html>
