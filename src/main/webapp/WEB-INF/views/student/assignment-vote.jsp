<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="vi">
<head>
    <link rel="icon" type="image/svg+xml" href="${ctx}/static/images/favicon.svg">
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Assignment Vote - AMS</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css?v=sidebar-smooth-20261030">
    <%-- Tải kiểu menu trước khi hiển thị header để biểu tượng tài khoản không bị nháy sai kiểu. --%>
    <link rel="stylesheet" href="${ctx}/static/css/account-menu.css?v=20261101-1">
    <style>
        .muted { color:var(--text-muted); }
        .badge { display:inline-block; padding:3px 11px; border-radius:999px; font-size:12px; font-weight:700; }
        .badge-ok { background:#dcfce7; color:#15803d; }
        .badge-off { background:#f1f5f9; color:#475569; }
        .vote-card { border:1px solid var(--border-light); border-radius:10px; padding:16px 20px; margin-bottom:14px; background:#fff; }
        .vote-card.chosen { border-color:#16a34a; background:#f0fdf4; }
        .vote-row { display:flex; justify-content:space-between; gap:16px; align-items:flex-start; flex-wrap:wrap; }
    </style>
</head>
<body>
<div class="app-layout">
    <aside class="app-sidebar">
        <div class="sidebar-brand">
            <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 10v6M2 10l10-5 10 5-10 5z"/><path d="M6 12v5c3 3 9 3 12 0v-5"/></svg>
            <span>AMS</span>
        </div>
        <nav class="sidebar-nav">
            <a href="${ctx}/dashboard" class="nav-item">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/></svg>
                <span>Dashboard</span>
            </a>
            <a href="${ctx}/classes" class="nav-item">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
                <span>My Class</span>
            </a>
            <a href="${ctx}/student/scopes" class="nav-item">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 19.5v-15A2.5 2.5 0 0 1 6.5 2H20v20H6.5a2.5 2.5 0 0 1-2.5-2.5Z"/><path d="M6 6h10"/><path d="M6 10h10"/></svg>
                <span>Assignment Scope</span>
            </a>
            <a href="${ctx}/student/tasks" class="nav-item">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 11l3 3L22 4"/><path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"/></svg>
                <span>Task Manager</span>
            </a>
            <c:if test="${sessionScope.userRole == 'STUDENT'}">
                <a href="${pageContext.request.contextPath}/student/time-logs" class="nav-item"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg><span>Time Logs</span></a>
            </c:if>
        </nav>
    </aside>
    <div class="app-main">
        <%-- assignment-vote.jsp --> account-menu.jsp --> Profile, Change Password hoặc Log Out. --%>
        <header class="app-topbar" aria-label="Account navigation">
            <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
        </header>
        <main class="page-container">
            <div class="page-header">
                <div class="page-title-group">
                    <h1>Assignment Vote</h1>
                    <p>Chọn 1 đề tài cho lớp. Bạn có thể đổi vote cho đến khi hết hạn.</p>
                </div>
                <a href="${ctx}/classes" class="btn btn-secondary">&larr; Back to My Classes</a>
            </div>

            <c:if test="${not empty flashSuccess}"><div class="alert-toast alert-success"><c:out value="${flashSuccess}"/></div></c:if>
            <c:if test="${not empty flashError}"><div class="alert-toast alert-error"><c:out value="${flashError}"/></div></c:if>
            <c:if test="${not empty error}"><div class="alert-toast alert-error"><c:out value="${error}"/></div></c:if>

            <c:if test="${not empty votePage}">
                <c:if test="${not empty votePage.blockedMessage}">
                    <div class="alert-toast alert-error"><c:out value="${votePage.blockedMessage}"/></div>
                </c:if>
                <c:if test="${empty votePage.blockedMessage}">
                    <p class="muted">Lớp: <strong><c:out value="${votePage.classRow.classCode}"/></strong> - <c:out value="${votePage.classRow.className}"/>
                        <c:if test="${not votePage.open}"> &middot; <span class="badge badge-off">Vote đã đóng hoặc chưa mở</span></c:if>
                    </p>
                    <c:if test="${empty votePage.options}"><div class="content-card"><p class="muted" style="padding:16px;">Giáo viên chưa mở vote cho lớp này.</p></div></c:if>
                    <c:forEach var="o" items="${votePage.options}">
                        <div class="vote-card ${votePage.votedAssignmentId == o.assignmentId ? 'chosen' : ''}">
                            <div class="vote-row">
                                <div>
                                    <h3 style="margin:0 0 6px;"><c:out value="${o.title}"/>
                                        <c:if test="${votePage.votedAssignmentId == o.assignmentId}"><span class="badge badge-ok">Bạn đã vote</span></c:if></h3>
                                    <div class="muted"><c:out value="${o.description}"/></div>
                                    <div class="muted" style="margin-top:6px;font-size:13px;">
                                        <c:if test="${not empty o.voteDeadline}">Hạn vote: <c:out value="${o.voteDeadline.toString().replace('T',' ')}"/></c:if>
                                    </div>
                                </div>
                                <c:if test="${votePage.open and votePage.votedAssignmentId != o.assignmentId}">
                                    <form method="post" action="${ctx}/student/votes">
                                        <input type="hidden" name="classId" value="${classId}">
                                        <input type="hidden" name="assignmentId" value="${o.assignmentId}">
                                        <button type="submit" class="btn btn-primary">${empty votePage.votedAssignmentId ? 'Vote' : 'Đổi sang đề tài này'}</button>
                                    </form>
                                </c:if>
                            </div>
                        </div>
                    </c:forEach>
                </c:if>
            </c:if>
        </main>
    </div>
</div>
</body>
</html>

