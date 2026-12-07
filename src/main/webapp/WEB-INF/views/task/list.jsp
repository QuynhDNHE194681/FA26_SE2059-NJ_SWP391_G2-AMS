<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Task Manager - AMS</title>
        <link rel="stylesheet" href="${ctx}/static/css/app.css">
        <link rel="stylesheet" href="${ctx}/static/css/student-workflow.css?v=20261124-square-rows">
    </head>
    <body>
        <div class="app-layout">
            <jsp:include page="/WEB-INF/views/common/account-sidebar.jsp" />
            <div class="app-main">
                <header class="app-topbar">
                    <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
                </header>
                <main class="page-container student-workflow">
                    <div class="page-header">
                        <h1>Task Manager</h1>
                    </div>

                    <c:set var="workflowPath" value="/student/tasks" />
                    <%@ include file="/WEB-INF/views/scope/workflow-filters.jspf" %>
                    <c:if test="${not empty flashSuccess}">
                        <p role="status"><c:out value="${flashSuccess}"/></p>
                    </c:if>
                    <c:if test="${not empty flashError}">
                        <p role="alert"><c:out value="${flashError}"/></p>
                    </c:if>
                    <c:choose>
                        <c:when
                            test="${(empty selectedClassId or empty selectedSubjectId) and empty currentAssignmentId}">
                            <section class="content-card workflow-empty">Select a class, then a subject to view your
                                tasks.</section>
                        </c:when>
                        <c:otherwise>
                            <form method="get" action="${ctx}/student/tasks" class="content-card workflow-filters">
                                <input type="hidden" name="classId" value="${selectedClassId}">
                                <input type="hidden" name="subjectId" value="${selectedSubjectId}">
                                <label>Assignment<select name="assignmentId">
                                        <option value="">All assignments in this subject</option>
                                        <c:forEach var="item" items="${taskAssignments}">
                                            <option value="${item.id}" ${currentAssignmentId==item.id ? 'selected' : ''
                                                }><c:out value="${item.title}"/></option>
                                        </c:forEach>
                                    </select></label>
                                <label>Search<input name="keyword" maxlength="200" value="<c:out value='${currentKeyword}'/>"
                                        placeholder="Search tasks"></label>
                                <button class="btn btn-secondary" type="submit">Apply</button>
                            </form>
                            <section class="content-card">
                                <div class="table-responsive">
                                    <table class="workflow-table">
                                        <thead>
                                            <tr>
                                                <th>Task</th>
                                                <th>Assignment</th>
                                                <th>Due</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="task" items="${taskList}">
                                                <tr>
                                                    <td><c:out value="${task.taskName}"/><small><c:out value="${task.description}"/></small></td>
                                                    <td><c:out value="${task.assignmentTitle}"/></td>
                                                    <td><c:out value="${task.dueDate}"/></td>
                                                </tr>
                                            </c:forEach>
                                            <c:if test="${empty taskList}">
                                                <tr>
                                                    <td colspan="3">No tasks match these filters.</td>
                                                </tr>
                                            </c:if>
                                        </tbody>
                                    </table>
                                </div>
                            </section>

                        </c:otherwise>
                    </c:choose>
                </main>
            </div>
        </div>
        <script defer src="${ctx}/static/js/sidebar-toggle.js"></script>
    </body>
</html>
