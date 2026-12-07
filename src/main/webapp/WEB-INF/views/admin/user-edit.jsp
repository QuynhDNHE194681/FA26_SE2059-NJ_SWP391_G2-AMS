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
    <title>Edit Account - AMS</title>
    <link rel="stylesheet" href="${ctx}/static/css/admin-dashboard.css?v=sidebar-sync-20261021">
    <link rel="stylesheet" href="${ctx}/static/css/ams-sidebar.css?v=20261021">
    <link rel="stylesheet" href="${ctx}/static/css/admin-users.css">
    <link rel="stylesheet" href="${ctx}/static/css/admin-user-detail.css">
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
            <div class="breadcrumbs">
                <a href="${ctx}/admin/dashboard">System Administration</a><span aria-hidden="true">&rsaquo;</span>
                <a href="${ctx}/admin/users">Accounts</a><span aria-hidden="true">&rsaquo;</span>
                <span>Edit Account</span>
            </div>

            <div class="user-list-heading">
                <div>
                    <h1>Edit Account</h1>
                    <p>Edit this account's profile, role, and access status.</p>
                </div>
            </div>

            <c:if test="${not empty error}">
                <div class="user-alert error" role="alert"><c:out value="${error}" /></div>
            </c:if>
            <c:if test="${param.result == 'saved'}">
                <div class="user-alert success" role="status">Account details were updated. The password was changed if a new one was provided.</div>
            </c:if>
            <c:if test="${param.result == 'status'}">
                <div class="user-alert success" role="status">Account access status was updated.</div>
            </c:if>
            <c:if test="${param.result == 'self'}">
                <div class="user-alert error" role="alert">You cannot disable or lock your own administrator account.</div>
            </c:if>
            <c:if test="${param.result == 'unchanged'}">
                <div class="user-alert error" role="alert">The account status was not changed. Reload and try again.</div>
            </c:if>
            <c:if test="${param.result == 'invalid'}">
                <div class="user-alert error" role="alert">Invalid account action.</div>
            </c:if>
            <c:if test="${param.result == 'missing'}">
                <div class="user-alert error" role="alert">The account no longer exists.</div>
            </c:if>
            <c:if test="${param.result == 'error'}">
                <div class="user-alert error" role="alert">Could not update the account right now. Please try again.</div>
            </c:if>

            <div class="detail-layout">
                <section class="detail-panel">
                    <header class="detail-panel-heading">
                        <div>
                            <h2>Account profile</h2>
                            <p>Account ID <fmt:formatNumber value="${account.id}" pattern="000" /></p>
                        </div>
                        <span class="detail-status ${account.status == 'ACTIVE' ? 'is-active' : account.status == 'PENDING' ? 'is-pending' : 'is-disabled'}">
                            <c:out value="${account.status}" />
                        </span>
                    </header>

                    <form method="post" action="${ctx}/admin/users/edit" class="detail-form">
                        <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">
                        <input type="hidden" name="userId" value="${account.id}">
                        <input type="hidden" name="action" value="save">

                        <div class="detail-fields">
                            <label class="detail-field" for="fullName">
                                <span>Full name</span>
                                <input id="fullName" name="fullName" type="text" maxlength="100" required
                                       value="<c:out value='${formFullName != null ? formFullName : account.fullName}'/>">
                            </label>
                            <label class="detail-field" for="username">
                                <span>Username</span>
                                <input id="username" name="username" type="text" minlength="3" maxlength="50"
                                       pattern="[A-Za-z0-9]{3,50}" required
                                       value="<c:out value='${formUsername != null ? formUsername : account.username}'/>">
                                <small>3&ndash;50 English letters or numbers.</small>
                            </label>
                            <label class="detail-field" for="email">
                                <span>Email</span>
                                <input id="email" name="email" type="email" maxlength="100" required
                                       value="<c:out value='${formEmail != null ? formEmail : account.email}'/>">
                            </label>
                            <label class="detail-field" for="role">
                                <span>Role</span>
                                <select id="role" name="role" required>
                                    <option value="STUDENT" ${formRole == 'STUDENT' || (formRole == null && account.role == 'STUDENT') ? 'selected' : ''}>Student</option>
                                    <option value="TEACHER" ${formRole == 'TEACHER' || (formRole == null && account.role == 'TEACHER') ? 'selected' : ''}>Teacher</option>
                                    <option value="EXPERT" ${formRole == 'EXPERT' || (formRole == null && account.role == 'EXPERT') ? 'selected' : ''}>Expert</option>
                                    <option value="ADMIN" ${formRole == 'ADMIN' || (formRole == null && account.role == 'ADMIN') ? 'selected' : ''}>Admin</option>
                                </select>
                                <small>Role determines the pages and actions available to this account.</small>
                            </label>
                            <label class="detail-field" for="newPassword">
                                <span>New password <small>(optional)</small></span>
                                <input id="newPassword" name="newPassword" type="password" minlength="8" maxlength="32" autocomplete="new-password">
                                <small>Leave blank to keep the current password. Use 8–32 characters with uppercase, lowercase, and a number.</small>
                            </label>
                            <label class="detail-field" for="confirmPassword">
                                <span>Confirm new password</span>
                                <input id="confirmPassword" name="confirmPassword" type="password" minlength="8" maxlength="32" autocomplete="new-password">
                                <small>Required when setting a new password.</small>
                            </label>
                        </div>
                        <div class="detail-actions">
                            <a class="detail-button secondary" href="${ctx}/admin/users">Back to accounts</a>
                            <button class="detail-button primary" type="submit">Save changes</button>
                        </div>
                    </form>
                </section>

                <aside class="detail-panel access-panel">
                    <h2>Account access</h2>
                    <p>Disable an account to block sign-in. You can enable it again later; linked classes, assignments, and history are kept.</p>
                    <div class="account-access-actions">
                        <c:choose>
                            <c:when test="${account.status == 'ACTIVE'}">
                                <form method="post" action="${ctx}/admin/users/edit" onsubmit="return confirm('Disable this account? Its data will be retained.');">
                                    <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">
                                    <input type="hidden" name="userId" value="${account.id}">
                                    <input type="hidden" name="action" value="status">
                                    <input type="hidden" name="targetStatus" value="INACTIVE">
                                    <button class="detail-button danger" type="submit" ${sessionScope.userId == account.id ? 'disabled' : ''}>Disable account</button>
                                </form>
                            </c:when>
                            <c:when test="${account.status == 'INACTIVE'}">
                                <form method="post" action="${ctx}/admin/users/edit">
                                    <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">
                                    <input type="hidden" name="userId" value="${account.id}">
                                    <input type="hidden" name="action" value="status">
                                    <input type="hidden" name="targetStatus" value="ACTIVE">
                                    <button class="detail-button primary" type="submit">Enable account</button>
                                </form>
                            </c:when>
                            <c:otherwise>
                                <p class="account-status-note">This account status is managed by the registration or security flow.</p>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <dl class="detail-meta">
                        <dt>Created</dt>
                        <dd><c:if test="${not empty account.createdAt}"><fmt:formatDate value="${account.createdAt}" pattern="yyyy-MM-dd HH:mm" /></c:if></dd>
                    </dl>
                </aside>
            </div>
        </section>
    </main>
</div>
    <script defer src="${pageContext.request.contextPath}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
</body>
</html>
