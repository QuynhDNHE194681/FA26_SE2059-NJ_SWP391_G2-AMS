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
    <title><c:choose><c:when test="${isEdit}">Edit Class: <c:out value="${classItem.classCode}"/> - AMS</c:when><c:otherwise>Create New Class - AMS</c:otherwise></c:choose></title>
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
        .form-card {
            background: #fff;
            border: 1px solid var(--border-color);
            border-radius: var(--radius-lg);
            padding: 32px;
            box-shadow: var(--shadow-sm);
            max-width: 980px;
            margin: 0 auto 36px auto;
        }
        .form-section-title {
            font-size: 16px;
            font-weight: 700;
            color: var(--text-primary);
            margin: 0 0 18px 0;
            padding-bottom: 10px;
            border-bottom: 1px solid var(--border-light);
            display: flex;
            align-items: center;
            justify-content: space-between;
        }
        .form-grid-2 {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 20px 24px;
            margin-bottom: 24px;
        }
        @media (max-width: 768px) {
            .form-grid-2 {
                grid-template-columns: 1fr;
            }
        }
        .form-col-full {
            grid-column: 1 / -1;
        }
        .form-group {
            margin-bottom: 0;
        }
        .form-group label {
            display: block;
            font-size: 13px;
            font-weight: 600;
            color: #334155;
            margin-bottom: 6px;
        }
        .form-control-input, .form-control-select, .form-control-textarea {
            width: 100%;
            padding: 10px 14px;
            border: 1px solid #cbd5e1;
            border-radius: 8px;
            font: inherit;
            font-size: 14px;
            color: #1e293b;
            box-sizing: border-box;
            background: #fff;
            transition: border-color .15s, box-shadow .15s;
        }
        .form-control-input:focus, .form-control-select:focus, .form-control-textarea:focus {
            outline: none;
            border-color: #2563eb;
            box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
        }
        .form-control-textarea {
            min-height: 120px;
            line-height: 1.6;
            resize: vertical;
        }
        .subject-teacher-box {
            background: #f8fafc;
            border: 1px solid #e2e8f0;
            border-radius: 10px;
            padding: 20px;
            margin-bottom: 24px;
        }
        .subject-teacher-row {
            display: flex;
            gap: 16px;
            align-items: flex-end;
            margin-bottom: 14px;
            padding-bottom: 14px;
            border-bottom: 1px dashed #e2e8f0;
        }
        .subject-teacher-row:last-child {
            margin-bottom: 0;
            padding-bottom: 0;
            border-bottom: none;
        }
        .btn-remove-row {
            background: #fee2e2;
            border: 1px solid #fca5a5;
            color: #dc2626;
            border-radius: 6px;
            width: 38px;
            height: 38px;
            font-size: 18px;
            font-weight: 700;
            cursor: pointer;
            display: flex;
            align-items: center;
            justify-content: center;
            transition: background .15s;
        }
        .btn-remove-row:hover {
            background: #fecaca;
        }
        .form-footer-actions {
            display: flex;
            justify-content: flex-end;
            align-items: center;
            gap: 12px;
            padding-top: 24px;
            border-top: 1px solid var(--border-light);
            margin-top: 24px;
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
                <c:choose>
                    <c:when test="${isEdit}">
                        <a href="${ctx}/class/detail?id=${classItem.classId}"><c:out value="${classItem.classCode}"/></a>
                        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
                        <span>Edit Class</span>
                    </c:when>
                    <c:otherwise>
                        <span>Create New Class</span>
                    </c:otherwise>
                </c:choose>
            </div>

            <!-- Page Header -->
            <div class="page-header" style="margin-bottom:24px;">
                <div class="page-title-group">
                    <h1>
                        <c:choose>
                            <c:when test="${isEdit}">Edit Class: <c:out value="${classItem.classCode}"/></c:when>
                            <c:otherwise>Create New Class</c:otherwise>
                        </c:choose>
                    </h1>
                    <p>
                        <c:choose>
                            <c:when test="${isEdit}">Update class metadata, semester schedule, and subject/lecturer assignments.</c:when>
                            <c:otherwise>Set up a new class, select semester, and assign subjects with corresponding lecturers.</c:otherwise>
                        </c:choose>
                    </p>
                </div>
                <div>
                    <a href="${classesUrl}" class="btn btn-secondary">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="15 18 9 12 15 6"/></svg>
                        Back to Classes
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

            <!-- Form Card -->
            <div class="form-card">
                <form method="post" action="${ctx}/expert/class/${isEdit ? 'edit' : 'create'}">
                    <c:if test="${isEdit}">
                        <input type="hidden" name="classId" value="${classItem.classId}">
                        <input type="hidden" name="returnUrl" value="${ctx}/class/detail?id=${classItem.classId}">
                    </c:if>

                    <div class="form-section-title">
                        <span>1. Class General Information</span>
                    </div>

                    <div class="form-grid-2">
                        <div class="form-group">
                            <label for="classCode">Class Code *</label>
                            <c:choose>
                                <c:when test="${isEdit}">
                                    <input type="text" id="classCode" class="form-control-input" value="<c:out value="${classItem.classCode}"/>" disabled style="background:#f1f5f9; cursor:not-allowed;">
                                </c:when>
                                <c:otherwise>
                                    <input type="text" id="classCode" name="classCode" class="form-control-input" placeholder="e.g. SE1701" required autofocus>
                                </c:otherwise>
                            </c:choose>
                        </div>

                        <div class="form-group">
                            <label for="className">Class Name *</label>
                            <input type="text" id="className" name="className" class="form-control-input" placeholder="e.g. Software Engineering SE1701" value="<c:out value="${classItem.className}"/>" required>
                        </div>

                        <div class="form-group">
                            <label for="semesterId">Semester * (Active / Upcoming)</label>
                            <select id="semesterId" name="semesterId" class="form-control-select" required>
                                <option value="">-- Select Semester --</option>
                                <c:forEach var="sem" items="${not empty semesters ? semesters : allSemesters}">
                                    <option value="${sem.semesterId}" ${isEdit && classItem.semesterId == sem.semesterId ? 'selected' : ''}>
                                        <c:out value="${sem.name}"/> <c:if test="${not empty sem.status}">(<c:out value="${sem.status}"/>)</c:if>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="form-group">
                            <label for="status">Class Status</label>
                            <select id="status" name="status" class="form-control-select">
                                <option value="PLANNED" ${classItem.status == 'PLANNED' ? 'selected' : ''}>PLANNED</option>
                                <option value="ACTIVE" ${classItem.status == 'ACTIVE' || (!isEdit && empty classItem.status) ? 'selected' : ''}>ACTIVE</option>
                                <c:if test="${classItem.status == 'COMPLETED'}">
                                    <option value="COMPLETED" selected disabled>COMPLETED (Auto - Linked to Semester)</option>
                                </c:if>
                            </select>
                            <span style="font-size:12px;color:var(--text-muted);margin-top:4px;display:block;">
                                Note: Classes can only be created or edited as Planned or Active. The Completed status is automatically updated when the semester ends.
                            </span>
                        </div>

                        <div class="form-group form-col-full">
                            <label for="description">Description &amp; Course Overview</label>
                            <textarea id="description" name="description" class="form-control-textarea" rows="4" placeholder="Course overview, learning objectives, notes..."><c:out value="${classItem.description}"/></textarea>
                        </div>
                    </div>

                    <div class="form-section-title">
                        <span>2. Subjects &amp; Assigned Lecturers</span>
                        <button type="button" class="btn btn-secondary btn-sm" onclick="addSubjectTeacherRow()">
                            + Add Another Subject
                        </button>
                    </div>

                    <div class="subject-teacher-box">
                        <p style="font-size:13px; color:#64748b; margin:0 0 16px 0;">
                            Configure the academic subjects taught in this class and assign the corresponding lead lecturer for each subject.
                        </p>
                        <div id="subjectTeacherContainer">
                            <c:choose>
                                <c:when test="${isEdit && not empty classItem.subjectList}">
                                    <c:forEach var="cs" items="${classItem.subjectList}" varStatus="status">
                                        <div class="subject-teacher-row">
                                            <div style="flex:1;">
                                                <label style="font-size:12px; font-weight:600; color:#475569; margin-bottom:4px; display:block;">Subject *</label>
                                                <select name="subjectId[]" class="form-control-select" required>
                                                    <option value="">-- Select Subject --</option>
                                                    <c:forEach var="s" items="${subjects}">
                                                        <option value="${s.id}" ${cs.subjectId == s.id ? 'selected' : ''}>
                                                            <c:out value="${s.subjectCode}"/> - <c:out value="${s.subjectName}"/>
                                                        </option>
                                                    </c:forEach>
                                                </select>
                                            </div>
                                            <div style="flex:1;">
                                                <label style="font-size:12px; font-weight:600; color:#475569; margin-bottom:4px; display:block;">Assigned Lecturer *</label>
                                                <select name="teacherId[]" class="form-control-select" required>
                                                    <option value="">-- Select Lecturer --</option>
                                                    <c:forEach var="t" items="${teachers}">
                                                        <option value="${t.id}" ${cs.teacherId == t.id ? 'selected' : ''}>
                                                            <c:out value="${t.fullName != null ? t.fullName : t.username}"/> (<c:out value="${t.email}"/>)
                                                        </option>
                                                    </c:forEach>
                                                </select>
                                            </div>
                                            <div>
                                                <button type="button" class="btn-remove-row" onclick="removeSubjectTeacherRow(this)" title="Remove this subject">&times;</button>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <div class="subject-teacher-row">
                                        <div style="flex:1;">
                                            <label style="font-size:12px; font-weight:600; color:#475569; margin-bottom:4px; display:block;">Subject *</label>
                                            <select name="subjectId[]" class="form-control-select" required>
                                                <option value="">-- Select Subject --</option>
                                                <c:forEach var="s" items="${subjects}">
                                                    <option value="${s.id}" ${isEdit && classItem.subjectId == s.id ? 'selected' : ''}>
                                                        <c:out value="${s.subjectCode}"/> - <c:out value="${s.subjectName}"/>
                                                    </option>
                                                </c:forEach>
                                            </select>
                                        </div>
                                        <div style="flex:1;">
                                            <label style="font-size:12px; font-weight:600; color:#475569; margin-bottom:4px; display:block;">Assigned Lecturer *</label>
                                            <select name="teacherId[]" class="form-control-select" required>
                                                <option value="">-- Select Lecturer --</option>
                                                <c:forEach var="t" items="${teachers}">
                                                    <option value="${t.id}" ${isEdit && classItem.teacherId == t.id ? 'selected' : ''}>
                                                        <c:out value="${t.fullName != null ? t.fullName : t.username}"/> (<c:out value="${t.email}"/>)
                                                    </option>
                                                </c:forEach>
                                            </select>
                                        </div>
                                        <div>
                                            <button type="button" class="btn-remove-row" onclick="removeSubjectTeacherRow(this)" style="display:none;" title="Remove this subject">&times;</button>
                                        </div>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <div class="form-footer-actions">
                        <a href="${isEdit ? pageContext.request.contextPath.concat('/class/detail?id=').concat(classItem.classId) : classesUrl}" class="btn btn-secondary">
                            Cancel
                        </a>
                        <button type="submit" class="btn btn-primary" style="padding:10px 24px; font-weight:600;">
                            <c:choose>
                                <c:when test="${isEdit}">Save Changes</c:when>
                                <c:otherwise>Create Class</c:otherwise>
                            </c:choose>
                        </button>
                    </div>
                </form>
            </div>
        </main>
    </div>
</div>

<script>
    function addSubjectTeacherRow() {
        var container = document.getElementById('subjectTeacherContainer');
        if (!container) return;
        var rows = container.getElementsByClassName('subject-teacher-row');
        if (rows.length === 0) return;
        var clone = rows[0].cloneNode(true);
        var selects = clone.getElementsByTagName('select');
        for (var i = 0; i < selects.length; i++) {
            selects[i].selectedIndex = 0;
        }
        var removeBtn = clone.querySelector('.btn-remove-row');
        if (removeBtn) {
            removeBtn.style.display = 'flex';
        }
        container.appendChild(clone);
        updateRemoveButtons();
    }

    function removeSubjectTeacherRow(btn) {
        var container = document.getElementById('subjectTeacherContainer');
        if (!container) return;
        var row = btn.closest('.subject-teacher-row');
        if (row && container.getElementsByClassName('subject-teacher-row').length > 1) {
            container.removeChild(row);
        }
        updateRemoveButtons();
    }

    function updateRemoveButtons() {
        var container = document.getElementById('subjectTeacherContainer');
        if (!container) return;
        var rows = container.getElementsByClassName('subject-teacher-row');
        for (var i = 0; i < rows.length; i++) {
            var btn = rows[i].querySelector('.btn-remove-row');
            if (btn) {
                btn.style.display = (rows.length > 1) ? 'flex' : 'none';
            }
        }
    }

    document.addEventListener('DOMContentLoaded', function() {
        updateRemoveButtons();
    });
</script>
<script defer src="${ctx}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
</body>
</html>

