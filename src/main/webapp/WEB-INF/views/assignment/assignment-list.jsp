<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
    <meta charset="UTF-8">
    <title>Assignment Management - AMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css?v=sidebar-smooth-20261030">
</head>
<body>
<div class="app-layout">
<!-- Sidebar Teacher chuẩn CSS app.css -->
    <aside class="app-sidebar">
        <div class="sidebar-brand">
            <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 10v6M2 10l10-5 10 5-10 5z"/><path d="M6 12v5c3 3 9 3 12 0v-5"/></svg>
            <span>AMS</span>
        </div>
        <nav class="sidebar-nav">
            <a href="${pageContext.request.contextPath}/dashboard" class="nav-item">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/></svg>
                <span>Dashboard</span>
            </a>
            <a href="${pageContext.request.contextPath}/teacher/classes" class="nav-item">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
                <span>Classes</span>
            </a>
            <a href="${pageContext.request.contextPath}/teacher/assignments" class="nav-item active">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/><polyline points="10 9 9 9 8 9"/></svg>
                <span>Assignments</span>
            </a>

            <a href="${pageContext.request.contextPath}/curriculum" class="nav-item">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
                <span>Curriculum</span>
            </a>
        </nav>
    </aside>
<!-- Main Content -->
<div class="app-main">
<header class="app-topbar">
    <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
</header>

<main class="page-container">
<div class="page-header">
    <div class="page-title-group">
        <h1>Assignment Management</h1>
        <p>Manage and create assignments for your classes</p>
    </div>
    <div style="display:flex;gap:8px;">
    <a href="${pageContext.request.contextPath}/teacher/assignment/detail" class="btn btn-primary">+ Create Assignment</a>
    <a href="${pageContext.request.contextPath}/teacher/votes" class="btn btn-secondary">Quản lý Vote</a>
    </div>
</div>

<c:if test="${not empty param.error}">
    <div class="alert-toast alert-error"><c:out value="${param.error}"/></div>
</c:if>
<c:if test="${not empty filterError}">
    <div class="alert-toast alert-error"><c:out value="${filterError}"/></div>
</c:if>

<div class="content-card">
<div class="card-header">
    <form method="get" action="${pageContext.request.contextPath}/teacher/assignments" class="filter-bar" style="width:100%;">
        <div class="search-input-wrap" style="flex:1;">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
            <input type="search" name="search" value="${param.search}" placeholder="Search assignment by title..." class="search-input">
        </div>
        <select name="status" class="filter-select">
            <option value="">Status: All</option>
            <option value="DRAFT" ${param.status == 'DRAFT' ? 'selected' : ''}>DRAFT</option>
            <option value="PUBLISHED" ${param.status == 'PUBLISHED' ? 'selected' : ''}>PUBLISHED</option>
            <option value="ACTIVE" ${param.status == 'ACTIVE' ? 'selected' : ''}>ACTIVE</option>
            <option value="CLOSED" ${param.status == 'CLOSED' ? 'selected' : ''}>CLOSED</option>
        </select>
        <select name="classId" class="filter-select" aria-label="Filter by class">
            <option value="">All classes</option>
            <c:forEach var="cls" items="${classes}">
                <option value="${cls.classId}" ${filterClassId == cls.classId ? 'selected' : ''}>
                    <c:out value="${cls.classCode}"/> - <c:out value="${cls.className}"/>
                </option>
            </c:forEach>
        </select>
        <select name="templateId" class="filter-select" aria-label="Filter by template">
            <option value="">All templates</option>
            <c:forEach var="template" items="${templates}">
                <option value="${template.templateId}" ${filterTemplateId == template.templateId ? 'selected' : ''}>
                    <c:out value="${template.templateName}"/>
                </option>
            </c:forEach>
        </select>
        <button type="submit" class="btn btn-secondary">Filter</button>
    </form>
</div>

<div class="table-responsive">
<table class="data-table" id="assignmentTable">
<thead>
<tr>
    <th>ID</th>
    <th>Assignment Title</th>
    <th>Class</th>
    <th>Start Date</th>
    <th>Due Date</th>
    <th>Status</th>
    <th>Actions</th>
</tr>
</thead>
<tbody>
<c:forEach var="a" items="${assignments}">
    <tr>
        <td>#ASM${a.assignmentId}</td>
        <td><strong><c:out value="${a.title}"/></strong></td>
        <td><strong><c:out value="${a.classCode}"/></strong><br><span style="color:var(--text-muted);"><c:out value="${a.className}"/></span></td>
        <td>${a.startDate}</td>
        <td>${a.dueDate}</td>
        <td><span class="badge badge-${a.status.toLowerCase()}">${a.status}</span></td>
        <td>
            <div class="table-actions">
                <a href="${pageContext.request.contextPath}/teacher/assignment/detail?id=${a.assignmentId}" class="btn btn-secondary btn-sm">Edit</a>
                <a href="${pageContext.request.contextPath}/teacher/assignment/scopes?assignmentId=${a.assignmentId}" class="btn btn-secondary btn-sm">Scope</a> <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/teacher/assignment/tasks?assignmentId=${a.assignmentId}">Assign Tasks</a>
                <a href="${pageContext.request.contextPath}/teacher/submissions?assignmentId=${a.assignmentId}" class="btn btn-primary btn-sm">Submissions</a>
                <form method="post" action="${pageContext.request.contextPath}/teacher/assignment/delete" style="display:inline; margin:0;"
                      onsubmit="return confirm('Bạn có chắc muốn xóa bài tập này? Bài tập đã có bài nộp sẽ không thể xóa.');">
                    <input type="hidden" name="id" value="${a.assignmentId}">
                    <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                </form>
            </div>
        </td>
    </tr>
</c:forEach>
<c:if test="${empty assignments}">
    <tr>
        <td colspan="7" style="text-align:center; padding: 40px; color: var(--text-muted);">
            Chưa có bài tập nào. Nhấn <strong>"+ Create Assignment"</strong> để tạo bài tập mới.
        </td>
    </tr>
</c:if>
</tbody>
</table>
</div>
</div>
</main>
</div>
<script defer src="${pageContext.request.contextPath}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
</body>
</html>
