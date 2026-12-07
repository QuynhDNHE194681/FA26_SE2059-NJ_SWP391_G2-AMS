<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Time Logs - AMS</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <link rel="stylesheet" href="${ctx}/static/css/student-workflow.css">
</head>
<body>
<div class="app-layout">
    <jsp:include page="/WEB-INF/views/common/account-sidebar.jsp"/>
    <div class="app-main">
        <header class="app-topbar"><jsp:include page="/WEB-INF/views/common/account-menu.jsp"/></header>
        <main class="page-container student-workflow">
            <div class="page-header"><h1>Time Logs</h1></div>

<c:set var="workflowPath" value="/student/time-logs"/>
<%@ include file="/WEB-INF/views/scope/workflow-filters.jspf" %>
<section class="content-card">
<c:choose>
    <c:when test="${empty selectedClassId}"><div class="workflow-empty">Select a class to view completed tasks.</div></c:when>
    <c:otherwise><div class="table-responsive"><table class="workflow-table">
        <thead><tr><th>Completed Task</th><th>Assignment</th><th>Completed At</th><th>Latest Assignment Submission</th><th>Action</th></tr></thead>
        <tbody>
            <c:forEach var="task" items="${completedTasks}"><tr>
                <td><c:out value="${task.taskName}"/></td><td><c:out value="${task.assignmentTitle}"/></td>
                <td><c:out value="${task.completedAt}" default="Not recorded"/></td>
                <td><c:out value="${task.latestSubmissionAt}" default="Not submitted"/></td>
                <td><a class="btn btn-secondary btn-sm" href="${ctx}/student/time-logs/detail?taskId=${task.taskId}">History</a></td>
            </tr></c:forEach>
            <c:if test="${empty completedTasks}"><tr><td colspan="5">No completed tasks in this class.</td></tr></c:if>
        </tbody>
    </table></div></c:otherwise>
</c:choose>
</section>
        </main>
    </div>
</div>
<script defer src="${ctx}/static/js/sidebar-toggle.js"></script>
</body>
</html>
