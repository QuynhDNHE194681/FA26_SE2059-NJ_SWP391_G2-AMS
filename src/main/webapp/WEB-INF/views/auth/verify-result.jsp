<%--
// Hien thi loi xu ly xac minh khi Controller chuyen tiep den trang nay
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Verify Your Email | AMS</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/register.css?v=20261005-1">
        <script defer src="${pageContext.request.contextPath}/static/js/register.js"></script>
    </head>
    <body>
        <%@ include file="/WEB-INF/views/common/header.jspf" %>
        <main class="card">
            <div class="tabs"><a href="${pageContext.request.contextPath}/auth/login">Sign In</a><span
                    class="active">Sign Up</span></div>
            <div class="content">
                <p class="eyebrow">Email verification</p>
                <h1>Verify Your Email</h1>
                <c:if test="${not empty error}">
                    <p class="alert error" role="alert"><c:out value="${error}"/></p>
                </c:if>
                <c:choose>
                    <c:when test="${verified}">
                        <p class="alert" role="status">Email verified successfully. Please sign
                            in.</p>
                    </c:when>
                    <c:otherwise>
                        <p>Need a new code? Sign in with your pending account and request another
                            email.</p>
                    </c:otherwise>
                </c:choose>
                <div class="bottom-link"><a href="${pageContext.request.contextPath}/auth/login">Back to Sign In</a>
                </div>
            </div>
        </main>
    </body>
</html>
