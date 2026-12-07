<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
        <%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
            <c:set var="ctx" value="${pageContext.request.contextPath}" />
            <c:set var="classesUrl"
                value="${sessionScope.userRole == 'EXPERT' ? pageContext.request.contextPath.concat('/classes') : pageContext.request.contextPath.concat('/teacher/classes')}" />
            <!DOCTYPE html>
            <html lang="en">

            <head>
                <link rel="icon" type="image/svg+xml"
                    href="${pageContext.request.contextPath}/static/images/favicon.svg">
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Groups -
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

                    .class-breadcrumb {
                        display: flex;
                        align-items: center;
                        gap: 8px;
                        font-size: 13px;
                        color: var(--text-muted);
                        margin-bottom: 8px;
                    }

                    .class-breadcrumb a {
                        color: var(--color-blue);
                        text-decoration: none;
                        font-weight: 500;
                    }

                    .class-breadcrumb a:hover {
                        text-decoration: underline;
                    }

                    .student-avatar {
                        width: 32px;
                        height: 32px;
                        border-radius: 50%;
                        background: var(--color-blue-light);
                        color: var(--color-blue);
                        display: inline-flex;
                        align-items: center;
                        justify-content: center;
                        font-size: 12px;
                        font-weight: 700;
                        flex-shrink: 0;
                    }

                    .student-item-row {
                        display: flex;
                        align-items: center;
                        padding: 10px 14px;
                        border-bottom: 1px solid var(--border-light);
                        transition: background .15s;
                        cursor: pointer;
                        gap: 12px;
                    }

                    .student-item-row:hover {
                        background-color: #f8fafc;
                    }

                    .student-item-row:last-child {
                        border-bottom: none;
                    }

                    .student-item-row.is-disabled {
                        opacity: 0.55;
                        background-color: #f8fafc;
                        cursor: not-allowed;
                        pointer-events: none;
                    }

                    .modal-form-grid {
                        display: grid;
                        grid-template-columns: 1fr 1.35fr;
                        gap: 24px;
                        align-items: start;
                    }

                    @media (max-width: 768px) {
                        .modal-form-grid {
                            grid-template-columns: 1fr;
                            gap: 16px;
                        }
                    }

                    .modal-col-left,
                    .modal-col-right {
                        display: flex;
                        flex-direction: column;
                    }

                    .student-checklist-container {
                        max-height: 250px;
                        overflow-y: auto;
                        border: 1px solid var(--border-color);
                        border-radius: var(--radius-md);
                        background: #fff;
                    }

                    /* Fullscreen Modal Styles */
                    .modal-dialog.modal-fullscreen {
                        width: 95vw !important;
                        max-width: 1350px !important;
                        height: 90vh !important;
                        max-height: 90vh !important;
                        border-radius: 16px !important;
                        display: flex !important;
                        flex-direction: column !important;
                        overflow: hidden !important;
                        box-shadow: 0 25px 50px -12px rgba(15, 23, 42, 0.35) !important;
                    }

                    .modal-fullscreen .modal-header {
                        padding: 18px 28px;
                        border-bottom: 1px solid var(--border-color);
                        background: #ffffff;
                        flex-shrink: 0;
                    }

                    .modal-fullscreen .modal-body {
                        padding: 20px 28px;
                        flex: 1;
                        display: flex;
                        flex-direction: column;
                        overflow: hidden;
                        gap: 16px;
                        background: #f8fafc;
                        min-height: 0;
                    }

                    .modal-fullscreen .modal-footer {
                        padding: 16px 28px;
                        border-top: 1px solid var(--border-color);
                        background: #ffffff;
                        flex-shrink: 0;
                    }

                    .modal-members-table-wrap {
                        flex: 1;
                        overflow-y: auto;
                        border: 1px solid var(--border-color);
                        border-radius: var(--radius-md);
                        background: #fff;
                        min-height: 0;
                    }

                    .modal-members-table-wrap th {
                        position: sticky;
                        top: 0;
                        background: #f1f5f9;
                        z-index: 2;
                        padding: 12px 18px;
                        font-size: 13px;
                        font-weight: 600;
                        color: var(--text-secondary);
                        border-bottom: 1px solid var(--border-color);
                        white-space: nowrap;
                    }

                    .modal-members-table-wrap td {
                        padding: 13px 18px;
                        border-bottom: 1px solid var(--border-light);
                        font-size: 13.5px;
                        white-space: nowrap;
                        vertical-align: middle;
                    }

                    .modal-members-table-wrap tr:last-child td {
                        border-bottom: none;
                    }

                    .modal-members-table-wrap tr:hover td {
                        background-color: #f8fafc;
                    }

                    .member-avatar-stack {
                        display: flex;
                        align-items: center;
                    }

                    .member-avatar-stack .student-avatar {
                        border: 2px solid #fff;
                        margin-left: -8px;
                        box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
                    }

                    .member-avatar-stack .student-avatar:first-child {
                        margin-left: 0;
                    }

                    .group-badge-pill {
                        font-size: 11px;
                        font-weight: 600;
                        padding: 2px 8px;
                        border-radius: 12px;
                        display: inline-block;
                    }

                    .pill-unassigned {
                        background-color: #ecfdf5;
                        color: #047857;
                    }

                    .pill-assigned {
                        background-color: #fef3c7;
                        color: #92400e;
                    }

                    .pill-this-group {
                        background-color: #eff6ff;
                        color: #1d4ed8;
                    }

                    .pill-planned {
                        background-color: #eff6ff;
                        color: #1d4ed8;
                    }

                    .pill-completed {
                        background-color: #f1f5f9;
                        color: #475569;
                    }

                    .pill-active {
                        background-color: #ecfdf5;
                        color: #047857;
                    }

                    .filter-select {
                        padding: 8px 12px;
                        border: 1px solid var(--border-color);
                        border-radius: var(--radius-md);
                        font-size: 13px;
                        font-family: inherit;
                        color: var(--text-secondary);
                        background: #fff;
                        outline: none;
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
                            <!-- Breadcrumbs -->
                            <div class="class-breadcrumb">
                                <a href="${classesUrl}">Classes</a>
                                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                    stroke-width="2">
                                    <polyline points="9 18 15 12 9 6" />
                                </svg>
                                <a
                                    href="${pageContext.request.contextPath}/teacher/class/detail?id=${classItem.classId}">
                                    <c:out value="${classItem.classCode}" />
                                </a>
                                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                    stroke-width="2">
                                    <polyline points="9 18 15 12 9 6" />
                                </svg>
                                <span>Group Management</span>
                            </div>

                            <!-- Page Header -->
                            <div class="page-header">
                                <div class="page-title-group">
                                    <h1>Group Management</h1>
                                    <p>Manage project teams and student allocations for class <strong>
                                            <c:out value="${classItem.classCode} - ${classItem.className}" />
                                        </strong></p>
                                </div>
                                <div style="display:flex;gap:10px;flex-wrap:wrap;">
                                    <a href="${pageContext.request.contextPath}/teacher/class/detail?id=${classItem.classId}"
                                        class="btn btn-secondary">
                                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none"
                                            stroke="currentColor" stroke-width="2">
                                            <polyline points="15 18 9 12 15 6" />
                                        </svg>
                                        Back to Class Detail
                                    </a>
                                    <c:if test="${canManageGroups}">
                                        <c:choose>
                                            <c:when test="${empty activeAssignments}">
                                                <button type="button" class="btn btn-secondary" disabled
                                                    title="All group assignments have expired"
                                                    style="display:inline-flex; align-items:center; gap:6px; opacity:0.6; cursor:not-allowed;">
                                                    Auto-Generate Groups
                                                </button>
                                                <button type="button" class="btn btn-primary" disabled
                                                    title="All group assignments have expired"
                                                    style="display:inline-flex; align-items:center; gap:6px; opacity:0.6; cursor:not-allowed;">
                                                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
                                                        <line x1="12" y1="5" x2="12" y2="19" />
                                                        <line x1="5" y1="12" x2="19" y2="12" />
                                                    </svg>
                                                    Create Group
                                                </button>
                                            </c:when>
                                            <c:otherwise>
                                                <button type="button" class="btn btn-secondary"
                                                    onclick="openAutoGroupModal('${isCurrentAsgExpired ? '' : selectedAssignmentId}')"
                                                    style="display:inline-flex; align-items:center; gap:6px;">
                                                    Auto-Generate Groups
                                                </button>
                                                <a href="${pageContext.request.contextPath}/groups/form?classId=${classId}<c:if test="${not empty selectedAssignmentId && !isCurrentAsgExpired}">&assignmentId=${selectedAssignmentId}</c:if>" class="btn btn-primary" style="display:inline-flex; align-items:center; gap:6px; text-decoration:none;">
                                                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
                                                        <line x1="12" y1="5" x2="12" y2="19" />
                                                        <line x1="5" y1="12" x2="19" y2="12" />
                                                    </svg>
                                                    Create Group
                                                </a>
                                            </c:otherwise>
                                        </c:choose>
                                    </c:if>
                                </div>
                            </div>

                            <!-- Flash alerts -->
                            <c:if test="${not empty flashSuccess}">
                                <div class="alert-toast alert-success" style="margin-bottom:20px;">
                                    <span>&#10003;
                                        <c:out value="${flashSuccess}" />
                                    </span>
                                </div>
                            </c:if>
                            <c:if test="${not empty flashError}">
                                <div class="alert-toast alert-error" style="margin-bottom:20px;">
                                    <span>&#10005;
                                        <c:out value="${flashError}" />
                                    </span>
                                </div>
                            </c:if>

                            <c:if test="${empty assignments && canManageGroups}">
                                <div
                                    style="background:#fffbeb; border:1px solid #fef3c7; border-left:4px solid #f59e0b; padding:14px 18px; border-radius:8px; margin-bottom:20px; display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:12px;">
                                    <div>
                                        <div style="font-weight:600; color:#92400e; font-size:14px;">⚠️ No Group
                                            Assignment Available</div>
                                        <div style="font-size:13px; color:#b45309; margin-top:2px;">
                                            At least one group assignment is required to form student groups.
                                        </div>
                                    </div>
                                    <a href="${pageContext.request.contextPath}/teacher/assignment/detail?targetClassId=${classId}&scopeType=GROUP"
                                        class="btn btn-primary btn-sm"
                                        style="display:inline-flex; align-items:center; gap:6px; text-decoration:none;">
                                        Create Group Assignment
                                    </a>
                                </div>
                            </c:if>

                            <c:if test="${empty activeAssignments && not empty assignments && canManageGroups}">
                                <div
                                    style="background:#fffbeb; border:1px solid #fef3c7; border-left:4px solid #f59e0b; padding:14px 18px; border-radius:8px; margin-bottom:20px; display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:12px;">
                                    <div>
                                        <div style="font-weight:600; color:#92400e; font-size:14px;">⚠️ All Group Assignments Expired</div>
                                        <div style="font-size:13px; color:#b45309; margin-top:2px;">
                                            All existing group assignments in this class have expired. Group creation is locked until a new active group assignment is available.
                                        </div>
                                    </div>
                                    <a href="${pageContext.request.contextPath}/teacher/assignment/detail?targetClassId=${classId}&scopeType=GROUP"
                                        class="btn btn-primary btn-sm"
                                        style="display:inline-flex; align-items:center; gap:6px; text-decoration:none;">
                                        Create Group Assignment
                                    </a>
                                </div>
                            </c:if>

                            <!-- Stats Grid -->
                            <div class="stats-grid" style="grid-template-columns:repeat(4,1fr);margin-bottom:24px;">
                                <div class="stat-card">
                                    <div class="stat-icon purple">
                                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                            <circle cx="9" cy="7" r="4" />
                                            <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
                                            <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                                        </svg>
                                    </div>
                                    <div class="stat-info">
                                        <span class="stat-label">Total Groups</span>
                                        <span class="stat-value">
                                            <c:out value="${totalGroups}" />
                                        </span>
                                    </div>
                                </div>
                                <div class="stat-card">
                                    <div class="stat-icon blue">
                                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                            <circle cx="9" cy="7" r="4" />
                                        </svg>
                                    </div>
                                    <div class="stat-info">
                                        <span class="stat-label">Assigned Students</span>
                                        <span class="stat-value">
                                            <c:out value="${assignedStudentCount}" /> /
                                            <c:out value="${totalStudents}" />
                                        </span>
                                    </div>
                                </div>
                                <div class="stat-card">
                                    <div class="stat-icon orange">
                                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                            <circle cx="12" cy="12" r="10" />
                                            <line x1="12" y1="8" x2="12" y2="12" />
                                            <line x1="12" y1="16" x2="12.01" y2="16" />
                                        </svg>
                                    </div>
                                    <div class="stat-info">
                                        <span class="stat-label">Unassigned Students</span>
                                        <span class="stat-value"
                                            style="${unassignedStudentCount > 0 ? 'color:var(--color-amber-dark);' : 'color:var(--color-green-dark);'}">
                                            <c:out value="${unassignedStudentCount}" />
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
                                        <span class="stat-label">Class Status</span>
                                        <span class="stat-value" style="font-size:18px;color:var(--color-green-dark);">
                                            <c:out value="${classItem.status}" />
                                        </span>
                                    </div>
                                </div>
                            </div>

                            <!-- Groups Table Card -->
                            <div class="content-card">
                                <div class="card-header" style="flex-wrap:wrap;gap:12px;">
                                    <span class="card-title">Groups for Selected Assignment</span>
                                    <div style="display:flex;align-items:center;gap:10px;flex-wrap:wrap;">
                                        <div class="search-input-wrap" style="width:240px;">
                                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
                                                stroke-linecap="round" stroke-linejoin="round">
                                                <circle cx="11" cy="11" r="8" />
                                                <line x1="21" y1="21" x2="16.65" y2="16.65" />
                                            </svg>
                                            <input type="text" id="groupSearchInput" class="search-input"
                                                placeholder="Search groups or members...">
                                        </div>
                                        <select id="asgFilterSelect" class="filter-select"
                                            onchange="window.location.href='${pageContext.request.contextPath}/groups?classId=${classId}&assignmentId=' + this.value">
                                            <option value="" disabled="disabled">-- Select an Assignment --</option>
                                            <c:forEach var="asg" items="${assignments}">
                                                <option value="${asg.assignmentId}"
                                                    ${selectedAssignmentId==asg.assignmentId ? 'selected' : '' }>
                                                    Assignment:
                                                    <c:out value="${asg.title}" />
                                                    <c:if test="${not empty expiredAssignmentIds && expiredAssignmentIds.contains(asg.assignmentId)}"> (Expired)</c:if>
                                                </option>
                                            </c:forEach>
                                        </select>
                                        <select id="statusFilterSelect" class="filter-select">
                                            <option value="">All Statuses</option>
                                            <option value="ACTIVE">ACTIVE</option>
                                            <option value="PLANNED">PLANNED</option>
                                            <option value="COMPLETED">COMPLETED</option>
                                        </select>
                                    </div>
                                </div>

                                <div class="table-responsive">
                                    <table class="data-table" id="groupsTable">
                                        <thead>
                                            <tr>
                                                <th style="width:48px;">#</th>
                                                <th class="sortable-col" data-col="1" style="cursor:pointer;">Group Name
                                                    <span class="sort-icon">&#8597;</span></th>
                                                <th class="sortable-col" data-col="2" style="cursor:pointer;">Assignment
                                                    <span class="sort-icon">&#8597;</span></th>
                                                <th class="sortable-col" data-col="3" style="cursor:pointer;">
                                                    Description <span class="sort-icon">&#8597;</span></th>
                                                <th class="sortable-col" data-col="4" style="cursor:pointer;">Members
                                                    <span class="sort-icon">&#8597;</span></th>
                                                <th class="sortable-col" data-col="5" style="cursor:pointer;">Status
                                                    <span class="sort-icon">&#8597;</span></th>
                                                <th style="text-align:right;">Actions</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:choose>
                                                <c:when test="${empty groups}">
                                                    <tr>
                                                        <td colspan="7">
                                                            <div class="empty-state">
                                                                <svg width="44" height="44" viewBox="0 0 24 24"
                                                                    fill="none" stroke="currentColor"
                                                                    stroke-width="1.5">
                                                                    <path
                                                                        d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                                                    <circle cx="9" cy="7" r="4" />
                                                                    <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
                                                                    <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                                                                </svg>
                                                                <c:choose>
                                                                    <c:when test="${empty assignments}">
                                                                        <p
                                                                            style="font-size:15px;font-weight:600;color:var(--text-primary);margin-top:8px;">
                                                                            No group assignments in this class yet</p>
                                                                        <p
                                                                            style="color:var(--text-muted);margin-bottom:16px;">
                                                                            Please create a group assignment before
                                                                            forming student groups.</p>
                                                                        <c:if test="${canManageGroups}">
                                                                            <a href="${pageContext.request.contextPath}/teacher/assignment/detail?targetClassId=${classId}&scopeType=GROUP"
                                                                                class="btn btn-primary btn-sm"
                                                                                style="display:inline-flex; align-items:center; gap:6px; text-decoration:none;">Create
                                                                                Group Assignment</a>
                                                                        </c:if>
                                                                    </c:when>
                                                                    <c:otherwise>
                                                                        <p
                                                                            style="font-size:15px;font-weight:600;color:var(--text-primary);margin-top:8px;">
                                                                            No groups created yet.</p>
                                                                        <p
                                                                            style="color:var(--text-muted);margin-bottom:16px;">
                                                                            These groups belong only to the selected
                                                                            Assignment. They do not change teams for
                                                                            other Assignments.</p>
                                                                        <c:if test="${canManageGroups}">
                                                                            <a href="${pageContext.request.contextPath}/groups/form?classId=${classId}<c:if test="
                                                                                ${not empty
                                                                                selectedAssignmentId}">&assignmentId=${selectedAssignmentId}
                                                                        </c:if>" class="btn btn-primary btn-sm"
                                                                        style="display:inline-flex; align-items:center;
                                                                        gap:6px; text-decoration:none;">Create First
                                                                        Group</a>
                                                                        </c:if>
                                                                    </c:otherwise>
                                                                </c:choose>
                                                            </div>
                                                        </td>
                                                    </tr>
                                                </c:when>
                                                <c:otherwise>
                                                    <c:forEach var="grp" items="${groups}" varStatus="loop">
                                                        <c:set var="grpDisplayStatus" value="${not empty groupDisplayStatusMap[grp.groupId] ? groupDisplayStatusMap[grp.groupId] : (grp.status != null ? grp.status : 'ACTIVE')}"/>
                                                        <tr data-group-name="${fn:toLowerCase(grp.groupName)}"
                                                            data-group-desc="${fn:toLowerCase(not empty grp.description ? grp.description : '')}"
                                                            data-status="${grpDisplayStatus}">
                                                            <td style="color:var(--text-light);width:48px;">
                                                                ${loop.count}</td>
                                                            <td>
                                                                <div style="display:flex;align-items:center;gap:10px;">
                                                                    <div
                                                                        style="width:36px;height:36px;border-radius:var(--radius-md);background:var(--color-purple-light);color:var(--color-purple-dark);display:flex;align-items:center;justify-content:center;font-weight:700;font-size:14px;flex-shrink:0;">
                                                                        <svg width="18" height="18" viewBox="0 0 24 24"
                                                                            fill="none" stroke="currentColor"
                                                                            stroke-width="2">
                                                                            <path
                                                                                d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                                                            <circle cx="9" cy="7" r="4" />
                                                                            <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
                                                                            <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                                                                        </svg>
                                                                    </div>
                                                                    <div>
                                                                        <a href="javascript:void(0)"
                                                                            onclick="openViewMembersModal(${grp.groupId})"
                                                                            style="font-weight:700;color:var(--text-primary);text-decoration:none;"
                                                                            class="group-name-link">
                                                                            <c:out value="${grp.groupName}" />
                                                                        </a>
                                                                    </div>
                                                                </div>
                                                            </td>
                                                            <td>
                                                                <c:choose>
                                                                    <c:when
                                                                        test="${not empty groupAssignmentNameMap[grp.groupId]}">
                                                                        <span class="badge"
                                                                            style="background:#e0f2fe;color:#0369a1;font-weight:600;font-size:12px;">
                                                                            <c:out
                                                                                value="${groupAssignmentNameMap[grp.groupId]}" />
                                                                        </span>
                                                                    </c:when>
                                                                    <c:otherwise>
                                                                        <span
                                                                            style="color:var(--text-light);font-size:12px;">Class-wide</span>
                                                                    </c:otherwise>
                                                                </c:choose>
                                                            </td>
                                                            <td style="color:var(--text-muted);max-width:240px;">
                                                                <c:choose>
                                                                    <c:when test="${not empty grp.description}">
                                                                        <c:out value="${grp.description}" />
                                                                    </c:when>
                                                                    <c:otherwise><em>No description</em></c:otherwise>
                                                                </c:choose>
                                                            </td>
                                                            <td>
                                                                <div style="display:flex;align-items:center;gap:10px;">
                                                                    <span class="badge"
                                                                        style="background:#e0e7ff;color:#3730a3;font-weight:600;font-size:12px;">
                                                                        <c:out value="${grp.memberCount}" /> member<c:if
                                                                            test="${grp.memberCount != 1}">s</c:if>
                                                                    </span>
                                                                    <c:if test="${not empty grp.members}">
                                                                        <div class="member-avatar-stack"
                                                                            title="<c:forEach var='m' items='${grp.members}' varStatus='ml'><c:out value='${m.fullName != null ? m.fullName : m.username}'/><c:if test='${!ml.last}'>, </c:if></c:forEach>">
                                                                            <c:forEach var="m" items="${grp.members}"
                                                                                begin="0" end="3">
                                                                                <div class="student-avatar"
                                                                                    style="font-size:11px;width:28px;height:28px;">
                                                                                    <c:out
                                                                                        value="${not empty m.fullName ? m.fullName.substring(0,1).toUpperCase() : m.username.substring(0,1).toUpperCase()}" />
                                                                                </div>
                                                                            </c:forEach>
                                                                            <c:if test="${grp.members.size() > 4}">
                                                                                <div class="student-avatar"
                                                                                    style="font-size:10px;width:28px;height:28px;background:#e2e8f0;color:#475569;">
                                                                                    +${grp.members.size() - 4}
                                                                                </div>
                                                                            </c:if>
                                                                        </div>
                                                                    </c:if>
                                                                </div>
                                                            </td>
                                                            <td>
                                                                <span
                                                                    class="badge badge-${grpDisplayStatus != null ? grpDisplayStatus.toLowerCase() : 'active'}">
                                                                    <c:out value="${grpDisplayStatus}" />
                                                                </span>
                                                            </td>
                                                            <td style="text-align:right;white-space:nowrap;">
                                                                <button type="button" class="btn btn-secondary btn-sm"
                                                                    onclick="openViewMembersModal(${grp.groupId})"
                                                                    title="View members" style="margin-right:4px;">
                                                                    <svg width="13" height="13" viewBox="0 0 24 24"
                                                                        fill="none" stroke="currentColor"
                                                                        stroke-width="2">
                                                                        <path
                                                                            d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
                                                                        <circle cx="12" cy="12" r="3" />
                                                                    </svg>
                                                                    Members
                                                                </button>
                                                                <c:if test="${canManageGroups}">
                                                                    <c:choose>
                                                                        <c:when test="${grpDisplayStatus == 'COMPLETED'}">
                                                                            <span class="badge"
                                                                                style="background:#f1f5f9;color:#64748b;font-size:11px;padding:4px 8px;"
                                                                                title="Completed groups cannot be edited">Completed</span>
                                                                        </c:when>
                                                                        <c:when
                                                                            test="${startedWorkGroupIds != null && startedWorkGroupIds.contains(grp.groupId)}">
                                                                            <span class="badge"
                                                                                style="background:#fef3c7;color:#92400e;font-size:11px;padding:4px 8px;"
                                                                                title="Group has started or completed assignment work — locked">Locked</span>
                                                                        </c:when>
                                                                        <c:otherwise>
                                                                            <a href="${pageContext.request.contextPath}/groups/form?classId=${classId}&groupId=${grp.groupId}"
                                                                                class="btn btn-secondary btn-sm"
                                                                                title="Edit group"
                                                                                style="margin-right:4px; display:inline-flex; align-items:center; gap:4px; text-decoration:none;">
                                                                                <svg width="13" height="13"
                                                                                    viewBox="0 0 24 24" fill="none"
                                                                                    stroke="currentColor"
                                                                                    stroke-width="2">
                                                                                    <path
                                                                                        d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7" />
                                                                                    <path
                                                                                        d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z" />
                                                                                </svg>
                                                                                Edit
                                                                            </a>
                                                                            <form method="post"
                                                                                action="${pageContext.request.contextPath}/groups"
                                                                                style="display:inline;"
                                                                                onsubmit="return confirm('Delete group \x27<c:out value="
                                                                                ${grp.groupName}" />\x27? Student
                                                                            members will become unassigned.');">
                                                                            <input type="hidden" name="classId"
                                                                                value="${classItem.classId}">
                                                                            <input type="hidden" name="groupId"
                                                                                value="${grp.groupId}">
                                                                            <input type="hidden" name="action"
                                                                                value="delete">
                                                                            <button type="submit"
                                                                                class="btn btn-danger btn-sm"
                                                                                title="Delete group">
                                                                                <svg width="13" height="13"
                                                                                    viewBox="0 0 24 24" fill="none"
                                                                                    stroke="currentColor"
                                                                                    stroke-width="2.5">
                                                                                    <polyline points="3 6 5 6 21 6" />
                                                                                    <path
                                                                                        d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6" />
                                                                                </svg>
                                                                                Delete
                                                                            </button>
                                                                            </form>
                                                                        </c:otherwise>
                                                                    </c:choose>
                                                                </c:if>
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

                <!-- ========================================== -->
                <!-- MODAL: VIEW GROUP MEMBERS                  -->
                <!-- ========================================== -->
                <div class="modal-overlay" id="viewMembersModal">
                    <div class="modal-dialog modal-fullscreen">
                        <div class="modal-header">
                            <div style="display:flex; align-items:center; gap:16px;">
                                <div class="stat-icon purple"
                                    style="width:42px;height:42px;border-radius:10px;display:flex;align-items:center;justify-content:center;">
                                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
                                        width="22" height="22">
                                        <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                        <circle cx="9" cy="7" r="4" />
                                        <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
                                        <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                                    </svg>
                                </div>
                                <div>
                                    <div style="display:flex; align-items:center; gap:12px;">
                                        <h2 class="modal-title" id="vmGroupName"
                                            style="font-size:22px; font-weight:700; margin:0; color:var(--text-primary);">
                                            Group Details</h2>
                                        <span id="vmGroupStatusBadge" class="group-badge-pill pill-unassigned"
                                            style="font-size:12px; padding:3px 10px;">ACTIVE</span>
                                    </div>
                                    <div style="font-size:13px; color:var(--text-muted); margin-top:2px;"
                                        id="vmGroupMeta">
                                        0 members &bull; Class:
                                        <c:out value="${classItem.classCode}" />
                                    </div>
                                </div>
                            </div>
                            <button class="modal-close" onclick="closeViewMembersModal()"
                                style="font-size:24px; padding:6px 10px;">&times;</button>
                        </div>
                        <div class="modal-body">
                            <!-- Top Info Bar: Description & Member Search -->
                            <div
                                style="display:flex; justify-content:space-between; align-items:center; background:#ffffff; padding:16px 20px; border-radius:var(--radius-md); border:1px solid var(--border-color); gap:16px; flex-wrap:wrap; box-shadow:0 1px 2px rgba(0,0,0,0.03);">
                                <div style="flex:1; min-width:260px;">
                                    <div
                                        style="font-size:11px; font-weight:700; text-transform:uppercase; color:var(--text-muted); letter-spacing:0.5px; margin-bottom:4px;">
                                        Group Description / Topic</div>
                                    <div id="vmGroupDesc"
                                        style="font-size:13.5px; color:var(--text-primary); font-weight:500;">No
                                        description provided.</div>
                                </div>
                                <div style="display:flex; align-items:center; gap:12px;">
                                    <div class="search-input-wrap" style="width:300px; margin:0;">
                                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                            <circle cx="11" cy="11" r="8" />
                                            <line x1="21" y1="21" x2="16.65" y2="16.65" />
                                        </svg>
                                        <input type="text" id="vmMemberSearch" class="search-input"
                                            placeholder="Search members by name, user, email..."
                                            oninput="filterViewMembersTable()">
                                    </div>
                                </div>
                            </div>

                            <!-- Fullscreen Members Table -->
                            <div class="modal-members-table-wrap">
                                <table class="data-table" id="vmMembersTable" style="margin:0; width:100%;">
                                    <thead>
                                        <tr>
                                            <th style="width:60px; text-align:center;">#</th>
                                            <th style="min-width:240px;">Student Name</th>
                                            <th style="min-width:180px;">Account / Username</th>
                                            <th style="min-width:240px;">Email Address</th>
                                            <th style="width:130px; text-align:center;">Status</th>
                                            <th style="width:120px; text-align:right;">Action</th>
                                        </tr>
                                    </thead>
                                    <tbody id="vmMembersTbody">
                                        <!-- Populated by JS -->
                                    </tbody>
                                </table>
                            </div>
                        </div>
                        <div class="modal-footer">
                            <div style="margin-right:auto; font-size:13px; color:var(--text-muted); font-weight:500;"
                                id="vmFooterCount">
                                Showing all members
                            </div>
                            <button type="button" class="btn btn-secondary" onclick="closeViewMembersModal()"
                                style="padding:8px 18px;">Close</button>
                            <button type="button" class="btn btn-primary" id="vmEditBtn"
                                style="padding:8px 20px; display:inline-flex; align-items:center; gap:6px;">
                                <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                    stroke-width="2">
                                    <path d="M17 3a2.828 2.828 0 1 1 4 4L7.5 20.5 2 22l1.5-5.5L17 3z" />
                                </svg>
                                Edit Group &amp; Members
                            </button>
                        </div>
                    </div>
                </div>

                <!-- Hidden removal form -->
                <form method="post" action="${pageContext.request.contextPath}/groups" id="removeMemberForm"
                    style="display:none;">
                    <input type="hidden" name="classId" value="${classItem.classId}">
                    <input type="hidden" name="action" value="remove_member">
                    <input type="hidden" name="groupId" id="rmGroupId">
                    <input type="hidden" name="studentId" id="rmStudentId">
                </form>

                <script>
                    // Groups Data Cache
                    const groupsData = [
                        <c:forEach var="grp" items="${groups}" varStatus="status">
                            <c:set var="grpEffectiveStatus" value="${not empty groupDisplayStatusMap[grp.groupId] ? groupDisplayStatusMap[grp.groupId] : (grp.status != null ? grp.status : 'ACTIVE')}"/>
                            {
                                groupId: ${grp.groupId},
                            groupName: "<c:out value='${grp.groupName}' escapeXml='false' />",
                            description: "<c:out value='${not empty grp.description ? grp.description : \"\"}' escapeXml='false' />",
                            assignmentId: "${groupAssignmentIdMap[grp.groupId] != null ? groupAssignmentIdMap[grp.groupId] : ''}",
                            assignmentName: "<c:out value='${groupAssignmentNameMap[grp.groupId] != null ? groupAssignmentNameMap[grp.groupId] : \"\"}' escapeXml='false' />",
                            status: "<c:out value='${grpEffectiveStatus}' />",
                            memberCount: ${grp.memberCount},
                            members: [
                            <c:forEach var="m" items="${grp.members}" varStatus="mstatus">
                                {
                                    classStudentId: ${m.classStudentId},
                                studentId: ${m.studentId},
                                username: "<c:out value='${m.username}' />",
                                fullName: "<c:out value='${not empty m.fullName ? m.fullName : m.username}' />",
                                email: "<c:out value='${m.email}' />"
                }<c:if test="${!mstatus.last}">,</c:if>
                            </c:forEach>
                            ]
        }<c:if test="${!status.last}">,</c:if>
                        </c:forEach>
                    ];

                    // Modal Controls for View Members
                    function openViewMembersModal(groupId) {
                        const group = groupsData.find(g => g.groupId === groupId);
                        if (!group) return;

                        document.getElementById('vmGroupName').textContent = group.groupName;
                        document.getElementById('vmGroupMeta').textContent = group.members.length + ' member(s) • Status: ' + group.status;
                        const descElem = document.getElementById('vmGroupDesc');
                        if (group.description && group.description.trim() !== '') {
                            descElem.textContent = group.description;
                            descElem.style.display = 'block';
                        } else {
                            descElem.style.display = 'none';
                        }

                        // Clear search input
                        const searchInput = document.getElementById('vmMemberSearch');
                        if (searchInput) searchInput.value = '';

                        // Status badge
                        const badgeElem = document.getElementById('vmGroupStatusBadge');
                        if (badgeElem) {
                            const curStatus = (group.status || 'ACTIVE').toUpperCase();
                            badgeElem.textContent = curStatus;
                            if (curStatus === 'ACTIVE') {
                                badgeElem.className = 'group-badge-pill pill-unassigned';
                            } else if (curStatus === 'PLANNED') {
                                badgeElem.className = 'group-badge-pill pill-assigned';
                            } else if (curStatus === 'COMPLETED') {
                                badgeElem.className = 'group-badge-pill pill-this-group';
                            } else {
                                badgeElem.className = 'group-badge-pill pill-assigned';
                            }
                        }

                        const tbody = document.getElementById('vmMembersTbody');
                        tbody.innerHTML = '';

                        const canManage = ${ canManageGroups ?'true': 'false'};
                        if (group.members.length === 0) {
                            tbody.innerHTML = '<tr><td colspan="6" style="text-align:center;padding:48px 24px;color:var(--text-muted);font-size:14px;">No students assigned to this group yet.</td></tr>';
                            document.getElementById('vmFooterCount').textContent = '0 members';
                        } else {
                            group.members.forEach((m, idx) => {
                                const tr = document.createElement('tr');
                                const initial = (m.fullName ? m.fullName.charAt(0) : m.username.charAt(0)).toUpperCase();
                                tr.setAttribute('data-search', ((m.fullName || '') + ' ' + (m.username || '') + ' ' + (m.email || '')).toLowerCase());
                                const startedGroupIds = [
                                    <c:forEach var="sid" items="${startedWorkGroupIds}" varStatus="loop">${sid}<c:if test="${!loop.last}">,</c:if></c:forEach>
                                ];
                                const isGroupStarted = startedGroupIds.includes(group.groupId);
                                const isGroupCompleted = group.status === 'COMPLETED';
                                let removeBtnHtml = '<span style="color:#94a3b8;font-size:12px;">—</span>';
                                if (canManage) {
                                    if (isGroupCompleted) {
                                        removeBtnHtml = '<span class="badge" style="background:#f1f5f9;color:#64748b;font-size:11px;padding:3px 7px;" title="Completed groups cannot be modified">Completed</span>';
                                    } else if (isGroupStarted) {
                                        removeBtnHtml = '<span class="badge" style="background:#f1f5f9;color:#64748b;font-size:11px;padding:3px 7px;" title="Group has started work — members cannot be changed">Locked</span>';
                                    } else {
                                        removeBtnHtml = '<button type="button" class="btn btn-secondary btn-sm" style="color:var(--color-red);border-color:#fecaca;padding:4px 10px;font-size:12px;font-weight:500;display:inline-flex;align-items:center;gap:4px;" onclick="removeMemberDirect(' + group.groupId + ', ' + m.studentId + ', \'' + escapeHtml(m.fullName) + '\')">' +
                                            '<svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="3 6 5 6 21 6"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/></svg>' +
                                            'Remove' +
                                            '</button>';
                                    }
                                }
                                tr.innerHTML =
                                    '<td style="color:var(--text-light);text-align:center;font-weight:600;">' + (idx + 1) + '</td>' +
                                    '<td>' +
                                    '<div style="display:flex;align-items:center;gap:12px;">' +
                                    '<div class="student-avatar" style="width:34px;height:34px;font-size:13px;flex-shrink:0;">' + initial + '</div>' +
                                    '<div>' +
                                    '<div style="font-weight:600;font-size:14px;color:var(--text-primary);white-space:nowrap;">' + escapeHtml(m.fullName) + '</div>' +
                                    '</div>' +
                                    '</div>' +
                                    '</td>' +
                                    '<td>' +
                                    '<span style="font-family:monospace;font-size:12.5px;padding:3px 8px;background:#f1f5f9;color:var(--color-blue);border-radius:6px;border:1px solid #e2e8f0;font-weight:600;">' + escapeHtml(m.username) + '</span>' +
                                    '</td>' +
                                    '<td style="color:var(--text-secondary);font-size:13px;">' + escapeHtml(m.email) + '</td>' +
                                    '<td style="text-align:center;">' +
                                    '<span class="group-badge-pill pill-unassigned" style="font-size:11px;">Enrolled</span>' +
                                    '</td>' +
                                    '<td style="text-align:right;">' +
                                    removeBtnHtml +
                                    '</td>';
                                tbody.appendChild(tr);
                            });
                            document.getElementById('vmFooterCount').textContent = 'Showing ' + group.members.length + ' member(s)';
                        }

                        const editBtn = document.getElementById('vmEditBtn');
                        if (editBtn) {
                            const startedGroupIds = [
                                <c:forEach var="sid" items="${startedWorkGroupIds}" varStatus="loop">${sid}<c:if test="${!loop.last}">,</c:if></c:forEach>
                            ];
                            const isGroupStarted = startedGroupIds.includes(group.groupId);
                            if (!canManage || group.status === 'COMPLETED' || isGroupStarted) {
                                editBtn.style.display = 'none';
                            } else {
                                editBtn.style.display = 'inline-flex';
                                editBtn.onclick = function () {
                                    window.location.href = '${pageContext.request.contextPath}/groups/form?classId=' + ${ classId } + '&groupId=' + group.groupId;
                                };
                            }
                        }

                        document.getElementById('viewMembersModal').classList.add('open');
                    }
                    function closeViewMembersModal() {
                        document.getElementById('viewMembersModal').classList.remove('open');
                    }

                    function filterViewMembersTable() {
                        const q = (document.getElementById('vmMemberSearch').value || '').toLowerCase().trim();
                        const rows = document.querySelectorAll('#vmMembersTbody tr');
                        let visibleCount = 0;
                        let totalCount = 0;
                        rows.forEach(tr => {
                            const searchData = tr.getAttribute('data-search');
                            if (searchData === null) return; // empty state row
                            totalCount++;
                            if (!q || searchData.includes(q)) {
                                tr.style.display = '';
                                visibleCount++;
                            } else {
                                tr.style.display = 'none';
                            }
                        });
                        const footerCount = document.getElementById('vmFooterCount');
                        if (footerCount) {
                            footerCount.textContent = q ? ('Showing ' + visibleCount + ' of ' + totalCount + ' member(s)') : ('Showing all ' + totalCount + ' member(s)');
                        }
                    }

                    function removeMemberDirect(groupId, studentId, name) {
                        if (confirm('Remove ' + name + ' from this group?')) {
                            document.getElementById('rmGroupId').value = groupId;
                            document.getElementById('rmStudentId').value = studentId;
                            document.getElementById('removeMemberForm').submit();
                        }
                    }

                    function escapeHtml(text) {
                        if (!text) return '';
                        return text.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;').replace(/'/g, '&#039;');
                    }

                    // Outside click & ESC listener for View Members Modal
                    window.addEventListener('click', function (e) {
                        if (e.target === document.getElementById('viewMembersModal')) closeViewMembersModal();
                    });
                    window.addEventListener('keydown', function (e) {
                        if (e.key === 'Escape') {
                            closeViewMembersModal();
                        }
                    });

                    // Real-time Search and Status Filter for Groups Table
                    const searchInput = document.getElementById('groupSearchInput');
                    const statusSelect = document.getElementById('statusFilterSelect');

                    function filterGroupsTable() {
                        const q = searchInput.value.toLowerCase().trim();
                        const s = statusSelect.value.toUpperCase();
                        document.querySelectorAll('#groupsTable tbody tr').forEach(row => {
                            const name = row.getAttribute('data-group-name') || '';
                            const desc = row.getAttribute('data-group-desc') || '';
                            const status = row.getAttribute('data-status') || '';
                            const textContent = row.textContent.toLowerCase();

                            const matchesText = (q === '' || name.includes(q) || desc.includes(q) || textContent.includes(q));
                            const matchesStatus = (s === '' || status === s);

                            row.style.display = (matchesText && matchesStatus) ? '' : 'none';
                        });
                    }

                    if (searchInput) searchInput.addEventListener('input', filterGroupsTable);
                    if (statusSelect) statusSelect.addEventListener('change', filterGroupsTable);
                </script>
                <script src="${pageContext.request.contextPath}/static/js/table-pagination.js"></script>
                <script>
                    // Sort table columns on header click
                    (function () {
                        var table = document.getElementById('groupsTable');
                        if (!table) return;
                        var headers = table.querySelectorAll('th.sortable-col');
                        var sortDir = {};
                        headers.forEach(function (th) {
                            th.addEventListener('click', function () {
                                var col = parseInt(th.getAttribute('data-col'));
                                var dir = sortDir[col] === 'asc' ? 'desc' : 'asc';
                                sortDir[col] = dir;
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
                                var numRows = tbody.querySelectorAll('tr');
                                var n = 1;
                                numRows.forEach(function (r) {
                                    if (r.cells[0]) r.cells[0].textContent = n++;
                                });
                            });
                        });
                    })();
                </script>
                <jsp:include page="/WEB-INF/views/class/auto-generate-modal.jsp" />
                <script defer
                    src="${pageContext.request.contextPath}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
            </body>

            </html>