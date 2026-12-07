<%--
// Hien thi du lieu tu Controller: notice, error va csrfToken
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Verify Reset Code | AMS</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/forgot.css">
    </head>
    <body>
        <main class="forgot-card">
            <h1>Verify Reset Code</h1>
            <p class="forgot-intro">Enter the six-digit code sent to your account email. It expires in 10 minutes.</p>
            <c:if test="${not empty notice}">
                <p class="forgot-status" role="status"><c:out value="${notice}"/></p>
            </c:if>
            <c:if test="${not empty error}">
                <p class="forgot-error" role="alert"><c:out value="${error}"/></p>
            </c:if>
            <%--
    // Gui gia tri cac input theo thuoc tinh name bang HTTP POST
    --%>
            <form method="post" action="${pageContext.request.contextPath}/auth/verify-reset">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                <label for="code">Reset code</label>
                <input id="code" name="code" type="text" inputmode="numeric" autocomplete="one-time-code"
                    pattern="[0-9]{6}" maxlength="6" required>
                <button type="submit">Verify Code</button>
            </form>
            <%--
    // Quay ve bieu mau de yeu cau ma dat lai moi
    --%>
            <a class="forgot-back" href="${pageContext.request.contextPath}/auth/forgot">Request another code after 60
                seconds</a>
        </main>
    </body>
</html>
