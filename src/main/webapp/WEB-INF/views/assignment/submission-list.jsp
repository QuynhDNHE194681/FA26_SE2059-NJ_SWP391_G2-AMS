<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">

  <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
  <meta charset="UTF-8">
  <title>Submission List - AMS</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css?v=sidebar-smooth-20261030">
  <style>
    .sub-badge { display:inline-block; padding:2px 10px; border-radius:999px; font-size:12px; font-weight:600; }
    .sub-submitted { background:#e0f2fe; color:#0369a1; }
    .sub-submitted_late { background:#fef3c7; color:#b45309; }
    .sub-evaluated { background:#dcfce7; color:#15803d; }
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
      <a href="${pageContext.request.contextPath}/dashboard" class="nav-item">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/></svg>
        <span>Dashboard</span>
      </a>
      <a href="${pageContext.request.contextPath}/teacher/classes" class="nav-item">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
        <span>Classes</span>
      </a>
      <a href="${pageContext.request.contextPath}/teacher/assignments" class="nav-item active">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/><polyline points="10 9 9 9 8 9"/></svg>
        <span>Assignments</span>
      </a>

      <a href="${pageContext.request.contextPath}/curriculum" class="nav-item">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
        <span>Curriculum</span>
      </a>
    </nav>
  </aside>


  <div class="app-main">
    <header class="app-topbar">
        <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
    </header>

    <main class="page-container">
      <div class="page-header">
        <div class="page-title-group">
          <h1>Submission List</h1>
          <p>Assignment: <strong><c:out value="${assignment.title}"/></strong> (#ASM${assignment.assignmentId})</p>
        </div>
        <a href="${pageContext.request.contextPath}/teacher/assignments" class="btn btn-secondary">&larr; Back to Assignments</a>
      </div>

      <div class="content-card">
        <div class="card-header">
          <form method="get" action="${pageContext.request.contextPath}/teacher/submissions" class="filter-bar" style="width:100%;">
            <input type="hidden" name="assignmentId" value="${assignment.assignmentId}">
            <div class="search-input-wrap" style="flex:1;">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
              <input type="text" name="search" value="<c:out value='${param.search}'/>" placeholder="Search by student, group name or ID..." class="search-input">
            </div>
            <select name="status" class="filter-select">
              <option value="">Status: All</option>
              <option value="SUBMITTED" ${param.status == 'SUBMITTED' ? 'selected' : ''}>Submitted</option>
              <option value="SUBMITTED_LATE" ${param.status == 'SUBMITTED_LATE' ? 'selected' : ''}>Submitted Late</option>
              <option value="PENDING" ${param.status == 'PENDING' ? 'selected' : ''}>Pending Evaluation</option>
              <option value="EVALUATED" ${param.status == 'EVALUATED' ? 'selected' : ''}>Evaluated</option>
            </select>
            <button type="submit" class="btn btn-secondary">Filter</button>
          </form>
        </div>

        <div class="table-responsive">
          <table class="data-table" id="submissionTable">
            <thead>
            <tr>
              <th>ID</th>
              <th>Student / Group</th>
              <th>Submitted Date</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="s" items="${submissions}">
              <tr>
                <td><c:out value="${s.studentUsername}"/></td>
                <td>
                  <c:choose>
                    <c:when test="${not empty s.groupName}">
                      <strong><c:out value="${s.groupName}"/></strong><br>
                      <span style="color:var(--text-muted);">Submitted by <c:out value="${s.studentName}"/> (<c:out value="${s.studentUsername}"/>)</span>
                    </c:when>
                    <c:otherwise><strong><c:out value="${s.studentName}"/></strong></c:otherwise>
                  </c:choose>
                </td>
                <td>
                  <c:choose>
                    <c:when test="${s.submittedAt != null}">${fn:replace(s.submittedAt, 'T', ' ')}</c:when>
                    <c:otherwise>-</c:otherwise>
                  </c:choose>
                </td>
                <td><span class="sub-badge sub-${s.status.toLowerCase()}">${fn:replace(s.status, '_', ' ')}</span></td>
                <td>
                  <div class="table-actions">
                    <a href="${pageContext.request.contextPath}/teacher/submission/detail?id=${s.submissionId}"
                       class="btn btn-primary btn-sm">Evaluate</a>
                  </div>
                </td>
              </tr>
            </c:forEach>
            <c:if test="${empty submissions}">
              <tr>
                <td colspan="5" style="text-align:center; padding: 40px; color: var(--text-muted);">
                  Chưa có bài nộp nào phù hợp.
                </td>
              </tr>
            </c:if>
            </tbody>
          </table>
        </div>
      </div>

    </main>
  </div>
</div>

<script src="${pageContext.request.contextPath}/static/js/table-pagination.js"></script>
<script defer src="${pageContext.request.contextPath}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
</body>
</html>


</html>
