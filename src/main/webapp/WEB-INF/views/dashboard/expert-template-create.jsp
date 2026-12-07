<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Create Template | AMS Expert</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css?v=sidebar-smooth-20261030">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/expert-dashboard.css">
        <link rel="stylesheet"
            href="${pageContext.request.contextPath}/static/css/expert-template-create.css?v=20261123-inline-3">
        <script defer src="${pageContext.request.contextPath}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
        <script defer src="${pageContext.request.contextPath}/static/js/expert-template-create.js?v=20261123-inline-3"></script>
    </head>
    <body class="expert-page">
        <div class="app-layout">
            <%@ include file="taskbarexpert.jsp" %>
            <div class="app-main">
                <%@ include file="headerexpert.jsp" %>
                <main class="page-container expert-content template-create-page">
                    <a class="expert-text-link" href="${pageContext.request.contextPath}/expert/templates">← Back to
                        Templates</a>
                    <h1>Create Template</h1>
                    <p class="expert-muted">A rubric requires unique criteria with positive points totaling exactly 10.
                    </p>
                    <c:if test="${not empty error}">
                        <p class="expert-message error" role="alert"><c:out value="${error}"/></p>
                    </c:if>
                    <form id="create-template-form" class="expert-panel template-create-card" method="post" novalidate
                        action="${pageContext.request.contextPath}/expert/template/create">
                        <h2>Template Details</h2>
                        <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                        <div class="template-create-body">
                            <div class="template-detail-grid">
                                <label>Template Name *<input name="name" maxlength="200" required
                                        value="<c:out value='${param.name}'/>"></label>
                                <label>Subject *<select name="subjectId" required>
                                        <option value="">Select a subject</option>
                                        <c:forEach var="subject" items="${subjects}">
                                            <option value="${subject.id}" ${param.subjectId==subject.id ? 'selected'
                                                : '' }><c:out value="${subject.code}"/> — <c:out value="${subject.name}"/></option>
                                        </c:forEach>
                                    </select></label>
                            </div>
                            <label>Description *<textarea name="description" maxlength="1000" required rows="4"><c:out value="${param.description}"/></textarea></label>
                            <label class="template-availability">Availability<select name="status" required>
                                    <option value="DRAFT" ${param.status !='ACTIVE' ? 'selected' : '' }>Draft</option>
                                    <option value="ACTIVE" ${param.status=='ACTIVE' ? 'selected' : '' }>Active</option>
                                </select></label>
                            <h3>Rubric · maximum 10 points</h3>
                            <div id="rubric-criteria">
                                <c:forEach var="criterion" items="${criteria}">
                                    <div class="rubric-row"><label>Criterion<input name="criterionName" required
                                                maxlength="200" value="<c:out value='${criterion.name}'/>"></label><label>Points<input
                                                name="criterionPoints" type="number" min="0.01" max="10" step="0.01"
                                                required value="<c:out value='${criterion.points}'/>"></label><button
                                            class="rubric-remove" type="button" aria-label="Remove criterion">×</button>
                                    </div>
                                </c:forEach>
                            </div>
                            <div class="rubric-summary"><button id="add-criterion" class="expert-button secondary"
                                    type="button">+ Add Criterion</button>
                                <div><output id="rubric-total" aria-live="polite">Total: 0 / 10</output>
                                    <p id="rubric-total-error" role="alert" hidden></p>
                                </div>
                            </div>
                            <p id="rubric-field-error" class="rubric-error" role="alert" hidden></p>
                            <c:if test="${empty subjects}">
                                <p class="rubric-error">No active, accepted subjects are assigned to your account.</p>
                            </c:if>
                            <div class="template-create-actions"><a class="expert-button secondary"
                                    href="${pageContext.request.contextPath}/expert/templates">Cancel</a><button
                                    type="submit" class="expert-button" ${empty subjects ? 'disabled' : '' }>Save
                                    Template</button></div>
                        </div>
                    </form>
                    <template id="rubric-row-template">
                        <div class="rubric-row"><label>Criterion<input name="criterionName" required
                                    maxlength="200"></label><label>Points<input name="criterionPoints" type="number"
                                    min="0.01" max="10" step="0.01" required value="1"></label><button
                                class="rubric-remove" type="button" aria-label="Remove criterion">×</button></div>
                    </template>
                </main>
            </div>
        </div>
    </body>
</html>
