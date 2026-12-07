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
  <title>Rubric Evaluation - AMS</title>
  <link rel="stylesheet" href="${ctx}/static/css/app.css?v=sidebar-smooth-20261030">
  <style>
    .breadcrumb { font-size:13px; color:var(--text-muted); margin-bottom:8px; display:flex; gap:6px; align-items:center; }
    .breadcrumb a { color:var(--color-blue); text-decoration:none; }
    .muted { color:var(--text-muted); }
    .st-badge { display:inline-block; padding:3px 11px; border-radius:999px; font-size:12px; font-weight:700; white-space:nowrap; }
    .st-passed { background:#dcfce7; color:#15803d; }
    .st-failed { background:#fef2f2; color:#b91c1c; }
    .preview { width:100%; height:450px; border:1px solid var(--border-color); border-radius:var(--radius-md); background:#f8fafc; }
    .rubric-table { width:100%; border-collapse:collapse; margin-bottom:16px; }
    .rubric-table th { background:#f8fafc; padding:10px 12px; text-align:left; border-bottom:2px solid var(--border-color); font-size:13px; font-weight:600; color:var(--text-muted); }
    .rubric-table td { padding:12px; border-bottom:1px solid var(--border-color); vertical-align:top; }
    .rubric-input { width:90px; padding:8px 10px; border:1px solid var(--border-color); border-radius:var(--radius-sm); font-size:14px; text-align:center; font-weight:600; }
    .rubric-input:focus { border-color:var(--color-blue); outline:none; }
    .rubric-comment { width:100%; margin-top:6px; padding:6px 10px; border:1px solid #e2e8f0; border-radius:var(--radius-sm); font-size:12.5px; }
    .total-box { display:flex; justify-content:space-between; align-items:center; background:#f1f5f9; padding:14px 18px; border-radius:var(--radius-md); margin-bottom:16px; }
    .total-title { font-size:15px; font-weight:600; }
    .total-score { font-size:22px; font-weight:700; color:var(--color-blue); }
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
          <div class="breadcrumb">
            <a href="${ctx}/teacher/assignments">Assignments</a><span>/</span>
            <a href="${ctx}/teacher/submissions?assignmentId=${assignment.assignmentId}">Submissions</a><span>/</span>
            <a href="${ctx}/teacher/submission/detail?id=${submission.submissionId}">Detail</a><span>/</span>
            <span>Rubric Evaluation</span>
          </div>
          <h1>Rubric Evaluation</h1>
          <p>Assignment: <strong><c:out value="${assignment.title}"/></strong> | Student: <strong><c:out value="${student.fullName}"/></strong> (<c:out value="${student.username}"/>)</p>
        </div>
        <a href="${ctx}/teacher/submission/detail?id=${submission.submissionId}" class="btn btn-secondary">&larr; Back</a>
      </div>

      <div class="detail-grid">
        <!-- Left column: submission content -->
        <div class="info-card">
          <h3 class="card-title" style="margin-top:0;">Submission Content</h3>
          <c:if test="${not empty submission.fileUrl}">
            <p style="margin-top:0;"><strong>Attached File:</strong> <c:out value="${fileName}"/></p>
            <c:choose>
              <c:when test="${not fileExists}">
                <div class="alert-toast alert-error" style="margin-bottom:12px;">File not found on the server.</div>
              </c:when>
              <c:when test="${filePdf}">
                <iframe class="preview" title="PDF preview" src="${ctx}/teacher/submission/file?id=${submission.submissionId}&inline=1"></iframe>
              </c:when>
              <c:otherwise>
                <p class="muted">This file is not a PDF and cannot be previewed.</p>
              </c:otherwise>
            </c:choose>
            <c:if test="${fileExists}">
              <p style="margin-top:10px;">
                <a class="btn btn-secondary" href="${ctx}/teacher/submission/file?id=${submission.submissionId}">Download File</a>
              </p>
            </c:if>
          </c:if>

          <c:if test="${not empty submission.submissionLink}">
            <p style="margin-top:16px;"><strong>Submission Link:</strong>
              <a href="<c:out value='${submission.submissionLink}'/>" target="_blank" rel="noopener noreferrer"><c:out value="${submission.submissionLink}"/></a>
            </p>
          </c:if>

          <c:if test="${empty submission.fileUrl and empty submission.submissionLink}">
            <p class="muted">This submission has no file or link.</p>
          </c:if>
        </div>

        <!-- Right column: rubric scoring form -->
        <div class="info-card">
          <h3 class="card-title" style="margin-top:0;">Rubric Criteria</h3>

          <c:choose>
            <c:when test="${empty criteria}">
              <div class="note" style="background:#fef2f2; border:1px solid #fecaca; color:#991b1b; padding:12px; border-radius:var(--radius-md);">
                No grading criteria have been configured for this assignment.
              </div>
            </c:when>
            <c:otherwise>
              <form action="${ctx}/evaluations" method="POST" id="evalForm">
                <input type="hidden" name="submissionId" value="${submission.submissionId}">
                <input type="hidden" name="assignmentId" value="${assignment.assignmentId}">

                <table class="rubric-table">
                  <thead>
                  <tr>
                    <th style="width:50%;">Criterion</th>
                    <th style="width:20%; text-align:center;">Max Points</th>
                    <th style="width:30%; text-align:center;">Score</th>
                  </tr>
                  </thead>
                  <tbody>
                  <c:forEach var="c" items="${criteria}">
                    <c:set var="curScore" value="${existingScores[c.criterionId()]}" />
                    <c:set var="curComment" value="${existingComments[c.criterionId()]}" />
                    <tr>
                      <td>
                        <input type="hidden" name="criterionId" value="${c.criterionId()}">
                        <strong><c:out value="${c.criterionName()}"/></strong>
                        <input type="text" class="rubric-comment" name="comment_${c.criterionId()}"
                               placeholder="Feedback for this criterion (optional)"
                               value="<c:out value='${curComment}'/>">
                      </td>
                      <td style="text-align:center; font-weight:600; color:var(--text-muted); padding-top:14px;">
                          ${c.maxPoints()}
                      </td>
                      <td style="text-align:center;">
                        <input type="number" step="0.1" min="0" max="${c.maxPoints()}"
                               name="score_${c.criterionId()}"
                               class="rubric-input score-field"
                               data-max="${c.maxPoints()}"
                               required
                               value="${curScore != null ? curScore : ''}">
                      </td>
                    </tr>
                  </c:forEach>
                  </tbody>
                </table>

                <!-- Automatically calculated total score -->
                <div class="total-box">
                  <div>
                    <div class="total-title">Total Score:</div>
                    <div style="font-size:13px; color:var(--text-muted); margin-top:2px;">
                      Result: <span id="predictedResult" class="st-badge">-</span>
                    </div>
                  </div>
                  <div class="total-score">
                    <span id="totalScore">0.0</span> <span style="font-size:15px; color:var(--text-muted); font-weight:normal;">/ <span id="maxScore">0.0</span></span>
                  </div>
                </div>

                <!-- Overall feedback -->
                <div class="form-group" style="margin-bottom:20px;">
                  <label style="display:block; font-weight:600; font-size:13.5px; margin-bottom:6px;">Overall Feedback:</label>
                  <textarea name="feedback" rows="4" style="width:100%; padding:10px 12px; border:1px solid var(--border-color); border-radius:var(--radius-sm); font-family:inherit; font-size:14px; line-height:1.5;"
                            placeholder="Enter overall feedback for this submission..."><c:out value="${evaluation.feedback}"/></textarea>
                </div>

                <div style="display:flex; gap:12px; align-items:center;">
                  <button type="submit" class="btn btn-primary" style="padding:10px 24px; font-weight:600;">Save Evaluation</button>
                  <a href="${ctx}/teacher/submission/detail?id=${submission.submissionId}" class="btn btn-secondary">Cancel</a>
                </div>
              </form>
            </c:otherwise>
          </c:choose>
        </div>
      </div>
    </main>
  </div>
</div>

<script>
  function recalculateScore() {
    let total = 0;
    let maxTotal = 0;
    const inputs = document.querySelectorAll('.score-field');

    inputs.forEach(input => {
      const max = parseFloat(input.getAttribute('data-max')) || 0;
      maxTotal += max;
      let val = parseFloat(input.value);
      if (!isNaN(val)) {
        if (val < 0) {
          val = 0;
          input.value = 0;
        } else if (val > max) {
          val = max;
          input.value = max;
        }
        total += val;
      }
    });

    document.getElementById('totalScore').textContent = (Math.round(total * 100) / 100).toFixed(2);
    document.getElementById('maxScore').textContent = maxTotal.toFixed(1);

    const badge = document.getElementById('predictedResult');
    const passThreshold = maxTotal * 0.5;
    if (total >= passThreshold && total > 0) {
      badge.textContent = 'PASSED';
      badge.className = 'st-badge st-passed';
    } else {
      badge.textContent = 'FAILED';
      badge.className = 'st-badge st-failed';
    }
  }

  document.querySelectorAll('.score-field').forEach(input => {
    input.addEventListener('input', recalculateScore);
  });

  // Calculate the initial total when the page loads.
  recalculateScore();
</script>
</body>
</html>
