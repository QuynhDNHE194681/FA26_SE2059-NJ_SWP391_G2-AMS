<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>General Settings - AMS</title>
    <link rel="stylesheet" href="${ctx}/static/css/admin-dashboard.css?v=sidebar-sync-20261021">
    <link rel="stylesheet" href="${ctx}/static/css/ams-sidebar.css?v=20261021">
    <link rel="stylesheet" href="${ctx}/static/css/admin-settings.css">
    <link rel="stylesheet" href="${ctx}/static/css/general-settings.css?v=20261108-light-2">
</head>
<body>
<div class="admin-shell">
    <c:set var="adminActive" value="general" />
    <%@ include file="admin-sidebar.jsp" %>
    <main class="admin-main">
        <header class="admin-topbar">
            <%-- Dùng menu tài khoản chung như các trang Settings còn lại. --%>
            <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
        </header>
        <div class="settings-content">
            <div class="settings-heading"><div><p class="settings-eyebrow">System settings</p><h1>General configuration</h1><p>Configure upload limits, login protection, session timeout, and email notifications.</p></div></div>
            <nav class="settings-tabs" aria-label="Settings and master data">
                <a href="${ctx}/admin/settings/semesters">Semester</a>
                <a href="${ctx}/admin/settings/subjects">Subject Category</a>
                <a class="active" href="${ctx}/admin/settings/general" aria-current="page">General</a>
            </nav>
            <c:if test="${param.result == 'general-saved'}"><div class="settings-alert success">Settings saved for this running session. Values reset after application restart.</div></c:if>
            <c:if test="${param.result == 'invalid-input'}"><div class="settings-alert error">Check the values: session 1–480 minutes, attempts 1–20, lockout 1–1440 minutes, and file size 1–200 MB.</div></c:if>
            <section class="settings-section" aria-labelledby="general-title">
                <form class="general-settings-form" method="post" action="${ctx}/admin/settings/general">
                    <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">
                    <input type="hidden" name="action" value="saveGeneral">
                    <input type="hidden" name="lockoutMinutes" value="<c:out value='${generalSettings.lockoutMinutes}'/>">
                    <header class="general-card-heading">
                        <div><h2 id="general-title">General Settings</h2><p>Manage basic system configuration.</p></div>
                        <svg width="23" height="23" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="m9 3-1 3-3 1-2 3 2 2-1 3 3 2 2-1 3 2 3-1 1-3 3-1 2-3-2-2 1-3-3-2-2 1-3-2z"/><circle cx="12" cy="11" r="3"/></svg>
                    </header>
                    <div class="general-setting-row">
                        <label for="uploadMaxMb">Maximum File Upload Size (MB)</label>
                        <div class="general-select-wrap"><select id="uploadMaxMb" name="uploadMaxMb" required aria-describedby="upload-help">
                            <c:set var="uploadMatched" value="${false}" />
                            <c:forTokens items="5,10,20,25,50,100,200" delims="," var="size">
                                <c:if test="${generalSettings.uploadMaxMb == size}"><c:set var="uploadMatched" value="${true}" /></c:if>
                                <option value="${size}" ${generalSettings.uploadMaxMb == size ? 'selected' : ''}>${size} MB</option>
                            </c:forTokens>
                            <c:if test="${not uploadMatched}"><option value="<c:out value='${generalSettings.uploadMaxMb}'/>" selected><c:out value="${generalSettings.uploadMaxMb}" /> MB</option></c:if>
                        </select></div>
                        <p id="upload-help">Maximum file size students can upload for submissions.</p>
                    </div>
                    <div class="general-setting-row">
                        <label for="maxLoginAttempts">Maximum Failed Login Attempts</label>
                        <div class="general-select-wrap"><select id="maxLoginAttempts" name="maxLoginAttempts" required aria-describedby="login-help">
                            <c:set var="attemptsMatched" value="${false}" />
                            <c:forTokens items="3,5,10,15,20" delims="," var="attempts">
                                <c:if test="${generalSettings.maxLoginAttempts == attempts}"><c:set var="attemptsMatched" value="${true}" /></c:if>
                                <option value="${attempts}" ${generalSettings.maxLoginAttempts == attempts ? 'selected' : ''}>${attempts} attempts</option>
                            </c:forTokens>
                            <c:if test="${not attemptsMatched}"><option value="<c:out value='${generalSettings.maxLoginAttempts}'/>" selected><c:out value="${generalSettings.maxLoginAttempts}" /> attempts</option></c:if>
                        </select></div>
                        <p id="login-help">Maximum failed login attempts before an account is temporarily locked.</p>
                    </div>
                    <div class="general-setting-row">
                        <label for="sessionTimeout">Session Timeout (minutes)</label>
                        <div class="general-select-wrap"><select id="sessionTimeout" name="sessionTimeout" required aria-describedby="session-help">
                            <c:set var="timeoutMatched" value="${false}" />
                            <c:forTokens items="15,30,60,120,240,480" delims="," var="minutes">
                                <c:if test="${generalSettings.sessionTimeout == minutes}"><c:set var="timeoutMatched" value="${true}" /></c:if>
                                <option value="${minutes}" ${generalSettings.sessionTimeout == minutes ? 'selected' : ''}>${minutes} minutes</option>
                            </c:forTokens>
                            <c:if test="${not timeoutMatched}"><option value="<c:out value='${generalSettings.sessionTimeout}'/>" selected><c:out value="${generalSettings.sessionTimeout}" /> minutes</option></c:if>
                        </select></div>
                        <p id="session-help">Automatically end inactive user sessions.</p>
                    </div>
                    <div class="general-email-row">
                        <div><label for="mailNotifyEnabled">Email Notifications</label><p id="email-help">Enable or disable system email notifications.</p></div>
                        <input id="mailNotifyEnabled" name="mailNotifyEnabled" type="checkbox" value="true" aria-describedby="email-help" ${generalSettings.mailNotifyEnabled == 'true' ? 'checked' : ''}>
                    </div>
                    <footer class="general-card-footer"><button class="general-save-button" type="submit"><svg width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M19 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h12l4 4v12a2 2 0 0 1-2 2Z"/><path d="M7 3v6h10V3M7 21v-8h10v8"/></svg>Save Changes</button></footer>
                </form>
            </section>
        </div>
    </main>
</div>
<script defer src="${ctx}/static/js/sidebar-toggle.js"></script>
</body>
</html>
