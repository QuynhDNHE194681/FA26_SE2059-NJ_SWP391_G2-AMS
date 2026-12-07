<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Activity History - AMS</title>
    <link rel="stylesheet" href="${ctx}/static/css/admin-dashboard.css?v=20261023-activity-log">
    <style>
        .activity-page{max-width:1400px;margin:0 auto;padding:32px}.activity-page-heading{display:flex;align-items:flex-end;justify-content:space-between;gap:16px;margin-bottom:22px}.activity-page-heading h1{margin:0;color:#0f172a;font-size:27px}.activity-page-heading p{margin:7px 0 0;color:#64748b;font-size:14px}.activity-back{color:#2563eb;font-size:14px;font-weight:700;text-decoration:none}.activity-history-card{overflow:hidden;border:1px solid #e2e8f0;border-radius:14px;background:#fff;box-shadow:0 4px 12px rgba(15,23,42,.04)}.activity-history-meta{display:flex;justify-content:space-between;gap:12px;padding:16px 20px;border-bottom:1px solid #e2e8f0;color:#64748b;font-size:13px}.activity-history-scroll{overflow-x:auto}.activity-history-table{width:100%;border-collapse:collapse;text-align:left}.activity-history-table th{padding:14px 18px;background:#f8fafc;color:#64748b;font-size:12px;white-space:nowrap}.activity-history-table td{padding:14px 18px;border-top:1px solid #eef2f7;color:#334155;font-size:13px;vertical-align:top}.activity-history-table td:last-child{min-width:280px;white-space:normal;overflow-wrap:anywhere}.activity-history-empty{text-align:center!important;color:#64748b!important;padding:36px!important}.activity-history-pages{display:flex;justify-content:flex-end;align-items:center;gap:14px;padding:15px 20px;border-top:1px solid #e2e8f0;color:#64748b;font-size:13px}.activity-history-pages a{color:#2563eb;font-weight:700;text-decoration:none}.activity-error{margin-bottom:16px;padding:12px 15px;border:1px solid #fecaca;border-radius:9px;background:#fef2f2;color:#991b1b}@media(max-width:640px){.activity-page{padding:22px 16px}.activity-page-heading{align-items:flex-start;flex-direction:column}.activity-history-meta{flex-direction:column}}
    </style>
</head>
<body>
<div class="admin-shell">
    <c:set var="adminActive" value="dashboard" />
    <%@ include file="admin-sidebar.jsp" %>
    <main class="admin-main">
        <header class="admin-topbar">
            <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
        </header>
        <section class="activity-page">
            <div class="activity-page-heading">
                <div><h1>Activity History</h1><p>All recorded actions across the system.</p></div>
                <a class="activity-back" href="${ctx}/admin/dashboard">Back to dashboard</a>
            </div>
            <c:if test="${not empty loadError}"><div class="activity-error" role="alert"><c:out value="${loadError}" /></div></c:if>
            <section class="activity-history-card" aria-label="All system activities">
                <div class="activity-history-meta"><span>Total <strong><c:out value="${totalActivities}" /></strong> activities</span><span>Showing <c:out value="${firstResult}" />&ndash;<c:out value="${lastResult}" /> of <c:out value="${totalActivities}" /></span></div>
                <div class="activity-history-scroll"><table class="activity-history-table">
                    <thead><tr><th>Time</th><th>Action</th><th>User</th><th>Details</th></tr></thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${not empty activities}">
                                <c:forEach var="activity" items="${activities}">
                                    <tr><td><c:out value="${activity.time}" /></td><td><c:out value="${activity.action}" /></td><td><c:out value="${activity.username}" /></td><td><c:out value="${activity.detail}" /></td></tr>
                                </c:forEach>
                            </c:when>
                            <c:otherwise><tr><td class="activity-history-empty" colspan="4">No activity history found.</td></tr></c:otherwise>
                        </c:choose>
                    </tbody>
                </table></div>
                <c:if test="${pageCount > 1}"><nav class="activity-history-pages" aria-label="Activity history pages">
                    <c:if test="${page > 1}"><a href="${ctx}/admin/activities?page=${page - 1}">Previous</a></c:if>
                    <span>Page <c:out value="${page}" /> of <c:out value="${pageCount}" /></span>
                    <c:if test="${page < pageCount}"><a href="${ctx}/admin/activities?page=${page + 1}">Next</a></c:if>
                </nav></c:if>
            </section>
        </section>
    </main>
</div>
<script defer src="${ctx}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
</body>
</html>
