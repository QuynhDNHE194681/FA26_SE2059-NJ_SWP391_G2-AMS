<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="isAdmin" value="${sessionScope.userRole == 'ADMIN'}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Semesters &amp; Subjects - AMS</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/static/images/favicon.svg">
    <link rel="stylesheet" href="${ctx}/static/css/app.css?v=sidebar-smooth-20261030">
    <link rel="stylesheet" href="${ctx}/static/css/ams-sidebar.css?v=20261021">
    <style>
        .curriculum-container {
            max-width: 1040px;
            margin: 0 auto;
        }
        .academic-header-banner {
            background: linear-gradient(135deg, #0f172a 0%, #1e293b 60%, #334155 100%);
            border-radius: var(--radius-lg, 12px);
            padding: 28px 32px;
            color: #ffffff;
            margin-bottom: 24px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            box-shadow: 0 10px 25px -5px rgba(15, 23, 42, 0.25);
        }
        .curriculum-tabs-nav {
            display: flex;
            gap: 8px;
            border-bottom: 2px solid var(--border-color, #e2e8f0);
            margin-bottom: 24px;
        }
        .curriculum-tab-btn {
            background: none;
            border: none;
            padding: 12px 20px;
            font-size: 14px;
            font-weight: 600;
            color: var(--text-secondary, #64748b);
            cursor: pointer;
            border-bottom: 2px solid transparent;
            margin-bottom: -2px;
            display: inline-flex;
            align-items: center;
            gap: 8px;
            transition: all 0.2s;
        }
        .curriculum-tab-btn:hover {
            color: var(--color-blue, #2563eb);
        }
        .curriculum-tab-btn.active {
            color: var(--color-blue, #2563eb);
            border-bottom-color: var(--color-blue, #2563eb);
        }
        .tab-pane {
            display: none;
            animation: fadeIn 0.2s ease;
        }
        .tab-pane.active {
            display: block;
        }
        .search-box-wrap {
            position: relative;
            max-width: 320px;
            width: 100%;
        }
        .search-box-wrap input {
            width: 100%;
            padding: 8px 12px 8px 36px;
            border: 1px solid var(--border-color, #e2e8f0);
            border-radius: var(--radius-md, 8px);
            font-size: 13.5px;
            outline: none;
            transition: border-color 0.2s;
        }
        .search-box-wrap input:focus {
            border-color: var(--color-blue, #2563eb);
            box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.15);
        }
        /* Sortable table columns */
        th.sortable-col {
            cursor: pointer;
            user-select: none;
            transition: background 0.15s, color 0.15s;
            white-space: nowrap;
        }
        th.sortable-col:hover {
            color: var(--color-blue, #2563eb);
            background: rgba(37, 99, 235, 0.04);
        }
        .sort-icon {
            display: inline-block;
            margin-left: 4px;
            font-size: 13px;
            color: var(--text-muted, #94a3b8);
        }
        th.sortable-col.sorted-asc .sort-icon,
        th.sortable-col.sorted-desc .sort-icon {
            color: var(--color-blue, #2563eb);
            font-weight: bold;
        }
        .search-box-wrap svg {
            position: absolute;
            left: 10px;
            top: 50%;
            transform: translateY(-50%);
            color: var(--text-muted, #94a3b8);
        }
        .badge-status {
            padding: 3px 8px;
            border-radius: 999px;
            font-size: 11.5px;
            font-weight: 600;
            display: inline-flex;
            align-items: center;
            gap: 4px;
        }
        .badge-active {
            background: #ecfdf5;
            color: #047857;
            border: 1px solid #a7f3d0;
        }
        .badge-upcoming {
            background: #eff6ff;
            color: #1d4ed8;
            border: 1px solid #bfdbfe;
        }
        .badge-completed {
            background: #f1f5f9;
            color: #475569;
            border: 1px solid #e2e8f0;
        }
    </style>
</head>
<body>
<div class="app-layout">
    <c:choose>
        <c:when test="${isAdmin}">
            <c:set var="adminActive" value="" />
            <%@ include file="/WEB-INF/views/admin/admin-sidebar.jsp" %>
        </c:when>
        <c:otherwise>
    <!-- App Sidebar -->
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
                    <a href="${ctx}/classes" class="nav-item">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/>
                        </svg>
                        <span>My Class</span>
                    </a>
                    <a href="${ctx}/student/scopes" class="nav-item">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M4 19.5v-15A2.5 2.5 0 0 1 6.5 2H20v20H6.5a2.5 2.5 0 0 1-2.5-2.5Z"/>
                            <path d="M6 6h10"/>
                            <path d="M6 10h10"/>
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
                    <a href="${ctx}/student/time-logs" class="nav-item">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <circle cx="12" cy="12" r="9"/>
                            <path d="M12 7v5l3 2"/>
                        </svg>
                        <span>Time Logs</span>
                    </a>
                    <a href="${ctx}/curriculum" class="nav-item active">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
                            <line x1="16" y1="2" x2="16" y2="6"/>
                            <line x1="8" y1="2" x2="8" y2="6"/>
                            <line x1="3" y1="10" x2="21" y2="10"/>
                        </svg>
                        <span>Curriculum</span>
                    </a>
                </c:when>
                <c:when test="${sessionScope.userRole == 'EXPERT'}">
                    <%@ include file="/WEB-INF/views/dashboard/expert-workspace-links.jspf" %>
                    <a href="${ctx}/classes" class="nav-item">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M22 10v6M2 10l10-5 10 5-10 5z"/>
                            <path d="M6 12v5c3 3 9 3 12 0v-5"/>
                        </svg>
                        <span>Class Management</span>
                    </a>
                    <a href="${ctx}/curriculum" class="nav-item active">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
                            <line x1="16" y1="2" x2="16" y2="6"/>
                            <line x1="8" y1="2" x2="8" y2="6"/>
                            <line x1="3" y1="10" x2="21" y2="10"/>
                        </svg>
                        <span>Curriculum</span>
                    </a>
                </c:when>
                <c:otherwise>
                    <a href="${ctx}/dashboard" class="nav-item">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/></svg>
                        <span>Dashboard</span>
                    </a>
                    <a href="${ctx}/teacher/classes" class="nav-item">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
                        <span>Classes</span>
                    </a>
                    <a href="${ctx}/teacher/assignments" class="nav-item">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/><polyline points="10 9 9 9 8 9"/></svg>
                        <span>Assignments</span>
                    </a>
                    <a href="${ctx}/curriculum" class="nav-item active">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
                            <line x1="16" y1="2" x2="16" y2="6"/>
                            <line x1="8" y1="2" x2="8" y2="6"/>
                            <line x1="3" y1="10" x2="21" y2="10"/>
                        </svg>
                        <span>Curriculum</span>
                    </a>
                </c:otherwise>
            </c:choose>
        </nav>
    </aside>
        </c:otherwise>
    </c:choose>

    <!-- Main Content Area -->
    <div class="app-main">
        <header class="app-topbar">
            <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
        </header>

        <main class="page-container">
            <div class="curriculum-container">

                <!-- Page Header (Đồng bộ chuẩn giao diện với Classes và Assignments) -->
                <div class="page-header">
                    <div class="page-title-group">
                        <h1>Semesters &amp; Subjects</h1>
                        <p>Explore academic semesters and subjects in the AMS system.</p>
                    </div>
                </div>

                <!-- Navigation Tabs -->
                <div class="curriculum-tabs-nav">
                    <button type="button" class="curriculum-tab-btn ${activeTab == 'semesters' ? 'active' : ''}" onclick="switchTab('semesters', this)">
                        <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
                        Semesters (${not empty semesters ? semesters.size() : 0})
                    </button>
                    <button type="button" class="curriculum-tab-btn ${activeTab == 'subjects' ? 'active' : ''}" onclick="switchTab('subjects', this)">
                        <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="8" y1="6" x2="21" y2="6"/><line x1="8" y1="12" x2="21" y2="12"/><line x1="8" y1="18" x2="21" y2="18"/><line x1="3" y1="6" x2="3.01" y2="6"/><line x1="3" y1="12" x2="3.01" y2="12"/><line x1="3" y1="18" x2="3.01" y2="18"/></svg>
                        Subjects (${not empty subjects ? subjects.size() : 0})
                    </button>
                </div>

                <!-- TAB 1: SEMESTERS -->
                <div class="tab-pane ${activeTab == 'semesters' ? 'active' : ''}" id="pane-semesters">
                    <div class="content-card">
                        <div class="card-header" style="display:flex; justify-content:space-between; align-items:center;">
                            <span class="card-title">Academic Semesters List</span>
                            <c:if test="${isAdmin}">
                                <a href="${ctx}/admin/settings/semesters" class="btn btn-primary btn-sm">
                                    Manage Semesters
                                </a>
                            </c:if>
                        </div>
                        <div class="table-responsive">
                            <table class="data-table" id="semestersTable" style="margin:0;">
                                <thead>
                                    <tr>
                                        <th style="width:60px;">#</th>
                                        <th class="sortable-col" data-col="1">Semester Name <span class="sort-icon">&#8597;</span></th>
                                        <th class="sortable-col" data-col="2">Status <span class="sort-icon">&#8597;</span></th>
                                        <th class="sortable-col" data-col="3">Start Date <span class="sort-icon">&#8597;</span></th>
                                        <th class="sortable-col" data-col="4">End Date <span class="sort-icon">&#8597;</span></th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:choose>
                                        <c:when test="${empty semesters}">
                                            <tr><td colspan="5" style="text-align:center; padding:32px; color:var(--text-muted, #64748b);">No semesters found in the system.</td></tr>
                                        </c:when>
                                        <c:otherwise>
                                            <c:forEach var="sem" items="${semesters}" varStatus="status">
                                                <tr class="semester-row">
                                                    <td>${status.index + 1}</td>
                                                    <td style="font-weight:600; color:var(--color-blue, #2563eb);"><c:out value="${sem.name}"/></td>
                                                    <td>
                                                        <c:choose>
                                                            <c:when test="${sem.status == 'ACTIVE'}">
                                                                <span class="badge-status badge-active">● Active</span>
                                                            </c:when>
                                                            <c:when test="${sem.status == 'UPCOMING'}">
                                                                <span class="badge-status badge-upcoming">Upcoming</span>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <span class="badge-status badge-completed"><c:out value="${sem.status}"/></span>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </td>
                                                    <td><c:out value="${not empty sem.startDate ? sem.startDate : '—'}"/></td>
                                                    <td><c:out value="${not empty sem.endDate ? sem.endDate : '—'}"/></td>
                                                </tr>
                                            </c:forEach>
                                        </c:otherwise>
                                    </c:choose>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <!-- TAB 2: SUBJECTS -->
                <div class="tab-pane ${activeTab == 'subjects' ? 'active' : ''}" id="pane-subjects">
                    <div class="content-card">
                        <div class="card-header" style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:12px;">
                            <span class="card-title">Subjects List</span>
                            <div style="display:flex; align-items:center; gap:12px;">
                                <div class="search-box-wrap">
                                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
                                    <input type="text" id="subjectFilterInput" placeholder="Filter subject code or name...">
                                </div>
                                <c:if test="${isAdmin}">
                                    <a href="${ctx}/admin/settings/subjects" class="btn btn-primary btn-sm">
                                        Manage Subjects
                                    </a>
                                </c:if>
                            </div>
                        </div>
                        <div class="table-responsive">
                            <table class="data-table" id="subjectsTable" style="margin:0;">
                                <thead>
                                    <tr>
                                        <th style="width:60px;">#</th>
                                        <th class="sortable-col" data-col="1" style="width:160px;">Subject Code <span class="sort-icon">&#8597;</span></th>
                                        <th class="sortable-col" data-col="2">Subject Name <span class="sort-icon">&#8597;</span></th>
                                        <th class="sortable-col" data-col="3" style="width:160px;">Category <span class="sort-icon">&#8597;</span></th>
                                        <th class="sortable-col" data-col="4" style="width:100px;">Credits <span class="sort-icon">&#8597;</span></th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:choose>
                                        <c:when test="${empty subjects}">
                                            <tr><td colspan="5" style="text-align:center; padding:32px; color:var(--text-muted, #64748b);">No subjects found in the system.</td></tr>
                                        </c:when>
                                        <c:otherwise>
                                            <c:forEach var="sub" items="${subjects}" varStatus="status">
                                                <tr class="subject-row">
                                                    <td>${status.index + 1}</td>
                                                    <td style="font-weight:700; color:var(--color-blue, #2563eb); font-family:monospace; font-size:14px;"><c:out value="${sub.subjectCode}"/></td>
                                                    <td style="font-weight:500;"><c:out value="${sub.subjectName}"/></td>
                                                    <td><c:out value="${not empty sub.category ? sub.category : 'General'}"/></td>
                                                    <td><c:out value="${not empty sub.credit ? sub.credit : '—'}"/></td>
                                                </tr>
                                            </c:forEach>
                                        </c:otherwise>
                                    </c:choose>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

            </div>
        </main>
    </div>
</div>

<script>
    function switchTab(tabName, btn) {
        document.querySelectorAll('.curriculum-tab-btn').forEach(function(b) {
            b.classList.remove('active');
        });
        document.querySelectorAll('.tab-pane').forEach(function(p) {
            p.classList.remove('active');
        });

        btn.classList.add('active');
        var targetPane = document.getElementById('pane-' + tabName);
        if (targetPane) {
            targetPane.classList.add('active');
        }
    }

    // --- Bộ điều khiển Tìm kiếm & Phân trang chuyên dụng cho Semesters & Subjects ---
    (function () {
        const PAGE_SIZE = 10;

        function initSemestersPagination() {
            const table = document.getElementById('semestersTable');
            if (!table) return;
            const tbody = table.querySelector('tbody');
            if (!tbody) return;
            const rows = Array.from(tbody.querySelectorAll('.semester-row'));
            if (rows.length === 0) return;

            let footer = document.getElementById('semestersPaginationFooter');
            if (!footer) {
                footer = document.createElement('div');
                footer.id = 'semestersPaginationFooter';
                footer.className = 'table-pagination-footer';
                footer.style.cssText = 'padding:16px 24px;border-top:1px solid var(--border-color,#e2e8f0);display:flex;align-items:center;justify-content:space-between;gap:12px;font-size:13.5px;color:var(--text-muted,#64748b);background:#fff;border-bottom-left-radius:var(--radius-lg,12px);border-bottom-right-radius:var(--radius-lg,12px);';
                table.closest('.content-card').appendChild(footer);
            }

            let currentPage = 1;
            const totalPages = Math.ceil(rows.length / PAGE_SIZE) || 1;

            function render() {
                const start = (currentPage - 1) * PAGE_SIZE;
                const end = start + PAGE_SIZE;
                rows.forEach(function (row, i) {
                    row.style.display = (i >= start && i < end) ? '' : 'none';
                });

                const displayedCount = Math.min(end, rows.length);
                let navHtml = '';
                if (totalPages > 1) {
                    for (var p = 1; p <= totalPages; p++) {
                        var isActive = p === currentPage;
                        navHtml += '<button type="button" class="btn-page" data-page="' + p + '" style="min-width:32px;height:32px;padding:0 8px;border:1px solid var(--border-color,#e2e8f0);border-radius:6px;background:' + (isActive ? 'var(--color-blue,#2563eb)' : '#fff') + ';color:' + (isActive ? '#fff' : 'var(--text-primary,#0f172a)') + ';font-weight:' + (isActive ? '700' : '500') + ';cursor:pointer;">' + p + '</button>';
                    }
                }

                footer.innerHTML = '<span>Total <strong style="color:var(--text-primary,#0f172a);">' + rows.length + '</strong> records</span>' +
                    '<div style="display:flex;align-items:center;justify-content:flex-end;gap:14px;flex-wrap:wrap;">' +
                    '<span>Showing ' + (rows.length > 0 ? (start + 1) : 0) + '–' + displayedCount + ' of ' + rows.length + ' semesters</span>' +
                    '<nav aria-label="Semesters pages" style="display:flex;align-items:center;gap:4px;">' + navHtml + '</nav>' +
                    '</div>';

                footer.querySelectorAll('.btn-page').forEach(function (btn) {
                    btn.addEventListener('click', function () {
                        currentPage = parseInt(this.getAttribute('data-page'), 10);
                        render();
                    });
                });
            }
            render();
        }

        function initSubjectsPagination() {
            const table = document.getElementById('subjectsTable');
            const input = document.getElementById('subjectFilterInput');
            if (!table) return;
            const tbody = table.querySelector('tbody');
            if (!tbody) return;
            const rows = Array.from(tbody.querySelectorAll('.subject-row'));
            if (rows.length === 0) return;

            let footer = document.getElementById('subjectsPaginationFooter');
            if (!footer) {
                footer = document.createElement('div');
                footer.id = 'subjectsPaginationFooter';
                footer.className = 'table-pagination-footer';
                footer.style.cssText = 'padding:16px 24px;border-top:1px solid var(--border-color,#e2e8f0);display:flex;align-items:center;justify-content:space-between;gap:12px;font-size:13.5px;color:var(--text-muted,#64748b);background:#fff;border-bottom-left-radius:var(--radius-lg,12px);border-bottom-right-radius:var(--radius-lg,12px);';
                table.closest('.content-card').appendChild(footer);
            }

            let noMatchRow = document.getElementById('noMatchSubjectsRow');
            if (!noMatchRow) {
                noMatchRow = document.createElement('tr');
                noMatchRow.id = 'noMatchSubjectsRow';
                noMatchRow.innerHTML = '<td colspan="5" style="text-align:center;padding:36px;color:var(--text-muted,#64748b);">No subjects match your search.</td>';
                noMatchRow.style.display = 'none';
                tbody.appendChild(noMatchRow);
            }

            let currentPage = 1;

            function getFilteredRows() {
                var query = input ? input.value.trim().toLowerCase() : '';
                if (!query) return rows;
                return rows.filter(function (row) {
                    return row.innerText.toLowerCase().indexOf(query) !== -1;
                });
            }

            function render() {
                var filtered = getFilteredRows();
                var totalPages = Math.ceil(filtered.length / PAGE_SIZE) || 1;
                if (currentPage > totalPages) currentPage = 1;

                var start = (currentPage - 1) * PAGE_SIZE;
                var end = start + PAGE_SIZE;

                rows.forEach(function (r) { r.style.display = 'none'; });

                if (filtered.length === 0) {
                    noMatchRow.style.display = '';
                } else {
                    noMatchRow.style.display = 'none';
                    filtered.forEach(function (row, i) {
                        row.style.display = (i >= start && i < end) ? '' : 'none';
                    });
                }

                var displayedCount = Math.min(end, filtered.length);
                var navHtml = '';
                if (totalPages > 1) {
                    for (var p = 1; p <= totalPages; p++) {
                        var isActive = p === currentPage;
                        navHtml += '<button type="button" class="btn-page" data-page="' + p + '" style="min-width:32px;height:32px;padding:0 8px;border:1px solid var(--border-color,#e2e8f0);border-radius:6px;background:' + (isActive ? 'var(--color-blue,#2563eb)' : '#fff') + ';color:' + (isActive ? '#fff' : 'var(--text-primary,#0f172a)') + ';font-weight:' + (isActive ? '700' : '500') + ';cursor:pointer;">' + p + '</button>';
                    }
                }

                var filterNote = (filtered.length !== rows.length) ? ' (filtered from ' + rows.length + ')' : '';
                footer.innerHTML = '<span>Total <strong style="color:var(--text-primary,#0f172a);">' + filtered.length + '</strong> records' + filterNote + '</span>' +
                    '<div style="display:flex;align-items:center;justify-content:flex-end;gap:14px;flex-wrap:wrap;">' +
                    '<span>Showing ' + (filtered.length > 0 ? (start + 1) : 0) + '–' + displayedCount + ' of ' + filtered.length + ' subjects</span>' +
                    '<nav aria-label="Subjects pages" style="display:flex;align-items:center;gap:4px;">' + navHtml + '</nav>' +
                    '</div>';

                footer.querySelectorAll('.btn-page').forEach(function (btn) {
                    btn.addEventListener('click', function () {
                        currentPage = parseInt(this.getAttribute('data-page'), 10);
                        render();
                    });
                });
            }

            if (input) {
                input.addEventListener('input', function () {
                    currentPage = 1;
                    render();
                });
            }

            render();
        }

        function initAll() {
            initSemestersPagination();
            initSubjectsPagination();
        }

        window._amsReInit = initAll;

        if (document.readyState === 'loading') {
            document.addEventListener('DOMContentLoaded', initAll);
        } else {
            initAll();
        }
    })();

    // --- Sort handler for Semesters & Subjects tables ---
    (function () {
        function installSort(tableId) {
            var table = document.getElementById(tableId);
            if (!table) return;
            var headers = table.querySelectorAll('th.sortable-col');
            var sortDir = {};
            headers.forEach(function (th) {
                th.addEventListener('click', function () {
                    var col = parseInt(th.getAttribute('data-col'), 10);
                    var dir = sortDir[col] === 'asc' ? 'desc' : 'asc';
                    sortDir[col] = dir;
                    // Reset all sort icons
                    headers.forEach(function (h) {
                        h.classList.remove('sorted-asc', 'sorted-desc');
                        var icon = h.querySelector('.sort-icon');
                        if (icon) icon.innerHTML = '&#8597;';
                    });
                    th.classList.add(dir === 'asc' ? 'sorted-asc' : 'sorted-desc');
                    var icon = th.querySelector('.sort-icon');
                    if (icon) icon.innerHTML = dir === 'asc' ? '&#8593;' : '&#8595;';

                    var tbody = table.querySelector('tbody');
                    var rows = Array.from(tbody.querySelectorAll('tr')).filter(function (r) {
                        return !r.id || (r.id !== 'noMatchSemestersRow' && r.id !== 'noMatchSubjectsRow');
                    });
                    rows.sort(function (a, b) {
                        var aVal = a.cells[col] ? a.cells[col].innerText.trim() : '';
                        var bVal = b.cells[col] ? b.cells[col].innerText.trim() : '';
                        // Date sort (YYYY-MM-DD)
                        if (/^\d{4}-\d{2}-\d{2}/.test(aVal) && /^\d{4}-\d{2}-\d{2}/.test(bVal)) {
                            return dir === 'asc' ? aVal.localeCompare(bVal) : bVal.localeCompare(aVal);
                        }
                        // Numeric sort
                        var aNum = parseFloat(aVal);
                        var bNum = parseFloat(bVal);
                        if (!isNaN(aNum) && !isNaN(bNum)) {
                            return dir === 'asc' ? (aNum - bNum) : (bNum - aNum);
                        }
                        return dir === 'asc' ? aVal.localeCompare(bVal) : bVal.localeCompare(aVal);
                    });
                    rows.forEach(function (r) { tbody.appendChild(r); });

                    // Reinit pagination to reflect new row order
                    if (typeof window._amsReInit === 'function') window._amsReInit();
                });
            });
        }

        function init() {
            installSort('semestersTable');
            installSort('subjectsTable');
        }

        if (document.readyState === 'loading') {
            document.addEventListener('DOMContentLoaded', init);
        } else {
            init();
        }
    })();
</script>
<script defer src="${ctx}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
</body>
</html>
