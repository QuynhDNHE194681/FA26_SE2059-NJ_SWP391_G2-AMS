<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Task Details - AMS</title>
        <link rel="stylesheet" href="${ctx}/static/css/app.css?v=20261121">
        <style>.detail-grid{display:grid;grid-template-columns:2fr 1fr;gap:20px}.form-group{margin-bottom:16px}.form-control{width:100%;padding:11px;border:1px solid var(--border-color);border-radius:0}.badge{display:inline-flex;padding:5px 9px;border-radius:0;background:#eef2ff;color:#3730a3;font-size:12px;font-weight:700}.flash{padding:12px 16px;border-radius:0;margin-bottom:14px}.flash.ok{background:#ecfdf5;color:#166534}.flash.error{background:#fef2f2;color:#991b1b}@media(max-width:850px){.detail-grid{grid-template-columns:1fr}}</style>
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
                    <div class="breadcrumb"><a
                            href="${ctx}/student/tasks?classId=${task.classId}&amp;subjectId=${task.subjectId}">Task
                            List</a><span>&rsaquo;</span><span>Details</span></div>
                    <div class="page-header">
                        <div class="page-title-group">
                            <h1><c:out value="${task.taskName}"/></h1>
                            <p><c:out value="${task.assignmentDisplayName}"/></p>
                        </div><a class="btn btn-secondary"
                            href="${ctx}/student/tasks?classId=${task.classId}&amp;subjectId=${task.subjectId}">Back to
                            Tasks</a>
                    </div>
                    <c:if test="${not empty flashSuccess}">
                        <div class="flash ok"><c:out value="${flashSuccess}"/></div>
                    </c:if>
                    <c:if test="${not empty flashError}">
                        <div class="flash error"><c:out value="${flashError}"/></div>
                    </c:if>
                    <div class="detail-grid">
                        <section class="content-card" style="padding:22px">
                            <h2 class="card-title">Task Information</h2>
                            <p><c:out value="${task.description}" default="No description"/></p>
                            <p>Start · <c:out value="${task.startDate}"/></p>
                            <p>Due · <c:out value="${task.dueDate}"/></p>
                        </section>
                    </div>
                </main>
            </div>
        </div>
        <script defer src="${ctx}/static/js/sidebar-toggle.js?v=20261121"></script>
    </body>
</html>
