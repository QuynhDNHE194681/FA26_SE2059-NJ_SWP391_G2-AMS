<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="classesUrl" value="${sessionScope.userRole == 'EXPERT' ? pageContext.request.contextPath.concat('/classes') : pageContext.request.contextPath.concat('/teacher/classes')}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <link rel="icon" type="image/svg+xml" href="${ctx}/static/images/favicon.svg">
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Import Students - <c:out value="${classItem.classCode}"/> - AMS</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css?v=sidebar-smooth-20261030">
    <link rel="stylesheet" href="${ctx}/static/css/ams-sidebar.css?v=20261021">
    <style>
        .class-breadcrumb {
            display: flex;
            align-items: center;
            gap: 8px;
            font-size: 13px;
            color: var(--text-muted);
            margin-bottom: 20px;
        }
        .class-breadcrumb a {
            color: var(--color-blue);
            text-decoration: none;
            font-weight: 500;
        }
        .class-breadcrumb a:hover {
            text-decoration: underline;
        }
        .import-layout {
            display: grid;
            grid-template-columns: 360px 1fr;
            gap: 24px;
            max-width: 1100px;
            margin: 0 auto 36px auto;
        }
        @media (max-width: 900px) {
            .import-layout {
                grid-template-columns: 1fr;
            }
        }
        .info-card {
            background: #fff;
            border: 1px solid var(--border-color);
            border-radius: var(--radius-lg);
            padding: 24px;
            box-shadow: var(--shadow-sm);
            height: fit-content;
        }
        .info-card h3 {
            font-size: 16px;
            font-weight: 700;
            color: var(--text-primary);
            margin: 0 0 14px 0;
            display: flex;
            align-items: center;
            gap: 8px;
        }
        .step-list {
            margin: 0;
            padding-left: 20px;
            color: #475569;
            font-size: 13.5px;
            line-height: 1.7;
        }
        .step-list li {
            margin-bottom: 12px;
        }
        .step-list li:last-child {
            margin-bottom: 0;
        }
        .upload-card {
            background: #fff;
            border: 1px solid var(--border-color);
            border-radius: var(--radius-lg);
            padding: 32px;
            box-shadow: var(--shadow-sm);
        }
        .dropzone-area {
            border: 2px dashed #cbd5e1;
            border-radius: 12px;
            padding: 40px 24px;
            text-align: center;
            background: #f8fafc;
            cursor: pointer;
            transition: all .2s ease-in-out;
            position: relative;
        }
        .dropzone-area:hover, .dropzone-area.dragover {
            border-color: #2563eb;
            background: #eff6ff;
        }
        .dropzone-icon {
            width: 52px;
            height: 52px;
            border-radius: 50%;
            background: #e2e8f0;
            color: #475569;
            display: flex;
            align-items: center;
            justify-content: center;
            margin: 0 auto 16px auto;
            transition: all .2s;
        }
        .dropzone-area:hover .dropzone-icon, .dropzone-area.dragover .dropzone-icon {
            background: #dbeafe;
            color: #2563eb;
        }
        .dropzone-title {
            font-size: 16px;
            font-weight: 600;
            color: #1e293b;
            margin-bottom: 6px;
        }
        .dropzone-desc {
            font-size: 13px;
            color: #64748b;
            margin-bottom: 16px;
        }
        .file-info-badge {
            display: none;
            margin-top: 16px;
            padding: 10px 16px;
            background: #ecfdf5;
            border: 1px solid #a7f3d0;
            border-radius: 8px;
            color: #065f46;
            font-size: 13px;
            font-weight: 500;
            text-align: left;
        }
        .error-table-card {
            grid-column: 1 / -1;
            background: #fff;
            border: 1px solid #fca5a5;
            border-radius: var(--radius-lg);
            padding: 24px;
            box-shadow: 0 4px 12px rgba(239, 68, 68, 0.08);
        }
        .table-custom {
            width: 100%;
            border-collapse: collapse;
            font-size: 13.5px;
            margin-top: 12px;
        }
        .table-custom th {
            background: #fef2f2;
            color: #991b1b;
            font-weight: 600;
            text-align: left;
            padding: 10px 14px;
            border-bottom: 2px solid #fee2e2;
        }
        .table-custom td {
            padding: 10px 14px;
            border-bottom: 1px solid #fee2e2;
            color: #334155;
        }
        .table-custom tr:hover td {
            background: #fff5f5;
        }
        .badge-err {
            background: #fee2e2;
            color: #b91c1c;
            padding: 3px 8px;
            border-radius: 4px;
            font-size: 12px;
            font-weight: 600;
        }
    </style>
</head>
<body>
<div class="app-layout">
    <!-- Sidebar -->
    <aside class="app-sidebar">
        <div class="sidebar-brand">
            <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M22 10v6M2 10l10-5 10 5-10 5z"/>
                <path d="M6 12v5c3 3 9 3 12 0v-5"/>
            </svg>
            <span>AMS</span>
        </div>
        <nav class="sidebar-nav">
            <c:choose>
                <c:when test="${sessionScope.userRole == 'EXPERT'}">
                    <%@ include file="/WEB-INF/views/dashboard/expert-workspace-links.jspf" %>
                    <a href="${ctx}/classes" class="nav-item active">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M22 10v6M2 10l10-5 10 5-10 5z"/>
                            <path d="M6 12v5c3 3 9 3 12 0v-5"/>
                        </svg>
                        <span>Class Management</span>
                    </a>
                    <a href="${ctx}/curriculum" class="nav-item">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
                        <span>Curriculum</span>
                    </a>
                </c:when>
                <c:otherwise>
                    <a href="${ctx}/dashboard" class="nav-item">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/></svg>
                        <span>Dashboard</span>
                    </a>
                    <a href="${classesUrl}" class="nav-item active">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
                        <span>Classes</span>
                    </a>
                    <a href="${ctx}/teacher/assignments" class="nav-item">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/><polyline points="10 9 9 9 8 9"/></svg>
                        <span>Assignments</span>
                    </a>
                </c:otherwise>
            </c:choose>
        </nav>
    </aside>

    <div class="app-main">
        <header class="app-topbar">
            <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
        </header>

        <main class="page-container">
            <!-- Breadcrumbs -->
            <div class="class-breadcrumb">
                <a href="${classesUrl}">Classes</a>
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
                <a href="${ctx}/teacher/class/detail?id=${classItem.classId}"><c:out value="${classItem.classCode}"/></a>
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
                <a href="${ctx}/teacher/class/students?classId=${classItem.classId}">Students</a>
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
                <span>Import Students</span>
            </div>

            <!-- Page Header -->
            <div class="page-header" style="margin-bottom:24px;">
                <div class="page-title-group">
                    <h1>Import Students from Excel</h1>
                    <p>Batch enroll students into class <strong><c:out value="${classItem.classCode} - ${classItem.className}"/></strong></p>
                </div>
                <div>
                    <a href="${ctx}/teacher/class/students?classId=${classItem.classId}" class="btn btn-secondary">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="15 18 9 12 15 6"/></svg>
                        Back to Students
                    </a>
                </div>
            </div>

            <!-- Flash Notifications -->
            <c:if test="${not empty flashSuccess}">
                <div class="alert-toast alert-success" style="margin-bottom:20px;"><span>&#10003; <c:out value="${flashSuccess}"/></span></div>
            </c:if>
            <c:if test="${not empty flashError}">
                <div class="alert-toast alert-error" style="margin-bottom:20px;"><span>&#10005; <c:out value="${flashError}"/></span></div>
            </c:if>

            <div class="import-layout">
                <!-- Guidance Card -->
                <div class="info-card">
                    <h3>
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#2563eb" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="12" y1="16" x2="12" y2="12"/><line x1="12" y1="8" x2="12.01" y2="8"/></svg>
                        Import Instructions
                    </h3>
                    <ol class="step-list">
                        <li>
                            <strong>Download Template:</strong> Download the pre-formatted spreadsheet template to ensure column headers match.
                            <div style="margin-top:8px;">
                                <a href="${ctx}/teacher/class/students/template" class="btn btn-outline-primary btn-sm" style="display:inline-flex; align-items:center; gap:6px;">
                                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/></svg>
                                    Download Template (.csv)
                                </a>
                            </div>
                        </li>
                        <li>
                            <strong>Required Columns:</strong>
                            <ul style="margin:4px 0 0 0; padding-left:18px; font-size:13px; color:#64748b;">
                                <li><code>username</code>: Student ID (e.g. SE123456)</li>
                                <li><code>fullName</code>: Student's full name</li>
                                <li><code>email</code>: Email address</li>
                            </ul>
                        </li>
                        <li>
                            <strong>Enrolled Students:</strong> Only registered students with active accounts in the AMS system will be enrolled. If a student account does not exist, please have the student register or contact Administrator first.
                        </li>
                        <li>
                            <strong>File Format:</strong> Supported formats are <code>.xlsx</code>, <code>.xls</code>, or <code>.csv</code> (up to 10MB).
                        </li>
                    </ol>
                </div>

                <!-- Upload Card -->
                <div class="upload-card">
                    <form method="post" action="${ctx}/teacher/class/students/import?classId=${classItem.classId}" enctype="multipart/form-data">
                        <div class="dropzone-area" id="dropzone" onclick="document.getElementById('fileInput').click()">
                            <input type="file" id="fileInput" name="file" accept=".xlsx, .xls, .csv" style="display:none;" onchange="handleFileSelect(this)">
                            <div class="dropzone-icon">
                                <svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" y1="3" x2="12" y2="15"/></svg>
                            </div>
                            <div class="dropzone-title">Click to upload or drag and drop your file here</div>
                            <div class="dropzone-desc">Excel (.xlsx, .xls) or CSV spreadsheet (max 10MB)</div>
                            <button type="button" class="btn btn-secondary btn-sm" onclick="event.stopPropagation(); document.getElementById('fileInput').click()">
                                Choose File
                            </button>
                            <div id="fileInfo" class="file-info-badge">
                                &#128196; Selected file: <strong id="fileName">None</strong> (<span id="fileSize">0 KB</span>)
                            </div>
                            <div id="fileTypeError" style="display:none;margin-top:12px;padding:10px 16px;background:#fef2f2;border:1px solid #fca5a5;border-radius:8px;color:#b91c1c;font-size:13px;font-weight:500;text-align:left;"></div>
                        </div>

                        <div style="display:flex; justify-content:flex-end; gap:12px; margin-top:28px;">
                            <a href="${ctx}/teacher/class/students?classId=${classItem.classId}" class="btn btn-secondary">
                                Cancel
                            </a>
                            <button type="submit" id="submitBtn" class="btn btn-primary" style="padding:10px 24px;" disabled>
                                Import Students Now
                            </button>
                        </div>
                    </form>
                </div>

                <!-- Import Errors Table (if any) -->
                <c:if test="${not empty flashImportErrors}">
                    <div class="error-table-card">
                        <div style="display:flex; align-items:center; justify-content:space-between; margin-bottom:12px;">
                            <h3 style="font-size:16px; font-weight:700; color:#991b1b; margin:0; display:flex; align-items:center; gap:8px;">
                                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#dc2626" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="15" y1="9" x2="9" y2="15"/><line x1="9" y1="9" x2="15" y2="15"/></svg>
                                Failed Rows / Accounts Not Enrolled (${flashImportErrors.size()} rows)
                            </h3>
                        </div>
                        <p style="font-size:13.5px; color:#7f1d1d; margin:0 0 16px 0;">
                            The following accounts could not be imported. Please review the reasons and correct the spreadsheet before retrying.
                        </p>
                        <div style="overflow-x:auto;">
                            <table class="table-custom">
                                <thead>
                                    <tr>
                                        <th style="width:90px;">Row #</th>
                                        <th>Username / Student ID</th>
                                        <th>Reason / Error Message</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="err" items="${flashImportErrors}">
                                        <tr>
                                            <td><span class="badge-err">Row ${err.rowNumber}</span></td>
                                            <td><strong><c:out value="${err.username}"/></strong></td>
                                            <td style="color:#b91c1c;"><c:out value="${err.reason}"/></td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </c:if>
            </div>
        </main>
    </div>
</div>

<script>
    var dropzone = document.getElementById('dropzone');
    var fileInput = document.getElementById('fileInput');
    var submitBtn = document.getElementById('submitBtn');

    ['dragenter', 'dragover'].forEach(eventName => {
        dropzone.addEventListener(eventName, function(e) {
            e.preventDefault();
            e.stopPropagation();
            dropzone.classList.add('dragover');
        }, false);
    });

    ['dragleave', 'drop'].forEach(eventName => {
        dropzone.addEventListener(eventName, function(e) {
            e.preventDefault();
            e.stopPropagation();
            dropzone.classList.remove('dragover');
        }, false);
    });

    dropzone.addEventListener('drop', function(e) {
        var dt = e.dataTransfer;
        var files = dt.files;
        if (files.length > 0) {
            // Validate extension on drop
            var name = files[0].name.toLowerCase();
            var validExt = name.endsWith('.xlsx') || name.endsWith('.xls') || name.endsWith('.csv');
            if (!validExt) {
                var errorEl = document.getElementById(FILE_ERROR_ID);
                if (errorEl) {
                    errorEl.style.display = 'block';
                    errorEl.textContent = 'Invalid file type: "' + files[0].name + '". Only .xlsx, .xls or .csv files are accepted.';
                }
                document.getElementById('fileInfo').style.display = 'none';
                submitBtn.disabled = true;
                return;
            }
            fileInput.files = files;
            handleFileSelect(fileInput);
        }
    });

    var FILE_ERROR_ID = 'fileTypeError';

    function handleFileSelect(input) {
        var errorEl = document.getElementById(FILE_ERROR_ID);
        if (input.files && input.files[0]) {
            var file = input.files[0];
            var name = file.name.toLowerCase();
            var validExt = name.endsWith('.xlsx') || name.endsWith('.xls') || name.endsWith('.csv');
            if (!validExt) {
                // Show error, reset input, disable submit
                if (errorEl) {
                    errorEl.style.display = 'block';
                    errorEl.textContent = 'Invalid file type: "' + file.name + '". Only .xlsx, .xls or .csv files are accepted.';
                }
                input.value = '';
                document.getElementById('fileInfo').style.display = 'none';
                submitBtn.disabled = true;
                return;
            }
            if (errorEl) errorEl.style.display = 'none';
            document.getElementById('fileName').innerText = file.name;
            var sizeKb = Math.round(file.size / 1024);
            document.getElementById('fileSize').innerText = sizeKb + ' KB';
            document.getElementById('fileInfo').style.display = 'block';
            submitBtn.disabled = false;
        } else {
            if (errorEl) errorEl.style.display = 'none';
            document.getElementById('fileInfo').style.display = 'none';
            submitBtn.disabled = true;
        }
    }
</script>
<script defer src="${ctx}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
</body>
</html>

