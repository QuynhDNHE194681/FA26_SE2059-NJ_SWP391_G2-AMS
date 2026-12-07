<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>
            <c:choose>
                <c:when test="${isNew}">Create Template</c:when>
                <c:otherwise>Template details</c:otherwise>
            </c:choose> | AMS Expert
        </title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css?v=sidebar-smooth-20261030">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/ams-sidebar.css?v=20261021">
        <link rel="stylesheet"
            href="${pageContext.request.contextPath}/static/css/expert-dashboard.css?v=sidebar-sync-20261108">
        <script defer src="${pageContext.request.contextPath}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
        <script defer src="${pageContext.request.contextPath}/static/js/expert-dashboard.js"></script>
        <script defer src="${pageContext.request.contextPath}/static/js/expert-template.js"></script>
    </head>
    <body class="expert-page">
        <div class="app-layout">
            <%@ include file="taskbarexpert.jsp" %>
            <div class="app-main">
                <%@ include file="headerexpert.jsp" %>
                <main class="page-container expert-content">
                    <a class="expert-text-link" href="${pageContext.request.contextPath}/expert/templates">&larr; Back
                        to template library</a>

                    <div class="expert-page-heading">
                        <div>
                            <p class="expert-eyebrow">TEMPLATE MANAGEMENT</p>
                            <h1>
                                <c:choose>
                                    <c:when test="${isNew}">Create Assignment Template</c:when>
                                    <c:otherwise>Template details</c:otherwise>
                                </c:choose>
                            </h1>
                        </div>
                        <c:if test="${not isNew}">
                            <span class="expert-subject-code"><c:out value="${template.subjectCode}"/></span>
                        </c:if>
                    </div>

                    <c:if test="${param.saved == '1'}">
                        <p class="expert-message success" role="status">Template changes saved successfully.</p>
                    </c:if>
                    <c:if test="${not empty error}">
                        <p class="expert-message error" role="alert"><c:out value="${error}"/></p>
                    </c:if>

                    <section class="expert-panel expert-edit-panel">
                        <c:choose>
                            <c:when test="${isNew}">
                                <h2>New Assignment Template</h2>
                                <p class="expert-muted">Create a reusable assignment template for your assigned
                                    subjects.</p>
                            </c:when>
                            <c:otherwise>
                                <h2><c:out value="${template.subjectName}"/></h2>
                                <p class="expert-muted">Last updated: <c:out value="${template.updatedAtText}"/></p>
                            </c:otherwise>
                        </c:choose>

                        <%-- expert-template.jsp --> ExpertTemplateController.doPost() --> ExpertTemplateService --> ExpertDashboardDAO --%>
                        <form method="post" action="${pageContext.request.contextPath}/expert/template"
                            class="expert-edit-form">
                            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                            <input type="hidden" name="id" value="${isNew ? '0' : template.id}">

                            <c:choose>
                                <c:when test="${isNew}">
                                    <label for="template-subject">Subject <span aria-hidden="true">*</span></label>
                                    <select id="template-subject" name="subjectId" required>
                                        <option value="">-- Select an assigned subject --</option>
                                        <c:forEach var="sub" items="${assignedSubjects}">
                                            <option value="${sub.id}" <c:if test="${selectedSubjectId == sub.id}">
                                                selected</c:if>>
                                                <c:out value="${sub.code}"/> - <c:out value="${sub.name}"/>
                                            </option>
                                        </c:forEach>
                                    </select>
                                </c:when>
                                <c:otherwise>
                                    <input type="hidden" name="subjectId" value="${template.subjectId}">
                                </c:otherwise>
                            </c:choose>

                            <label for="template-name">Template name <span aria-hidden="true">*</span></label>
                            <input id="template-name" name="name" maxlength="200" required value="<c:out value='${templateName}'/>"
                                placeholder="e.g. Lab 1 - Web Fundamentals">

                            <label for="template-description">Description</label>
                            <textarea id="template-description" name="description" maxlength="1000" rows="3" placeholder="Provide instructions or overview of the assignment..."><c:out value="${templateDescription}"/></textarea>

                            <label for="template-rubric">Rubric</label>
                            <textarea id="template-rubric" name="rubric" maxlength="5000" rows="7" placeholder="Evaluation criteria or rubric guide..."><c:out value="${templateRubric}"/></textarea>

                            <label for="template-status">Status</label>
                            <select id="template-status" name="status" required>
                                <option value="DRAFT" <c:if test="${templateStatus == 'DRAFT'}">selected</c:if>>Draft
                                </option>
                                <option value="ACTIVE" <c:if test="${templateStatus == 'ACTIVE'}">selected</c:if>>Active
                                </option>
                                <option value="INACTIVE" <c:if test="${templateStatus == 'INACTIVE'}">selected</c:if>
                                    >Inactive</option>
                            </select>

                            <p id="template-save-status" class="expert-muted" role="status" aria-live="polite"></p>

                            <div class="expert-edit-actions">
                                <a class="expert-button secondary"
                                    href="${pageContext.request.contextPath}/expert/templates">Back</a>
                                <button class="expert-button" type="submit">
                                    <c:choose>
                                        <c:when test="${isNew}">Create Template</c:when>
                                        <c:otherwise>Save changes</c:otherwise>
                                    </c:choose>
                                </button>
                            </div>
                        </form>
                    </section>
                </main>
            </div>
        </div>
    </body>
</html>
