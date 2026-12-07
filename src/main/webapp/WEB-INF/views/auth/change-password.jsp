<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%-- AuthController.java --> change-password.jsp --> change-password.js --> POST /auth/change. --%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="accountPageTitle" value="Change Password" scope="request" />
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Change Password | AMS</title>
        <link rel="icon" type="image/svg+xml" href="${ctx}/static/images/favicon.svg">
        <link rel="stylesheet" href="${ctx}/static/css/app.css">
        <link rel="stylesheet" href="${ctx}/static/css/ams-sidebar.css">
        <link rel="stylesheet" href="${ctx}/static/css/expert-dashboard.css?v=sidebar-sync-20261108">
        <c:if test="${sessionScope.userRole == 'ADMIN'}">
            <link rel="stylesheet" href="${ctx}/static/css/admin-dashboard.css">
        </c:if>
        <link rel="stylesheet" href="${ctx}/static/css/account-pages.css?v=20261107-1">
        <script defer src="${ctx}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
        <script defer src="${ctx}/static/js/change-password.js?v=20261107-1"></script>
    </head>
    <body class="account-page ${sessionScope.userRole == 'EXPERT' ? 'expert-page' : ''}">
        <%@ include file="/WEB-INF/views/common/account-icons.jspf" %>
        <div class="app-layout">
            <jsp:include page="/WEB-INF/views/common/account-sidebar.jsp" />
            <div class="app-main">
                <jsp:include page="/WEB-INF/views/common/account-header.jsp" />
                <main class="account-content">
                    <a class="account-back" href="${ctx}/profile">
                        <svg class="account-icon" aria-hidden="true">
                            <use href="#account-arrow" />
                        </svg>
                        Back to Profile</a>
                    <div class="account-heading">
                        <h1>Change Password</h1>
                        <p>Update your password to keep your account secure.</p>
                    </div>
                    <c:if test="${not empty error}">
                        <div class="account-alert" role="alert"><c:out value="${error}"/></div>
                    </c:if>
                    <form class="account-panel" id="change-password-form" method="post" action="${ctx}/auth/change"
                        novalidate>
                        <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">
                        <div class="account-panel-heading">
                            <h2>Account Password</h2>
                        </div>
                        <div class="account-password-layout">
                            <div class="account-password-fields">
                                <div class="account-field">
                                    <label for="currentPassword">Current Password <span
                                            class="account-required">*</span></label>
                                    <div class="account-password-wrap"><input id="currentPassword"
                                            name="currentPassword" type="password" autocomplete="current-password"
                                            placeholder="Enter current password"
                                            aria-describedby="currentPassword-error" <c:if
                                            test="${not empty currentPasswordError}">aria-invalid="true"</c:if>>
                                        <button class="account-password-toggle" type="button"
                                            data-password-target="currentPassword"
                                            data-password-label="current password" aria-label="Show current password"
                                            aria-pressed="false" hidden>
                                            <svg class="account-icon account-eye-open" aria-hidden="true">
                                                <use href="#account-eye" />
                                            </svg>
                                            <svg class="account-icon account-eye-closed" aria-hidden="true">
                                                <use href="#account-eye-off" />
                                            </svg>
                                        </button>
                                    </div>
                                    <p class="account-field-error" id="currentPassword-error" role="alert">
                                        <c:out
                                    value="${currentPasswordError}"/></p>
                                    <a class="account-small-link" href="${ctx}/auth/forgot">Forgot current password?</a>
                                </div>
                                <div class="account-field">
                                    <label for="newPassword">New Password <span
                                            class="account-required">*</span></label>
                                    <div class="account-password-wrap"><input id="newPassword" name="newPassword"
                                            type="password" autocomplete="new-password" maxlength="32"
                                            placeholder="Enter new password"
                                            aria-describedby="newPassword-error newPassword-rule" <c:if
                                            test="${not empty newPasswordError}">aria-invalid="true"</c:if>>
                                        <button class="account-password-toggle" type="button"
                                            data-password-target="newPassword" data-password-label="new password"
                                            aria-label="Show new password" aria-pressed="false" hidden>
                                            <svg class="account-icon account-eye-open" aria-hidden="true">
                                                <use href="#account-eye" />
                                            </svg>
                                            <svg class="account-icon account-eye-closed" aria-hidden="true">
                                                <use href="#account-eye-off" />
                                            </svg>
                                        </button>
                                    </div>
                                    <p class="account-field-error" id="newPassword-error" role="alert">
                                        <c:out
                                    value="${newPasswordError}"/></p>
                                    <p class="account-field-note" id="newPassword-rule">8–32 characters, including
                                        uppercase,
                                        lowercase, and digits. Maximum 72 UTF-8 bytes.</p>
                                </div>
                                <div class="account-field">
                                    <label for="confirmPassword">Confirm New Password <span
                                            class="account-required">*</span></label>
                                    <div class="account-password-wrap"><input id="confirmPassword"
                                            name="confirmPassword" type="password" autocomplete="new-password"
                                            maxlength="32" placeholder="Re-enter new password"
                                            aria-describedby="confirmPassword-error" <c:if
                                            test="${not empty confirmPasswordError}">aria-invalid="true"</c:if>>
                                        <button class="account-password-toggle" type="button"
                                            data-password-target="confirmPassword"
                                            data-password-label="confirm new password"
                                            aria-label="Show confirm new password" aria-pressed="false" hidden>
                                            <svg class="account-icon account-eye-open" aria-hidden="true">
                                                <use href="#account-eye" />
                                            </svg>
                                            <svg class="account-icon account-eye-closed" aria-hidden="true">
                                                <use href="#account-eye-off" />
                                            </svg>
                                        </button>
                                    </div>
                                    <p class="account-field-error" id="confirmPassword-error" role="alert">
                                        <c:out
                                    value="${confirmPasswordError}"/></p>
                                </div>
                            </div>
                            <aside class="account-security-note">
                                <svg class="account-icon" aria-hidden="true">
                                    <use href="#account-shield" />
                                </svg>
                                <h3>Account Security</h3>
                                <ul>
                                    <li>Choose a password different from your current one.</li>
                                    <li>Do not share your password with anyone.</li>
                                    <li>You will need to sign in again after changing.</li>
                                </ul>
                            </aside>
                        </div>
                        <div class="account-actions"><a class="account-button" href="${ctx}/profile">Cancel</a>
                            <button class="account-button account-button-primary" type="submit">
                                <svg class="account-icon" aria-hidden="true">
                                    <use href="#account-key" />
                                </svg>
                                Change Password
                            </button>
                        </div>
                    </form>
                </main>
            </div>
        </div>
    </body>
</html>
