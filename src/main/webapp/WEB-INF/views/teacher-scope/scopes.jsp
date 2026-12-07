<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Assignment Scopes - AMS</title>
        <link rel="icon" href="${ctx}/static/images/favicon.svg" type="image/svg+xml">
        <link rel="stylesheet" href="${ctx}/static/css/app.css?v=sidebar-smooth-20261030">
        <link rel="stylesheet" href="${ctx}/static/css/teacher-scope.css?v=20261124-square-rows">
    </head>
    <body>
        <div class="app-layout">
            <jsp:include page="/WEB-INF/views/common/account-sidebar.jsp" />
            <div class="app-main">
                <header class="app-topbar">
                    <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
                </header>
                <main class="page-container ts-page">
                    <a class="ts-back" href="${ctx}/teacher/assignments">← Back to Assignments</a>
                    <div class="page-header">
                        <div class="page-title-group">
                            <h1>Assignment Scopes</h1>
                            <p>Define shared learning guidance for this assignment.</p>
                        </div>
                        <c:if test="${not readOnly}"><a class="btn btn-primary"
                                href="${ctx}/teacher/assignment/scope?assignmentId=${assignment.assignment_id}">+ Create
                                Scope</a></c:if>
                    </div>
                    <div class="ts-actions"><a class="btn btn-secondary"
                            href="${ctx}/teacher/assignment/tasks?assignmentId=${assignment.assignment_id}">Assign
                            Tasks</a></div>
                    <%@ include file="assignment-context.jspf" %>
                    <c:if test="${not empty scopes}">
                        <section class="content-card">
                            <div class="ts-section-heading">
                                <h2>Scopes</h2><span>${scopes.size()} scopes</span>
                            </div>
                            <div class="table-responsive">
                                <table class="data-table">
                                    <thead>
                                        <tr>
                                            <th>Scope</th>
                                            <th>Status</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="item" items="${scopes}">
                                            <tr>
                                                <td><strong><c:out value="${item.title}"/></strong><small class="ts-muted">Scope
                                                        #${item.scope_id}</small></td>
                                                <td><span class="ts-status"><c:out value="${item.status}"/></span></td>
                                                <td>
                                                    <div class="ts-actions">
                                                        <a class="btn btn-secondary btn-sm"
                                                            href="${ctx}/teacher/assignment/scope?assignmentId=${assignment.assignment_id}&amp;scopeId=${item.scope_id}">${readOnly
                                                            or item.status == 'CLOSED' or item.status == 'COMPLETED' ?
                                                            'View' : 'Edit'}</a>
                                                        <c:if
                                                            test="${not readOnly and item.status != 'CLOSED' and item.status != 'COMPLETED'}">
                                                            <form method="post" action="${ctx}/teacher/assignment/scope"
                                                                onsubmit="return confirm('Delete this scope? Assigned tasks will be preserved.');">
                                                                <input type="hidden" name="csrfToken"
                                                                    value="${csrfToken}">
                                                                <input type="hidden" name="assignmentId"
                                                                    value="${assignment.assignment_id}">
                                                                <input type="hidden" name="scopeId"
                                                                    value="${item.scope_id}">
                                                                <input type="hidden" name="action" value="delete">
                                                                <button class="btn btn-danger btn-sm"
                                                                    type="submit">Delete</button>
                                                            </form>
                                                        </c:if>
                                                    </div>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </section>
                    </c:if>
                </main>
            </div>
        </div>
        <script defer src="${ctx}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
    </body>
</html>
