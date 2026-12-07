<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Assignment Scopes - AMS</title>
        <link rel="stylesheet" href="${ctx}/static/css/app.css">
        <link rel="stylesheet" href="${ctx}/static/css/student-workflow.css?v=20261124-square-rows">
        <link rel="stylesheet" href="${ctx}/static/css/assignment-workspace.css?v=20261124-square-rows">
    </head>
    <body>
        <div class="app-layout">
            <jsp:include page="/WEB-INF/views/common/account-sidebar.jsp" />
            <div class="app-main">
                <header class="app-topbar">
                    <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
                </header>
                <main class="page-container student-workflow assignment-workspace">
                    <c:choose>
                        <c:when test="${empty assignment}">
                            <div class="page-header">
                                <div>
                                    <h1>Assignment Scopes</h1>
                                    <p class="aw-muted">Choose a semester, then an assignment to view its scopes and
                                        your tasks.</p>
                                </div>
                            </div>
                            <div class="aw-browse">
                                <nav class="aw-semesters" aria-label="Semesters">
                                    <h2>Semesters <span>${semesters.size()}</span></h2>
                                    <c:forEach var="semester" items="${semesters}">
                                        <a class="aw-semester ${selectedSemesterId == semester.id ? 'is-selected' : ''}"
                                            href="${ctx}/student/scopes?semesterId=${semester.id}"><c:out value="${semester.name}"/></a>
                                    </c:forEach>
                                    <c:if test="${empty semesters}">
                                        <p class="aw-muted">No semesters available.</p>
                                    </c:if>
                                </nav>
                                <div>
                                    <c:forEach var="subject" items="${assignmentGroups}">
                                        <section class="aw-subject-group">
                                            <h2 class="aw-subject-heading"><c:out value="${subject.key}"/> · <c:out value="${subject.value[0].subject_name}"/></h2>
                                            <div class="aw-cards">
                                                <c:forEach var="item" items="${subject.value}">
                                                    <a class="aw-card"
                                                        href="${ctx}/student/scopes?assignmentId=${item.id}&amp;semesterId=${selectedSemesterId}">
                                                        <div class="aw-card-body">
                                                            <div class="aw-card-top"><span
                                                                    class="aw-icon"><c:out value="${item.subject_code}"/></span></div>
                                                            <p class="aw-code"><c:out value="${item.subject_name}"/></p>
                                                            <h2><c:out value="${item.title}"/></h2>
                                                            <p class="aw-muted"><c:out value="${item.class_code}"/> · <c:out value="${item.class_name}"/>
                                                            </p>
                                                        </div>
                                                        <div class="aw-card-footer"><span>View scopes and
                                                                tasks</span><span aria-hidden="true">→</span></div>
                                                    </a>
                                                </c:forEach>
                                            </div>
                                        </section>
                                    </c:forEach>
                                    <c:if test="${empty assignments}">
                                        <section class="content-card workflow-empty">No assignments are available in
                                            this semester.</section>
                                    </c:if>
                                </div>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <a class="aw-back" href="${ctx}/student/scopes?semesterId=${selectedSemesterId}">← All
                                assignments</a>
                            <div class="page-header">
                                <div>
                                    <h1><c:out value="${assignment.title}"/></h1>
                                    <p class="aw-muted"><c:out value="${assignment.semester_name}"/> · <c:out value="${assignment.subject_code}"/> · <c:out value="${assignment.subject_name}"/>
                                        · <c:out value="${assignment.class_code}"/></p>
                                </div>
                            </div>
                            <c:if test="${not empty flashSuccess}">
                                <p class="aw-message aw-success" role="status"><c:out value="${flashSuccess}"/></p>
                            </c:if>
                            <c:if test="${not empty flashError}">
                                <p class="aw-message aw-error" role="alert"><c:out value="${flashError}"/></p>
                            </c:if>
                            <div class="aw-columns">
                                <section class="aw-panel">
                                    <div class="aw-panel-heading">
                                        <h2>Assignment Scopes</h2><span class="aw-muted">${scopes.size()} scopes</span>
                                    </div>
                                    <c:forEach var="scope" items="${scopes}">
                                        <article class="aw-scope">
                                            <div class="aw-item-heading">
                                                <h3><c:out value="${scope.title}"/></h3>
                                            </div>
                                            <div class="aw-text"><c:out value="${scope.description}" default="No learning objectives provided."/></div>
                                        </article>
                                    </c:forEach>
                                    <c:if test="${empty scopes}">
                                        <p class="aw-empty">No scopes have been added to this assignment yet.</p>
                                    </c:if>
                                </section>
                                <section class="aw-panel">
                                    <div class="aw-panel-heading">
                                        <h2>My Tasks</h2><span class="aw-muted">${tasks.size()} tasks</span>
                                    </div>
                                    <c:forEach var="task" items="${tasks}">
                                        <article class="aw-task">
                                            <div class="aw-item-heading">
                                                <h3><c:out value="${task.taskName}"/></h3>
                                            </div>
                                            <div class="aw-text"><c:out value="${task.description}" default="No instructions provided."/></div>
                                        </article>
                                    </c:forEach>
                                    <c:if test="${empty tasks}">
                                        <p class="aw-empty">No tasks have been assigned to you for this assignment yet.
                                        </p>
                                    </c:if>
                                </section>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </main>
            </div>
        </div>
        <script defer src="${ctx}/static/js/sidebar-toggle.js"></script>
    </body>
</html>
