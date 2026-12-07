<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Dashboard - AMS</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css?v=20261121">
    <style>
        .workflow-grid{display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:16px;margin:20px 0}.workflow-card{background:#fff;border:1px solid var(--border-color);border-radius:0;padding:20px}.workflow-card span{display:block;color:var(--text-muted);font-size:13px}.workflow-card strong{display:block;font-size:28px;margin-top:6px}.class-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(230px,1fr));gap:14px}.class-card{border:1px solid var(--border-color);border-radius:0;padding:16px}.class-card h3{margin:0 0 6px}.progress-track{height:10px;background:#e5e7eb;border-radius:0;overflow:hidden}.progress-fill{height:100%;background:#2563eb}.task-row{display:flex;align-items:center;justify-content:space-between;gap:16px;padding:14px 0;border-bottom:1px solid var(--border-color)}.task-row:last-child{border-bottom:0}.badge{display:inline-flex;padding:5px 9px;border-radius:0;background:#eef2ff;color:#3730a3;font-size:12px;font-weight:700}@media(max-width:900px){.workflow-grid{grid-template-columns:repeat(2,1fr)}}
    </style>
</head>
<body>
<div class="app-layout">
    <jsp:include page="/WEB-INF/views/common/account-sidebar.jsp"/>
    <div class="app-main">
        <header class="app-topbar"><jsp:include page="/WEB-INF/views/common/account-menu.jsp"/></header>
        <main class="page-container">
            <div class="page-header">
                <div class="page-title-group"><h1>Student Dashboard</h1><p>Your classes, groups, and assigned tasks.</p></div>
                <a class="btn btn-primary" href="${ctx}/student/tasks">Open Task Manager</a>
            </div>

            <section class="workflow-grid" aria-label="Task statistics">
                <article class="workflow-card"><span>Total Tasks</span><strong><c:out value="${totalCount}"/></strong></article>
            </section>

            <section class="content-card" style="padding:22px;margin-bottom:20px">
                <div class="card-header"><h2 class="card-title">Classes and Groups</h2></div>
                <c:choose>
                    <c:when test="${empty studentClassGroups}"><p>You are not enrolled in an active class.</p></c:when>
                    <c:otherwise><div class="class-grid"><c:forEach var="membership" items="${studentClassGroups}">
                        <article class="class-card"><h3><c:out value="${membership.classCode}"/></h3><div><c:out value="${membership.className}"/></div><p><strong>Group:</strong> <c:choose><c:when test="${not empty membership.groupName}"><c:out value="${membership.groupName}"/></c:when><c:otherwise>Not assigned</c:otherwise></c:choose></p></article>
                    </c:forEach></div></c:otherwise>
                </c:choose>
            </section>

            <section class="content-card" style="padding:22px">
                <div class="card-header"><h2 class="card-title">Recent Tasks</h2><a class="btn btn-secondary btn-sm" href="${ctx}/student/tasks">View All</a></div>
                <c:choose>
                    <c:when test="${empty recentTasks}"><p>No tasks are available.</p></c:when>
                    <c:otherwise><c:forEach var="task" items="${recentTasks}">
                        <a class="task-row" href="${ctx}/student/scopes?assignmentId=${task.assignmentId}"><span><strong><c:out value="${task.taskName}"/></strong><br><small><c:out value="${task.assignmentDisplayName}"/></small></span></a>
                    </c:forEach></c:otherwise>
                </c:choose>
            </section>
        </main>
    </div>
</div>
<script defer src="${ctx}/static/js/sidebar-toggle.js?v=20261121"></script>
</body>
</html>
