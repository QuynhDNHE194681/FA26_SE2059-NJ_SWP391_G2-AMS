<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Accounts - AMS</title>
    <link rel="stylesheet" href="${ctx}/static/css/admin-dashboard.css?v=sidebar-sync-20261021">
    <link rel="stylesheet" href="${ctx}/static/css/ams-sidebar.css?v=20261021">
    <link rel="stylesheet" href="${ctx}/static/css/admin-users.css?v=20261022-account-action-buttons">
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
                <div class="breadcrumbs"><a href="${ctx}/admin/dashboard">System Administration</a><span aria-hidden="true">&rsaquo;</span><span>Accounts</span></div>
                <div class="user-list-heading">
                    <div>
                        <h1>Account Management</h1>
                        <p>Manage user accounts, roles, and access status.</p>
                    </div>
                    <a class="create-account-button" href="${ctx}/admin/users/new"><span aria-hidden="true">&plus;</span> Create Account</a>
                </div>

                <c:if test="${not empty loadError}">
                    <div class="user-alert error" role="alert"><c:out value="${loadError}" /></div>
                </c:if>
                <c:if test="${param.result == 'created'}">
                    <div class="user-alert success" role="status">Account created successfully.</div>
                </c:if>
                <c:if test="${param.result == 'updated'}">
                    <div class="user-alert success" role="status">Account status updated.</div>
                </c:if>
                <c:if test="${param.result == 'self'}">
                    <div class="user-alert error" role="alert">You cannot disable your own administrator account.</div>
                </c:if>
                <c:if test="${param.result == 'invalid'}">
                    <div class="user-alert error" role="alert">Invalid account status request.</div>
                </c:if>
                <c:if test="${param.result == 'error'}">
                    <div class="user-alert error" role="alert">Could not update account status. Please try again.</div>
                </c:if>
                <c:if test="${param.result == 'unchanged'}">
                    <div class="user-alert error" role="alert">The account status has changed or cannot be updated.</div>
                </c:if>

                <section class="user-list-panel" aria-label="Account list">
                    <form method="get" action="${ctx}/admin/users" class="user-filters">
                        <label class="search-control">
                            <span class="visually-hidden">Search by username, email, or name</span>
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" aria-hidden="true">
                                <circle cx="11" cy="11" r="7"/><path d="m20 20-4-4"/>
                            </svg>
                            <input type="search" name="q" value="<c:out value='${search}'/>" placeholder="Search by username, email, or name..." autocomplete="off">
                        </label>

                        <label class="filter-control">
                            <span>Role:</span>
                            <select name="role">
                                <option value="ALL" ${selectedRole == 'ALL' ? 'selected' : ''}>All</option>
                                <option value="ADMIN" ${selectedRole == 'ADMIN' ? 'selected' : ''}>Admin</option>
                                <option value="EXPERT" ${selectedRole == 'EXPERT' ? 'selected' : ''}>Expert</option>
                                <option value="TEACHER" ${selectedRole == 'TEACHER' ? 'selected' : ''}>Teacher</option>
                                <option value="STUDENT" ${selectedRole == 'STUDENT' ? 'selected' : ''}>Student</option>
                            </select>
                        </label>

                        <label class="filter-control">
                            <span>Status:</span>
                            <select name="status">
                                <option value="ALL" ${selectedStatus == 'ALL' ? 'selected' : ''}>All</option>
                                <option value="ACTIVE" ${selectedStatus == 'ACTIVE' ? 'selected' : ''}>Active</option>
                                <option value="INACTIVE" ${selectedStatus == 'INACTIVE' ? 'selected' : ''}>Disabled</option>
                                <option value="PENDING" ${selectedStatus == 'PENDING' ? 'selected' : ''}>Pending</option>
                                <option value="LOCKED" ${selectedStatus == 'LOCKED' ? 'selected' : ''}>Locked</option>
                            </select>
                        </label>
                        <button class="filter-submit" type="submit">Apply</button>
                    </form>

                    <div class="user-table-scroll">
                        <table class="user-table" id="adminUsersTable">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Username</th>
                                    <th>Email</th>
                                    <th>Role</th>
                                    <th>Status</th>
                                    <th>Created Date</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>

                            <tbody>
                                <c:choose>
                                    <c:when test="${not empty users}">
                                        <c:forEach var="account" items="${users}">
                                            <tr>
                                                <td class="account-id"><fmt:formatNumber value="${account.id}" pattern="000" /></td>
                                                <td class="username-cell"><c:out value="${account.username}" /></td>
                                                <td><c:out value="${account.email}" /></td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${account.role == 'ADMIN'}">Admin</c:when>
                                                        <c:when test="${account.role == 'EXPERT'}">Expert</c:when>
                                                        <c:when test="${account.role == 'TEACHER'}">Teacher</c:when>
                                                        <c:otherwise>Student</c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${account.status == 'ACTIVE'}"><span class="status-badge active">Active</span></c:when>
                                                        <c:when test="${account.status == 'INACTIVE'}"><span class="status-badge inactive">Disabled</span></c:when>
                                                        <c:when test="${account.status == 'PENDING'}"><span class="status-badge pending">Pending</span></c:when>
                                                        <c:otherwise><span class="status-badge locked">Locked</span></c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td class="date-cell">
                                                    <c:if test="${not empty account.createdAt}">
                                                        <fmt:formatDate value="${account.createdAt}" pattern="yyyy-MM-dd" />
                                                    </c:if>
                                                </td>
                                                <td>
                                                    <div class="account-actions">
                                                        <c:url var="viewAccountUrl" value="/admin/users/detail">
                                                            <c:param name="id" value="${account.id}" />
                                                        </c:url>
                                                        <a class="action-button view" href="${viewAccountUrl}">Detail</a>
                                                        <c:url var="editAccountUrl" value="/admin/users/edit">
                                                            <c:param name="id" value="${account.id}" />
                                                        </c:url>
                                                        <a class="action-button edit" href="${editAccountUrl}">Edit</a>
                                                    </div>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise>
                                        <tr><td colspan="7" class="empty-users">No accounts match your search.</td></tr>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>

                    <footer class="user-list-footer">
                        <span>
                            <c:choose>
                                <c:when test="${totalUsers > 0}">Showing ${firstResult}&ndash;${lastResult} of ${totalUsers} records</c:when>
                                <c:otherwise>0 records</c:otherwise>
                            </c:choose>
                        </span>

                        <nav class="pagination" aria-label="Account list pages">
                            <c:url var="previousPageUrl" value="/admin/users">
                                <c:param name="q" value="${search}" /><c:param name="role" value="${selectedRole}" />
                                <c:param name="status" value="${selectedStatus}" /><c:param name="page" value="${page - 1}" />
                            </c:url>
                            <a class="page-control ${page <= 1 ? 'disabled' : ''}" href="${page > 1 ? previousPageUrl : '#'}" aria-label="Previous page">&lsaquo;</a>
                            <c:forEach var="pageNumber" begin="1" end="${pageCount}">
                                <c:url var="numberedPageUrl" value="/admin/users">
                                    <c:param name="q" value="${search}" /><c:param name="role" value="${selectedRole}" />
                                    <c:param name="status" value="${selectedStatus}" /><c:param name="page" value="${pageNumber}" />
                                </c:url>
                                <a class="page-number ${pageNumber == page ? 'current' : ''}" href="${numberedPageUrl}" ${pageNumber == page ? 'aria-current="page"' : ''}>${pageNumber}</a>
                            </c:forEach>
                            <c:url var="nextPageUrl" value="/admin/users">
                                <c:param name="q" value="${search}" /><c:param name="role" value="${selectedRole}" />
                                <c:param name="status" value="${selectedStatus}" /><c:param name="page" value="${page + 1}" />
                            </c:url>
                            <a class="page-control ${page >= pageCount ? 'disabled' : ''}" href="${page < pageCount ? nextPageUrl : '#'}" aria-label="Next page">&rsaquo;</a>
                        </nav>

                    </footer>
                </section>
            </section>
        </main>
    </div>

    <script defer src="${pageContext.request.contextPath}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
</body>
</html>
