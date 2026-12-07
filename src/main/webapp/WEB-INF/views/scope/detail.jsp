<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Scope Details - AMS</title>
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
                        <h1>Scope Details</h1>
                    </div>

                    <a class="btn btn-secondary"
                        href="${ctx}/student/scopes?classId=${scope.classId}&amp;subjectId=${scope.subjectId}">Back to
                        Scopes</a>
                    <div class="brief-grid" style="margin-top:24px">
                        <section class="content-card workflow-body">
                            <h2><c:out value="${scope.title}"/></h2>
                            <p><c:out value="${brief.subject_code}"/> · <c:out value="${brief.class_code}"/></p>
                            <h3 style="margin-top:24px">Content and Requirements</h3>
                            <div class="brief-text"><c:out value="${scope.description}" default="No description provided."/></div>
                            <h3 style="margin-top:24px">Reference Materials</h3>
                            <div class="brief-text"><c:out value="${brief.reference_materials}" default="No references provided."/></div>
                            <h3 style="margin-top:24px">Rubric</h3>
                            <div class="brief-text"><c:out value="${brief.rubric}" default="No rubric provided."/></div>
                        </section>
                        <aside class="content-card workflow-body">
                            <h3>Assignment Information</h3>
                            <p>Teacher · <c:out value="${brief.teacher}"/></p>
                            <p>Type · <c:out value="${scope.scopeType}"/></p>
                            <p>Audience · All students in this class</p>
                            <p>Start · <c:out value="${brief.start_date}"/></p>
                            <p>Due · <c:out value="${brief.due_date}"/></p>
                        </aside>
                    </div>
                </main>
            </div>
        </div>
        <script defer src="${ctx}/static/js/sidebar-toggle.js"></script>
    </body>
</html>
