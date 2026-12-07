<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
        <c:set var="ctx" value="${pageContext.request.contextPath}" />
        <c:set var="classesUrl"
            value="${sessionScope.userRole == 'EXPERT' ? pageContext.request.contextPath.concat('/classes') : pageContext.request.contextPath.concat('/teacher/classes')}" />
        <!DOCTYPE html>
        <html lang="vi">

        <head>
            <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Students -
                <c:out value="${classItem.classCode}" /> - AMS
            </title>
            <link rel="stylesheet"
                href="${pageContext.request.contextPath}/static/css/app.css?v=sidebar-smooth-20261030">
            <style>
                .back-link {
                    display: inline-flex;
                    align-items: center;
                    gap: 6px;
                    color: var(--text-muted);
                    font-size: 13px;
                    font-weight: 500;
                    text-decoration: none;
                    margin-bottom: 20px;
                    transition: color .2s;
                }

                .back-link:hover {
                    color: var(--color-blue);
                }

                .student-avatar {
                    width: 36px;
                    height: 36px;
                    border-radius: 50%;
                    background: var(--color-blue-light);
                    color: var(--color-blue);
                    display: inline-flex;
                    align-items: center;
                    justify-content: center;
                    font-size: 13px;
                    font-weight: 700;
                    flex-shrink: 0;
                }

                .student-name-cell {
                    display: flex;
                    align-items: center;
                    gap: 10px;
                }

                .import-zone {
                    border: 2px dashed var(--border-color);
                    border-radius: var(--radius-md);
                    padding: 24px;
                    text-align: center;
                    background: #f8fafc;
                    transition: border-color .2s, background .2s;
                    cursor: pointer;
                }

                .import-zone:hover,
                .import-zone.drag-over {
                    border-color: var(--color-blue);
                    background: var(--color-blue-light);
                }

                .import-zone svg {
                    color: var(--text-light);
                    margin-bottom: 8px;
                }

                .import-zone p {
                    font-size: 13px;
                    color: var(--text-muted);
                    margin: 0;
                }

                .import-zone strong {
                    color: var(--color-blue);
                }

                .class-breadcrumb {
                    display: flex;
                    align-items: center;
                    gap: 8px;
                    font-size: 13px;
                    color: var(--text-muted);
                    margin-bottom: 4px;
                }

                .class-breadcrumb a {
                    color: var(--color-blue);
                    text-decoration: none;
                    font-weight: 500;
                }

                .class-breadcrumb a:hover {
                    text-decoration: underline;
                }

                .btn-warning-soft {
                    background: #fff7ed;
                    color: #c2410c;
                    border: 1px solid #fed7aa;
                    transition: all .2s;
                }

                .btn-warning-soft:hover {
                    background: #ffedd5;
                    color: #9a3412;
                    border-color: #fdba74;
                }

                .btn-success-soft {
                    background: #ecfdf5;
                    color: #047857;
                    border: 1px solid #a7f3d0;
                    transition: all .2s;
                }

                .btn-success-soft:hover {
                    background: #d1fae5;
                    color: #065f46;
                    border-color: #6ee7b7;
                }

                .action-cell {
                    display: inline-flex;
                    align-items: center;
                    gap: 6px;
                    justify-content: flex-end;
                }
            </style>
        </head>

        <body>
            <div class="app-layout">
                <aside class="app-sidebar">
                    <div class="sidebar-brand">
                        <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                            stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M22 10v6M2 10l10-5 10 5-10 5z" />
                            <path d="M6 12v5c3 3 9 3 12 0v-5" />
                        </svg>
                        <span>AMS</span>
                    </div>
                    <nav class="sidebar-nav">
                        <a href="${pageContext.request.contextPath}/dashboard" class="nav-item">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
                                stroke-linecap="round" stroke-linejoin="round">
                                <path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z" />
                                <polyline points="9 22 9 12 15 12 15 22" />
                            </svg>
                            <span>Dashboard</span>
                        </a>
                        <a href="${classesUrl}" class="nav-item active">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
                                stroke-linecap="round" stroke-linejoin="round">
                                <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                <circle cx="9" cy="7" r="4" />
                                <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
                                <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                            </svg>
                            <span>Classes</span>
                        </a>
                        <a href="${pageContext.request.contextPath}/teacher/assignments" class="nav-item">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
                                stroke-linecap="round" stroke-linejoin="round">
                                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
                                <polyline points="14 2 14 8 20 8" />
                                <line x1="16" y1="13" x2="8" y2="13" />
                                <line x1="16" y1="17" x2="8" y2="17" />
                                <polyline points="10 9 9 9 8 9" />
                            </svg>
                            <span>Assignments</span>
                        </a>

                        <a href="${pageContext.request.contextPath}/curriculum" class="nav-item">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
                                stroke-linecap="round" stroke-linejoin="round">
                                <rect x="3" y="4" width="18" height="18" rx="2" ry="2" />
                                <line x1="16" y1="2" x2="16" y2="6" />
                                <line x1="8" y1="2" x2="8" y2="6" />
                                <line x1="3" y1="10" x2="21" y2="10" />
                            </svg>
                            <span>Curriculum</span>
                        </a>

                    </nav>
                </aside>

                <div class="app-main">
                    <header class="app-topbar">
                        <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
                    </header>

                    <main class="page-container">
                        <!-- Breadcrumb -->
                        <div class="class-breadcrumb">
                            <a href="${classesUrl}">Classes</a>
                            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                stroke-width="2">
                                <polyline points="9 18 15 12 9 6" />
                            </svg>
                            <a href="${pageContext.request.contextPath}/teacher/class/detail?id=${classItem.classId}">
                                <c:out value="${classItem.classCode}" />
                            </a>
                            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                stroke-width="2">
                                <polyline points="9 18 15 12 9 6" />
                            </svg>
                            <span>Student Management</span>
                        </div>

                        <!-- Page Header -->
                        <div class="page-header">
                            <div class="page-title-group">
                                <h1>Student Management</h1>
                                <p>Manage enrolled students for class <strong>
                                        <c:out value="${classItem.classCode} - ${classItem.className}" />
                                    </strong></p>
                            </div>
                            <div style="display:flex;gap:10px;">
                                <a href="${pageContext.request.contextPath}/teacher/class/detail?id=${classItem.classId}"
                                    class="btn btn-secondary">
                                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                        stroke-width="2">
                                        <polyline points="15 18 9 12 15 6" />
                                    </svg>
                                    Back to Detail
                                </a>
                                <%-- Chỉ Expert mới thêm và import được sinh viên --%>
                                    <c:if test="${canAddRemoveStudents}">
                                        <button class="btn btn-primary" onclick="openAddModal()">
                                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2.5">
                                                <line x1="12" y1="5" x2="12" y2="19" />
                                                <line x1="5" y1="12" x2="19" y2="12" />
                                            </svg>
                                            Add Student
                                        </button>
                                        <a href="${pageContext.request.contextPath}/teacher/class/students/import?classId=${classItem.classId}"
                                            class="btn btn-secondary"
                                            style="display:inline-flex; align-items:center; gap:6px; text-decoration:none;">
                                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2">
                                                <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" />
                                                <polyline points="17 8 12 3 7 8" />
                                                <line x1="12" y1="3" x2="12" y2="15" />
                                            </svg>
                                            Import Excel
                                        </a>
                                    </c:if>
                            </div>
                        </div>

                        <!-- Flash -->
                        <c:if test="${not empty flashSuccess}">
                            <div class="alert-toast alert-success" style="margin-bottom:20px;"><span>&#10003;
                                    <c:out value="${flashSuccess}" />
                                </span></div>
                        </c:if>
                        <c:if test="${not empty flashError}">
                            <div class="alert-toast alert-error" style="margin-bottom:20px;"><span>&#10005;
                                    <c:out value="${flashError}" />
                                </span></div>
                        </c:if>

                        <!-- Import error details -->
                        <c:if test="${not empty flashImportErrors}">
                            <div class="import-error-box"
                                style="margin-bottom:24px;border:1px solid #fca5a5;background:#fff5f5;border-radius:12px;padding:16px 20px;box-shadow:0 4px 12px rgba(239,68,68,0.08);">
                                <div
                                    style="display:flex;align-items:center;justify-content:space-between;margin-bottom:12px;border-bottom:1px solid #fee2e2;padding-bottom:10px;">
                                    <div style="display:flex;align-items:center;gap:10px;">
                                        <span
                                            style="display:inline-flex;align-items:center;justify-content:center;width:24px;height:24px;border-radius:50%;background:#ef4444;color:#fff;font-weight:bold;font-size:13px;">!</span>
                                        <strong style="color:#991b1b;font-size:14.5px;">Accounts could not be added to
                                            the class (${flashImportErrors.size()} errors):</strong>
                                    </div>
                                    <button type="button"
                                        onclick="this.closest('.import-error-box').style.display='none'"
                                        style="background:none;border:none;color:#991b1b;font-size:20px;cursor:pointer;line-height:1;padding:0 4px;"
                                        title="Close">&times;</button>
                                </div>
                                <div style="max-height:220px;overflow-y:auto;padding-right:8px;">
                                    <ul
                                        style="margin:0;padding-left:20px;color:#7f1d1d;font-size:13px;line-height:1.7;">
                                        <c:forEach var="err" items="${flashImportErrors}">
                                            <li style="margin-bottom:5px;">
                                                <strong>Row ${err.rowNumber}:
                                                    <c:out value="${err.username}" />
                                                </strong> —
                                                <c:out value="${err.reason}" />
                                            </li>
                                        </c:forEach>
                                    </ul>
                                </div>
                            </div>
                        </c:if>

                        <!-- Compute Active and Inactive counts -->
                        <c:set var="activeCount" value="0" />
                        <c:set var="inactiveCount" value="0" />
                        <c:if test="${not empty students}">
                            <c:forEach var="s" items="${students}">
                                <c:choose>
                                    <c:when test="${s.enrollmentStatus == 'ACTIVE'}">
                                        <c:set var="activeCount" value="${activeCount + 1}" />
                                    </c:when>
                                    <c:otherwise>
                                        <c:set var="inactiveCount" value="${inactiveCount + 1}" />
                                    </c:otherwise>
                                </c:choose>
                            </c:forEach>
                        </c:if>

                        <!-- Stats -->
                        <div class="stats-grid"
                            style="grid-template-columns:repeat(auto-fit, minmax(200px, 1fr));margin-bottom:24px;">
                            <div class="stat-card">
                                <div class="stat-icon blue">
                                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                        <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                        <circle cx="9" cy="7" r="4" />
                                    </svg>
                                </div>
                                <div class="stat-info">
                                    <span class="stat-label">Total Enrolled</span>
                                    <span class="stat-value">
                                        <c:choose>
                                            <c:when test="${not empty students}">${students.size()}</c:when>
                                            <c:otherwise>0</c:otherwise>
                                        </c:choose>
                                    </span>
                                </div>
                            </div>
                            <div class="stat-card">
                                <div class="stat-icon green">
                                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                        <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" />
                                        <polyline points="22 4 12 14.01 9 11.01" />
                                    </svg>
                                </div>
                                <div class="stat-info">
                                    <span class="stat-label">Active</span>
                                    <span class="stat-value"
                                        style="color:var(--color-green-dark);">${activeCount}</span>
                                </div>
                            </div>
                            <div class="stat-card">
                                <div class="stat-icon yellow">
                                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                        <circle cx="12" cy="12" r="10" />
                                        <line x1="12" y1="8" x2="12" y2="12" />
                                        <line x1="12" y1="16" x2="12.01" y2="16" />
                                    </svg>
                                </div>
                                <div class="stat-info">
                                    <span class="stat-label">Inactive</span>
                                    <span class="stat-value" style="color:#b45309;">${inactiveCount}</span>
                                </div>
                            </div>
                            <div class="stat-card">
                                <div class="stat-icon purple">
                                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                        <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20" />
                                        <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z" />
                                    </svg>
                                </div>
                                <div class="stat-info">
                                    <span class="stat-label">Class Status</span>
                                    <span class="stat-value" style="font-size:18px;color:var(--color-purple);">
                                        <c:out value="${classItem.status}" />
                                    </span>
                                </div>
                            </div>
                        </div>

                        <!-- Student Table Card -->
                        <div class="content-card">
                            <div class="card-header" style="flex-wrap:wrap;gap:12px;">
                                <span class="card-title">Enrolled Students</span>
                                <form method="get" action="${pageContext.request.contextPath}/teacher/class/students"
                                    style="display:flex;align-items:center;gap:8px;margin:0;">
                                    <input type="hidden" name="classId" value="${classItem.classId}">
                                    <div class="search-input-wrap" style="width:280px;">
                                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
                                            stroke-linecap="round" stroke-linejoin="round">
                                            <circle cx="11" cy="11" r="8" />
                                            <line x1="21" y1="21" x2="16.65" y2="16.65" />
                                        </svg>
                                        <input type="search" id="studentSearch" name="keyword"
                                            value="<c:out value='${keyword}'/>" class="search-input"
                                            placeholder="Search by name, code or email...">
                                    </div>
                                    <c:if test="${not empty keyword}">
                                        <a href="${pageContext.request.contextPath}/teacher/class/students?classId=${classItem.classId}"
                                            class="btn btn-secondary btn-sm" title="Clear search">Clear</a>
                                    </c:if>
                                </form>
                            </div>
                            <div class="table-responsive">
                                <table class="data-table" id="studentsTable">
                                    <thead>
                                        <tr>
                                            <th style="width:48px;">#</th>
                                            <th class="sortable-col" data-col="1"
                                                style="cursor:pointer;user-select:none;">Student ID <span
                                                    class="sort-icon">&#8597;</span></th>
                                            <th class="sortable-col" data-col="2"
                                                style="cursor:pointer;user-select:none;">Full Name <span
                                                    class="sort-icon">&#8597;</span></th>
                                            <th class="sortable-col" data-col="3"
                                                style="cursor:pointer;user-select:none;">Email <span
                                                    class="sort-icon">&#8597;</span></th>
                                            <th class="sortable-col" data-col="4"
                                                style="cursor:pointer;user-select:none;">Status <span
                                                    class="sort-icon">&#8597;</span></th>
                                            <th style="text-align:right;">Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:choose>
                                            <c:when test="${empty students}">
                                                <tr>
                                                    <td colspan="6"
                                                        style="text-align:center;padding:56px 0;color:var(--text-muted);">
                                                        <svg width="40" height="40" viewBox="0 0 24 24" fill="none"
                                                            stroke="currentColor" stroke-width="1.5"
                                                            style="color:var(--text-light);display:block;margin:0 auto 12px;">
                                                            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                                            <circle cx="9" cy="7" r="4" />
                                                            <line x1="23" y1="11" x2="17" y2="11" />
                                                        </svg>
                                                        <p style="margin:0;">
                                                            <c:choose>
                                                                <c:when test="${not empty keyword}">No students found
                                                                    matching your search.</c:when>
                                                                <c:otherwise>No students enrolled in this class yet.
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </p>
                                                        <c:if test="${empty keyword and canAddRemoveStudents}">
                                                            <button onclick="openAddModal()"
                                                                class="btn btn-primary btn-sm"
                                                                style="margin-top:12px;">Add First Student</button>
                                                        </c:if>
                                                    </td>
                                                </tr>
                                            </c:when>
                                            <c:otherwise>
                                                <c:forEach var="stu" items="${students}" varStatus="loop">
                                                    <tr>
                                                        <td style="color:var(--text-light);width:48px;">${loop.count}
                                                        </td>
                                                        <td
                                                            style="font-family:monospace;font-size:13px;font-weight:600;color:var(--color-blue);">
                                                            <c:out value="${stu.username}" />
                                                        </td>
                                                        <td>
                                                            <div class="student-name-cell">
                                                                <div class="student-avatar">
                                                                    <c:out
                                                                        value="${not empty stu.fullName ? stu.fullName.substring(0,1).toUpperCase() : stu.username.substring(0,1).toUpperCase()}" />
                                                                </div>
                                                                <div>
                                                                    <a href="${pageContext.request.contextPath}/teacher/class/student/detail?classId=${classItem.classId}&studentId=${stu.studentId}"
                                                                        style="font-weight:600;color:var(--text-primary);text-decoration:none;"
                                                                        class="student-link"
                                                                        title="View & Edit Student Details">
                                                                        <c:out
                                                                            value="${not empty stu.fullName ? stu.fullName : stu.username}" />
                                                                    </a>
                                                                </div>
                                                            </div>
                                                        </td>
                                                        <td style="color:var(--text-muted);">
                                                            <c:out value="${stu.email}" />
                                                        </td>
                                                        <td>
                                                            <span
                                                                class="badge badge-${stu.enrollmentStatus != null ? stu.enrollmentStatus.toLowerCase() : 'active'}">
                                                                <c:choose>
                                                                    <c:when test="${stu.enrollmentStatus == 'ACTIVE'}">
                                                                        Active</c:when>
                                                                    <c:when
                                                                        test="${stu.enrollmentStatus == 'INACTIVE'}">
                                                                        Inactive</c:when>
                                                                    <c:otherwise>
                                                                        <c:out
                                                                            value="${stu.enrollmentStatus != null ? stu.enrollmentStatus : 'ACTIVE'}" />
                                                                    </c:otherwise>
                                                                </c:choose>
                                                            </span>
                                                        </td>
                                                        <td style="text-align:right;">
                                                            <div class="action-cell">
                                                                <a href="${pageContext.request.contextPath}/teacher/class/student/detail?classId=${classItem.classId}&studentId=${stu.studentId}"
                                                                    class="btn btn-secondary btn-sm"
                                                                    title="View & Edit Details">
                                                                    <svg width="13" height="13" viewBox="0 0 24 24"
                                                                        fill="none" stroke="currentColor"
                                                                        stroke-width="2">
                                                                        <circle cx="12" cy="12" r="10" />
                                                                        <line x1="12" y1="16" x2="12" y2="12" />
                                                                        <line x1="12" y1="8" x2="12.01" y2="8" />
                                                                    </svg>
                                                                    Detail
                                                                </a>
                                                                <c:if test="${canEditStudents}">
                                                                    <c:choose>
                                                                        <c:when
                                                                            test="${stu.enrollmentStatus == 'ACTIVE'}">
                                                                            <form method="post"
                                                                                action="${pageContext.request.contextPath}/teacher/class/students"
                                                                                style="display:inline;margin:0;"
                                                                                onsubmit="return confirm('Deactivate student \x27<c:out value="
                                                                                ${stu.username}" />\x27 in this
                                                                            class?');">
                                                                            <input type="hidden" name="action"
                                                                                value="toggleStatus">
                                                                            <input type="hidden" name="classId"
                                                                                value="${classItem.classId}">
                                                                            <input type="hidden" name="studentId"
                                                                                value="${stu.studentId}">
                                                                            <input type="hidden" name="targetStatus"
                                                                                value="INACTIVE">
                                                                            <button type="submit"
                                                                                class="btn btn-warning-soft btn-sm"
                                                                                title="Mark student as Inactive">
                                                                                <svg width="13" height="13"
                                                                                    viewBox="0 0 24 24" fill="none"
                                                                                    stroke="currentColor"
                                                                                    stroke-width="2">
                                                                                    <circle cx="12" cy="12" r="10" />
                                                                                    <line x1="4.93" y1="4.93" x2="19.07"
                                                                                        y2="19.07" />
                                                                                </svg>
                                                                                Deactivate
                                                                            </button>
                                                                            </form>
                                                                        </c:when>
                                                                        <c:otherwise>
                                                                            <form method="post"
                                                                                action="${pageContext.request.contextPath}/teacher/class/students"
                                                                                style="display:inline;margin:0;"
                                                                                onsubmit="return confirm('Re-activate student \x27<c:out value="
                                                                                ${stu.username}" />\x27 in this
                                                                            class?');">
                                                                            <input type="hidden" name="action"
                                                                                value="toggleStatus">
                                                                            <input type="hidden" name="classId"
                                                                                value="${classItem.classId}">
                                                                            <input type="hidden" name="studentId"
                                                                                value="${stu.studentId}">
                                                                            <input type="hidden" name="targetStatus"
                                                                                value="ACTIVE">
                                                                            <button type="submit"
                                                                                class="btn btn-success-soft btn-sm"
                                                                                title="Re-activate student">
                                                                                <svg width="13" height="13"
                                                                                    viewBox="0 0 24 24" fill="none"
                                                                                    stroke="currentColor"
                                                                                    stroke-width="2">
                                                                                    <path
                                                                                        d="M22 11.08V12a10 10 0 1 1-5.93-9.14" />
                                                                                    <polyline
                                                                                        points="22 4 12 14.01 9 11.01" />
                                                                                </svg>
                                                                                Activate
                                                                            </button>
                                                                            </form>
                                                                        </c:otherwise>
                                                                    </c:choose>
                                                                </c:if>
                                                            </div>
                                                        </td>
                                                    </tr>
                                                </c:forEach>
                                            </c:otherwise>
                                        </c:choose>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </main>
                </div>
            </div>

            <%-- Chỉ Expert mới thấy modal thêm và import sinh viên --%>
                <c:if test="${canAddRemoveStudents}">

                    <!-- Add Student Modal -->
                    <div class="modal-overlay" id="addModal">
                        <div class="modal-dialog">
                            <div class="modal-header">
                                <h3 class="modal-title">Add Student to Class</h3>
                                <button class="modal-close" onclick="closeAddModal()">&times;</button>
                            </div>
                            <form method="post" action="${pageContext.request.contextPath}/teacher/class/students">
                                <input type="hidden" name="action" value="add">
                                <input type="hidden" name="classId" value="${classItem.classId}">
                                <div class="modal-body">
                                    <div class="form-group" style="margin-bottom:0;">
                                        <label class="form-label" for="addUsername">Student Username / Student ID
                                            *</label>
                                        <input type="text" id="addUsername" name="username" class="form-control"
                                            placeholder="e.g. SE123456" required autocomplete="off">
                                        <div style="font-size:12px;color:var(--text-muted);margin-top:6px;">
                                            &#9432; The student must already have an active account in the AMS
                                            system.<br>
                                            If the student does not exist, please have them register or ask the
                                            Administrator to create an account first.
                                        </div>
                                    </div>
                                </div>
                                <div class="modal-footer">
                                    <button type="button" class="btn btn-secondary"
                                        onclick="closeAddModal()">Cancel</button>
                                    <button type="submit" class="btn btn-primary">Add Student</button>
                                </div>
                            </form>
                        </div>
                    </div>

                </c:if><%-- end canAddRemoveStudents --%>

                    <script>
                        function openAddModal() { var m = document.getElementById('addModal'); if (m) m.classList.add('open'); }
                        function closeAddModal() { var m = document.getElementById('addModal'); if (m) m.classList.remove('open'); }

                        window.addEventListener('DOMContentLoaded', function () {
                            var params = new URLSearchParams(window.location.search);
                            if (params.get('openAdd') === 'true' || window.location.hash === '#add') {
                                openAddModal();
                            }
                        });

                        window.onclick = function (e) {
                            if (e.target === document.getElementById('addModal')) closeAddModal();
                        };

                        document.getElementById('studentSearch').addEventListener('input', function () {
                            var q = this.value.toLowerCase().trim();
                            document.querySelectorAll('#studentsTable tbody tr').forEach(function (row) {
                                row.style.display = (q === '' || row.innerText.toLowerCase().includes(q)) ? '' : 'none';
                            });
                        });
                    </script>
                    <script src="${pageContext.request.contextPath}/static/js/table-pagination.js"></script>
                    <script>
                        // Sort table when clicking column headers
                        (function () {
                            var table = document.getElementById('studentsTable');
                            if (!table) return;
                            var headers = table.querySelectorAll('th.sortable-col');
                            var sortDir = {};
                            headers.forEach(function (th) {
                                th.addEventListener('click', function () {
                                    var col = parseInt(th.getAttribute('data-col'));
                                    var dir = sortDir[col] === 'asc' ? 'desc' : 'asc';
                                    sortDir[col] = dir;
                                    // Reset all icons
                                    headers.forEach(function (h) { h.querySelector('.sort-icon').innerHTML = '&#8597;'; });
                                    th.querySelector('.sort-icon').innerHTML = dir === 'asc' ? '&#8593;' : '&#8595;';
                                    var tbody = table.querySelector('tbody');
                                    var rows = Array.from(tbody.querySelectorAll('tr'));
                                    rows.sort(function (a, b) {
                                        var aCell = a.cells[col] ? a.cells[col].innerText.trim() : '';
                                        var bCell = b.cells[col] ? b.cells[col].innerText.trim() : '';
                                        return dir === 'asc' ? aCell.localeCompare(bCell) : bCell.localeCompare(aCell);
                                    });
                                    rows.forEach(function (r) { tbody.appendChild(r); });
                                    // Renumber
                                    var numRows = tbody.querySelectorAll('tr');
                                    var n = 1;
                                    numRows.forEach(function (r) {
                                        if (r.cells[0]) r.cells[0].textContent = n++;
                                    });
                                });
                            });
                        })();
                    </script>
                    <script defer
                        src="${pageContext.request.contextPath}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
        </body>

        </html>