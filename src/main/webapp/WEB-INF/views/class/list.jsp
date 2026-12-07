<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="isExpert" value="${sessionScope.userRole == 'EXPERT'}" />
<c:set var="canManageClass" value="${sessionScope.userRole == 'EXPERT'}" />
<c:set var="isStudent" value="${sessionScope.userRole == 'STUDENT'}" />
<!DOCTYPE html>
<html lang="vi">
<head>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:choose><c:when test="${canManageClass}">Class Management - AMS</c:when><c:otherwise>My Classes - AMS</c:otherwise></c:choose></title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css?v=sidebar-smooth-20261030">
    <link rel="stylesheet" href="${ctx}/static/css/ams-sidebar.css?v=20261021">
    <style>
        /* Modals & Dialogs */
        .modal-overlay {
            display: none;
            position: fixed;
            top: 0; left: 0; right: 0; bottom: 0;
            background: rgba(15, 23, 42, 0.55);
            backdrop-filter: blur(4px);
            z-index: 1000;
            align-items: center;
            justify-content: center;
            padding: 20px;
        }
        .modal-overlay.open { display: flex; }
        .modal-card {
            background: #fff;
            border-radius: 12px;
            width: 100%;
            max-width: 520px;
            box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
            overflow: hidden;
            animation: modalFadeIn 0.2s ease-out;
        }
        .modal-card.modal-fullscreen {
            max-width: 1120px;
            width: 94vw;
            max-height: 92vh;
            border-radius: 16px;
            display: flex;
            flex-direction: column;
            box-shadow: 0 25px 50px -12px rgba(15, 23, 42, 0.25);
        }
        .modal-fullscreen .modal-body {
            max-height: calc(92vh - 140px);
            padding: 28px 36px;
        }
        .form-grid-2col {
            display: grid;
            grid-template-columns: 1fr 1fr;
            column-gap: 28px;
            row-gap: 16px;
        }
        .form-grid-2col .form-row {
            margin-bottom: 0;
        }
        .form-col-full {
            grid-column: 1 / -1;
        }
        @keyframes modalFadeIn {
            from { opacity: 0; transform: scale(0.96); }
            to { opacity: 1; transform: scale(1); }
        }
        .modal-head {
            padding: 18px 24px;
            background: #f8fafc;
            border-bottom: 1px solid #e2e8f0;
            display: flex;
            align-items: center;
            justify-content: space-between;
        }
        .modal-head h3 { margin: 0; font-size: 17px; font-weight: 700; color: #1e293b; }
        .modal-close-btn {
            background: none; border: none; font-size: 22px; color: #94a3b8; cursor: pointer; line-height: 1;
        }
        .modal-close-btn:hover { color: #334155; }
        .modal-body { padding: 22px 24px; max-height: calc(85vh - 120px); overflow-y: auto; }
        .form-row { margin-bottom: 16px; }
        .form-row label { display: block; font-size: 13px; font-weight: 600; color: #334155; margin-bottom: 6px; }
        .form-control-input, .form-control-select, .form-control-textarea {
            width: 100%;
            padding: 10px 14px;
            border: 1px solid #cbd5e1;
            border-radius: 8px;
            font: inherit;
            font-size: 14px;
            color: #1e293b;
            box-sizing: border-box;
            background: #fff;
            transition: border-color .15s, box-shadow .15s;
        }
        .form-control-input:focus, .form-control-select:focus, .form-control-textarea:focus {
            outline: none;
            border-color: #2563eb;
            box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
        }
        .form-control-textarea { min-height: 160px; line-height: 1.6; resize: vertical; }
        .modal-foot {
            padding: 14px 24px;
            background: #f8fafc;
            border-top: 1px solid #e2e8f0;
            display: flex;
            justify-content: flex-end;
            gap: 10px;
        }
        .btn-cancel {
            padding: 8px 16px;
            border-radius: 6px;
            border: 1px solid #cbd5e1;
            background: #fff;
            color: #475569;
            font-size: 13px;
            font-weight: 600;
            cursor: pointer;
        }
        .btn-cancel:hover { background: #f1f5f9; }
        .btn-primary-act {
            padding: 8px 18px;
            border-radius: 6px;
            border: none;
            background: #2563eb;
            color: #fff;
            font-size: 13px;
            font-weight: 600;
            cursor: pointer;
        }
        .btn-primary-act:hover { background: #1d4ed8; }
        .filter-bar {
            display: flex;
            align-items: center;
            gap: 10px;
            flex-wrap: wrap;
        }
        .filter-select {
            padding: 7px 12px;
            border: 1px solid var(--border-color);
            border-radius: var(--radius-md);
            font-size: 13px;
            color: var(--text-primary);
            background: #fff;
            outline: none;
        }
        .btn-danger-outline {
            color: #dc2626;
            border-color: #fca5a5;
        }
        .btn-danger-outline:hover {
            background: #fef2f2;
            color: #b91c1c;
        }
    </style>
</head>
<body>

<div class="app-layout">
    <!-- Sidebar -->
    <aside class="app-sidebar">
        <div class="sidebar-brand">
            <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M22 10v6M2 10l10-5 10 5-10 5z"/>
                <path d="M6 12v5c3 3 9 3 12 0v-5"/>
            </svg>
            <span>AMS</span>
        </div>

        <nav class="sidebar-nav">
            <c:choose>
                <c:when test="${sessionScope.userRole == 'STUDENT'}">
                    <a href="${ctx}/dashboard" class="nav-item">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/>
                            <polyline points="9 22 9 12 15 12 15 22"/>
                        </svg>
                        <span>Dashboard</span>
                    </a>
                    <!-- My Class -->
                    <a href="${pageContext.request.contextPath}/classes" class="nav-item active">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
                        <span>My Class</span>
                    </a>
                    <a href="${ctx}/student/scopes" class="nav-item">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M4 19.5v-15A2.5 2.5 0 0 1 6.5 2H20v20H6.5a2.5 2.5 0 0 1-2.5-2.5Z"/>
                            <path d="M6 6h10"/><path d="M6 10h10"/>
                        </svg>
                        <span>Assignment Scope</span>
                    </a>

                    <a href="${ctx}/student/tasks" class="nav-item">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M9 11l3 3L22 4"/>
                            <path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"/>
                        </svg>
                        <span>Task Manager</span>
                    </a>
                </c:when>
                <c:when test="${sessionScope.userRole == 'EXPERT'}">
                    <%-- //HuyLQ thêm. Không sửa --%>
                    <%-- Nối menu Expert cũ với dashboard/template mới, giữ nguyên các liên kết cũ bên dưới. --%>
                    <%@ include file="/WEB-INF/views/dashboard/expert-workspace-links.jspf" %>
                    <%-- //Hết phần HuyLQ --%>
                    <a href="${ctx}/classes" class="nav-item active">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M22 10v6M2 10l10-5 10 5-10 5z"/>
                            <path d="M6 12v5c3 3 9 3 12 0v-5"/>
                        </svg>
                        <span>Class Management</span>
                    </a>
                    <a href="${ctx}/curriculum" class="nav-item">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
                        <span>Curriculum</span>
                    </a>
                </c:when>
                <c:otherwise>
                    <a href="${ctx}/dashboard" class="nav-item">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/>
                            <polyline points="9 22 9 12 15 12 15 22"/>
                        </svg>
                        <span>Dashboard</span>
                    </a>
                    <a href="${ctx}/teacher/classes" class="nav-item active">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
                            <circle cx="9" cy="7" r="4"/>
                            <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
                            <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
                        </svg>
                        <span>Classes</span>
                    </a>
                    <a href="${ctx}/teacher/assignments" class="nav-item">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                            <polyline points="14 2 14 8 20 8"/>
                            <line x1="16" y1="13" x2="8" y2="13"/>
                            <line x1="16" y1="17" x2="8" y2="17"/>
                            <polyline points="10 9 9 9 8 9"/>
                        </svg>
                        <span>Assignments</span>
                    </a>

                    <a href="${ctx}/curriculum" class="nav-item">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
                        <span>Curriculum</span>
                    </a>
                </c:otherwise>
            </c:choose>
            <c:if test="${sessionScope.userRole == 'STUDENT'}">
                <a href="${ctx}/student/time-logs" class="nav-item"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg><span>Time Logs</span></a>
            </c:if>
</nav>
    </aside>

    <!-- Main Container -->
    <div class="app-main">
        <!-- Topbar -->
        <header class="app-topbar">
            <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
        </header>

        <!-- Page Body -->
        <main class="page-container">
            <!-- Header -->
            <div class="page-header">
                <div class="page-title-group">
                    <c:choose>
                        <c:when test="${isExpert}">
                            <div style="font-size:13px; color:var(--text-muted); margin-bottom:4px;">
                                <a href="${ctx}/expert/dashboard" style="color:var(--text-muted); text-decoration:none;">Academic Management</a> › <span>Classes</span>
                            </div>
                            <h1>Class Management</h1>
                            <p>Create classes, assign semesters, subjects, and teachers.</p>
                        </c:when>
                        <c:when test="${sessionScope.userRole == 'STUDENT'}">
                            <h1>My Classes</h1>
                            <p>Overview of classes you are currently enrolled in.</p>
                        </c:when>
                        <c:otherwise>
                            <h1>My Classes</h1>
                            <p>Overview and manage enrolled students and groups for your assigned classes.</p>
                        </c:otherwise>
                    </c:choose>
                </div>

                <%-- Chỉ Expert mới có nút tạo lớp --%>
                <c:if test="${isExpert}">
                    <div>
                        <a href="${ctx}/expert/class/create" class="btn btn-primary" style="display:inline-flex; align-items:center; gap:8px; text-decoration:none;">
                            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                                <line x1="12" y1="5" x2="12" y2="19"/>
                                <line x1="5" y1="12" x2="19" y2="12"/>
                            </svg>
                            <span>Create Class</span>
                        </a>
                    </div>
                </c:if>
            </div>

            <!-- Toast Messages -->
            <c:if test="${not empty flashSuccess}">
                <div class="alert-toast alert-success">
                    <span>✓ <c:out value="${flashSuccess}"/></span>
                </div>
            </c:if>
            <c:if test="${not empty flashError}">
                <div class="alert-toast alert-error">
                    <span>✕ <c:out value="${flashError}"/></span>
                </div>
            </c:if>

            <!-- Stat Cards Grid -->
            <div class="stats-grid">
                <div class="stat-card">
                    <div class="stat-icon blue">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
                            <circle cx="9" cy="7" r="4"/>
                        </svg>
                    </div>
                    <div class="stat-info">
                        <span class="stat-label">Total Classes</span>
                        <span class="stat-value"><c:out value="${totalClasses != null ? totalClasses : 0}"/></span>
                    </div>
                </div>

                <div class="stat-card">
                    <div class="stat-icon green">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
                            <polyline points="22 4 12 14.01 9 11.01"/>
                        </svg>
                    </div>
                    <div class="stat-info">
                        <span class="stat-label">Active Classes</span>
                        <span class="stat-value"><c:out value="${activeClasses != null ? activeClasses : 0}"/></span>
                    </div>
                </div>

                <div class="stat-card">
                    <div class="stat-icon ${canManageClass ? 'amber' : 'purple'}">
                        <c:choose>
                            <c:when test="${canManageClass}">
                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                    <circle cx="12" cy="12" r="10"/><line x1="15" y1="9" x2="9" y2="15"/><line x1="9" y1="9" x2="15" y2="15"/>
                                </svg>
                            </c:when>
                            <c:otherwise>
                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                    <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
                                    <circle cx="9" cy="7" r="4"/>
                                    <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
                                    <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
                                </svg>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div class="stat-info">
                        <span class="stat-label"><c:out value="${canManageClass ? 'Completed Classes' : 'Enrolled Students'}"/></span>
                        <span class="stat-value"><c:out value="${canManageClass ? (completedClasses != null ? completedClasses : 0) : (totalStudents != null ? totalStudents : 0)}"/></span>
                    </div>
                </div>

                <div class="stat-card">
                    <div class="stat-icon ${canManageClass ? 'purple' : 'amber'}">
                        <c:choose>
                            <c:when test="${canManageClass}">
                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                    <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
                                    <circle cx="9" cy="7" r="4"/>
                                    <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
                                    <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
                                </svg>
                            </c:when>
                            <c:otherwise>
                                <circle cx="12" cy="12" r="10"/>
                                <polyline points="12 6 12 12 16 14"/>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div class="stat-info">
                        <span class="stat-label"><c:out value="${canManageClass ? 'Total Students' : 'System Status'}"/></span>
                        <span class="stat-value" style="${canManageClass ? '' : 'font-size: 20px; color: var(--color-green-dark);'}">
                            <c:out value="${canManageClass ? (totalStudents != null ? totalStudents : 0) : 'Online'}"/>
                        </span>
                    </div>
                </div>
            </div>

            <!-- Content Table Card -->
            <div class="content-card">
                <div class="card-header" style="flex-wrap: wrap; gap: 12px;">
                    <span class="card-title">Class Directory</span>

                    <!-- Search & Filter Form -->
                    <form method="get" action="${ctx}${canManageClass ? '/classes' : '/teacher/classes'}" class="filter-bar">
                        <div class="search-input-wrap">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <circle cx="11" cy="11" r="8"/>
                                <line x1="21" y1="21" x2="16.65" y2="16.65"/>
                            </svg>
                            <input type="search" name="keyword" class="search-input" placeholder="Search code or name..." value="<c:out value='${keyword}'/>">
                        </div>

                        <c:choose>
                            <c:when test="${isStudent}">
                                <select name="semesterId" class="filter-select" style="min-width: 140px;">
                                    <option value="">All Semesters</option>
                                    <c:forEach var="sem" items="${semesters}">
                                        <option value="${sem.semesterId}" <c:if test="${filterSemesterId == sem.semesterId}">selected</c:if>>
                                            <c:out value="${sem.name}"/>
                                        </option>
                                    </c:forEach>
                                </select>
                            </c:when>
                            <c:otherwise>
                                <select name="status" class="filter-select">
                                    <option value="" <c:if test="${empty status || status == 'ALL'}">selected</c:if>>All Status</option>
                                    <option value="ACTIVE" <c:if test="${status == 'ACTIVE'}">selected</c:if>>Active</option>
                                    <option value="PLANNED" <c:if test="${status == 'PLANNED'}">selected</c:if>>Planned</option>
                                    <option value="COMPLETED" <c:if test="${status == 'COMPLETED'}">selected</c:if>>Completed</option>
                                </select>
                            </c:otherwise>
                        </c:choose>

                        <c:if test="${canManageClass}">
                            <select name="teacherId" class="filter-select" style="max-width: 160px;">
                                <option value="">All Teachers</option>
                                <c:forEach var="t" items="${teachers}">
                                    <option value="${t.id}" <c:if test="${filterTeacherId == t.id}">selected</c:if>>
                                        <c:out value="${t.fullName != null ? t.fullName : t.username}"/>
                                    </option>
                                </c:forEach>
                            </select>

                            <select name="subjectId" class="filter-select" style="max-width: 140px;" title="Filter by Subject">
                                <option value="">All Subjects</option>
                                <c:forEach var="s" items="${subjects}">
                                    <option value="${s.id}" <c:if test="${filterSubjectId == s.id}">selected</c:if> title="<c:out value="${s.subjectCode}"/> - <c:out value="${s.subjectName}"/>">
                                        <c:out value="${s.subjectCode}"/>
                                    </option>
                                </c:forEach>
                            </select>

                            <select name="semesterId" class="filter-select" style="max-width: 150px;">
                                <option value="">All Semesters</option>
                                <c:forEach var="sem" items="${semesters}">
                                    <option value="${sem.semesterId}" <c:if test="${filterSemesterId == sem.semesterId}">selected</c:if>>
                                        <c:out value="${sem.name}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </c:if>

                        <button type="submit" class="btn btn-secondary btn-sm">Filter</button>
                        <c:if test="${not empty keyword || not empty status || not empty filterTeacherId || not empty filterSubjectId || not empty filterSemesterId}">
                            <a href="${ctx}${canManageClass ? '/classes' : '/teacher/classes'}" class="btn btn-secondary btn-sm" style="color:var(--text-muted);">Reset</a>
                        </c:if>
                    </form>
                </div>

                <div class="table-responsive">
                    <table class="data-table" id="classDirectoryTable">
                        <thead>
                            <tr>
                                <th class="sortable-col" data-col="0" style="cursor:pointer;">Class Code <span class="sort-icon">&#8597;</span></th>
                                <th class="sortable-col" data-col="1" style="cursor:pointer;">Class Name <span class="sort-icon">&#8597;</span></th>
                                <th class="sortable-col" data-col="2" style="cursor:pointer;">Subject <span class="sort-icon">&#8597;</span></th>
                                <th class="sortable-col" data-col="3" style="cursor:pointer;">Teacher <span class="sort-icon">&#8597;</span></th>
                                <th class="sortable-col" data-col="4" style="cursor:pointer;">Semester <span class="sort-icon">&#8597;</span></th>
                                <th class="sortable-col" data-col="5" style="cursor:pointer;">Students <span class="sort-icon">&#8597;</span></th>
                                <th class="sortable-col" data-col="6" style="cursor:pointer;">Groups <span class="sort-icon">&#8597;</span></th>
                                <c:if test="${!isStudent}">
                                    <th class="sortable-col" data-col="7" style="cursor:pointer;">Status <span class="sort-icon">&#8597;</span></th>
                                </c:if>
                                <th style="text-align: right;">Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${empty classes}">
                                    <tr>
                                        <td colspan="${isStudent ? 8 : 9}" style="text-align: center; color: var(--text-muted); padding: 48px 0;">
                                            <svg width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" style="color: var(--text-light); margin-bottom: 8px;">
                                                <rect width="18" height="18" x="3" y="3" rx="2" ry="2"/>
                                                <line x1="3" y1="9" x2="21" y2="9"/>
                                                <line x1="9" y1="21" x2="9" y2="9"/>
                                            </svg>
                                            <p>No classes found matching criteria.</p>
                                        </td>
                                    </tr>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="cls" items="${classes}">
                                        <tr>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${isStudent}">
                                                        <a href="${ctx}/student/class/detail?id=${cls.classId}" style="text-decoration: none; color: var(--color-blue); font-weight: 700;"><c:out value="${cls.classCode}"/></a>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <a href="${ctx}/teacher/class/detail?id=${cls.classId}" style="text-decoration: none; color: var(--color-blue); font-weight: 700;"><c:out value="${cls.classCode}"/></a>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td style="font-weight: 600; color: var(--text-primary);">
                                                <c:out value="${cls.className}"/>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${not empty cls.subjectList}">
                                                        <c:forEach var="cs" items="${cls.subjectList}" varStatus="csSt">
                                                            <div style="margin-bottom:2px;">
                                                                <span style="font-weight:600; color:var(--color-blue);" title="<c:out value="${cs.subjectName}"/>"><c:out value="${cs.subjectCode}"/></span>
                                                            </div>
                                                        </c:forEach>
                                                    </c:when>
                                                    <c:when test="${not empty cls.subjectCode}">
                                                        <span style="font-weight:600; color:var(--color-blue);" title="<c:out value="${cls.subjectName}"/>"><c:out value="${cls.subjectCode}"/></span>
                                                    </c:when>
                                                    <c:otherwise><span style="color:var(--text-light);">—</span></c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${not empty cls.subjectList}">
                                                        <c:forEach var="cs" items="${cls.subjectList}" varStatus="csSt">
                                                            <div style="margin-bottom:2px; font-size:13px;">
                                                                <c:out value="${not empty cs.teacherName ? cs.teacherName : 'Unassigned'}"/>
                                                            </div>
                                                        </c:forEach>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <c:out value="${not empty cls.teacherName ? cls.teacherName : 'Unassigned'}"/>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td style="color: var(--text-secondary); font-size: 13px;">
                                                <c:choose>
                                                    <c:when test="${not empty cls.semesterName}">
                                                        <span style="background: #f0f9ff; color: #0369a1; padding: 2px 8px; border-radius: 10px; font-weight: 600; font-size: 12px;">
                                                            <c:out value="${cls.semesterName}"/>
                                                        </span>
                                                    </c:when>
                                                    <c:otherwise><span style="color:var(--text-light);">—</span></c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${canManageClass || sessionScope.userRole == 'TEACHER'}">
                                                        <a href="${ctx}/teacher/class/students?classId=${cls.classId}" style="text-decoration: none; color: var(--text-secondary); display: inline-flex; align-items: center; gap: 4px;" title="View & Manage Students">
                                                            <span style="font-weight: 700; color: var(--color-blue);"><c:out value="${cls.studentCount}"/></span> students
                                                        </a>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span style="font-weight: 700; color: var(--color-blue);"><c:out value="${cls.studentCount}"/></span> students
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${canManageClass || sessionScope.userRole == 'TEACHER'}">
                                                        <a href="${ctx}/groups?classId=${cls.classId}" style="text-decoration: none; color: var(--text-secondary); display: inline-flex; align-items: center; gap: 4px;" title="View & Manage Groups">
                                                            <span style="font-weight: 700; color: var(--color-purple);"><c:out value="${cls.groupCount}"/></span> groups
                                                        </a>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span style="font-weight: 700; color: var(--color-purple);"><c:out value="${cls.groupCount}"/></span> groups
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <c:if test="${!isStudent}">
                                                <td>
                                                    <span class="badge badge-${cls.status != null ? cls.status.toLowerCase() : 'active'}">
                                                        <c:out value="${cls.status}"/>
                                                    </span>
                                                </td>
                                            </c:if>
                                            <td style="text-align: right;">
                                                <div class="table-actions" style="justify-content: flex-end;">
                                                    <c:choose>
                                                        <c:when test="${canManageClass}">
                                                            <a href="${ctx}/expert/class/edit?id=${cls.classId}" class="btn btn-secondary btn-sm" title="Edit Class">
                                                                Edit
                                                            </a>
                                                            <a href="${ctx}/teacher/class/detail?id=${cls.classId}" class="btn btn-secondary btn-sm" title="View Detail">
                                                                Detail
                                                            </a>
                                                            <c:choose>
                                                                <c:when test="${cls.studentCount == 0}">
                                                                    <form method="post" action="${ctx}/expert/class/delete" style="display:inline; margin:0;" onsubmit="return confirm('Are you sure you want to delete class ${cls.classCode}? All data will be removed.');">
                                                                        <input type="hidden" name="classId" value="${cls.classId}">
                                                                        <button type="submit" class="btn btn-secondary btn-sm btn-danger-outline">
                                                                            Delete
                                                                        </button>
                                                                    </form>
                                                                </c:when>
                                                                <c:otherwise>
                                                                    <span title="Cannot delete class because it has ${cls.studentCount} enrolled student(s)" style="display:inline-block;">
                                                                        <button type="button" class="btn btn-secondary btn-sm" disabled style="opacity:0.4; cursor:not-allowed;" title="Class has enrolled students - cannot be deleted">
                                                                            Delete
                                                                        </button>
                                                                    </span>
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </c:when>
                                                        <c:when test="${sessionScope.userRole == 'TEACHER'}">
                                                            <a href="${ctx}/teacher/class/detail?id=${cls.classId}" class="btn btn-secondary btn-sm" title="View Detail">
                                                                Detail
                                                            </a>
                                                        </c:when>
                                                        <c:when test="${sessionScope.userRole == 'STUDENT'}">
                                                            <a href="${ctx}/student/class/detail?id=${cls.classId}" class="btn btn-secondary btn-sm" title="My Class Detail">
                                                                Detail
                                                            </a>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <a href="${ctx}/teacher/class/detail?id=${cls.classId}" class="btn btn-secondary btn-sm" title="View Detail">
                                                                Detail
                                                            </a>
                                                        </c:otherwise>
                                                    </c:choose>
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

<script src="${pageContext.request.contextPath}/static/js/table-pagination.js"></script>
<script>
    // Sort table columns on header click
    (function(){
        var table = document.getElementById('classDirectoryTable');
        if(!table) return;
        var headers = table.querySelectorAll('th.sortable-col');
        var sortDir = {};
        headers.forEach(function(th){
            th.addEventListener('click', function(){
                var col = parseInt(th.getAttribute('data-col'));
                var dir = sortDir[col] === 'asc' ? 'desc' : 'asc';
                sortDir[col] = dir;
                headers.forEach(function(h){ h.querySelector('.sort-icon').innerHTML = '&#8597;'; });
                th.querySelector('.sort-icon').innerHTML = dir === 'asc' ? '&#8593;' : '&#8595;';
                var tbody = table.querySelector('tbody');
                var rows = Array.from(tbody.querySelectorAll('tr'));
                rows.sort(function(a,b){
                    var aCell = a.cells[col] ? a.cells[col].innerText.trim() : '';
                    var bCell = b.cells[col] ? b.cells[col].innerText.trim() : '';
                    // Numeric sorting for students and groups columns
                    var aNum = parseFloat(aCell.replace(/[^0-9.-]/g, ''));
                    var bNum = parseFloat(bCell.replace(/[^0-9.-]/g, ''));
                    if (!isNaN(aNum) && !isNaN(bNum) && (col === 5 || col === 6)) {
                        return dir === 'asc' ? (aNum - bNum) : (bNum - aNum);
                    }
                    return dir === 'asc' ? aCell.localeCompare(bCell) : bCell.localeCompare(aCell);
                });
                rows.forEach(function(r){ tbody.appendChild(r); });
            });
        });
    })();
</script>
<script defer src="${pageContext.request.contextPath}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
</body>
</html>
