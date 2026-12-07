<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<header class="app-topbar expert-topbar">
    <div class="expert-breadcrumb">
        <c:choose>
            <c:when test="${sessionScope.userRole == 'EXPERT'}">Expert Workspace</c:when>
            <c:otherwise>AMS</c:otherwise>
        </c:choose>
        <span>/</span><strong><c:out value="${accountPageTitle}"/></strong>
    </div>
    <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
</header>
