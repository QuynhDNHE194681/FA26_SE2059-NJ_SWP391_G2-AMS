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
  <title>Submission Detail - AMS</title>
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
    .preview { width:100%; height:560px; border:1px solid var(--border-color); border-radius:var(--radius-md); background:#f8fafc; }
    .note { padding:12px 14px; border-radius:var(--radius-md); background:#fffbeb; border:1px solid #fde68a; color:#92400e; font-size:13.5px; margin-bottom:16px; }
    .desc { white-space:pre-wrap; line-height:1.6; font-size:14px; }
    .btn[disabled] { opacity:.5; cursor:not-allowed; }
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
      <a href="${ctx}/teacher/classes" class="nav-item">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
        <span>Classes</span>
      </a>
      <a href="${ctx}/teacher/assignments" class="nav-item active">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/></svg>
        <span>Assignments</span>
      </a>
      <a href="${ctx}/curriculum" class="nav-item">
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
          <div class="breadcrumb"><a href="${ctx}/teacher/assignments">Assignments</a><span>/</span>
            <a href="${ctx}/teacher/submissions?assignmentId=${assignment.assignmentId}">Submissions</a><span>/</span><span>Detail</span></div>
          <h1>Submission Detail</h1>
          <p>Assignment: <strong><c:out value="${assignment.title}"/></strong> (#ASM${assignment.assignmentId})</p>
        </div>
        <a href="${ctx}/teacher/submissions?assignmentId=${assignment.assignmentId}" class="btn btn-secondary">&larr; Back to Submissions</a>
      </div>

      <c:if test="${not empty flashSuccess}">
        <div class="alert-toast alert-success" style="margin-bottom:16px; padding:12px 16px; background:#dcfce7; border:1px solid #86efac; border-radius:var(--radius-md); color:#166534; font-weight:500;">
          <c:out value="${flashSuccess}"/>
        </div>
      </c:if>

      <c:if test="${not isLatest}">
        <div class="note">This is an older submission. The student has submitted a newer version.
          <a href="${ctx}/teacher/submission/detail?id=${latestId}"><strong>View Latest Submission</strong></a></div>
      </c:if>

      <div class="detail-grid">
        <!-- Preview Panel -->
        <div class="info-card">
          <h3 class="card-title" style="margin-top:0;">Submission Content</h3>
          <c:if test="${not empty submission.fileUrl}">
            <p style="margin-top:0;"><strong>File:</strong> <c:out value="${fileName}"/></p>
            <c:choose>
              <c:when test="${not fileExists}">
                <div class="alert-toast alert-error">File not found on the server.</div>
              </c:when>
              <c:when test="${filePdf}">
                <iframe class="preview" title="PDF preview" src="${ctx}/teacher/submission/file?id=${submission.submissionId}&inline=1"></iframe>
              </c:when>
              <c:otherwise>
                <p class="muted">ZIP files cannot be previewed. Download the file to review it.</p>
              </c:otherwise>
            </c:choose>
            <c:if test="${fileExists}">
              <p><a class="btn btn-secondary" href="${ctx}/teacher/submission/file?id=${submission.submissionId}">Download</a></p>
            </c:if>
          </c:if>
          <c:if test="${not empty submission.submissionLink}">
            <p><strong>Link:</strong>
              <a href="<c:out value='${submission.submissionLink}'/>" target="_blank" rel="noopener noreferrer"><c:out value="${submission.submissionLink}"/></a></p>
            <p class="muted" style="font-size:12.5px;">Links open in a new tab. The system cannot preview external content.</p>
          </c:if>
          <c:if test="${empty submission.fileUrl and empty submission.submissionLink}">
            <p class="muted">This submission has no attached file or link.</p>
          </c:if>
        </div>

        <!-- Student Data Panel -->
        <div>
          <div class="info-card">
            <h3 class="card-title" style="margin-top:0;"><c:choose><c:when test="${not empty submissionGroup}">Group Submission</c:when><c:otherwise>Student</c:otherwise></c:choose></h3>
            <c:if test="${not empty submissionGroup}">
              <div class="info-item"><div class="info-label">Group</div><div class="info-val"><strong><c:out value="${submissionGroup.groupName}"/></strong></div></div>
            </c:if>
            <div class="info-item"><div class="info-label"><c:choose><c:when test="${not empty submissionGroup}">Submitted by</c:when><c:otherwise>Student Name</c:otherwise></c:choose></div><div class="info-val"><strong><c:out value="${student.fullName}"/></strong></div></div>
            <div class="info-item"><div class="info-label"><c:choose><c:when test="${not empty submissionGroup}">Submitter ID</c:when><c:otherwise>Student ID</c:otherwise></c:choose></div><div class="info-val"><c:out value="${student.username}"/></div></div>
            <div class="info-item"><div class="info-label">Submitted</div>
              <div class="info-val"><c:out value="${fn:replace(submission.submittedAt, 'T', ' ')}"/>
                <c:if test="${not empty lateBy}"><div class="muted" style="font-size:12.5px;">Late by <c:out value="${lateBy}"/></div></c:if></div></div>
            <div class="info-item"><div class="info-label">Due Date</div><div class="info-val"><c:out value="${fn:replace(assignment.dueDate, 'T', ' ')}"/></div></div>
            <div class="info-item"><div class="info-label">Status</div>
              <div class="info-val"><span class="st-badge st-${fn:toLowerCase(submission.status)}">${fn:replace(submission.status, '_', ' ')}</span></div></div>

            <c:choose>
              <c:when test="${not empty evaluation}">
                <div class="info-item"><div class="info-label">Score</div><div class="info-val"><strong><c:out value="${evaluation.score}"/></strong> (<c:out value="${evaluation.result}"/>)</div></div>
                <c:if test="${not empty evaluation.criteriaList}">
                  <div class="info-item" style="display:block;">
                    <div class="info-label" style="width:auto; margin-bottom:8px;">Rubric Breakdown</div>
                    <table style="width:100%; border-collapse:collapse; font-size:13px; margin-bottom:12px;">
                      <thead>
                      <tr style="border-bottom:1px solid var(--border-color); text-align:left; color:var(--text-muted);">
                        <th style="padding:6px 4px;">Criterion</th>
                        <th style="padding:6px 4px; text-align:center;">Score</th>
                        <th style="padding:6px 4px; text-align:center;">Max Points</th>
                        <th style="padding:6px 4px;">Feedback</th>
                      </tr>
                      </thead>
                      <tbody>
                      <c:forEach var="cr" items="${evaluation.criteriaList}">
                        <tr style="border-bottom:1px dashed #e2e8f0;">
                          <td style="padding:6px 4px;"><strong><c:out value="${cr.criterionName}"/></strong></td>
                          <td style="padding:6px 4px; text-align:center; font-weight:600; color:var(--color-blue);"><c:out value="${cr.score}"/></td>
                          <td style="padding:6px 4px; text-align:center; color:var(--text-muted);"><c:out value="${cr.maxPoints}"/></td>
                          <td style="padding:6px 4px; color:var(--text-muted);"><c:out value="${empty cr.comment ? '-' : cr.comment}"/></td>
                        </tr>
                      </c:forEach>
                      </tbody>
                    </table>
                  </div>
                </c:if>
                <div class="info-item" style="display:block;"><div class="info-label" style="width:auto; margin-bottom:6px;">Overall Feedback</div>
                  <div class="desc"><c:out value="${empty evaluation.feedback ? '-' : evaluation.feedback}"/></div></div>
                <div style="margin-top:16px;">
                  <a href="${ctx}/evaluations?assignmentId=${assignment.assignmentId}&submissionId=${submission.submissionId}"
                     class="btn btn-secondary">Regrade Submission</a>
                </div>
              </c:when>
              <c:otherwise>
                <div style="margin-top:16px;">
                  <a href="${ctx}/evaluations?assignmentId=${assignment.assignmentId}&submissionId=${submission.submissionId}"
                     class="btn btn-primary">Grade with Rubric</a>
                </div>
              </c:otherwise>
            </c:choose>
          </div>

          <c:if test="${fn:length(history) > 1}">
            <div class="info-card">
              <h3 class="card-title" style="margin-top:0;">Submission History</h3>
              <c:forEach var="h" items="${history}" varStatus="loop">
                <div class="info-item" style="align-items:center; gap:8px; flex-wrap:wrap;">
                  <div style="flex:1; min-width:150px;">
                    <c:choose>
                      <c:when test="${h.submissionId == submission.submissionId}"><strong><c:out value="${fn:replace(h.submittedAt, 'T', ' ')}"/></strong></c:when>
                      <c:otherwise><a href="${ctx}/teacher/submission/detail?id=${h.submissionId}"><c:out value="${fn:replace(h.submittedAt, 'T', ' ')}"/></a></c:otherwise>
                    </c:choose>
                    <c:if test="${loop.first}"> <span class="muted">(latest)</span></c:if>
                  </div>
                  <span class="st-badge st-${fn:toLowerCase(h.status)}">${fn:replace(h.status, '_', ' ')}</span>
                </div>
              </c:forEach>
            </div>
          </c:if>
        </div>
      </div>
    </main>
  </div>

</div>
<script defer src="${ctx}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
</body>
</html>
