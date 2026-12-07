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
    <title>Assignment Submission - AMS</title>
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
        .grid-2 { display:grid; grid-template-columns: 1fr 1fr; gap:20px; align-items:start; }
        @media (max-width: 900px) { .grid-2 { grid-template-columns: 1fr; } }
        .desc { white-space:pre-wrap; line-height:1.6; font-size:14px; }
        .dropzone {display:block; box-sizing:border-box; border:2px dashed var(--border-color); border-radius:var(--radius-md); padding:26px; text-align:center; background:#f8fafc; cursor:pointer; transition:border-color .2s, background .2s; }
        .dropzone.is-over, .dropzone:hover { border-color:var(--color-blue); background:var(--color-blue-light); }
        .dropzone input[type=file] { display:none; }
        .hint { font-size:12.5px; color:var(--text-muted); margin-top:6px; }
        .result-box { border:1px solid var(--border-color); border-radius:var(--radius-md); padding:16px; background:#f0fdf4; }
        .hist td, .hist th { font-size:13px; }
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
                    <div class="breadcrumb"><a href="${ctx}/classes">My Classes</a><span>/</span>
                        <a href="${ctx}/student/class/detail?id=${assignment.classId}">Class</a><span>/</span><span>Submission</span></div>
                    <h1>Assignment Submission</h1>
                    <p><strong><c:out value="${assignment.title}"/></strong></p>
                </div>
                <a href="${ctx}/student/class/detail?id=${assignment.classId}" class="btn btn-secondary">&larr; Back to My Class</a>
            </div>

            <c:if test="${not empty flashSuccess}"><div class="alert-toast alert-success"><c:out value="${flashSuccess}"/></div></c:if>
            <c:if test="${not empty error}"><div class="alert-toast alert-error"><c:out value="${error}"/></div></c:if>


            <section class="info-card" style="margin-bottom:20px">
                <h2 class="card-title">Assignment Scopes</h2>
                <p class="muted">Shared learning guidance for all students in this class.</p>
                <div class="table-responsive"><table class="data-table"><thead><tr><th>No.</th><th>Scope</th><th>Details</th></tr></thead><tbody>
                    <c:forEach var="scope" items="${assignmentScopes}" varStatus="row">
                        <tr><td>${row.count}</td><td><c:out value="${scope.title}"/></td><td class="desc"><c:out value="${scope.description}"/></td></tr>
                    </c:forEach>
                    <c:if test="${empty assignmentScopes}"><tr><td colspan="3">No scopes have been added to this assignment.</td></tr></c:if>
                </tbody></table></div>
            </section>
            <section class="info-card" style="margin-bottom:20px">
                <h2 class="card-title">My Assignment Tasks</h2>
                <p class="muted">Track your progress on the teacher's tasks. Submit your work through the assignment.</p>
                <div class="table-responsive"><table class="data-table"><thead><tr><th>Task</th><th>Status</th><th>Action</th></tr></thead><tbody>
                    <c:forEach var="task" items="${assignmentTasks}">
                        <tr><td><c:out value="${task.taskName}"/></td><td><c:out value="${task.status}"/></td><td><a class="btn btn-secondary btn-sm" href="${ctx}/student/tasks/detail?taskId=${task.taskId}">Details / Update Progress</a></td></tr>
                    </c:forEach>
                    <c:if test="${empty assignmentTasks}"><tr><td colspan="3">No tasks have been assigned to you for this assignment.</td></tr></c:if>
                </tbody></table></div>
            </section>

            <div class="grid-2">
                <!-- Requirements Panel (Left) -->
                <div class="info-card" style="margin-bottom:0;">
                    <h3 class="card-title" style="margin-top:0;">Requirements</h3>
                    <div class="info-item"><div class="info-label">Start</div><div class="info-val"><c:out value="${fn:replace(assignment.startDate, 'T', ' ')}"/></div></div>
                    <div class="info-item">
                        <div class="info-label">Due Date</div>
                        <div class="info-val"><c:out value="${fn:replace(assignment.dueDate, 'T', ' ')}"/>
                            <c:if test="${overdue}"> <span class="st-badge st-overdue">Overdue</span></c:if></div>
                    </div>
                    <div class="info-item" style="display:block;">
                        <div class="info-label" style="width:auto; margin-bottom:8px;">Instructions</div>
                        <div class="desc"><c:choose><c:when test="${empty assignment.description}"><span class="muted">Giáo viên chưa nhập hướng dẫn.</span></c:when><c:otherwise><c:out value="${assignment.description}"/></c:otherwise></c:choose></div>
                    </div>
                </div>

                <!-- Submission Form Panel (Right) -->
                <div class="info-card" style="margin-bottom:0;">
                    <h3 class="card-title" style="margin-top:0;">Your Submission
                        <span class="st-badge st-${fn:toLowerCase(empty latest ? 'not_submitted' : displayStatus)}" style="margin-left:8px;">
              <c:choose><c:when test="${empty latest}">NOT SUBMITTED</c:when><c:otherwise>${fn:replace(displayStatus, '_', ' ')}</c:otherwise></c:choose>
            </span>
                    </h3>
                            <c:if test="${not empty submissionGroupName}">
                                <div class="hint" style="margin:-6px 0 14px;">
                                    Bài nộp chung của nhóm <strong><c:out value="${submissionGroupName}"/></strong>.
                                    Bất kỳ thành viên nào cũng có thể nộp; bài mới nhất áp dụng cho cả nhóm.
                                </div>
                            </c:if>

                    <c:if test="${not empty latest}">
                        <div class="info-item"><div class="info-label">Submitted at</div>
                            <div class="info-val"><c:out value="${fn:replace(latest.submittedAt, 'T', ' ')}"/>
                                <c:if test="${not empty lateBy}"><span class="muted"> (late by <c:out value="${lateBy}"/>)</span></c:if></div></div>
                        <c:if test="${not empty latest.fileUrl}">
                            <div class="info-item"><div class="info-label">File</div>
                                <div class="info-val"><a href="${ctx}/student/submission/file?id=${latest.submissionId}"><c:out value="${latestFileName}"/></a></div></div>
                        </c:if>
                        <c:if test="${not empty latest.submissionLink}">
                            <div class="info-item"><div class="info-label">Link</div>
                                <div class="info-val"><a href="<c:out value='${latest.submissionLink}'/>" target="_blank" rel="noopener noreferrer"><c:out value="${latest.submissionLink}"/></a></div></div>
                        </c:if>
                    </c:if>

                    <c:choose>
                        <c:when test="${canSubmit}">
                            <form method="post" action="${ctx}/student/submission" enctype="multipart/form-data" id="submitForm" style="margin-top:16px;">
                                <input type="hidden" name="assignmentId" value="${assignment.assignmentId}">
                                <input type="hidden" name="formToken" value="<c:out value='${formToken}'/>">
                                <div class="form-group">
                                    <label class="form-label"><c:choose><c:when test="${empty latest}">Upload file</c:when><c:otherwise>Upload a new file (resubmit)</c:otherwise></c:choose></label>
                                    <label class="dropzone" id="dropzone" for="fileInput">
                                        <input type="file" name="file" id="fileInput" accept=".zip,.pdf,application/pdf,application/zip">
                                        <div id="dropText"><strong>Kéo thả file vào đây</strong> hoặc bấm để chọn<div class="hint">.zip / .pdf, tối đa 25MB</div></div>
                                    </label>
                                </div>
                                <div class="form-group">
                                    <label class="form-label" for="submissionLink">Or paste a link (GitHub, Google Drive...)</label>
                                    <input type="url" class="form-control" name="submissionLink" id="submissionLink" maxlength="500"
                                           placeholder="https://..." value="<c:out value='${linkValue}'/>">
                                    <div class="hint">Cần ít nhất một trong hai: file hoặc link.
                                        <c:if test="${not empty latest}">Nộp lại sẽ tạo bài nộp mới; bài nộp mới nhất sẽ được chấm.</c:if></div>
                                </div>
                                <button type="submit" class="btn btn-primary" id="submitBtn">
                                    <c:choose><c:when test="${empty latest}">Submit Assignment</c:when><c:otherwise>Resubmit Assignment</c:otherwise></c:choose>
                                </button>
                                <c:if test="${overdue}"><span class="muted" style="margin-left:10px; font-size:12.5px;">Bài sẽ được ghi nhận là nộp muộn.</span></c:if>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <div class="alert-toast alert-error" style="margin-top:16px; margin-bottom:0;"><c:out value="${blockedReason}"/></div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

            <c:if test="${not empty latest and displayStatus == 'EVALUATED'}">
                <div class="info-card" style="margin-top:20px; margin-bottom:0;">
                    <h3 class="card-title" style="margin-top:0;">Evaluation Result</h3>
                    <c:choose>
                        <c:when test="${not empty evaluation}">
                            <div class="result-box">
                                <div class="info-item"><div class="info-label">Score</div><div class="info-val"><strong><c:out value="${evaluation.score}"/></strong></div></div>
                                <div class="info-item"><div class="info-label">Result</div><div class="info-val"><c:out value="${evaluation.result}"/></div></div>
                                <c:if test="${not empty evaluation.criteriaList}">
                                    <div class="info-item" style="display:block;">
                                        <div class="info-label" style="width:auto; margin-bottom:8px;">Rubric Breakdown</div>
                                        <table style="width:100%; border-collapse:collapse; font-size:13px; margin-bottom:12px;">
                                            <thead>
                                            <tr style="border-bottom:1px solid var(--border-color); text-align:left; color:var(--text-muted);">
                                                <th style="padding:6px 4px;">Criterion</th>
                                                <th style="padding:6px 4px; text-align:center;">Score</th>
                                                <th style="padding:6px 4px; text-align:center;">Max Points</th>
                                                <th style="padding:6px 4px;">Instructor Feedback</th>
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
                                    <div class="desc"><c:choose><c:when test="${empty evaluation.feedback}"><span class="muted">No overall feedback provided.</span></c:when><c:otherwise><c:out value="${evaluation.feedback}"/></c:otherwise></c:choose></div></div>
                            </div>
                        </c:when>
                        <c:otherwise><p class="muted" style="margin:0;">This submission has been graded, but no score details are available.</p></c:otherwise>
                    </c:choose>
                </div>
            </c:if>

            <c:if test="${fn:length(history) > 1}">
                <div class="content-card" style="margin-top:20px;">
                    <div class="card-header"><h3 class="card-title" style="margin:0;">Submission History</h3></div>
                    <div class="table-responsive">
                        <table class="data-table hist">
                            <thead><tr><th>#</th><th>Submitted at</th><th>Status</th><th>Content</th></tr></thead>
                            <tbody>
                            <c:forEach var="h" items="${history}" varStatus="loop">
                                <tr>
                                    <td>${fn:length(history) - loop.index}<c:if test="${loop.first}"> <span class="muted">(latest)</span></c:if></td>
                                    <td><c:out value="${fn:replace(h.submittedAt, 'T', ' ')}"/></td>
                                    <td><span class="st-badge st-${fn:toLowerCase(h.status)}">${fn:replace(h.status, '_', ' ')}</span></td>
                                    <td>
                                        <c:if test="${not empty h.fileUrl}"><a href="${ctx}/student/submission/file?id=${h.submissionId}">Download file</a></c:if>
                                        <c:if test="${not empty h.fileUrl and not empty h.submissionLink}"> | </c:if>
                                        <c:if test="${not empty h.submissionLink}"><a href="<c:out value='${h.submissionLink}'/>" target="_blank" rel="noopener noreferrer">Open link</a></c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </c:if>
        </main>
    </div>
    <script>
        (function () {
            var input = document.getElementById('fileInput');
            var zone = document.getElementById('dropzone');
            var text = document.getElementById('dropText');
            var form = document.getElementById('submitForm');
            if (!input || !zone) return;
            var MAX = 25 * 1024 * 1024;
            function show() {
                if (!input.files.length) return;
                var f = input.files[0], name = f.name.toLowerCase();
                if (!(name.endsWith('.zip') || name.endsWith('.pdf'))) { alert('Chỉ chấp nhận file .zip hoặc .pdf.'); input.value = ''; return; }
                if (f.size > MAX) { alert('File vượt quá dung lượng tối đa 25MB.'); input.value = ''; return; }
                text.textContent = f.name + ' (' + (f.size / 1048576).toFixed(2) + ' MB)';
            }
            input.addEventListener('change', show);
            ['dragover', 'dragenter'].forEach(function (e) { zone.addEventListener(e, function (ev) { ev.preventDefault(); zone.classList.add('is-over'); }); });
            ['dragleave', 'drop'].forEach(function (e) { zone.addEventListener(e, function () { zone.classList.remove('is-over'); }); });
            zone.addEventListener('drop', function (ev) { ev.preventDefault(); if (ev.dataTransfer.files.length) { input.files = ev.dataTransfer.files; show(); } });
            form.addEventListener('submit', function (ev) {
                var link = document.getElementById('submissionLink').value.trim();
                if (!input.files.length && !link) { ev.preventDefault(); alert('Vui lòng chọn file hoặc dán link bài nộp.'); return; }
                var btn = document.getElementById('submitBtn'); btn.disabled = true; btn.textContent = 'Submitting...';
            });
        })();
    </script>

</div>
<script defer src="${ctx}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
</body>
</html>