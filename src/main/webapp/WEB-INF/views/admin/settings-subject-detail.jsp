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
    <title>Subject Details - AMS</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/static/images/favicon.svg">
    <link rel="stylesheet" href="${ctx}/static/css/admin-dashboard.css?v=20261021-subject-detail">
    <link rel="stylesheet" href="${ctx}/static/css/ams-sidebar.css?v=20261021">
    <link rel="stylesheet" href="${ctx}/static/css/admin-settings.css?v=subject-detail-20261108">
    <link rel="stylesheet" href="${ctx}/static/css/subject-detail.css?v=20261108-experts-only-4">
</head>
<body>
<div class="admin-shell">
    <c:set var="adminActive" value="subjects" />
    <%@ include file="admin-sidebar.jsp" %>
    <main class="admin-main">
        <header class="admin-topbar">
            <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
        </header>
        <div class="settings-content subject-detail-page">
            <nav class="subject-breadcrumb" aria-label="Breadcrumb"><a href="${ctx}/admin/settings/subjects">Subjects</a><span aria-hidden="true">/</span><span>Subject details</span></nav>
            <c:if test="${not empty loadError}"><div class="settings-alert error" role="alert"><c:out value="${loadError}" /></div></c:if>
            <c:if test="${not empty subject}">
                <c:if test="${param.result eq 'subject-created'}"><div class="settings-alert success" role="status">Subject created. Assign experts below.</div></c:if>
                <c:if test="${param.result eq 'expert-assigned'}"><div class="settings-alert success" role="status">Expert assigned to this subject successfully.</div></c:if>
                <c:if test="${param.result eq 'expert-revoked'}"><div class="settings-alert success" role="status">Expert assignment revoked. This expert can no longer access this subject's templates.</div></c:if>
                <c:if test="${param.result eq 'expert-assignment-not-found'}"><div class="settings-alert error" role="alert">This expert assignment no longer exists. The list below has been refreshed.</div></c:if>
                <c:if test="${param.result eq 'invalid-expert'}"><div class="settings-alert error" role="alert">Choose an active Expert account. The selected account may have changed since this page was opened.</div></c:if>
                <c:if test="${param.result eq 'error' or param.result eq 'invalid-input'}"><div class="settings-alert error" role="alert">Could not save the assignment. Please try again.</div></c:if>
                <header class="subject-hero">
                    <div class="subject-hero-icon" aria-hidden="true"><svg viewBox="0 0 24 24" width="28" height="28" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><path d="M12 6v15M3 4c3-1 6-1 9 2 3-3 6-3 9-2v15c-3-1-6-1-9 2-3-3-6-3-9-2z" /></svg></div>
                    <div class="subject-hero-copy"><span class="subject-detail-code"><c:out value="${subject.subjectCode}" /></span><h1 id="subject-name"><c:out value="${subject.subjectName}" /></h1><p>Subject information and assigned experts</p></div>
                    <div class="subject-hero-actions"><a class="subject-assign-shortcut" href="#subject-expert-assignment">+ Assign expert</a><a class="subject-detail-back" href="${ctx}/admin/settings/subjects">← Back to subjects</a></div>
                </header>
                <section class="subject-detail-card" aria-labelledby="subject-overview-title">
                    <div class="subject-card-heading"><div><p class="subject-section-kicker">Overview</p><h2 id="subject-overview-title">Subject information</h2></div></div>
                    <dl class="subject-detail-grid">
                        <div class="subject-detail-field"><dt>Category</dt><dd><c:out value="${not empty subject.category ? subject.category : 'Not specified'}" /></dd></div>
                        <div class="subject-detail-field"><dt>Level</dt><dd><c:out value="${not empty subject.level ? subject.level : 'Not specified'}" /></dd></div>
                        <div class="subject-detail-field"><dt>Credits</dt><dd><c:out value="${not empty subject.credit ? subject.credit : 'Not specified'}" /></dd></div>
                        <div class="subject-detail-field subject-detail-description"><dt>Description</dt><dd><c:out value="${not empty subject.description ? subject.description : 'No description provided.'}" /></dd></div>
                        <div class="subject-detail-field"><dt>Created</dt><dd><c:choose><c:when test="${not empty subject.createdAt}"><fmt:formatDate value="${subject.createdAt}" pattern="yyyy-MM-dd HH:mm" /></c:when><c:otherwise>—</c:otherwise></c:choose></dd></div>
                        <div class="subject-detail-field"><dt>Last updated</dt><dd><c:choose><c:when test="${not empty subject.updatedAt}"><fmt:formatDate value="${subject.updatedAt}" pattern="yyyy-MM-dd HH:mm" /></c:when><c:otherwise>—</c:otherwise></c:choose></dd></div>
                    </dl>
                </section>
                <section id="subject-expert-assignment" class="subject-detail-card subject-expert-card" aria-labelledby="subject-expert-title">
                    <div class="subject-card-heading"><div><p class="subject-section-kicker">Subject ownership</p><h2 id="subject-expert-title">Assigned experts</h2><p>Choose the experts responsible for this subject and its assignment templates.</p></div><c:if test="${expertAssignmentsLoaded}"><span class="subject-team-count"><c:out value="${fn:length(assignedExperts)}" /> assigned</span></c:if></div>
                    <p class="subject-permissions-note">Assigned experts can view and edit this subject's templates. Only Admin can assign or revoke access.</p>
                    <form class="subject-assignment-form" method="post" action="${ctx}/admin/settings/subjects/detail">
                        <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                        <input type="hidden" name="action" value="assignSubjectExpert">
                        <input type="hidden" name="subjectId" value="${subject.id}">
                        <div class="subject-assignment-field">
                            <label for="subject-expert">Assign this subject to an Expert</label>
                            <select id="subject-expert" name="expertId" required aria-describedby="expert-assignment-help" ${empty availableExperts || not expertAssignmentsLoaded ? 'disabled' : ''}>
                                <option value=""><c:choose><c:when test="${not expertAssignmentsLoaded}">Expert list is unavailable</c:when><c:when test="${empty availableExperts}">No available experts</c:when><c:otherwise>Select an expert</c:otherwise></c:choose></option>
                                <c:forEach var="expert" items="${availableExperts}"><option value="${expert.id}"><c:out value="${expert.fullName}" /> — <c:out value="${expert.email}" /></option></c:forEach>
                            </select>
                            <p id="expert-assignment-help">Select an active account with the Expert role, then click Assign expert.</p>
                        </div>
                        <button type="submit" class="settings-add-button" ${empty availableExperts || not expertAssignmentsLoaded ? 'disabled' : ''}>+ Assign expert</button>
                    </form>
                    <c:choose>
                        <c:when test="${not empty expertLoadError}"><div class="settings-alert error" role="alert"><c:out value="${expertLoadError}" /></div></c:when>
                        <c:when test="${expertAssignmentsLoaded}">
                            <c:if test="${empty availableExperts}"><div class="subject-team-notice">All active experts are already assigned, or there are no active Expert accounts. Check Accounts to see available experts.</div></c:if>
                            <c:choose>
                                <c:when test="${not empty assignedExperts}">
                                    <div class="settings-table-wrap"><table class="subject-team-table">
                                        <caption class="subject-visually-hidden">Experts assigned to this subject</caption>
                                        <thead><tr><th scope="col">Expert</th><th scope="col">Email</th><th scope="col">Account status</th><th scope="col">Action</th></tr></thead>
                                        <tbody><c:forEach var="expert" items="${assignedExperts}"><tr>
                                            <td><div class="subject-team-person"><span class="subject-person-avatar" aria-hidden="true"><c:out value="${fn:substring(empty expert.fullName ? expert.username : expert.fullName, 0, 1)}" /></span><div><strong><c:out value="${expert.fullName}" /></strong><span>@<c:out value="${expert.username}" /></span></div></div></td>
                                            <td><c:out value="${expert.email}" /></td>
                                            <td><span class="subject-account-status ${expert.status eq 'ACTIVE' ? 'is-active' : 'is-inactive'}"><c:out value="${expert.status}" /></span></td>
                                            <td><button class="subject-revoke-button" type="button" data-dialog-open="revokeExpert-${expert.id}">Revoke assignment<span class="subject-visually-hidden"> for <c:out value="${expert.fullName}" /></span></button>
                                                <dialog class="settings-modal subject-revoke-dialog" id="revokeExpert-${expert.id}" aria-labelledby="revoke-title-${expert.id}" aria-describedby="revoke-description-${expert.id}">
                                                    <div class="settings-modal-card">
                                                        <h2 id="revoke-title-${expert.id}">Revoke subject assignment?</h2>
                                                        <p id="revoke-description-${expert.id}"><strong><c:out value="${expert.fullName}" /></strong> will lose access to <strong><c:out value="${subject.subjectCode}" /></strong> and its templates. Existing templates, account role, and other subject assignments will be kept.</p>
                                                        <form method="post" action="${ctx}/admin/settings/subjects/detail">
                                                            <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                                                            <input type="hidden" name="action" value="revokeSubjectExpert">
                                                            <input type="hidden" name="subjectId" value="${subject.id}">
                                                            <input type="hidden" name="expertId" value="${expert.id}">
                                                            <div class="settings-modal-actions"><button class="settings-secondary" type="button" data-dialog-close autofocus>Cancel</button><button class="subject-revoke-confirm" type="submit">Revoke assignment</button></div>
                                                        </form>
                                                    </div>
                                                </dialog>
                                            </td>
                                        </tr></c:forEach></tbody>
                                    </table></div>
                                </c:when>
                                <c:otherwise><div class="subject-team-empty"><span class="subject-empty-icon" aria-hidden="true">+</span><h3>No experts assigned yet</h3><p>Select an expert above to start building the subject team.</p></div></c:otherwise>
                            </c:choose>
                        </c:when>
                        <c:otherwise><div class="settings-alert error" role="alert">Expert assignments are temporarily unavailable. <a href="${ctx}/admin/settings/subjects/detail?id=${subject.id}#subject-expert-assignment">Reload this page</a> to try again.</div></c:otherwise>
                    </c:choose>
                </section>

            </c:if>
        </div>
    </main>
</div>
<script defer src="${ctx}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
<script defer src="${ctx}/static/js/settings-modal.js?v=20261108-revoke"></script>
</body>
</html>
