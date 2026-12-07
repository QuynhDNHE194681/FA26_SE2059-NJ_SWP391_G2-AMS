<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%--
// Trang thong bao khi thieu cau hinh, callback khong hop le hoac nguoi dung huy Google Login
--%>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Google Sign-In | AMS</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/forgot.css">
    </head>
    <body>
        <main class="forgot-card">
            <h1>Sign in with Google</h1>
            <p class="forgot-intro">Use your Google account to sign in to AMS. An existing account with the same
                verified Gmail
                keeps its username, password and role.</p>
            <p>You can also return to Sign In and use your username and password.</p>
            <c:if test="${not empty error}">
                <p class="forgot-error" role="alert"><c:out value="${error}"/></p>
            </c:if>
            <c:if test="${not empty notice}">
                <p role="status"><c:out value="${notice}"/></p>
            </c:if>
            <%-- google-login.jsp --> AuthController.java.doPost() /auth/google --> GoogleLoginStateUtil.java --%>
            <form method="post" action="${pageContext.request.contextPath}/auth/google">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                <button type="submit">Try Google Sign-In again</button>
            </form>
            <a class="forgot-back" href="${pageContext.request.contextPath}/auth/login">Back to Sign In</a>
        </main>
    </body>
</html>
