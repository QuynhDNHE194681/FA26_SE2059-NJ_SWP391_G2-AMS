<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="vi">
<head>
  <link rel="icon" type="image/svg+xml" href="${ctx}/static/images/favicon.svg">
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>My Class Detail - AMS</title>
  <link rel="stylesheet" href="${ctx}/static/css/app.css?v=sidebar-smooth-20261030">
  <style>
    .st-badge { display:inline-block; padding:3px 11px; border-radius:999px; font-size:12px; font-weight:700; white-space:nowrap; }
    .st-pending { background:#fffbeb; color:#b45309; }
    .st-overdue { background:#fef2f2; color:#b91c1c; }
    .st-submitted { background:#e0f2fe; color:#0369a1; }
    .st-submitted_late { background:#fef3c7; color:#b45309; }
    .st-evaluated { background:#dcfce7; color:#15803d; }
    .st-not_open, .st-closed, .st-not_submitted { background:#f1f5f9; color:#475569; }
    .breadcrumb { font-size:13px; color:var(--text-muted); margin-bottom:8px; display:flex; gap:6px; align-items:center; }
    .breadcrumb a { color:var(--color-blue); text-decoration:none; }
    .muted { color:var(--text-muted); }
    .grid-2 { display:grid; grid-template-columns: 1fr 1fr; gap:20px; margin-bottom:20px; }
    @media (max-width: 900px) { .grid-2 { grid-template-columns: 1fr; } }
    .member { display:flex; align-items:center; gap:12px; padding:10px 0; border-bottom:1px solid var(--border-light); }
    .member:last-child { border-bottom:none; }
    .avatar { width:36px; height:36px; border-radius:50%; background:var(--color-blue-light); color:var(--color-blue-dark); display:flex; align-items:center; justify-content:center; font-weight:700; }
    .group-card { background:#f8fafc; border:1px solid var(--border-light); border-radius:10px; padding:16px 20px; margin-bottom:16px; }
    .group-card-header { display:flex; align-items:center; gap:10px; margin-bottom:10px; }
    .group-name-badge { font-size:14px; font-weight:700; color:var(--text-primary); }
    .member-count-badge { font-size:12px; background:#e0e7ff; color:#4338ca; padding:2px 9px; border-radius:999px; font-weight:600; }
    .group-members-grid { display:flex; flex-wrap:wrap; gap:8px; }
    .group-member-chip { display:flex; align-items:center; gap:7px; background:#fff; border:1px solid var(--border-light); border-radius:8px; padding:6px 12px; font-size:13px; }
    .group-member-chip .chip-avatar { width:26px; height:26px; border-radius:50%; background:var(--color-blue-light); color:var(--color-blue-dark); display:flex; align-items:center; justify-content:center; font-weight:700; font-size:11px; }
    .you-tag { font-size:11px; color:var(--color-blue); font-weight:600; margin-left:2px; }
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
      <a href="${ctx}/classes" class="nav-item active">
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
    <header class="app-topbar">
      <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
    </header>
    <main class="page-container">
      <div class="page-header">
        <div class="page-title-group">
          <div class="breadcrumb"><a href="${ctx}/classes">My Classes</a><span>/</span><span><c:out value="${classItem.classCode}"/></span></div>
          <h1>My Class Detail</h1>
          <p>Class information and your team for each assignment.</p>
        </div>
        <a href="${ctx}/classes" class="btn btn-secondary">&larr; Back to My Classes</a>
      </div>

      <c:if test="${readOnlyClass}"><div class="alert-toast alert-error"><c:out value="This class has ended (COMPLETED): you can only review assignments, submissions, and results."/></div></c:if>
      <c:if test="${not empty flashSuccess}"><div class="alert-toast alert-success"><c:out value="${flashSuccess}"/></div></c:if>
      <c:if test="${not empty error}"><div class="alert-toast alert-error"><c:out value="${error}"/></div></c:if>

      <div class="info-card">
        <h3 class="card-title" style="margin-top:0;">Class Summary</h3>
        <div class="info-item"><div class="info-label">Class Code</div><div class="info-val"><strong><c:out value="${classItem.classCode}"/></strong></div></div>
        <div class="info-item"><div class="info-label">Class Name</div><div class="info-val"><c:out value="${classItem.className}"/></div></div>
        <div class="info-item"><div class="info-label">Teacher</div><div class="info-val"><c:out value="${empty classItem.teacherName ? '-' : classItem.teacherName}"/></div></div>
        <div class="info-item"><div class="info-label">Subject</div><div class="info-val"><c:out value="${empty classItem.subjectCode ? '-' : classItem.subjectCode}"/><c:if test="${not empty classItem.subjectName}"> - <c:out value="${classItem.subjectName}"/></c:if></div></div>
        <div class="info-item"><div class="info-label">Semester</div><div class="info-val"><c:out value="${empty classItem.semesterName ? '-' : classItem.semesterName}"/></div></div>
      </div>

      <div class="content-card">
        <div class="card-header" style="display:flex;justify-content:space-between;align-items:center;">
          <h3 class="card-title" style="margin:0;">My Assignments &amp; Groups</h3>
          <c:if test="${not readOnlyClass}">
            <a href="${ctx}/student/votes?classId=${classItem.classId}" class="btn btn-primary btn-sm">Vote đề tài</a>
          </c:if>
        </div>
        <div class="table-responsive">
          <table class="data-table" id="myAssignmentTable">
            <thead>
            <tr><th>Assignment / My Group</th><th>Due Date</th><th>Status</th><th>Actions</th></tr>
            </thead>
            <tbody>
            <c:forEach var="a" items="${assignments}">
              <tr>
                <td>
                  <strong><c:out value="${a.title}"/></strong>
                  <c:choose>
                    <c:when test="${not empty a.groupName}">
                      <div class="group-card" style="margin:10px 0 0;padding:10px 12px;">
                        <strong>My Group: <c:out value="${a.groupName}"/></strong>
                        <span class="member-count-badge"><c:out value="${fn:length(a.groupMembers)}"/> members</span>
                        <div class="group-members-grid" style="margin-top:8px;">
                          <c:forEach var="m" items="${a.groupMembers}">
                            <span class="group-member-chip"><c:out value="${m.fullName}"/><c:if test="${m.me}"><span class="you-tag">(You)</span></c:if></span>
                          </c:forEach>
                        </div>
                      </div>
                    </c:when>
                    <c:when test="${a.scopeType == 'GROUP'}">
                      <div class="muted" style="margin-top:7px;font-size:12px;">Group assignment – no team assigned to you.</div>
                    </c:when>
                    <c:otherwise>
                      <div class="muted" style="margin-top:7px;font-size:12px;">Individual assignment</div>
                    </c:otherwise>
                  </c:choose>
                </td>
                <td><c:out value="${fn:replace(a.dueDate, 'T', ' ')}"/></td>
                <td>
                  <span class="st-badge st-${fn:toLowerCase(a.displayStatus)}">${fn:replace(a.displayStatus, '_', ' ')}</span>
                </td>
                <td>
                  <div class="table-actions">
                    <c:choose>
                      <c:when test="${not readOnlyClass and (a.displayStatus == 'PENDING' or a.displayStatus == 'OVERDUE')}">
                        <a class="btn btn-primary btn-sm" href="${ctx}/student/submission?assignmentId=${a.assignmentId}">Submit Work</a>
                      </c:when>
                      <c:when test="${a.displayStatus == 'NOT_OPEN'}">
                        <span class="muted" style="font-size:12.5px;">Opens <c:out value="${fn:replace(a.startDate, 'T', ' ')}"/></span>
                      </c:when>
                      <c:otherwise>
                        <a class="btn btn-secondary btn-sm" href="${ctx}/student/submission?assignmentId=${a.assignmentId}">View Submission</a>
                      </c:otherwise>
                    </c:choose>
                  </div>
                </td>
              </tr>
            </c:forEach>
            <c:if test="${empty assignments}">
              <tr><td colspan="4" style="text-align:center; padding:40px;" class="muted">No assignments have been assigned to you in this class yet.</td></tr>
            </c:if>
            </tbody>
          </table>
        </div>
      </div>

    </main>
  </div>

</div>
<script defer src="${ctx}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
</body>
</html>
