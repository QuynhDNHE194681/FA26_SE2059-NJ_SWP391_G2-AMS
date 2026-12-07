<%--
// Hien thi du lieu tu Controller: username, error va csrfToken
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Continue Verification | AMS</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/register.css?v=recover-ui-20261108">
        <script defer src="${pageContext.request.contextPath}/static/js/register.js"></script>
    </head>
    <body>
        <%@ include file="/WEB-INF/views/common/header.jspf" %>

        <main class="card verify-card recover-card">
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
                <a class="active" href="${pageContext.request.contextPath}/auth/register">Sign Up</a>
            </div>

            <div class="content verify-content">
                <h1>Continue Verification</h1>
                <p class="intro">Enter your pending account details to continue email verification.</p>

                <c:if test="${not empty error}">
                    <p class="alert error" role="alert"><c:out value="${error}"/></p>
                </c:if>

                <%--
        // Gui gia tri cac input theo thuoc tinh name bang HTTP POST
        --%>
                <form class="recover-form" method="post" action="${pageContext.request.contextPath}/auth/recover">
                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">

                    <label for="username">Username</label>
                    <input id="username" name="username" autocomplete="username" required value="<c:out value='${username}'/>">

                    <label for="password">Password</label>
                    <div class="password">
                        <input id="password" name="password" type="password" autocomplete="current-password" required>
                        <button type="button" data-toggle="password" aria-label="Show password">◉</button>
                    </div>

                    <button class="primary verify-submit" type="submit">Continue</button>
                </form>

                <div class="recover-back">
                    <a class="verify-back" href="${pageContext.request.contextPath}/auth/login">Back to Sign In</a>
                </div>
            </div>
        </main>
    </body>
</html>
