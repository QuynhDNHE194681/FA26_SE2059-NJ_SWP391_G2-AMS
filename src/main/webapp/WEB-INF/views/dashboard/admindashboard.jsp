<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <c:set var="ctx" value="${pageContext.request.contextPath}" />
        <c:set var="totalUsers" value="${empty stats ? 0 : stats.totalUsers}" />
        <c:set var="totalSubjects" value="${empty stats ? 0 : stats.totalSubjects}" />
        <c:set var="totalClasses" value="${empty stats ? 0 : stats.totalClasses}" />
        <c:set var="systemUptime" value="${empty stats ? 0 : stats.templateUsagePercent}" />
        <!DOCTYPE html>
        <html lang="vi">

        <head>
            <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Admin Dashboard</title>
            <link rel="stylesheet" href="${ctx}/static/css/admin-dashboard.css?v=sidebar-sync-20261021">
    <link rel="stylesheet" href="${ctx}/static/css/ams-sidebar.css?v=20261021">
        </head>

        <body>
            <div class="admin-shell">
                <c:set var="adminActive" value="dashboard" />
                <%@ include file="../admin/admin-sidebar.jsp" %>

                    <main class="admin-main">
                        <header class="admin-topbar">
                            <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
                        </header>

                        <div class="admin-content">
                            <h1 class="admin-page-title">Welcome, Admin</h1>
                            <div class="admin-subtitle">System Overview</div>

                            <section class="stats-wrap" aria-label="System overview statistics">
                                <article class="stat-card blue">
                                    <div class="stat-icon">
                                        <svg viewBox="0 0 24 24" fill="none" stroke-width="2" stroke-linecap="round"
                                            stroke-linejoin="round" aria-hidden="true">
                                            <path d="M16 21v-2a4 4 0 0 0-4-4H7a4 4 0 0 0-4 4v2" />
                                            <circle cx="9.5" cy="7" r="4" />
                                            <path d="M20 8v6" />
                                            <path d="M23 11h-6" />
                                        </svg>
                                    </div>
                                    <div>
                                        <span class="stat-label">Total Accounts</span>
                                        <span class="stat-value">${totalUsers}</span>
                                    </div>
                                </article>

                                <article class="stat-card green">
                                    <div class="stat-icon">
                                        <svg viewBox="0 0 24 24" fill="none" stroke-width="2" stroke-linecap="round"
                                            stroke-linejoin="round" aria-hidden="true">
                                            <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20" />
                                            <path d="M6.5 3h13v14h-13A2.5 2.5 0 0 1 4 14.5v-9A2.5 2.5 0 0 1 6.5 3Z" />
                                            <path d="M8 7h8M8 11h8" />
                                        </svg>
                                    </div>
                                    <div>
                                        <span class="stat-label">Total Subjects</span>
                                        <span class="stat-value">${totalSubjects}</span>
                                    </div>
                                </article>

                                <article class="stat-card purple">
                                    <div class="stat-icon">
                                        <svg viewBox="0 0 24 24" fill="none" stroke-width="2" stroke-linecap="round"
                                            stroke-linejoin="round" aria-hidden="true">
                                            <path d="M16 21v-2a4 4 0 0 0-4-4H7a4 4 0 0 0-4 4v2" />
                                            <circle cx="9.5" cy="7" r="4" />
                                            <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
                                            <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                                        </svg>
                                    </div>
                                    <div>
                                        <span class="stat-label">Total Classes</span>
                                        <span class="stat-value">${totalClasses}</span>
                                    </div>
                                </article>

                                <article class="stat-card amber">
                                    <div class="stat-icon">
                                        <svg viewBox="0 0 24 24" fill="none" stroke-width="2" stroke-linecap="round"
                                            stroke-linejoin="round" aria-hidden="true">
                                            <circle cx="12" cy="12" r="9" />
                                            <path d="M12 7v5l3 3" />
                                        </svg>
                                    </div>
                                    <div>
                                        <span class="stat-label">System Uptime</span>
                                        <span class="stat-value">${systemUptime}%</span>
                                    </div>
                                </article>
                            </section>

                            <section class="activity-panel" aria-labelledby="recent-activities-title">
                                <div class="activity-header">
                                    <h2 id="recent-activities-title">Recent Activities</h2>
                                    <a href="${ctx}/admin/activities" class="activity-link">View All <span
                                            aria-hidden="true">&nbsp;&gt;</span></a>
                                </div>

                                <div class="activity-table-wrap">
                                    <table class="activity-table">
                                        <thead>
                                            <tr>
                                                <th>Time</th>
                                                <th>Action</th>
                                                <th>User</th>
                                                <th>Details</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:choose>
                                                <c:when test="${not empty activities}">
                                                    <c:forEach var="activity" items="${activities}">
                                                        <tr>
                                                            <td>${activity.time}</td>
                                                            <td>${activity.action}</td>
                                                            <td>${activity.username}</td>
                                                            <td>${activity.detail}</td>
                                                        </tr>
                                                    </c:forEach>
                                                </c:when>
                                                <c:otherwise>
                                                    <tr class="empty-row">
                                                        <td colspan="4">No recent activities found.</td>
                                                    </tr>
                                                </c:otherwise>
                                            </c:choose>
                                        </tbody>
                                    </table>
                                </div>
                            </section>
                        </div>
                    </main>
            </div>
            <script src="${pageContext.request.contextPath}/static/js/table-pagination.js"></script>
            <script defer src="${pageContext.request.contextPath}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
        </body>

        </html>
