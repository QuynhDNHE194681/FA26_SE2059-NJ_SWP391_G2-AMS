<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="locked" value="${readOnly}" />
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Assign Tasks - AMS</title>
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
                    <a class="ts-back"
                        href="${ctx}/teacher/assignment/scopes?assignmentId=${assignment.assignment_id}">← Back to
                        Scopes</a>
                    <div class="page-header">
                        <div class="page-title-group">
                            <h1>Assign Tasks</h1>
                            <p>Create shared tasks for all students in this assignment’s class.</p>
                        </div>
                        <div class="ts-actions"><a class="btn btn-secondary"
                                href="${ctx}/teacher/assignment/scopes?assignmentId=${assignment.assignment_id}">View
                                Scopes</a>
                            <c:if test="${not locked}"><a class="btn btn-primary" href="#task-form">+ Assign Task</a>
                            </c:if>
                        </div>
                    </div>
                    <%@ include file="assignment-context.jspf" %>
                    <section class="content-card">
                        <div class="ts-section-heading">
                            <h2>Assigned Tasks</h2><span>${tasks.size()} tasks</span>
                        </div>
                        <div class="table-responsive">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>Task</th>
                                        <th>Actions</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="task" items="${tasks}">
                                        <tr>
                                            <td><strong><c:out value="${task.task_name}"/></strong><small
                                                    class="ts-muted ts-text"><c:out value="${task.description}"/></small></td>
                                            <td>
                                                <div class="ts-actions"><a class="btn btn-secondary btn-sm"
                                                        href="${ctx}/teacher/assignment/tasks?assignmentId=${assignment.assignment_id}&amp;taskId=${task.task_id}#task-form">${locked
                                                        or not task.editable ? 'View' : 'Edit'}</a>
                                                    <c:if test="${not locked and task.editable}">
                                                        <form method="post" action="${ctx}/teacher/assignment/tasks"
                                                            onsubmit="return confirm('Delete this task?');"><input
                                                                type="hidden" name="csrfToken"
                                                                value="${csrfToken}"><input type="hidden"
                                                                name="assignmentId"
                                                                value="${assignment.assignment_id}"><input type="hidden"
                                                                name="taskId" value="${task.task_id}"><input
                                                                type="hidden" name="action" value="delete"><button
                                                                type="submit"
                                                                class="btn btn-danger btn-sm">Delete</button></form>
                                                    </c:if>
                                                </div>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                    <c:if test="${empty tasks}">
                                        <tr>
                                            <td colspan="2" class="ts-empty">No tasks assigned to this assignment yet.
                                            </td>
                                        </tr>
                                    </c:if>
                                </tbody>
                            </table>
                        </div>
                    </section>
                    <form id="task-form" class="content-card ts-editor" method="post"
                        action="${ctx}/teacher/assignment/tasks">
                        <div class="ts-section-heading">
                            <h2>${empty form.task_id ? 'Assign a Task' : (taskReadOnly or locked ? 'Task Details' :
                                'Edit Task')}</h2>
                            <c:if test="${not empty form.task_id}"><a
                                    href="${ctx}/teacher/assignment/tasks?assignmentId=${assignment.assignment_id}#task-form">New
                                    Task</a></c:if>
                        </div>
                        <p class="ts-help">Tasks apply to all students in this assignment’s class. Students view the
                            instructions here and submit work through the assignment.</p>
                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                        <input type="hidden" name="assignmentId" value="${assignment.assignment_id}">

                        <input type="hidden" name="taskId" value="${form.task_id}">
                        <input type="hidden" name="action" value="save">
                        <fieldset ${locked or taskReadOnly ? 'disabled' : '' }>
                            <div class="ts-field"><label for="task-name">Task Name <span>*</span></label><input
                                    id="task-name" name="taskName" required maxlength="200" value="<c:out value='${form.taskName}'/>">
                            </div>
                            <div class="ts-field"><label
                                    for="task-description">Instructions</label><textarea id="task-description" name="description" rows="5" maxlength="1000"><c:out value="${form.description}"/></textarea><small>Maximum
                                    1,000 characters.</small></div>
                        </fieldset>
                        <div class="ts-form-footer"><a class="btn btn-secondary"
                                href="${ctx}/teacher/assignment/scopes?assignmentId=${assignment.assignment_id}">Back to
                                Scopes</a>
                            <c:if test="${not locked and not taskReadOnly}"><button type="submit"
                                    class="btn btn-primary">${empty form.task_id ? 'Assign Task' : 'Save Task'}</button>
                            </c:if>
                        </div>
                    </form>
                </main>
            </div>
        </div>
        <script defer src="${ctx}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
    </body>
</html>
