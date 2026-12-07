<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="expertRows" value="${dashboard.templates}" />
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Template Library | AMS Expert</title>
        <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css?v=sidebar-smooth-20261030">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/ams-sidebar.css?v=20261021">
        <link rel="stylesheet"
            href="${pageContext.request.contextPath}/static/css/expert-dashboard.css?v=layout-width-20261123">
        <script defer src="${pageContext.request.contextPath}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
        <script defer src="${pageContext.request.contextPath}/static/js/expert-dashboard.js"></script>
    </head>
    <body class="expert-page">
        <div class="app-layout">
            <%@ include file="taskbarexpert.jsp" %>
            <div class="app-main">
                <%@ include file="headerexpert.jsp" %>
                <main class="page-container expert-content" id="main-content">
                    <div class="expert-page-heading">
                        <div>
                            <p class="expert-eyebrow">EXPERT WORKSPACE</p>
                            <h1>Template library</h1>
                        </div>
                        <c:url var="expertDashboardUrl" value="/expert/dashboard">
                            <c:if test="${dashboard.semesterId > 0}">
                                <c:param name="semesterId" value="${dashboard.semesterId}" />
                            </c:if>
                            <c:if test="${dashboard.subjectId > 0}">
                                <c:param name="subjectId" value="${dashboard.subjectId}" />
                            </c:if>
                        </c:url>
                        <div style="display:flex;align-items:center;gap:18px;flex-wrap:wrap">
                            <a class="expert-text-link" href="<c:out value='${expertDashboardUrl}'/>">← Back to dashboard</a>
                            <a class="expert-button" href="${pageContext.request.contextPath}/expert/template/create">+
                                Create Template</a>
                        </div>
                    </div>
                    <c:if test="${param.result == 'created'}">
                        <p class="expert-message success" role="status">Template created successfully.</p>
                    </c:if>
                    <c:choose>
                        <c:when test="${not empty loadError}">
                            <div class="expert-message error" role="alert"><c:out value="${loadError}"/></div>
                            <a class="expert-button" href="${pageContext.request.contextPath}/expert/templates">Reload
                                templates</a>
                        </c:when>
                        <c:otherwise>
                            <%@ include file="expert-overview-filters.jspf" %>
                            <p class="expert-filter-note">Browse templates for your assigned subjects. The Classes
                                column shows where each template is used in the selected semester.</p>
                            <section class="expert-panel" id="all-templates" aria-labelledby="expert-recent-title">
                                <div class="expert-panel-heading">
                                    <div>
                                        <h2 id="expert-recent-title">All templates</h2>
                                        <p>Sorted by most recently updated · <c:out value="${dashboard.semesterName}"/></p>
                                    </div>

                                </div>
                                <c:choose>
                                    <c:when test="${empty expertRows}">
                                        <div class="expert-empty">
                                            <svg class="expert-icon" aria-hidden="true">
                                                <use href="#ex-file" />
                                            </svg>
                                            <p>No templates for this semester or subject yet.</p><small>Templates will
                                                appear when they are available for your assigned subjects.</small>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="expert-table-scroll">
                                            <table class="expert-table">
                                                <thead>
                                                    <tr>
                                                        <th scope="col">Template name</th>
                                                        <th scope="col">Subject</th>
                                                        <th scope="col">Classes</th>
                                                        <th scope="col">Updated</th>
                                                        <th scope="col">Status</th>
                                                        <th scope="col">Actions</th>
                                                    </tr>
                                                </thead>
                                                <tbody>
                                                    <c:forEach var="template" items="${expertRows}">
                                                        <tr>
                                                            <td>
                                                                <div class="expert-template-name"><span
                                                                        class="expert-file-icon"><svg
                                                                            class="expert-icon" aria-hidden="true">
                                                                            <use href="#ex-file" />
                                                                        </svg></span><strong><c:out
                                                    value="${template.name}"/></strong>
                                                                </div>
                                                            </td>
                                                            <td><span
                                                                    class="expert-subject-code"><c:out
                                                value="${template.subjectCode}"/></span>
                                                            </td>
                                                            <td>
                                                                <c:choose>
                                                                    <c:when test="${empty template.classCodes}"><span
                                                                            class="expert-muted">Not used this
                                                                            semester</span></c:when>
                                                                    <c:otherwise><c:out
                                                value="${template.classCodes}"/></c:otherwise>
                                                                </c:choose>
                                                            </td>
                                                            <td class="expert-time"><c:out value="${template.updatedAtText}"/></td>
                                                            <td><span
                                                                    class="expert-status ${template.statusClass}"><i></i><c:out
                                                value="${template.statusLabel}"/></span>
                                                            </td>
                                                            <td><a class="expert-row-action"
                                                                    href="${pageContext.request.contextPath}/expert/template?id=${template.id}"
                                                                    aria-label="View or edit <c:out value='${template.name}'/>">
                                                                    <svg class="expert-icon" aria-hidden="true">
                                                                        <use href="#ex-edit" />
                                                                    </svg>
                                                                    View / Edit</a></td>
                                                        </tr>
                                                    </c:forEach>
                                                </tbody>
                                            </table>
                                        </div>
                                        <div class="expert-table-footer">Showing <c:out value="${expertRows.size()}"/>
                                            / ${dashboard.templateCount} templates
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </section>

                        </c:otherwise>
                    </c:choose>
                    <footer class="expert-footer">AMS · Assignment Management System <span>Expert Workspace</span>
                    </footer>
                </main>
            </div>
        </div>
    </body>
</html>
