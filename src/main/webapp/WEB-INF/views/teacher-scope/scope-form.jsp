<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="locked" value="${readOnly or scopeReadOnly}" />
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>${empty scope ? 'Create' : 'View / Edit'} Scope - AMS</title>
        <link rel="icon" href="${ctx}/static/images/favicon.svg" type="image/svg+xml">
        <link rel="stylesheet" href="${ctx}/static/css/app.css?v=sidebar-smooth-20261030">
        <link rel="stylesheet" href="${ctx}/static/css/teacher-scope.css?v=20261124-square-rows">
    </head>
    <body>
        <div class="app-layout">
            <jsp:include page="/WEB-INF/views/common/account-sidebar.jsp" />
            <div class="app-main">
                <header class="app-topbar">
                    <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
                </header>
                <main class="page-container ts-page">
                    <a class="ts-back"
                        href="${ctx}/teacher/assignment/scopes?assignmentId=${assignment.assignment_id}">← Back to
                        Scopes</a>
                    <div class="page-header">
                        <div class="page-title-group">
                            <h1>${empty scope ? 'Create Scope' : (locked ? 'Scope Details' : 'Edit Scope')}</h1>
                            <p>Add learning objectives and reference materials as separate items.</p>
                        </div>
                    </div>
                    <%@ include file="assignment-context.jspf" %>
                    <c:if test="${scopeReadOnly and not readOnly}">
                        <div class="ts-notice">This scope is closed and read-only.</div>
                    </c:if>
                    <form class="content-card ts-editor" method="post" action="${ctx}/teacher/assignment/scope">
                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                        <input type="hidden" name="assignmentId" value="${assignment.assignment_id}">
                        <input type="hidden" name="scopeId" value="${scope.scope_id}">
                        <input type="hidden" name="action" value="save">
                        <fieldset ${locked ? 'disabled' : '' }>
                            <div class="ts-field"><label for="scope-title">Scope Title <span>*</span></label><input
                                    id="scope-title" name="title" required maxlength="200" value="<c:out value='${form.title}'/>">
                            </div>
                            <div class="ts-form-grid">
                                <div class="ts-field"><label>Applies To</label>
                                    <p>All students in this assignment’s class share this scope.</p>
                                </div>
                                <div class="ts-field"><label for="scope-status">Status <span>*</span></label>
                                    <select id="scope-status" name="status" required>
                                        <c:forTokens var="status" items="ACTIVE,DEFINED,INACTIVE,CLOSED" delims=",">
                                            <option value="${status}" ${form.status==status ? 'selected' : '' }>
                                                ${status}</option>
                                        </c:forTokens>
                                        <c:if test="${form.status == 'COMPLETED'}">
                                            <option selected value="COMPLETED">COMPLETED</option>
                                        </c:if>
                                    </select>
                                    <small>Closing a scope locks further changes to this scope.</small>
                                </div>
                            </div>
                            <section class="ts-field scope-item-section" data-items="objectives" data-max="2000">
                                <h3>Learning Objectives / Knowledge Scope</h3>
                                <div class="scope-item-list">
                                    <c:forEach var="item" items="${objectivesItems}" varStatus="row">
                                        <div class="scope-item-row">
                                            <span class="scope-item-number">${row.count}.</span>
                                            <input type="text" name="objectives" maxlength="2000"
                                                aria-label="Learning Objectives / Knowledge Scope item ${row.count}"
                                                value="<c:out value='${item}'/>">
                                            <button type="button" class="btn btn-secondary scope-remove-item"
                                                aria-label="Remove item">×</button>
                                        </div>
                                    </c:forEach>
                                </div>
                                <p class="scope-item-error" role="alert" hidden></p>
                                <button type="button" class="btn btn-secondary scope-add-item">+ Add item</button>
                                <small>Maximum 2000 characters in total. Up to 50 items.</small>
                            </section>
                            <section class="ts-field scope-item-section" data-items="references" data-max="4000">
                                <h3>Reference Materials</h3>
                                <div class="scope-item-list">
                                    <c:forEach var="item" items="${referencesItems}" varStatus="row">
                                        <div class="scope-item-row">
                                            <span class="scope-item-number">${row.count}.</span>
                                            <input type="text" name="references" maxlength="4000"
                                                aria-label="Reference Materials item ${row.count}"
                                                value="<c:out value='${item}'/>">
                                            <button type="button" class="btn btn-secondary scope-remove-item"
                                                aria-label="Remove item">×</button>
                                        </div>
                                    </c:forEach>
                                </div>
                                <p class="scope-item-error" role="alert" hidden></p>
                                <button type="button" class="btn btn-secondary scope-add-item">+ Add item</button>
                                <small>Maximum 4000 characters in total. Up to 50 items.</small>
                            </section>
                        </fieldset>
                        <div class="ts-form-footer">
                            <a class="btn btn-secondary"
                                href="${ctx}/teacher/assignment/scopes?assignmentId=${assignment.assignment_id}">Back to
                                Scopes</a>
                            <c:if test="${not locked}"><button class="btn btn-primary" type="submit">Save Scope</button>
                            </c:if>
                        </div>
                    </form>
                </main>
            </div>
        </div>
        <script defer src="${ctx}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
        <script defer src="${ctx}/static/js/scope-items.js"></script>
    </body>
</html>
