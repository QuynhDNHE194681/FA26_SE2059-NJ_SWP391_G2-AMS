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
  <title>Quản lý Vote - AMS</title>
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
  <!-- Sidebar Teacher chuẩn CSS app.css -->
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
      <a href="${pageContext.request.contextPath}/teacher/assignments" class="nav-item">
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
    <%-- vote-manage.jsp --> account-menu.jsp --> Profile, Change Password hoặc Log Out. --%>
    <header class="app-topbar" aria-label="Account navigation">
      <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
    </header>
    <main class="page-container">
      <div class="page-header">
        <div class="page-title-group">
          <h1>Assignment Vote (Teacher)</h1>
          <p>Chọn các assignment cho sinh viên vote, đặt hạn vote và xem số phiếu.</p>
        </div>
        <a href="${ctx}/teacher/assignments" class="btn btn-secondary">&larr; Assignments</a>
      </div>

      <c:if test="${not empty flashSuccess}"><div class="alert-toast alert-success"><c:out value="${flashSuccess}"/></div></c:if>
      <c:if test="${not empty flashError}"><div class="alert-toast alert-error"><c:out value="${flashError}"/></div></c:if>
      <c:if test="${not empty error}"><div class="alert-toast alert-error"><c:out value="${error}"/></div></c:if>

      <form method="get" action="${ctx}/teacher/votes" style="margin-bottom:18px;display:flex;gap:10px;align-items:center;">
        <label for="classId"><strong>Lớp:</strong></label>
        <select id="classId" name="classId" onchange="this.form.submit()">
          <option value="">-- Chọn lớp --</option>
          <c:forEach var="cl" items="${classes}">
            <option value="${cl.classId}" ${cl.classId == classId ? 'selected' : ''}><c:out value="${cl.classCode}"/> - <c:out value="${cl.className}"/></option>
          </c:forEach>
        </select>
        <noscript><button class="btn btn-primary" type="submit">Xem</button></noscript>
      </form>

      <c:if test="${not empty votePage}">
        <c:if test="${not empty votePage.blockedMessage}"><div class="alert-toast alert-error"><c:out value="${votePage.blockedMessage}"/></div></c:if>
        <c:if test="${empty votePage.blockedMessage}">
          <form method="post" action="${ctx}/teacher/votes">
            <input type="hidden" name="classId" value="${classId}">
            <div class="content-card">
              <div class="card-header"><h3 class="card-title" style="margin:0;">Đề tài của lớp <c:out value="${votePage.classRow.classCode}"/></h3></div>
              <div class="table-responsive">
                <table class="data-table">
                  <thead><tr><th>Cho vote</th><th>Assignment</th><th>Trạng thái</th><th>Số phiếu</th><th>Sinh viên đã vote</th></tr></thead>
                  <tbody>
                  <c:forEach var="o" items="${votePage.options}">
                    <tr>
                      <td><input type="checkbox" name="assignmentId" value="${o.assignmentId}" ${o.voteEnabled ? 'checked' : ''}></td>
                      <td><c:out value="${o.title}"/></td>
                      <td><c:out value="${o.status}"/></td>
                      <td><strong>${o.voteCount}</strong></td>
                      <td>
                        <c:forEach var="v" items="${votePage.votes}">
                          <c:if test="${v.assignmentId == o.assignmentId}"><div><c:out value="${v.fullName}"/> <span class="muted">(<c:out value="${v.username}"/>)</span></div></c:if>
                        </c:forEach>
                      </td>
                    </tr>
                  </c:forEach>
                  <c:if test="${empty votePage.options}"><tr><td colspan="5" class="muted">Lớp chưa có assignment.</td></tr></c:if>
                  </tbody>
                </table>
              </div>
            </div>
            <div style="margin-top:16px;display:flex;gap:12px;align-items:center;flex-wrap:wrap;">
              <label for="voteDeadline"><strong>Hạn vote:</strong></label>
              <input type="datetime-local" id="voteDeadline" name="voteDeadline" value="${votePage.deadline}">
              <button type="submit" class="btn btn-primary">Lưu cấu hình vote</button>
              <span class="muted">Bỏ chọn tất cả rồi lưu để tắt vote.</span>
            </div>
          </form>
        </c:if>
      </c:if>
    </main>
  </div>
</div>
</body>
</html>
