<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Account Details - AMS</title>
    <link rel="stylesheet" href="${ctx}/static/css/admin-dashboard.css?v=sidebar-sync-20261021">
    <link rel="stylesheet" href="${ctx}/static/css/ams-sidebar.css?v=20261021">
    <link rel="stylesheet" href="${ctx}/static/css/admin-users.css">
    <link rel="stylesheet" href="${ctx}/static/css/admin-user-detail.css?v=account-detail-20261104">

</head>
<body>
<div class="admin-shell">
    <c:set var="adminActive" value="accounts" />
    <%@ include file="admin-sidebar.jsp" %>
    <main class="admin-main">
        <header class="admin-topbar">
            <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
        </header>
        <section class="user-list-content">
            <div class="breadcrumbs"><a href="${ctx}/admin/dashboard">System Administration</a><span aria-hidden="true">›</span><a href="${ctx}/admin/users">Accounts</a><span aria-hidden="true">›</span><span>Account Details</span></div>
            <div class="user-list-heading"><div><h1>Account Details</h1><p>View account information and access details.</p></div></div>
            <section class="account-detail-card" aria-label="Account details">
                <header class="account-detail-hero">
                    <div class="account-detail-avatar" aria-hidden="true"><c:out value="${empty account.fullName ? 'U' : fn:toUpperCase(fn:substring(account.fullName, 0, 1))}" /></div>
                    <div class="account-detail-identity">
                        <h2><c:out value="${account.fullName}" /></h2>
                        <p>@<c:out value="${account.username}" /></p>
                        <div class="account-detail-badges">
                            <span class="account-info-badge ${account.status == 'ACTIVE' ? 'active' : account.status == 'PENDING' ? 'pending' : 'inactive'}"><c:out value="${account.status}" /></span>
                            <span class="account-info-badge role"><c:out value="${account.role}" /></span>
                        </div>
                    </div>
                </header>
                <section class="account-detail-section" aria-labelledby="personal-info-title">
                    <div class="account-detail-section-heading">
                        <h3 id="personal-info-title">Personal Information</h3>
                        <a class="detail-button secondary account-detail-edit" href="${ctx}/admin/users/edit?id=${account.id}"><span aria-hidden="true">&#9998;</span> Edit</a>
                    </div>
                    <dl class="account-detail-grid">
                        <div><dt>User ID</dt><dd><fmt:formatNumber value="${account.id}" pattern="000" /></dd></div>
                        <div><dt>Username</dt><dd><c:out value="${account.username}" /></dd></div>
                        <div><dt>Full Name</dt><dd><c:out value="${account.fullName}" /></dd></div>
                        <div><dt>Email Address</dt><dd><c:out value="${account.email}" /></dd></div>
                    </dl>
                </section>
                <section class="account-detail-section" aria-labelledby="account-info-title">
                    <h3 id="account-info-title">Account Information</h3>
                    <dl class="account-detail-grid">
                        <div><dt>Role</dt><dd><c:out value="${account.role}" /></dd></div>
                        <div><dt>Status</dt><dd><span class="account-info-badge ${account.status == 'ACTIVE' ? 'active' : account.status == 'PENDING' ? 'pending' : 'inactive'}"><c:out value="${account.status}" /></span></dd></div>
                        <div><dt>Created Date</dt><dd><c:choose><c:when test="${not empty account.createdAt}"><fmt:formatDate value="${account.createdAt}" pattern="dd/MM/yyyy" /></c:when><c:otherwise>&mdash;</c:otherwise></c:choose></dd></div>
                        <div><dt>Updated Date</dt><dd><c:choose><c:when test="${not empty account.updatedAt}"><fmt:formatDate value="${account.updatedAt}" pattern="dd/MM/yyyy" /></c:when><c:otherwise>&mdash;</c:otherwise></c:choose></dd></div>
                    </dl>
                </section>
                <div class="account-detail-footer"><a class="detail-button secondary" href="${ctx}/admin/users">Back to accounts</a></div>
            </section>
        </section>
    </main>
</div>
<script defer src="${ctx}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
</body>
</html>
