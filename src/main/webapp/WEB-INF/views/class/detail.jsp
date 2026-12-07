<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
            <html lang="vi">

            <head>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Class Detail - AMS</title>
                <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css?v=sidebar-smooth-20261030">
                <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/ams-sidebar.css?v=20261021">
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

                    .detail-header-card {
                        background: linear-gradient(135deg, #0f1c3f 0%, #1e3a6e 100%);
                        border-radius: var(--radius-lg);
                        padding: 32px;
                        margin-bottom: 24px;
                        color: #fff;
                        display: flex;
                        align-items: flex-start;
                        justify-content: space-between;
                        gap: 24px;
                        flex-wrap: wrap;
                    }

                    .detail-header-left {
                        flex: 1;
                        min-width: 0;
                    }

                    .detail-class-code {
                        font-size: 12px;
                        font-weight: 700;
                        letter-spacing: 1.5px;
                        text-transform: uppercase;
                        color: #93c5fd;
                        margin-bottom: 8px;
                    }

                    .detail-class-name {
                        font-size: 26px;
                        font-weight: 800;
                        letter-spacing: -.5px;
                        color: #fff;
                        margin-bottom: 10px;
                        line-height: 1.25;
                    }

                    .detail-class-desc {
                        font-size: 14px;
                        color: #94a3b8;
                        line-height: 1.6;
                    }

                    .detail-header-meta {
                        display: flex;
                        flex-direction: column;
                        align-items: flex-end;
                        gap: 12px;
                        flex-shrink: 0;
                    }

                    .detail-meta-badge {
                        display: flex;
                        align-items: center;
                        gap: 8px;
                        font-size: 13px;
                        color: #94a3b8;
                    }

                    .detail-actions-row {
                        display: flex;
                        gap: 10px;
                        flex-wrap: wrap;
                    }

                    .btn-outline-white {
                        background: rgba(255, 255, 255, .1);
                        color: #fff;
                        border: 1px solid rgba(255, 255, 255, .2);
                    }

                    .btn-outline-white:hover {
                        background: rgba(255, 255, 255, .2);
                    }

                    .section-tabs {
                        display: flex;
                        gap: 4px;
                        border-bottom: 2px solid var(--border-color);
                        width: 100%;
                    }

                    .tab-btn {
                        padding: 12px 20px;
                        font-size: 14px;
                        font-weight: 600;
                        color: var(--text-muted);
                        background: none;
                        border: none;
                        border-bottom: 2px solid transparent;
                        margin-bottom: -2px;
                        cursor: pointer;
                        transition: all .2s;
                        display: flex;
                        align-items: center;
                        gap: 8px;
                        font-family: inherit;
                    }

                    .tab-btn:hover {
                        color: var(--color-blue);
                    }

                    .tab-btn.active {
                        color: var(--color-blue);
                        border-bottom-color: var(--color-blue);
                    }

                    .tab-badge {
                        background: var(--color-blue-light);
                        color: var(--color-blue);
                        font-size: 11px;
                        font-weight: 700;
                        padding: 2px 7px;
                        border-radius: var(--radius-full);
                    }

                    .tab-content {
                        display: none;
                    }

                    .tab-content.active {
                        display: block;
                    }

                    .info-grid {
                        display: grid;
                        grid-template-columns: 1fr 1fr;
                    }

                    @media(max-width:700px) {
                        .info-grid {
                            grid-template-columns: 1fr
                        }

                        .detail-header-meta {
                            align-items: flex-start
                        }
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
                                    <a href="${pageContext.request.contextPath}/classes" class="nav-item">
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

                    <div class="app-main">
                        <header class="app-topbar">
                            <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
                        </header>

                        <main class="page-container">
                            <a href="${ctx}${sessionScope.userRole == 'TEACHER' ? '/teacher/classes' : '/classes'}" class="back-link">
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                    stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                                    <polyline points="15 18 9 12 15 6" />
                                </svg>
                                Back to Class List
                            </a>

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

                            <!-- Hero Card -->
                            <div class="detail-header-card">
                                <div class="detail-header-left">
                                    <div class="detail-class-code">&#9679;
                                        <c:out value="${classItem.classCode}" />
                                    </div>
                                    <div class="detail-class-name">
                                        <c:out value="${classItem.className}" />
                                    </div>
                                    <div class="detail-class-desc">
                                        <c:choose>
                                            <c:when test="${not empty classItem.description}">
                                                <c:out value="${classItem.description}" />
                                            </c:when>
                                            <c:otherwise><em style="color:#64748b;">No description provided.</em>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                                <div class="detail-header-meta">
                                    <span
                                        class="badge badge-${classItem.status != null ? classItem.status.toLowerCase() : 'active'}"
                                        style="font-size:13px;padding:6px 14px;">
                                        <c:out value="${classItem.status}" />
                                    </span>
                                    <div class="detail-meta-badge">
                                        Created:
                                        <fmt:formatDate value="${classItem.createdAt}" pattern="dd/MM/yyyy" />
                                    </div>
                                    <c:if test="${sessionScope.userRole == 'EXPERT' || sessionScope.userRole == 'TEACHER'}">
                                        <div class="detail-actions-row">
                                            <c:if test="${sessionScope.userRole == 'EXPERT'}">
                                                <a href="${pageContext.request.contextPath}/expert/class/edit?id=${classItem.classId}" class="btn btn-sm btn-outline-white">
                                                    Edit Class
                                                </a>
                                            </c:if>
                                            <a href="${ctx}${sessionScope.userRole == 'TEACHER' ? '/teacher/classes' : '/classes'}" class="btn btn-sm btn-outline-white">
                                                Class List
                                            </a>
                                        </div>
                                    </c:if>
                                </div>
                            </div>

                            <!-- Stat cards -->
                            <div class="stats-grid" style="grid-template-columns:repeat(3,1fr);margin-bottom:24px;">
                                <c:choose>
                                    <c:when test="${sessionScope.userRole == 'TEACHER' || sessionScope.userRole == 'EXPERT'}">
                                        <a href="${pageContext.request.contextPath}/teacher/class/students?classId=${classItem.classId}"
                                            class="stat-card" style="text-decoration:none;color:inherit;">
                                            <div class="stat-icon blue">
                                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                    <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                                    <circle cx="9" cy="7" r="4" />
                                                </svg>
                                            </div>
                                            <div class="stat-info">
                                                <span class="stat-label">Students Count</span>
                                                <span class="stat-value">
                                                    <c:out value="${classItem.studentCount}" />
                                                </span>
                                            </div>
                                        </a>
                                        <a href="${pageContext.request.contextPath}/teacher/class/groups?classId=${classItem.classId}"
                                            class="stat-card" style="text-decoration:none;color:inherit;">
                                            <div class="stat-icon purple">
                                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                    <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                                    <circle cx="9" cy="7" r="4" />
                                                    <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
                                                    <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                                                </svg>
                                            </div>
                                            <div class="stat-info">
                                                <span class="stat-label">Groups Count</span>
                                                <span class="stat-value">
                                                    <c:out value="${classItem.groupCount}" />
                                                </span>
                                            </div>
                                        </a>
                                        <a href="${pageContext.request.contextPath}/teacher/assignments?classId=${classItem.classId}"
                                            class="stat-card" style="text-decoration:none;color:inherit;">
                                            <div class="stat-icon orange">
                                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                    <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
                                                    <polyline points="14 2 14 8 20 8" />
                                                    <line x1="16" y1="13" x2="8" y2="13" />
                                                    <line x1="16" y1="17" x2="8" y2="17" />
                                                </svg>
                                            </div>
                                            <div class="stat-info">
                                                <span class="stat-label">Assignments Count</span>
                                                <span class="stat-value">
                                                    <c:out value="${classItem.assignmentCount}" />
                                                </span>
                                            </div>
                                        </a>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="stat-card" style="cursor:default;">
                                            <div class="stat-icon blue">
                                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                    <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                                    <circle cx="9" cy="7" r="4" />
                                                </svg>
                                            </div>
                                            <div class="stat-info">
                                                <span class="stat-label">Students Count</span>
                                                <span class="stat-value">
                                                    <c:out value="${classItem.studentCount}" />
                                                </span>
                                            </div>
                                        </div>
                                        <div class="stat-card" style="cursor:default;">
                                            <div class="stat-icon purple">
                                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                    <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                                    <circle cx="9" cy="7" r="4" />
                                                    <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
                                                    <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                                                </svg>
                                            </div>
                                            <div class="stat-info">
                                                <span class="stat-label">Groups Count</span>
                                                <span class="stat-value">
                                                    <c:out value="${classItem.groupCount}" />
                                                </span>
                                            </div>
                                        </div>
                                        <div class="stat-card" style="cursor:default;">
                                            <div class="stat-icon orange">
                                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                                    <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
                                                    <polyline points="14 2 14 8 20 8" />
                                                    <line x1="16" y1="13" x2="8" y2="13" />
                                                    <line x1="16" y1="17" x2="8" y2="17" />
                                                </svg>
                                            </div>
                                            <div class="stat-info">
                                                <span class="stat-label">Assignments Count</span>
                                                <span class="stat-value">
                                                    <c:out value="${classItem.assignmentCount}" />
                                                </span>
                                            </div>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <!-- Navigation Links -->
                            <div class="content-card">
                                <div class="card-header" style="padding-bottom:0;border-bottom:none;">
                                    <div class="section-tabs">
                                        <a href="${pageContext.request.contextPath}/teacher/class/detail?id=${classItem.classId}" class="tab-btn active" style="text-decoration:none;">
                                            <svg width="15" height="15" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="2">
                                                <circle cx="12" cy="12" r="10" />
                                                <line x1="12" y1="8" x2="12" y2="12" />
                                                <line x1="12" y1="16" x2="12.01" y2="16" />
                                            </svg>
                                            Class Info
                                        </a>
                                        <c:if test="${sessionScope.userRole == 'TEACHER' || sessionScope.userRole == 'EXPERT'}">
                                            <a href="${pageContext.request.contextPath}/teacher/class/students?classId=${classItem.classId}" class="tab-btn" style="text-decoration:none;">
                                                <svg width="15" height="15" viewBox="0 0 24 24" fill="none"
                                                    stroke="currentColor" stroke-width="2">
                                                    <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                                    <circle cx="9" cy="7" r="4" />
                                                </svg>
                                                Students <span class="tab-badge">
                                                    <c:out value="${classItem.studentCount}" />
                                                </span>
                                            </a>
                                            <a href="${pageContext.request.contextPath}/groups?classId=${classItem.classId}" class="tab-btn" style="text-decoration:none;">
                                                <svg width="15" height="15" viewBox="0 0 24 24" fill="none"
                                                    stroke="currentColor" stroke-width="2">
                                                    <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                                    <circle cx="9" cy="7" r="4" />
                                                    <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
                                                    <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                                                </svg>
                                                Groups <span class="tab-badge">
                                                    <c:out value="${classItem.groupCount}" />
                                                </span>
                                            </a>
                                        </c:if>
                                    </div>
                                </div>
                                <!-- Tab Info -->
                                <div id="tab-info" class="tab-content active">
                                    <div class="info-grid">
                                        <%-- Row 1: Class Code | Status --%>
                                        <div style="padding:18px 24px;border-bottom:1px solid var(--border-light);border-right:1px solid var(--border-light);">
                                            <div class="info-label">Class Code</div>
                                            <div class="info-val" style="font-weight:700;color:var(--color-blue);font-size:16px;margin-top:4px;">
                                                <c:out value="${classItem.classCode}" />
                                            </div>
                                        </div>
                                        <div style="padding:18px 24px;border-bottom:1px solid var(--border-light);">
                                            <div class="info-label">Status</div>
                                            <div style="margin-top:4px;"><span
                                                    class="badge badge-${classItem.status != null ? classItem.status.toLowerCase() : 'active'}">
                                                    <c:out value="${classItem.status}" />
                                                </span></div>
                                        </div>

                                        <%-- Row 2: Class Name | Semester --%>
                                        <div style="padding:18px 24px;border-bottom:1px solid var(--border-light);border-right:1px solid var(--border-light);">
                                            <div class="info-label">Class Name</div>
                                            <div class="info-val" style="margin-top:4px;">
                                                <c:out value="${classItem.className}" />
                                            </div>
                                        </div>
                                        <div style="padding:18px 24px;border-bottom:1px solid var(--border-light);">
                                            <div class="info-label">Semester</div>
                                            <div class="info-val" style="margin-top:6px;">
                                                <c:choose>
                                                    <c:when test="${not empty classItem.semesterName}">
                                                        <span style="background:#f0f9ff; color:#0369a1; padding:3px 10px; border-radius:10px; font-weight:700; font-size:12.5px; letter-spacing:0.2px;">
                                                            <c:out value="${classItem.semesterName}"/>
                                                        </span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <em style="color:var(--text-light);">Not assigned</em>
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>
                                        </div>

                                        <%-- Row 3: Teacher | Subject (Supports Multiple Subjects) --%>
                                        <div style="padding:18px 24px;border-bottom:1px solid var(--border-light);border-right:1px solid var(--border-light);">
                                            <div class="info-label">Lecturer(s)</div>
                                            <div class="info-val" style="margin-top:4px;font-weight:600;">
                                                <c:choose>
                                                    <c:when test="${not empty classItem.subjectList}">
                                                        <c:forEach var="cs" items="${classItem.subjectList}">
                                                            <div style="margin-bottom:4px;">
                                                                <c:out value="${not empty cs.teacherName ? cs.teacherName : 'Not assigned'}" />
                                                                <span style="font-size:12px;color:var(--text-secondary);font-weight:400;">(<c:out value="${cs.subjectCode}"/>)</span>
                                                            </div>
                                                        </c:forEach>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <c:out value="${not empty classItem.teacherName ? classItem.teacherName : 'Not assigned'}" />
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>
                                        </div>
                                        <div style="padding:18px 24px;border-bottom:1px solid var(--border-light);">
                                            <div class="info-label">Subject(s)</div>
                                            <div class="info-val" style="margin-top:4px;">
                                                <c:choose>
                                                    <c:when test="${not empty classItem.subjectList}">
                                                        <c:forEach var="cs" items="${classItem.subjectList}">
                                                            <div style="margin-bottom:4px;">
                                                                <span style="font-weight:700;color:var(--color-blue);"><c:out value="${cs.subjectCode}"/></span>
                                                                <span style="color:var(--text-secondary);font-size:13px;">(<c:out value="${cs.subjectName}"/>)</span>
                                                            </div>
                                                        </c:forEach>
                                                    </c:when>
                                                    <c:when test="${not empty classItem.subjectCode}">
                                                        <span style="font-weight:700;color:var(--color-blue);"><c:out value="${classItem.subjectCode}"/></span>
                                                        <span style="color:var(--text-secondary);font-size:13px;">(<c:out value="${classItem.subjectName}"/>)</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <em style="color:var(--text-light);">Not assigned</em>
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>
                                        </div>

                                        <%-- Row 4: Created At | Updated At --%>
                                        <div style="padding:18px 24px;border-bottom:1px solid var(--border-light);border-right:1px solid var(--border-light);">
                                            <div class="info-label">Created At</div>
                                            <div class="info-val" style="margin-top:4px;">
                                                <fmt:formatDate value="${classItem.createdAt}" pattern="dd/MM/yyyy HH:mm" />
                                            </div>
                                        </div>
                                        <div style="padding:18px 24px;border-bottom:1px solid var(--border-light);">
                                            <div class="info-label">Updated At</div>
                                            <div class="info-val" style="margin-top:4px;">
                                                <fmt:formatDate value="${classItem.updatedAt}" pattern="dd/MM/yyyy HH:mm" />
                                            </div>
                                        </div>

                                        <%-- Row 5: Students/Groups | Description --%>
                                        <div style="padding:18px 24px;border-right:1px solid var(--border-light);">
                                            <div class="info-label">Students / Groups</div>
                                            <div class="info-val" style="margin-top:6px; display:flex; flex-direction:column; gap:4px;">
                                                <div>
                                                    <span style="color:var(--color-blue); font-weight:700; font-size:15px;"><c:out value="${classItem.studentCount}" /></span>
                                                    <span style="color:var(--text-secondary); font-size:13px;"> students</span>
                                                </div>
                                                <div>
                                                    <span style="color:var(--color-purple); font-weight:700; font-size:15px;"><c:out value="${classItem.groupCount}" /></span>
                                                    <span style="color:var(--text-secondary); font-size:13px;"> groups</span>
                                                </div>
                                            </div>
                                        </div>
                                        <div style="padding:18px 24px;">
                                            <div class="info-label" style="margin-bottom:8px;">Description</div>
                                            <div class="info-val" style="line-height:1.7;color:var(--text-secondary);">
                                                <c:choose>
                                                    <c:when test="${not empty classItem.description}">
                                                        <c:out value="${classItem.description}" />
                                                    </c:when>
                                                    <c:otherwise><em style="color:var(--text-light);">No description provided.</em></c:otherwise>
                                                </c:choose>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </main>
                    </div>
                </div>

                <script defer src="${pageContext.request.contextPath}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
            </body>
            </html>
