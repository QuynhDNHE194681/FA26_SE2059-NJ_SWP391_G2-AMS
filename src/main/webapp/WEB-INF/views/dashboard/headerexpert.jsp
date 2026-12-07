<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Header khu vực Expert dùng chung menu tài khoản với các vai trò khác. --%>
<header class="app-topbar expert-topbar">
    <div class="expert-breadcrumb">Expert Workspace <span>/</span> <strong>
            <c:choose>
                <c:when test="${expertActivePage == 'templates'}">Template library</c:when>
                <c:otherwise>Work overview</c:otherwise>
            </c:choose>
        </strong></div>
    <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
</header>
