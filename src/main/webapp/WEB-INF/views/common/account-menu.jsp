<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%--
Các header --> account-menu.jsp: mở menu tài khoản, chưa đăng xuất khi bấm biểu tượng.
account-menu.jsp --> UserProfileController.java /profile hoặc AuthController.java /auth/change, /auth/logout.
--%>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/account-menu.css?v=20261117-1">
<script defer src="${pageContext.request.contextPath}/static/js/account-menu.js?v=20261101-1"></script>
<details class="ams-account-menu">
    <summary class="ams-account-trigger" aria-label="Account menu" title="Account">
        <span class="ams-account-icon"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7"
                stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <circle cx="12" cy="12" r="10" />
                <circle cx="12" cy="9" r="3" />
                <path d="M6.5 19v-1a5.5 5.5 0 0 1 11 0v1" />
            </svg></span>
        <c:choose>
            <c:when test="${sessionScope.userRole == 'ADMIN'}"><span class="ams-account-role">Admin</span></c:when>
            <c:when test="${sessionScope.userRole == 'EXPERT'}"><span class="ams-account-role">Expert</span></c:when>
            <c:when test="${sessionScope.userRole == 'TEACHER'}"><span class="ams-account-role">Teacher</span></c:when>
            <c:when test="${sessionScope.userRole == 'STUDENT'}"><span class="ams-account-role">Student</span></c:when>
        </c:choose>
    </summary>
    <nav class="ams-account-options" aria-label="Account">
        <a href="${pageContext.request.contextPath}/profile">Profile</a>
        <a href="${pageContext.request.contextPath}/auth/change">Change Password</a>
        <a class="ams-account-signout" href="${pageContext.request.contextPath}/auth/logout">Log Out</a>
    </nav>
</details>
