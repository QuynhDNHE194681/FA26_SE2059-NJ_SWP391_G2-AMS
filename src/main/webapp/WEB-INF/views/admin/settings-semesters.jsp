<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Semesters - AMS</title>
    <link rel="stylesheet" href="${ctx}/static/css/admin-dashboard.css?v=sidebar-sync-20261021">
    <link rel="stylesheet" href="${ctx}/static/css/ams-sidebar.css?v=20261021">
    <link rel="stylesheet" href="${ctx}/static/css/admin-settings.css">
</head>
<body>
<div class="admin-shell">
    <c:set var="adminActive" value="semesters" />
    <%@ include file="admin-sidebar.jsp" %>

    <main class="admin-main">
        <header class="admin-topbar">
            <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
        </header>

        <div class="settings-content">
            <div class="settings-heading">
                <div>
                    <p class="settings-eyebrow">System configuration</p>
                    <h1>Semesters</h1>
                    <p>Set semester dates and choose the current academic semester.</p>
                </div>
            </div>

            <nav class="settings-tabs" aria-label="Settings and master data">
                <a class="active" href="${ctx}/admin/settings/semesters" aria-current="page">Semester</a>
                <a href="${ctx}/admin/settings/subjects">Subject Category</a>
                <a href="${ctx}/admin/settings/general">General</a>
            </nav>

            <c:if test="${not empty loadError}">
                <div class="settings-alert error" role="alert"><c:out value="${loadError}" /></div>
            </c:if>
            <c:if test="${param.result == 'semester-created'}"><div class="settings-alert success">Semester created.</div></c:if>
            <c:if test="${param.result == 'semester-activated'}"><div class="settings-alert success">Active semester updated.</div></c:if>
            <c:if test="${param.result == 'duplicate'}"><div class="settings-alert error">That subject code or semester name already exists.</div></c:if>
            <c:if test="${param.result == 'invalid-input' || param.result == 'invalid-semester'}"><div class="settings-alert error">Please check the form values and date range.</div></c:if>
            <c:if test="${param.result == 'not-found'}"><div class="settings-alert error">That semester could not be found.</div></c:if>
            <c:if test="${param.result == 'error'}"><div class="settings-alert error">Settings could not be saved. Please try again.</div></c:if>

            <section class="settings-section" aria-labelledby="semester-title">
                <div class="settings-section-heading">
                    <div>
                        <span class="settings-section-kicker">Academic calendar</span>
                        <h2 id="semester-title">Semesters</h2>
                        <p>Set semester dates and choose the current semester.</p>
                    </div>
                    <div class="settings-heading-actions">
                        <span class="settings-count"><c:out value="${empty semesters ? 0 : fn:length(semesters)}" /> semesters</span>
                        <button class="settings-add-button" type="button" data-dialog-open="addSemesterDialog"><span aria-hidden="true">+</span> Add semester</button>
                    </div>
                </div>
                <div class="settings-grid settings-grid-list">
                    <dialog class="settings-modal" id="addSemesterDialog" aria-labelledby="add-semester-title">
                    <div class="settings-modal-card">
                    <button class="settings-modal-close" type="button" data-dialog-close aria-label="Close">&times;</button>
                    <form class="settings-form-card" method="post" action="${ctx}/admin/settings">
                        <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">
                        <input type="hidden" name="action" value="createSemester">
                        <h3 id="add-semester-title">Add semester</h3>
                        <label for="semesterName">Semester name</label>
                        <input id="semesterName" name="semesterName" required maxlength="80" placeholder="e.g. Fall 2026">
                        <div class="settings-date-row">
                            <div><label for="startDate">Start date</label><input id="startDate" name="startDate" type="date" required></div>
                            <div><label for="endDate">End date</label><input id="endDate" name="endDate" type="date" required></div>
                        </div>
                        <label class="settings-checkbox"><input type="checkbox" name="active" value="true"><span>Set as current semester</span></label>
                        <div class="settings-modal-actions"><button class="settings-secondary" type="button" data-dialog-close>Cancel</button><button class="settings-primary" type="submit">Add semester</button></div>
                    </form>
                    </div>
                    </dialog>

                    <div class="settings-table-card">
                        <div class="settings-table-wrap">
                            <table id="semestersTable">
                                <thead><tr><th>Semester</th><th>Dates</th><th>Status</th><th></th></tr></thead>
                                <tbody>
                                <c:choose>
                                    <c:when test="${not empty semesters}">
                                        <c:forEach var="semester" items="${semesters}">
                                            <tr>
                                                <td class="settings-name"><c:out value="${semester.name}" /></td>
                                                <td><c:out value="${semester.startDate}" /> – <c:out value="${semester.endDate}" /></td>
                                                <td><span class="settings-status ${semester.status == 'ACTIVE' ? 'active' : 'inactive'}"><c:out value="${semester.status}" /></span></td>
                                                <td>
                                                    <c:if test="${semester.status != 'ACTIVE'}">
                                                        <form method="post" action="${ctx}/admin/settings">
                                                            <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">
                                                            <input type="hidden" name="action" value="activateSemester">
                                                            <input type="hidden" name="semesterId" value="${semester.id}">
                                                            <button class="settings-link-button" type="submit">Set active</button>
                                                        </form>
                                                    </c:if>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise><tr><td colspan="4" class="settings-empty">No semesters configured yet.</td></tr></c:otherwise>
                                 </c:choose>
                                 </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </section>


        </div>
    </main>
</div>
<script src="${pageContext.request.contextPath}/static/js/table-pagination.js"></script>
<script defer src="${pageContext.request.contextPath}/static/js/settings-modal.js"></script>
<script defer src="${pageContext.request.contextPath}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
</body>
</html>
</body>
</html>
