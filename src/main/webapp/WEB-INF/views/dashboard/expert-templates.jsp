<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Assignment Templates | AMS Expert</title>
        <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css?v=sidebar-smooth-20261030">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/expert-dashboard.css">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/expert-templates.css">
        <script defer src="${pageContext.request.contextPath}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
        <script defer src="${pageContext.request.contextPath}/static/js/expert-templates.js"></script>
    </head>
    <body class="expert-page">
        <div class="app-layout">
            <%@ include file="taskbarexpert.jsp" %>
            <div class="app-main">
                <%@ include file="headerexpert.jsp" %>
                <main class="page-container expert-content expert-template-library">
                    <p class="expert-eyebrow">EXPERT / SUBJECT ASSIGNMENTS</p>
                    <div class="template-library-heading">
                        <div>
                            <h1>Assignment Templates</h1>
                            <p>Templates for your active assigned subjects. Active templates can be used to create
                                Assignments.</p>
                        </div>
                        <a class="template-primary-button"
                            href="${pageContext.request.contextPath}/expert/template/create">+ Create Template</a>
                    </div>

                    <c:if test="${param.result == 'created'}">
                        <div class="expert-message success" role="status">Template created successfully.</div>
                    </c:if>
                    <c:if test="${param.result == 'not-created'}">
                        <div class="expert-message error" role="alert">The selected subject is not assigned to your
                            account.</div>
                    </c:if>
                    <c:if test="${param.result == 'error'}">
                        <div class="expert-message error" role="alert">Could not create the template. Please try again.
                        </div>
                    </c:if>
                    <c:if test="${not empty param.error}">
                        <div class="expert-message error" role="alert"><c:out value="${param.error}"/></div>
                    </c:if>
                    <c:if test="${not empty loadError}">
                        <div class="expert-message error" role="alert"><c:out value="${loadError}"/></div>
                        <a class="expert-button" href="${pageContext.request.contextPath}/expert/templates">Reload
                            templates</a>
                    </c:if>

                    <c:if test="${empty loadError}">
                        <section class="template-library-card" aria-label="Assignment template list">
                            <div class="template-filters">
                                <label class="template-search"><span class="visually-hidden">Search</span><input
                                        id="template-search" type="search"
                                        placeholder="Search template name or subject..."></label>
                                <label><span class="visually-hidden">Subject</span><select id="template-subject-filter">
                                        <option value="">All assigned subjects</option>
                                        <c:forEach var="subject" items="${acceptedSubjects}">
                                            <option value="<c:out value='${subject.code}'/>"><c:out value="${subject.code}"/></option>
                                        </c:forEach>
                                    </select></label>
                                <label><span class="visually-hidden">Status</span><select id="template-status-filter">
                                        <option value="">All statuses</option>
                                        <option value="ACTIVE">Active</option>
                                        <option value="DRAFT">Draft</option>
                                        <option value="INACTIVE">Inactive</option>
                                    </select></label>
                                <button class="template-secondary-button" id="template-filter-button"
                                    type="button">Filter</button>
                                <button class="template-reset-button" id="template-reset-button"
                                    type="button">Reset</button>
                            </div>

                            <div class="template-table-wrap">
                                <table class="template-table">
                                    <thead>
                                        <tr>
                                            <th>Template</th>
                                            <th>Subject</th>
                                            <th>Status</th>
                                            <th>Updated</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody id="template-list">
                                        <c:forEach var="template" items="${templateItems}">
                                            <tr class="template-list-row" data-template-name="<c:out value='${template.name}'/>"
                                                data-subject="<c:out value='${template.subjectCode}'/>" data-status="<c:out value='${template.status}'/>">
                                                <td><strong><c:out value="${template.name}"/></strong><small><c:out value="${template.description}"/></small>
                                                </td>
                                                <td><c:out value="${template.subjectCode}"/></td>
                                                <td><span
                                                        class="template-status-badge ${template.statusClass}"><c:out value="${template.statusLabel}"/></span>
                                                </td>
                                                <td><c:out value="${template.updatedAtText}"/></td>
                                                <td><a class="template-row-link"
                                                        href="${pageContext.request.contextPath}/expert/template?id=${template.id}">View
                                                        / Edit</a></td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                            <div class="template-list-footer"><span
                                    id="template-result-count"><c:out value="${templateItems.size()}"/></span> templates</div>
                            <p class="template-no-results" id="template-no-results" <c:if
                                test="${not empty templateItems}">hidden
                    </c:if>>No templates found. Create a template for one of your accepted subjects.</p>
                    </section>
                    </c:if>
                    <footer class="expert-footer"><span>AMS · Assignment Management System</span><span>Expert
                            Workspace</span></footer>
                </main>
            </div>
        </div>
    </body>
</html>
