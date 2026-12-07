<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Teacher Dashboard - AMS</title>
            <meta name="description"
                content="AMS Teacher Dashboard - Manage your classes, students, and assignments efficiently.">
            <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css?v=sidebar-smooth-20261030">
            <style>
                /* ===== Welcome Banner ===== */
                .welcome-banner {
                    background: linear-gradient(135deg, #0f3460 0%, #16213e 40%, #1a1a2e 100%);
                    border-radius: var(--radius-lg);
                    padding: 32px 36px;
                    margin-bottom: 28px;
                    display: flex;
                    align-items: center;
                    justify-content: space-between;
                    gap: 24px;
                    position: relative;
                    overflow: hidden;
                }

                .welcome-banner::before {
                    content: '';
                    position: absolute;
                    right: -60px;
                    top: -60px;
                    width: 240px;
                    height: 240px;
                    border-radius: 50%;
                    background: rgba(99, 179, 237, 0.08);
                }

                .welcome-banner::after {
                    content: '';
                    position: absolute;
                    right: 80px;
                    bottom: -80px;
                    width: 180px;
                    height: 180px;
                    border-radius: 50%;
                    background: rgba(139, 92, 246, 0.07);
                }

                .welcome-text h2 {
                    font-size: 24px;
                    font-weight: 800;
                    color: #fff;
                    letter-spacing: -0.5px;
                    margin-bottom: 6px;
                }

                .welcome-text p {
                    color: rgba(255, 255, 255, 0.65);
                    font-size: 14px;
                }

                .welcome-pills {
                    display: flex;
                    gap: 8px;
                    margin-top: 16px;
                    flex-wrap: wrap;
                }

                .welcome-pill {
                    display: inline-flex;
                    align-items: center;
                    gap: 6px;
                    background: rgba(255, 255, 255, 0.10);
                    border: 1px solid rgba(255, 255, 255, 0.14);
                    border-radius: var(--radius-full);
                    padding: 5px 14px;
                    font-size: 12px;
                    font-weight: 600;
                    color: rgba(255, 255, 255, 0.88);
                }

                .welcome-pill-dot {
                    width: 7px;
                    height: 7px;
                    border-radius: 50%;
                }

                .welcome-cta {
                    flex-shrink: 0;
                    z-index: 1;
                    display: flex;
                    flex-direction: column;
                    gap: 10px;
                    align-items: flex-end;
                }

                .btn-white {
                    background: #fff;
                    color: #0f3460;
                    font-weight: 700;
                    padding: 10px 20px;
                    border-radius: var(--radius-md);
                    border: none;
                    font-size: 14px;
                    text-decoration: none;
                    display: inline-flex;
                    align-items: center;
                    gap: 8px;
                    transition: box-shadow 0.2s, transform 0.2s;
                    white-space: nowrap;
                }

                .btn-white:hover {
                    box-shadow: 0 6px 20px rgba(0, 0, 0, 0.25);
                    transform: translateY(-1px);
                }

                .btn-white-outline {
                    background: rgba(255, 255, 255, 0.08);
                    color: rgba(255, 255, 255, 0.88);
                    font-weight: 600;
                    padding: 9px 18px;
                    border-radius: var(--radius-md);
                    border: 1px solid rgba(255, 255, 255, 0.20);
                    font-size: 13px;
                    text-decoration: none;
                    display: inline-flex;
                    align-items: center;
                    gap: 7px;
                    transition: background 0.2s;
                    white-space: nowrap;
                }

                .btn-white-outline:hover {
                    background: rgba(255, 255, 255, 0.14);
                }

                /* ===== Quick Nav Grid ===== */
                .quick-nav-grid {
                    display: grid;
                    grid-template-columns: repeat(auto-fit, minmax(190px, 1fr));
                    gap: 14px;
                    margin-bottom: 28px;
                }

                .quick-nav-card {
                    background: #fff;
                    border: 1px solid var(--border-color);
                    border-radius: var(--radius-lg);
                    padding: 18px 20px;
                    text-decoration: none;
                    color: inherit;
                    display: flex;
                    align-items: center;
                    gap: 14px;
                    transition: transform 0.2s, box-shadow 0.2s, border-color 0.2s;
                }

                .quick-nav-card:hover {
                    transform: translateY(-2px);
                    box-shadow: var(--shadow-md);
                    border-color: var(--color-blue);
                }

                .quick-nav-icon {
                    width: 42px;
                    height: 42px;
                    border-radius: var(--radius-md);
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    flex-shrink: 0;
                }

                .quick-nav-icon svg {
                    width: 20px;
                    height: 20px;
                }

                .quick-nav-label {
                    font-size: 13px;
                    font-weight: 700;
                    color: var(--text-primary);
                }

                .quick-nav-sub {
                    font-size: 12px;
                    color: var(--text-muted);
                    margin-top: 2px;
                }

                /* ===== Recent Classes List ===== */
                .class-list-item {
                    display: flex;
                    align-items: center;
                    gap: 16px;
                    padding: 16px 20px;
                    border-bottom: 1px solid var(--border-light);
                    text-decoration: none;
                    color: inherit;
                    transition: background 0.15s;
                }

                .class-list-item:last-child {
                    border-bottom: none;
                }

                .class-list-item:hover {
                    background: #f8fafc;
                }

                .class-code-badge {
                    width: 48px;
                    height: 48px;
                    border-radius: var(--radius-md);
                    background: var(--color-blue-light);
                    color: var(--color-blue-dark);
                    font-size: 11px;
                    font-weight: 800;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    flex-shrink: 0;
                    text-align: center;
                    word-break: break-all;
                }

                .class-item-info {
                    flex: 1;
                    min-width: 0;
                }

                .class-item-name {
                    font-size: 14px;
                    font-weight: 700;
                    color: var(--text-primary);
                    white-space: nowrap;
                    overflow: hidden;
                    text-overflow: ellipsis;
                }

                .class-item-meta {
                    font-size: 12px;
                    color: var(--text-muted);
                    margin-top: 3px;
                    display: flex;
                    align-items: center;
                    gap: 12px;
                }

                .class-item-meta-chip {
                    display: inline-flex;
                    align-items: center;
                    gap: 4px;
                }

                /* ===== Dashboard 2-col grid ===== */
                .dashboard-grid {
                    display: grid;
                    grid-template-columns: 1fr 320px;
                    gap: 20px;
                    align-items: start;
                }

                @media (max-width: 1024px) {
                    .dashboard-grid {
                        grid-template-columns: 1fr;
                    }

                    .welcome-banner {
                        flex-direction: column;
                        align-items: flex-start;
                    }

                    .welcome-cta {
                        flex-direction: row;
                    }
                }

                .section-label {
                    font-size: 11px;
                    font-weight: 700;
                    text-transform: uppercase;
                    letter-spacing: 0.8px;
                    color: var(--text-light);
                    margin-bottom: 12px;
                }

                /* ===== Empty State ===== */
                .empty-state {
                    padding: 48px 24px;
                    text-align: center;
                    color: var(--text-muted);
                }

                .empty-state svg {
                    opacity: 0.3;
                    margin-bottom: 12px;
                }

                /* ===== Animations ===== */
                @keyframes fadeUp {
                    from {
                        opacity: 0;
                        transform: translateY(12px);
                    }

                    to {
                        opacity: 1;
                        transform: translateY(0);
                    }
                }

                .stat-card {
                    animation: fadeUp 0.35s ease both;
                }

                .stat-card:nth-child(2) {
                    animation-delay: 0.05s;
                }

                .stat-card:nth-child(3) {
                    animation-delay: 0.10s;
                }

                .stat-card:nth-child(4) {
                    animation-delay: 0.15s;
                }
            </style>
        </head>

        <body>

            <div class="app-layout">
                <!-- ===== SIDEBAR ===== -->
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
                        <a href="${pageContext.request.contextPath}/dashboard" class="nav-item active"
                            aria-current="page">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
                                stroke-linecap="round" stroke-linejoin="round">
                                <path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z" />
                                <polyline points="9 22 9 12 15 12 15 22" />
                            </svg>
                            <span>Dashboard</span>
                        </a>
                        <a href="${pageContext.request.contextPath}/teacher/classes" class="nav-item">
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
                                <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
                                <line x1="16" y1="2" x2="16" y2="6"/>
                                <line x1="8" y1="2" x2="8" y2="6"/>
                                <line x1="3" y1="10" x2="21" y2="10"/>
                            </svg>
                            <span>Curriculum</span>
                        </a>
</nav>
                </aside>

                <!-- ===== MAIN ===== -->
                <div class="app-main">
                    <!-- Topbar -->
                    <header class="app-topbar">
                        <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
                    </header>

                    <!-- Page Content -->
                    <main class="page-container">

                        <c:if test="${param.error == 'access-denied'}">
                            <div style="background:#fef2f2; color:#991b1b; border:1px solid #fecaca;
                            padding:14px 18px; border-radius:var(--radius-md); margin-bottom:20px; font-size:14px;">
                                &#9888; You don't have permission to access that page.
                            </div>
                        </c:if>

                        <!-- ===== Welcome Banner ===== -->
                        <div class="welcome-banner">
                            <div class="welcome-text">
                                <h2>Welcome back,
                                    <c:out
                                        value="${sessionScope.user.fullName != null ? sessionScope.user.fullName : sessionScope.user.username != null ? sessionScope.user.username : 'Teacher'}" />
                                    &#128075;
                                </h2>
                                <p>Here's your class management overview. Keep your students on track!</p>
                                <div class="welcome-pills">
                                    <div class="welcome-pill">
                                        <div class="welcome-pill-dot" style="background:#34d399;"></div>
                                        <c:out value="${activeClasses != null ? activeClasses : 0}" /> Active Classes
                                    </div>
                                    <div class="welcome-pill">
                                        <div class="welcome-pill-dot" style="background:#60a5fa;"></div>
                                        <c:out value="${totalClasses != null ? totalClasses : 0}" /> Total Classes
                                    </div>
                                    <div class="welcome-pill">
                                        <div class="welcome-pill-dot" style="background:#c084fc;"></div>
                                        <c:out value="${totalStudents != null ? totalStudents : 0}" /> Students
                                    </div>
                                </div>
                            </div>
                            <div class="welcome-cta">
                                <a href="${pageContext.request.contextPath}/teacher/classes" class="btn-white"
                                    id="btn-manage-classes">
                                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                        stroke-width="2.5">
                                        <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                        <circle cx="9" cy="7" r="4" />
                                        <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
                                        <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                                    </svg>
                                    Manage Classes
                                </a>
                                <a href="${pageContext.request.contextPath}/teacher/assignments"
                                    class="btn-white-outline" id="btn-assignments">
                                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                        stroke-width="2.5">
                                        <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
                                        <polyline points="14 2 14 8 20 8" />
                                    </svg>
                                    Assignments
                                </a>
                            </div>
                        </div>

                        <!-- ===== Stats Grid ===== -->
                        <div class="stats-grid" style="margin-bottom: 28px;">
                            <div class="stat-card">
                                <div class="stat-icon blue">
                                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                        <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                        <circle cx="9" cy="7" r="4" />
                                    </svg>
                                </div>
                                <div class="stat-info">
                                    <span class="stat-label">Total Classes</span>
                                    <span class="stat-value" id="stat-total-classes">
                                        <c:out value="${totalClasses != null ? totalClasses : 0}" />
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
                                    <span class="stat-label">Active Classes</span>
                                    <span class="stat-value" id="stat-active-classes">
                                        <c:out value="${activeClasses != null ? activeClasses : 0}" />
                                    </span>
                                </div>
                            </div>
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
                                    <span class="stat-label">Enrolled Students</span>
                                    <span class="stat-value" id="stat-total-students">
                                        <c:out value="${totalStudents != null ? totalStudents : 0}" />
                                    </span>
                                </div>
                            </div>
                            <div class="stat-card">
                                <div class="stat-icon amber">
                                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                        <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
                                        <polyline points="14 2 14 8 20 8" />
                                        <line x1="16" y1="13" x2="8" y2="13" />
                                        <line x1="16" y1="17" x2="8" y2="17" />
                                    </svg>
                                </div>
                                <div class="stat-info">
                                    <span class="stat-label">Assignments</span>
                                    <span class="stat-value" id="stat-assignments">
                                        <c:out value="${assignmentsCount != null ? assignmentsCount : 0}" />
                                    </span>
                                </div>
                            </div>
                        </div>

                        <!-- ===== Quick Navigation ===== -->
                        <div class="section-label">Quick Access</div>
                        <div class="quick-nav-grid">
                            <a href="${pageContext.request.contextPath}/teacher/classes" class="quick-nav-card"
                                id="qnav-classes">
                                <div class="quick-nav-icon" style="background:var(--color-blue-light);">
                                    <svg viewBox="0 0 24 24" fill="none" stroke="var(--color-blue)" stroke-width="2">
                                        <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                        <circle cx="9" cy="7" r="4" />
                                        <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
                                        <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                                    </svg>
                                </div>
                                <div>
                                    <div class="quick-nav-label">Class Management</div>
                                    <div class="quick-nav-sub">View &amp; manage all classes</div>
                                </div>
                            </a>
                            <a href="${pageContext.request.contextPath}/teacher/classes?status=ACTIVE"
                                class="quick-nav-card" id="qnav-active">
                                <div class="quick-nav-icon" style="background:var(--color-green-light);">
                                    <svg viewBox="0 0 24 24" fill="none" stroke="var(--color-green)" stroke-width="2">
                                        <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" />
                                        <polyline points="22 4 12 14.01 9 11.01" />
                                    </svg>
                                </div>
                                <div>
                                    <div class="quick-nav-label">Active Classes</div>
                                    <div class="quick-nav-sub">
                                        <c:out value="${activeClasses != null ? activeClasses : 0}" /> currently running
                                    </div>
                                </div>
                            </a>
                            <a href="${pageContext.request.contextPath}/teacher/assignments" class="quick-nav-card"
                                id="qnav-assignments">
                                <div class="quick-nav-icon" style="background:#fef3c7;">
                                    <svg viewBox="0 0 24 24" fill="none" stroke="#d97706" stroke-width="2">
                                        <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
                                        <polyline points="14 2 14 8 20 8" />
                                        <line x1="16" y1="13" x2="8" y2="13" />
                                        <line x1="16" y1="17" x2="8" y2="17" />
                                    </svg>
                                </div>
                                <div>
                                    <div class="quick-nav-label">Assignments</div>
                                    <div class="quick-nav-sub">Manage &amp; grade assignments</div>
                                </div>
                            </a>

                            <a href="${pageContext.request.contextPath}/curriculum" class="quick-nav-card"
                                id="qnav-curriculum">
                                <div class="quick-nav-icon" style="background:#f8fafc;">
                                    <svg viewBox="0 0 24 24" fill="none" stroke="var(--text-muted)" stroke-width="2">
                                        <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
                                        <line x1="16" y1="2" x2="16" y2="6"/>
                                        <line x1="8" y1="2" x2="8" y2="6"/>
                                        <line x1="3" y1="10" x2="21" y2="10"/>
                                    </svg>
                                </div>
                                <div>
                                    <div class="quick-nav-label">Curriculum</div>
                                    <div class="quick-nav-sub">Semesters &amp; subjects</div>
                                </div>
                            </a>
                        </div>

                        <!-- ===== 2-Column Grid ===== -->
                        <div class="dashboard-grid">

                            <!-- LEFT: Recent Classes -->
                            <div class="content-card">
                                <div class="card-header">
                                    <span class="card-title">Recent Classes</span>
                                    <a href="${pageContext.request.contextPath}/teacher/classes"
                                        class="btn btn-secondary btn-sm" id="btn-view-all-classes">
                                        View All
                                    </a>
                                </div>
                                <c:choose>
                                    <c:when test="${empty recentClasses}">
                                        <div class="empty-state">
                                            <svg width="48" height="48" viewBox="0 0 24 24" fill="none"
                                                stroke="currentColor" stroke-width="1.5">
                                                <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                                <circle cx="9" cy="7" r="4" />
                                                <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
                                                <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                                            </svg>
                                            <p style="font-size:15px; font-weight:600; margin-top:12px;">No assigned classes yet
                                            </p>
                                            <p style="font-size:13px; margin-top:4px;">You have not been assigned to teach any classes yet.</p>
                                            <a href="${pageContext.request.contextPath}/teacher/classes"
                                                class="btn btn-primary" style="margin-top:16px;">
                                                View Classes
                                            </a>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <c:forEach var="cls" items="${recentClasses}">
                                            <a href="${pageContext.request.contextPath}/teacher/class/detail?id=${cls.classId}"
                                                class="class-list-item">
                                                <div class="class-code-badge">
                                                    <c:out value="${cls.classCode}" />
                                                </div>
                                                <div class="class-item-info">
                                                    <div class="class-item-name">
                                                        <c:out value="${cls.className}" />
                                                    </div>
                                                    <div class="class-item-meta">
                                                        <span class="class-item-meta-chip">
                                                            <svg width="12" height="12" viewBox="0 0 24 24" fill="none"
                                                                stroke="currentColor" stroke-width="2">
                                                                <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                                                <circle cx="9" cy="7" r="4" />
                                                            </svg>
                                                            <c:out value="${cls.studentCount}" /> students
                                                        </span>
                                                        <span class="class-item-meta-chip">
                                                            <svg width="12" height="12" viewBox="0 0 24 24" fill="none"
                                                                stroke="currentColor" stroke-width="2">
                                                                <rect x="3" y="3" width="18" height="18" rx="2" />
                                                                <line x1="3" y1="9" x2="21" y2="9" />
                                                                <line x1="9" y1="21" x2="9" y2="9" />
                                                            </svg>
                                                            <c:out value="${cls.groupCount}" /> groups
                                                        </span>
                                                    </div>
                                                </div>
                                                <div style="flex-shrink:0; display:flex; align-items:center; gap:10px;">
                                                    <span
                                                        class="badge badge-${cls.status != null ? cls.status.toLowerCase() : 'active'}">
                                                        <c:out value="${cls.status}" />
                                                    </span>
                                                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none"
                                                        stroke="var(--text-light)" stroke-width="2">
                                                        <polyline points="9 18 15 12 9 6" />
                                                    </svg>
                                                </div>
                                            </a>
                                        </c:forEach>
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <!-- RIGHT: Info Panel -->
                            <div style="display:flex; flex-direction:column; gap:18px;">

                                <!-- Class Status Breakdown -->
                                <div class="content-card">
                                    <div class="card-header"
                                        style="padding-bottom:14px; border-bottom:1px solid var(--border-light);">
                                        <span class="card-title" style="font-size:14px;">Class Status Breakdown</span>
                                    </div>
                                    <div style="padding:16px 20px; display:flex; flex-direction:column; gap:14px;">
                                        <div>
                                            <div
                                                style="display:flex; justify-content:space-between; margin-bottom:6px;">
                                                <span
                                                    style="font-size:13px; color:var(--text-secondary); font-weight:600;">Active</span>
                                                <span
                                                    style="font-size:13px; font-weight:800; color:var(--color-green-dark);">
                                                    <c:out value="${activeClasses != null ? activeClasses : 0}" />
                                                </span>
                                            </div>
                                            <div
                                                style="background:var(--border-color); border-radius:var(--radius-full); height:6px; overflow:hidden;">
                                                <div style="height:100%; border-radius:var(--radius-full); background:#10b981;
                                                width:${totalClasses > 0 ? (activeClasses * 100 / totalClasses) : 0}%;
                                                transition:width 0.6s ease;"></div>
                                            </div>
                                        </div>
                                        <div>
                                            <div
                                                style="display:flex; justify-content:space-between; margin-bottom:6px;">
                                                <span
                                                    style="font-size:13px; color:var(--text-secondary); font-weight:600;">Planned</span>
                                                <span
                                                    style="font-size:13px; font-weight:800; color:var(--color-blue-dark);">
                                                    <c:out value="${plannedClasses != null ? plannedClasses : 0}" />
                                                </span>
                                            </div>
                                            <div
                                                style="background:var(--border-color); border-radius:var(--radius-full); height:6px; overflow:hidden;">
                                                <div style="height:100%; border-radius:var(--radius-full); background:#2563eb;
                                                width:${totalClasses > 0 ? (plannedClasses * 100 / totalClasses) : 0}%;
                                                transition:width 0.6s ease;"></div>
                                            </div>
                                        </div>
                                        <div>
                                            <div
                                                style="display:flex; justify-content:space-between; margin-bottom:6px;">
                                                <span
                                                    style="font-size:13px; color:var(--text-secondary); font-weight:600;">Completed</span>
                                                <span style="font-size:13px; font-weight:800; color:var(--text-muted);">
                                                    <c:out value="${completedClasses != null ? completedClasses : 0}" />
                                                </span>
                                            </div>
                                            <div
                                                style="background:var(--border-color); border-radius:var(--radius-full); height:6px; overflow:hidden;">
                                                <div style="height:100%; border-radius:var(--radius-full); background:#94a3b8;
                                                width:${totalClasses > 0 ? (completedClasses * 100 / totalClasses) : 0}%;
                                                transition:width 0.6s ease;"></div>
                                            </div>
                                        </div>
                                    </div>
                                </div>

                                <!-- Teacher Profile Card -->
                                <div class="content-card" style="padding:20px;">
                                    <div style="display:flex; align-items:center; gap:14px; margin-bottom:16px;">
                                        <div class="user-avatar-circle"
                                            style="width:48px; height:48px; font-size:20px; font-weight:800;">
                                            <c:out
                                                value="${sessionScope.user.username != null ? sessionScope.user.username.substring(0,1).toUpperCase() : 'T'}" />
                                        </div>
                                        <div>
                                            <div style="font-weight:700; font-size:15px; color:var(--text-primary);">
                                                <c:out
                                                    value="${sessionScope.user.fullName != null ? sessionScope.user.fullName : sessionScope.user.username}" />
                                            </div>
                                            <div style="font-size:12px; color:var(--text-muted);">
                                                <c:out
                                                    value="${sessionScope.user.email != null ? sessionScope.user.email : 'teacher@ams.edu'}" />
                                            </div>
                                        </div>
                                    </div>
                                    <div style="display:flex; gap:8px; flex-wrap:wrap;">
                                        <span
                                            style="background:var(--color-blue-light); color:var(--color-blue-dark);
                                         font-size:11px; font-weight:700; padding:4px 10px; border-radius:var(--radius-full);">
                                            TEACHER
                                        </span>
                                        <span
                                            style="background:var(--color-green-light); color:var(--color-green-dark);
                                         font-size:11px; font-weight:700; padding:4px 10px; border-radius:var(--radius-full);">
                                            Active
                                        </span>
                                    </div>
                                    <div style="margin-top:16px; border-top:1px solid var(--border-light); padding-top:14px;
                                    display:flex; gap:8px; flex-direction:column;">
                                        <a href="${pageContext.request.contextPath}/teacher/classes"
                                            class="btn btn-primary btn-sm"
                                            style="text-align:center; justify-content:center;">
                                            Go to Class Management
                                        </a>
                                        <a href="${pageContext.request.contextPath}/curriculum"
                                            class="btn btn-secondary btn-sm"
                                            style="text-align:center; justify-content:center;">
                                            Curriculum
                                        </a>
                                    </div>
                                </div>

                            </div><!-- /RIGHT -->
                        </div><!-- /dashboard-grid -->

                    </main>
                </div>
            </div>
            <script defer src="${pageContext.request.contextPath}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
        </body>

        </html>
