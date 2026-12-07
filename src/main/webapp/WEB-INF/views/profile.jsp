<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%-- UserProfileController.java --> UserProfileDTO.java --> profile.jsp --> profile.js / POST /profile. --%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="accountPageTitle" value="Profile" scope="request" />
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Profile | AMS</title>
        <link rel="icon" type="image/svg+xml" href="${ctx}/static/images/favicon.svg">
        <link rel="stylesheet" href="${ctx}/static/css/app.css">
        <link rel="stylesheet" href="${ctx}/static/css/ams-sidebar.css">
        <link rel="stylesheet" href="${ctx}/static/css/expert-dashboard.css?v=sidebar-sync-20261108">
        <c:if test="${sessionScope.userRole == 'ADMIN'}">
            <link rel="stylesheet" href="${ctx}/static/css/admin-dashboard.css">
        </c:if>
        <link rel="stylesheet" href="${ctx}/static/css/account-pages.css?v=20261107-1">
        <script defer src="${ctx}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
        <script defer src="${ctx}/static/js/profile.js?v=20261107-1"></script>
    </head>
    <body class="account-page ${sessionScope.userRole == 'EXPERT' ? 'expert-page' : ''}">
        <%@ include file="/WEB-INF/views/common/account-icons.jspf" %>
        <div class="app-layout">
            <jsp:include page="/WEB-INF/views/common/account-sidebar.jsp" />
            <div class="app-main">
                <jsp:include page="/WEB-INF/views/common/account-header.jsp" />
                <main class="account-content">
                    <c:choose>
                        <c:when test="${not empty dashboardPath}">
                            <c:set var="returnPath" value="${dashboardPath}" />
                        </c:when>
                        <c:otherwise>
                            <c:set var="returnPath" value="/dashboard" />
                        </c:otherwise>
                    </c:choose>
                    <a class="account-back" href="${ctx}${returnPath}">
                        <svg class="account-icon" aria-hidden="true">
                            <use href="#account-arrow" />
                        </svg>
                        Back to Dashboard</a>
                    <div class="account-heading">
                        <h1>Profile</h1>
                        <p>View your account information and update your full name.</p>
                    </div>
                    <c:if test="${not empty notice}">
                        <div class="account-notice" id="profile-notice" role="status">
                            <svg class="account-icon" aria-hidden="true">
                                <use href="#account-check" />
                            </svg>
                            <c:out value="${notice}"/>
                        </div>
                    </c:if>
                    <c:if test="${not empty error}">
                        <div class="account-alert" role="alert"><c:out value="${error}"/></div>
                    </c:if>
                    <c:choose>
                        <c:when test="${not empty loadError}">
                            <div class="account-panel">
                                <p class="account-alert" role="alert"><c:out value="${loadError}"/></p><a class="account-button"
                                    href="${ctx}/profile">Reload Profile</a>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="account-profile-grid">
                                <aside class="account-panel account-identity">
                                    <div class="account-avatar"><c:out value="${profile.initials}"/></div>
                                    <div class="account-identity-text">
                                        <h2><c:out value="${profile.fullName}"/></h2>
                                        <p><c:out value="${profile.role}"/></p>
                                    </div>
                                    <div class="account-security-link"><a class="account-button"
                                            href="${ctx}/auth/change">
                                            <svg class="account-icon" aria-hidden="true">
                                                <use href="#account-key" />
                                            </svg>
                                            Change Password</a></div>
                                </aside>
                                <form class="account-panel" id="profile-form" method="post" action="${ctx}/profile"
                                    novalidate>
                                    <input type="hidden" name="action" value="update_profile">
                                    <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">
                                    <div class="account-panel-heading">
                                        <div>
                                            <h2>Account Information</h2>
                                            <p>Only full name can be edited.</p>
                                        </div>
                                        <a class="account-button" id="profile-edit" href="${ctx}/profile?edit=true"
                                            <c:if test="${editingProfile}">hidden</c:if>>
                                            <svg class="account-icon" aria-hidden="true">
                                                <use href="#account-pencil" />
                                            </svg>
                                            Edit</a>
                                    </div>
                                    <div class="account-form-grid">
                                        <div class="account-field account-field-full">
                                            <label for="profile-full-name">Full Name <span
                                                    class="account-required">*</span></label>
                                            <c:choose>
                                                <c:when test="${fullNameDraft ne null}">
                                                    <c:set var="displayName" value="${fullNameDraft}" />
                                                </c:when>
                                                <c:otherwise>
                                                    <c:set var="displayName" value="${profile.fullName}" />
                                                </c:otherwise>
                                            </c:choose>
                                            <input id="profile-full-name" name="fullName" value="<c:out value='${displayName}'/>"
                                                data-original-name="<c:out value='${profile.fullName}'/>" maxlength="100"
                                                autocomplete="name" aria-describedby="profile-full-name-error" <c:if
                                                test="${not editingProfile}">readonly</c:if>
                                            <c:if test="${not empty fullNameError}">aria-invalid="true"</c:if>>
                                            <p class="account-field-error" id="profile-full-name-error" role="alert">
                                                <c:out
                                            value="${fullNameError}"/></p>
                                        </div>
                                        <div class="account-field account-field-full"><label for="profile-email">Email
                                                <svg class="account-lock" aria-hidden="true">
                                                    <use href="#account-lock" />
                                                </svg>
                                            </label><input id="profile-email" type="email" value="<c:out value='${profile.email}'/>"
                                                readonly>
                                            <p class="account-field-note">Account email cannot be changed on this page.
                                            </p>
                                        </div>
                                        <div class="account-field"><label for="profile-username">Username
                                                <svg class="account-lock" aria-hidden="true">
                                                    <use href="#account-lock" />
                                                </svg>
                                            </label><input id="profile-username" value="<c:out value='${profile.username}'/>" readonly>
                                        </div>
                                        <div class="account-field"><label for="profile-role">Role
                                                <svg class="account-lock" aria-hidden="true">
                                                    <use href="#account-lock" />
                                                </svg>
                                            </label><input id="profile-role" value="<c:out value='${profile.role}'/>" readonly>
                                        </div>
                                    </div>
                                    <div class="account-metadata">
                                        <div><span>Joined Date</span>
                                            <time>
                                                <fmt:formatDate value="${profile.createdAt}" pattern="dd/MM/yyyy" />
                                            </time>
                                        </div>
                                        <div><span>Last Updated</span>
                                            <time>
                                                <fmt:formatDate value="${profile.updatedAt}"
                                                    pattern="HH:mm dd/MM/yyyy" />
                                            </time>
                                        </div>
                                    </div>
                                    <div class="account-actions" id="profile-actions" <c:if
                                        test="${not editingProfile}">hidden</c:if>><a class="account-button"
                                            id="profile-cancel" href="${ctx}/profile">Cancel</a>
                                        <button class="account-button account-button-primary" type="submit">
                                            <svg class="account-icon" aria-hidden="true">
                                                <use href="#account-save" />
                                            </svg>
                                            Save Changes
                                        </button>
                                    </div>
                                </form>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </main>
            </div>
        </div>
    </body>
</html>
