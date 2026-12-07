<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <link rel="icon" type="image/svg+xml" href="${ctx}/static/images/favicon.svg">
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Subjects - AMS</title>
    <link rel="stylesheet" href="${ctx}/static/css/admin-dashboard.css?v=sidebar-sync-20261021">
    <link rel="stylesheet" href="${ctx}/static/css/ams-sidebar.css?v=20261021">
    <link rel="stylesheet" href="${ctx}/static/css/admin-settings.css?v=subject-search-20261108-3">
</head>
<body>
<div class="admin-shell">
    <c:set var="adminActive" value="subjects" />
    <%@ include file="admin-sidebar.jsp" %>
                        <main class="admin-main">
                            <header class="admin-topbar">
                                <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
                            </header>

                            <div class="settings-content">
                                <div class="settings-heading">
                                    <div>
                                        <p class="settings-eyebrow">System configuration</p>
                                        <h1>Subjects</h1>
                                        <p>Maintain the subject catalog used by classes and assignments.</p>
                                    </div>
                                </div>

                                <nav class="settings-tabs" aria-label="Settings and master data">
                                    <a href="${ctx}/admin/settings/semesters">Semester</a>
                                    <a class="active" href="${ctx}/admin/settings/subjects" aria-current="page">Subject Category</a>
                                    <a href="${ctx}/admin/settings/general">General</a>
                                </nav>

                                <c:if test="${not empty loadError}">
                                    <div class="settings-alert error" role="alert">
                                        <c:out value="${loadError}" />
                                    </div>
                                </c:if>
                                <c:if test="${param.result == 'subject-created'}">
                                    <div class="settings-alert success">Subject created.</div>
                                </c:if>
                                <c:if test="${param.result == 'duplicate'}">
                                    <div class="settings-alert error">That subject code or semester name already exists.
                                    </div>
                                </c:if>
                                <c:if test="${param.result == 'invalid-input'}">
                                    <div class="settings-alert error">Please check the form values and date range.</div>
                                </c:if>
                                <c:if test="${param.result == 'error'}">
                                    <div class="settings-alert error">Settings could not be saved. Please try again.
                                    </div>
                                </c:if>



                                <section class="settings-section" aria-labelledby="subjects-title">
                                    <div class="settings-section-heading">
                                        <div>
                                            <span class="settings-section-kicker">Curriculum</span>
                                            <h2 id="subjects-title">Subjects</h2>
                                            <p>Maintain the subject catalog used by classes and assignments.</p>
                                        </div>
                                        <div class="settings-heading-actions">
                                            <span class="settings-count"><c:out value="${empty subjects ? 0 : fn:length(subjects)}" /> subjects</span>
                                            <button class="settings-add-button" type="button" data-dialog-open="addSubjectDialog"><span aria-hidden="true">+</span> Add subject</button>
                                        </div>
                                    </div>
                                    <div class="settings-grid settings-grid-list">
                                        <dialog class="settings-modal" id="addSubjectDialog" aria-labelledby="add-subject-title">
                                        <div class="settings-modal-card">
                                        <button class="settings-modal-close" type="button" data-dialog-close aria-label="Close">&times;</button>
                                        <form class="settings-form-card" method="post" action="${ctx}/admin/settings">
                                            <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">
                                            <input type="hidden" name="action" value="createSubject">
                                            <h3 id="add-subject-title">Add subject</h3>
                                            <label for="subjectCode">Subject code</label>
                                            <input id="subjectCode" name="subjectCode" required maxlength="30"
                                                pattern="[A-Za-z0-9-]{2,30}" placeholder="e.g. SE2059">
                                            <label for="subjectName">Subject name</label>
                                            <input id="subjectName" name="subjectName" required maxlength="150"
                                                placeholder="e.g. Software Engineering">
                                            <div class="settings-date-row">
                                                <div><label for="category">Category</label><input id="category"
                                                        name="category" maxlength="50" placeholder="e.g. Technology">
                                                </div>
                                                <div><label for="level">Level</label><input id="level" name="level"
                                                        maxlength="50" placeholder="e.g. Undergraduate"></div>
                                            </div>
                                            <label for="credit">Credits <span
                                                    class="settings-optional">optional</span></label>
                                            <input id="credit" name="credit" type="number" min="1" max="60"
                                                placeholder="e.g. 3">
                                            <label for="description">Description <span
                                                    class="settings-optional">optional</span></label>
                                            <textarea id="description" name="description" rows="3" maxlength="1000"
                                                placeholder="Short subject description"></textarea>
                                            <div class="settings-modal-actions"><button class="settings-secondary" type="button" data-dialog-close>Cancel</button><button class="settings-primary" type="submit">Add subject</button></div>
                                        </form>
                                        </div>
                                        </dialog>

                                        <div class="settings-table-card">
                                            <form class="settings-subject-search" role="search" aria-label="Search subjects"
                                                method="get" action="${ctx}/admin/settings/subjects">
                                                <label for="subjectFilterInput">Search subjects</label>
                                                <c:if test="${not empty selectedCategory}">
                                                    <input type="hidden" name="category" value="<c:out value='${selectedCategory}' />">
                                                </c:if>
                                                <div class="settings-subject-search-field">
                                                    <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" aria-hidden="true" focusable="false">
                                                        <circle cx="10.5" cy="10.5" r="6.5" />
                                                        <path d="m16 16 4 4" />
                                                    </svg>
                                                    <input id="subjectFilterInput" name="q" type="search"
                                                        value="<c:out value='${search}' />"
                                                        placeholder="Search by subject code or name"
                                                        aria-controls="subjectsTable">
                                                </div>
                                                <button class="settings-subject-search-button" type="submit">Search</button>
                                                <c:if test="${not empty search || not empty selectedCategory}">
                                                    <a class="settings-subject-search-reset" href="${ctx}/admin/settings/subjects">Clear</a>
                                                </c:if>
                                            </form>
                                            <div class="settings-table-wrap">
                                                <table id="subjectsTable">
                                                    <thead>
                                                        <tr>
                                                            <th>Code</th>
                                                            <th>Subject</th>
                                                            <th>Category</th>
                                                            <th>Level</th>
                                                            <th>Credits</th>
                                                            <th>Details</th>
                                                        </tr>
                                                    </thead>
                                                    <tbody>
                                                        <c:choose>
                                                            <c:when test="${not empty subjects}">
                                                                <c:forEach var="subject" items="${subjects}">
                                                                    <tr>
                                                                        <td class="settings-code">
                                                                            <c:out value="${subject.subjectCode}" />
                                                                        </td>
                                                                        <td class="settings-name">
                                                                            <c:out value="${subject.subjectName}" />
                                                                        </td>
                                                                        <td>
                                                                            <c:out
                                                                                value="${empty subject.category ? '—' : subject.category}" />
                                                                        </td>
                                                                        <td>
                                                                            <c:out
                                                                                value="${empty subject.level ? '—' : subject.level}" />
                                                                        </td>
                                                                        <td>
                                                                            <c:out
                                                                                value="${empty subject.credit ? '—' : subject.credit}" />
                                                                        </td>
                                                                        <td><a class="subject-detail-link" href="${ctx}/admin/settings/subjects/detail?id=${subject.id}">Detail</a></td>
                                                                    </tr>
                                                                </c:forEach>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <tr>
                                                                    <td colspan="6" class="settings-empty">
                                                                        <c:choose>
                                                                            <c:when test="${not empty search || not empty selectedCategory}">No subjects match your search.</c:when>
                                                                            <c:otherwise>No subjects configured yet.</c:otherwise>
                                                                        </c:choose>
                                                                    </td>
                                                                </tr>
                                                            </c:otherwise>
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
<script src="${ctx}/static/js/table-pagination.js?v=subject-search-20261108-3"></script>
<script defer src="${ctx}/static/js/settings-modal.js"></script>
<script defer src="${ctx}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
</body>
</html>
