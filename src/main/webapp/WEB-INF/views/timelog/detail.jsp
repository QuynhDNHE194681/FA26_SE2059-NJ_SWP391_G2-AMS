<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Task History - AMS</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <link rel="stylesheet" href="${ctx}/static/css/student-workflow.css">
</head>
<body>
<div class="app-layout">
    <jsp:include page="/WEB-INF/views/common/account-sidebar.jsp"/>
    <div class="app-main">
        <header class="app-topbar"><jsp:include page="/WEB-INF/views/common/account-menu.jsp"/></header>
        <main class="page-container student-workflow">
            <div class="page-header"><h1>Task History</h1></div>

<a class="btn btn-secondary" href="${ctx}/student/time-logs?classId=${task.classId}">Back to Time Logs</a>
<div class="brief-grid" style="margin-top:24px">
    <section class="content-card workflow-body">
        <h2><c:out value="${task.taskName}"/></h2>
        <p><c:out value="${task.assignmentTitle}"/></p>
        <h3 style="margin-top:24px">Task Activity</h3>
        <c:forEach var="event" items="${events}">
            <article class="history-item"><strong><c:out value="${event.detail}"/></strong><time><c:out value="${event.time}"/></time></article>
        </c:forEach>
        <c:if test="${empty events}">
            <p>No activity history was recorded for this older task.</p>
            <p>Recorded completion · <c:out value="${task.completedAt}" default="Not recorded"/></p>
        </c:if>
    </section>
    <section class="content-card workflow-body">
        <h3>Assignment Submission History</h3>
        <p>These submissions belong to the assignment and its assigned student or group.</p>
        <c:forEach var="submission" items="${submissions}" varStatus="loop">
            <article class="history-item">
                <strong>${loop.first ? 'Submitted' : 'Resubmitted'}</strong>
                <time><c:out value="${submission.time}"/></time>
                <span><c:out value="${submission.status}"/></span>
            </article>
        </c:forEach>
        <c:if test="${empty submissions}"><p>No assignment submissions recorded.</p></c:if>
    </section>
</div>
        </main>
    </div>
</div>
<script defer src="${ctx}/static/js/sidebar-toggle.js"></script>
</body>
</html>
