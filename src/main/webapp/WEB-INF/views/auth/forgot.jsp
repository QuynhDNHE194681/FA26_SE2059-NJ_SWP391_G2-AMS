<%--
// Hien thi du lieu tu Controller: usernameOrEmail, csrfToken, fieldError va error
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Forgot Password | AMS</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/forgot.css">
        <script defer src="${pageContext.request.contextPath}/static/js/forgot.js"></script>
    </head>
    <body>
        <main class="forgot-card">
            <div class="forgot-brand">
                <span class="forgot-brand-icon" aria-hidden="true">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                        stroke-linejoin="round">
                        <path
                            d="M12 5.5c-2.3-1.4-4.8-1.5-8-1v13c3.2-.5 5.7-.4 8 1 2.3-1.4 4.8-1.5 8-1v-13c-3.2-.5-5.7-.4-8 1Z" />
                        <path d="M12 5.5v13" />
                    </svg>
                </span>
                <span class="forgot-brand-text"><strong>AMS</strong><small>Assignment Management System</small></span>
            </div>

            <h1>Forgot Password</h1>
            <p class="forgot-intro">Enter your registered username or Gmail address. We will send a reset code to your
                Gmail.</p>

            <c:if test="${not empty error}">
                <p class="forgot-error" role="alert"><c:out value="${error}"/></p>
            </c:if>

            <%--
    // Gui gia tri cac input theo thuoc tinh name bang HTTP POST
    --%>
            <%-- Chuan bi gia tri bang cac nhanh JSTL ro rang truoc khi dua vao o nhap --%>
            <c:set var="inputClass" value="" />
            <c:set var="errorDescriptionId" value="" />
            <c:if test="${not empty fieldError}">
                <c:set var="inputClass" value="has-error" />
                <c:set var="errorDescriptionId" value="usernameOrEmail-error" />
            </c:if>
            <c:set var="identifierValue" value="${param.usernameOrEmail}" />
            <c:if test="${not empty usernameOrEmail}">
                <c:set var="identifierValue" value="${usernameOrEmail}" />
            </c:if>
            <form id="forgot-form" method="post" action="${pageContext.request.contextPath}/auth/forgot">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                <label for="usernameOrEmail">Username or Gmail Address</label>
                <input id="usernameOrEmail" name="usernameOrEmail" type="text" autocomplete="username"
                    placeholder="Enter username or Gmail address" required class="${inputClass}"
                    aria-invalid="${not empty fieldError}" aria-describedby="${errorDescriptionId}"
                    value="<c:out value='${identifierValue}'/>">
                <c:if test="${not empty fieldError}">
                    <p id="usernameOrEmail-error" class="forgot-field-error" role="alert"><c:out value="${fieldError}"/></p>
                </c:if>
                <button id="forgot-submit" type="submit">Send Verification Code</button>
                <p id="forgot-status" class="forgot-status" role="status" aria-live="polite"></p>
            </form>

            <a class="forgot-back" href="${pageContext.request.contextPath}/auth/login">← Back to Sign In</a>
        </main>
    </body>
</html>
