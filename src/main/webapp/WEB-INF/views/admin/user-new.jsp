<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>New User - AMS</title>
    <link rel="stylesheet" href="${ctx}/static/css/admin-dashboard.css?v=sidebar-sync-20261021">
    <link rel="stylesheet" href="${ctx}/static/css/ams-sidebar.css?v=20261021">
    <link rel="stylesheet" href="${ctx}/static/css/admin-users.css">
    <link rel="stylesheet" href="${ctx}/static/css/admin-user-new.css?v=cols-20261030">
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
                    <a href="${ctx}/admin/dashboard">System Administration</a>
                    <span aria-hidden="true">›</span>
                    <a href="${ctx}/admin/users">Accounts</a>
                    <span aria-hidden="true">›</span>
                    <span>New User</span>
                </div>

                <div class="user-list-heading">
                    <div>
                        <h1>Create New Account</h1>
                        <p>Add an active account and assign its system role.</p>
                    </div>
                </div>

                <c:if test="${not empty error}">
                    <div class="user-alert error" role="alert"><c:out value="${error}" /></div>
                </c:if>

                <section class="new-user-panel">
                    <form method="post" action="${ctx}/admin/users/new" class="new-user-form" autocomplete="off">
                        <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">

                        <div class="new-user-grid">
                            <div class="new-user-column">
                                <div class="new-user-field">
                                    <label for="username">Username <span aria-hidden="true">*</span></label>
                                    <input id="username" name="username" type="text" minlength="3" maxlength="50" pattern="[A-Za-z0-9]{3,50}" autocomplete="off" required value="<c:out value='${username}'/>" placeholder="3-50 letters or numbers">
                                </div>
                                <div class="new-user-field">
                                    <label for="fullName">Full Name <span aria-hidden="true">*</span></label>
                                    <input id="fullName" name="fullName" type="text" maxlength="100" autocomplete="name" required value="<c:out value='${fullName}'/>" placeholder="Enter full name">
                                </div>
                                <div class="new-user-field">
                                    <label for="email">Email <span aria-hidden="true">*</span></label>
                                    <input id="email" name="email" type="email" maxlength="100" autocomplete="email" required value="<c:out value='${email}'/>" placeholder="name@example.com">
                                </div>
                            </div>
                            <div class="new-user-column">
                                <div class="new-user-field password-field">
                                    <label for="password">Password <span aria-hidden="true">*</span></label>
                                    <input id="password" name="password" type="password" minlength="8" maxlength="32" autocomplete="new-password" required placeholder="Set an initial password">
                                </div>
                                <div class="new-user-field">
                                    <label for="confirmPassword">Confirm Password <span aria-hidden="true">*</span></label>
                                    <input id="confirmPassword" name="confirmPassword" type="password" autocomplete="new-password" required placeholder="Re-enter the password">
                                </div>
                                <div class="new-user-field">
                                    <label for="role">Role <span aria-hidden="true">*</span></label>
                                    <select id="role" name="role" required>
                                        <option value="STUDENT" ${role == 'STUDENT' ? 'selected' : ''}>Student</option>
                                        <option value="TEACHER" ${role == 'TEACHER' ? 'selected' : ''}>Teacher</option>
                                        <option value="EXPERT" ${role == 'EXPERT' ? 'selected' : ''}>Expert</option>
                                        <option value="ADMIN" ${role == 'ADMIN' ? 'selected' : ''}>Admin</option>
                                    </select>
                                </div>
                                <div class="new-user-field">
                                    <label for="status">Status <span aria-hidden="true">*</span></label>
                                    <select id="status" name="status" required>
                                        <option value="ACTIVE" ${status == null || status == 'ACTIVE' ? 'selected' : ''}>Active</option>
                                        <option value="INACTIVE" ${status == 'INACTIVE' ? 'selected' : ''}>Inactive</option>
                                    </select>
                                </div>
                            </div>
                        </div>
                        <div class="new-user-notice">
                            Share the initial password securely with the user after the account is created.
                        </div>

                        <div class="new-user-actions">
                            <a class="new-user-cancel" href="${ctx}/admin/users">Cancel</a>
                            <button class="new-user-submit" type="submit">Create Account</button>
                        </div>
                    </form>
                </section>
            </section>
        </main>
    </div>
    <script defer src="${pageContext.request.contextPath}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
</body>
</html>
