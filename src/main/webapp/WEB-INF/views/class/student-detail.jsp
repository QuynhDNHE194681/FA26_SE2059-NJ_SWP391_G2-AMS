<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="classesUrl" value="${sessionScope.userRole == 'EXPERT' ? pageContext.request.contextPath.concat('/classes') : pageContext.request.contextPath.concat('/teacher/classes')}" />
<!DOCTYPE html>
<html lang="en">
<head>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Details - <c:out value="${studentDetail.fullName != null ? studentDetail.fullName : studentDetail.username}"/> - AMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css?v=sidebar-smooth-20261030">
    <style>
        .class-breadcrumb{display:flex;align-items:center;gap:8px;font-size:13px;color:var(--text-muted);margin-bottom:20px;}
        .class-breadcrumb a{color:var(--color-blue);text-decoration:none;font-weight:500;}
        .class-breadcrumb a:hover{text-decoration:underline;}
        .student-hero{display:flex;align-items:center;gap:18px;background:#fff;border:1px solid var(--border-color);border-radius:var(--radius-lg);padding:24px 28px;margin-bottom:24px;box-shadow:var(--shadow-sm);}
        .student-large-avatar{width:56px;height:56px;border-radius:50%;background:var(--color-blue-light);color:var(--color-blue);display:flex;align-items:center;justify-content:center;font-size:22px;font-weight:800;flex-shrink:0;}
        .info-grid{display:grid;grid-template-columns:1fr 1fr;gap:20px;}
        @media(max-width:700px){.info-grid{grid-template-columns:1fr;}}
        .detail-card{background:#fff;border:1px solid var(--border-color);border-radius:var(--radius-lg);padding:24px;box-shadow:var(--shadow-sm);}
        .detail-card-title{font-size:16px;font-weight:700;color:var(--text-primary);margin:0 0 16px 0;padding-bottom:12px;border-bottom:1px solid var(--border-light);display:flex;align-items:center;gap:8px;}
        .field-group{margin-bottom:16px;}
        .field-label{font-size:12px;font-weight:600;color:var(--text-muted);text-transform:uppercase;letter-spacing:.5px;margin-bottom:4px;}
        .field-value{font-size:15px;color:var(--text-primary);font-weight:500;}
        .group-row{display:flex;align-items:flex-start;gap:12px;padding:10px 14px;border-bottom:1px solid var(--border-light);font-size:13px;}
        .group-row:last-child{border-bottom:none;}
        .group-asg-label{font-size:11px;font-weight:700;text-transform:uppercase;letter-spacing:.5px;color:#0369a1;background:#e0f2fe;padding:2px 8px;border-radius:10px;white-space:nowrap;}
        .group-asg-label.general{background:#f1f5f9;color:#475569;}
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
            <a href="${classesUrl}" class="nav-item active">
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
        <header class="app-topbar">
            <jsp:include page="/WEB-INF/views/common/account-menu.jsp" />
        </header>

        <main class="page-container">
            <!-- Breadcrumb -->
            <div class="class-breadcrumb">
                <a href="${classesUrl}">Classes</a>
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
                <a href="${pageContext.request.contextPath}/teacher/class/detail?id=${classItem.classId}"><c:out value="${classItem.classCode}"/></a>
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
                <a href="${pageContext.request.contextPath}/teacher/class/students?classId=${classItem.classId}">Students</a>
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
                <span>Student Details</span>
            </div>

            <!-- Page Title -->
            <div class="page-header" style="margin-bottom:16px;">
                <div class="page-title-group">
                    <h1>Student Details</h1>
                    <p>Enrollment details and status for class <strong><c:out value="${classItem.classCode} - ${classItem.className}"/></strong></p>
                </div>
                <div>
                    <a href="${pageContext.request.contextPath}/teacher/class/students?classId=${classItem.classId}" class="btn btn-secondary">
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

            <!-- Student Hero Header -->
            <div class="student-hero">
                <div class="student-large-avatar">
                    <c:out value="${not empty studentDetail.fullName ? studentDetail.fullName.substring(0,1).toUpperCase() : studentDetail.username.substring(0,1).toUpperCase()}"/>
                </div>
                <div>
                    <h2 style="margin:0 0 4px 0;font-size:20px;font-weight:700;color:var(--text-primary);"><c:out value="${not empty studentDetail.fullName ? studentDetail.fullName : studentDetail.username}"/></h2>
                    <div style="font-size:13px;color:var(--text-muted);display:flex;align-items:center;gap:12px;">
                        <span>Student ID: <strong style="color:var(--text-secondary);font-family:monospace;"><c:out value="${studentDetail.username}"/></strong></span>
                        <span>&#8226;</span>
                        <span>Email: <c:out value="${studentDetail.email}"/></span>
                    </div>
                </div>
            </div>

            <!-- Details Content Grid -->
            <div class="info-grid">
                <!-- 1. Student Information (Read-only) -->
                <div class="detail-card">
                    <h3 class="detail-card-title">
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="7" r="4"/><path d="M20 21v-2a4 4 0 0 0-4-4H4a4 4 0 0 0-4 4v2"/></svg>
                        Student Information
                    </h3>
                    <div class="field-group">
                        <div class="field-label">Student ID (Username)</div>
                        <div class="field-value" style="font-family:monospace;color:var(--color-blue);font-weight:700;"><c:out value="${studentDetail.username}"/></div>
                    </div>
                    <div class="field-group">
                        <div class="field-label">Full Name</div>
                        <div class="field-value"><c:out value="${not empty studentDetail.fullName ? studentDetail.fullName : '—'}"/></div>
                    </div>
                    <div class="field-group">
                        <div class="field-label">Email</div>
                        <div class="field-value"><c:out value="${studentDetail.email}"/></div>
                    </div>
                    <div class="field-group">
                        <div class="field-label">System Account Status</div>
                        <div class="field-value">
                            <span class="badge badge-${studentDetail.userStatus != null ? studentDetail.userStatus.toLowerCase() : 'active'}">
                                <c:choose>
                                    <c:when test="${studentDetail.userStatus == 'ACTIVE'}">Active</c:when>
                                    <c:when test="${studentDetail.userStatus == 'INACTIVE'}">Inactive</c:when>
                                    <c:when test="${studentDetail.userStatus == 'LOCKED'}">Locked</c:when>
                                    <c:otherwise><c:out value="${studentDetail.userStatus}"/></c:otherwise>
                                </c:choose>
                            </span>
                        </div>
                    </div>
                </div>

                <!-- 2. Enrollment Info & Form -->
                <div class="detail-card">
                    <h3 class="detail-card-title">
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2"/><rect x="8" y="2" width="8" height="4" rx="1" ry="1"/></svg>
                        Class Enrollment Information
                    </h3>

                    <c:choose>
                        <c:when test="${canEditStudent}">
                            <form method="post" action="${pageContext.request.contextPath}/teacher/class/student/detail">
                                <input type="hidden" name="classId" value="${classItem.classId}">
                                <input type="hidden" name="studentId" value="${studentDetail.studentId}">

                                <div class="field-group">
                                    <div class="field-label">Class</div>
                                    <div class="field-value" style="font-weight:600;"><c:out value="${classItem.classCode} - ${classItem.className}"/></div>
                                </div>

                                <div class="form-group" style="margin-top:16px;">
                                    <label class="form-label" for="enrollmentStatus" style="font-weight:600;">Enrollment Status *</label>
                                    <select id="enrollmentStatus" name="status" class="form-control" style="font-size:14px;" required>
                                        <option value="ACTIVE" ${studentDetail.enrollmentStatus == 'ACTIVE' || empty studentDetail.enrollmentStatus ? 'selected' : ''}>
                                            Active — Currently enrolled
                                        </option>
                                        <option value="INACTIVE" ${studentDetail.enrollmentStatus == 'INACTIVE' ? 'selected' : ''}>
                                            Inactive — No longer active
                                        </option>
                                    </select>
                                    <div style="font-size:12px;color:var(--text-muted);margin-top:5px;">
                                        Only 2 statuses: <strong>Active</strong> (enrolled) and <strong>Inactive</strong> (not active).
                                    </div>
                                </div>

                                <div class="form-group" style="margin-top:16px;">
                                    <label class="form-label" for="enrollmentNote" style="font-weight:600;">Note</label>
                                    <textarea id="enrollmentNote" name="note" class="form-control" rows="3"
                                              placeholder="Enter a private note about this student in the class (optional)..."
                                              style="font-size:14px;resize:vertical;"><c:out value="${not empty studentDetail.note ? studentDetail.note : ''}"/></textarea>
                                    <div style="font-size:12px;color:var(--text-muted);margin-top:5px;">
                                        Private note for the teacher — not visible to the student.
                                    </div>
                                </div>

                                <div style="margin-top:24px;display:flex;gap:10px;">
                                    <button type="submit" class="btn btn-primary">
                                        <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><polyline points="20 6 9 17 4 12"/></svg>
                                        Save Changes
                                    </button>
                                    <a href="${pageContext.request.contextPath}/teacher/class/students?classId=${classItem.classId}" class="btn btn-secondary">
                                        Cancel
                                    </a>
                                </div>
                            </form>
                        </c:when>
                        <c:otherwise>
                            <%-- Teacher View-Only Mode --%>
                            <div class="field-group">
                                <div class="field-label">Class</div>
                                <div class="field-value" style="font-weight:600;"><c:out value="${classItem.classCode} - ${classItem.className}"/></div>
                            </div>
                            <div class="field-group" style="margin-top:16px;">
                                <div class="field-label">Enrollment Status</div>
                                <div class="field-value">
                                    <span class="badge badge-${studentDetail.enrollmentStatus != null ? studentDetail.enrollmentStatus.toLowerCase() : 'active'}" style="font-size:13px;padding:4px 10px;">
                                        <c:choose>
                                            <c:when test="${studentDetail.enrollmentStatus == 'ACTIVE'}">Active</c:when>
                                            <c:when test="${studentDetail.enrollmentStatus == 'INACTIVE'}">Inactive</c:when>
                                            <c:otherwise><c:out value="${studentDetail.enrollmentStatus != null ? studentDetail.enrollmentStatus : 'ACTIVE'}"/></c:otherwise>
                                        </c:choose>
                                    </span>
                                </div>
                            </div>
                            <div class="field-group" style="margin-top:16px;">
                                <div class="field-label">Note</div>
                                <div class="field-value" style="color:var(--text-secondary);font-style:${empty studentDetail.note ? 'italic' : 'normal'};">
                                    <c:out value="${not empty studentDetail.note ? studentDetail.note : 'No notes recorded.'}"/>
                                </div>
                            </div>
                            <div style="margin-top:24px;display:flex;gap:10px;">
                                <a href="${pageContext.request.contextPath}/teacher/class/students?classId=${classItem.classId}" class="btn btn-secondary">
                                    Back to Students
                                </a>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

            <!-- Group Memberships Card -->
            <div class="detail-card" style="margin-top:20px;">
                <h3 class="detail-card-title">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
                    Group Memberships
                    <span style="font-size:12px;font-weight:500;color:var(--text-muted);margin-left:4px;">— which group per assignment</span>
                </h3>
                <c:choose>
                    <c:when test="${empty studentGroupsByAssignment}">
                        <div style="padding:16px;text-align:center;color:var(--text-muted);font-size:13px;background:#f8fafc;border-radius:8px;border:1px dashed #e2e8f0;">
                            <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" style="display:block;margin:0 auto 8px;"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/></svg>
                            This student has not been assigned to any group yet.
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div style="border:1px solid var(--border-color);border-radius:8px;overflow:hidden;">
                            <c:forEach var="grpRow" items="${studentGroupsByAssignment}" varStatus="grpSt">
                                <div style="display:flex;align-items:center;gap:14px;padding:11px 16px;border-bottom:${grpSt.last ? 'none' : '1px solid var(--border-light)'};font-size:13px;background:${grpSt.index % 2 == 0 ? '#fff' : '#f8fafc'};">
                                    <!-- Assignment badge -->
                                    <div style="min-width:160px;max-width:220px;">
                                        <c:choose>
                                            <c:when test="${not empty grpRow.assignmentTitle}">
                                                <span style="font-size:11px;font-weight:700;text-transform:uppercase;letter-spacing:.4px;color:#0369a1;background:#e0f2fe;padding:3px 9px;border-radius:10px;display:inline-block;">
                                                    <c:out value="${grpRow.assignmentTitle}"/>
                                                </span>
                                            </c:when>
                                            <c:otherwise>
                                                <span style="font-size:11px;font-weight:700;text-transform:uppercase;letter-spacing:.4px;color:#475569;background:#f1f5f9;padding:3px 9px;border-radius:10px;display:inline-block;">
                                                    General / All
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                    <!-- Arrow -->
                                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#94a3b8" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
                                    <!-- Group name -->
                                    <div style="font-weight:700;color:var(--text-primary);flex:1;">
                                        <c:out value="${grpRow.groupName}"/>
                                    </div>
                                    <!-- Group status badge -->
                                    <span class="badge badge-${not empty grpRow.groupStatus ? fn:toLowerCase(grpRow.groupStatus) : 'active'}" style="font-size:11px;">
                                        <c:out value="${not empty grpRow.groupStatus ? grpRow.groupStatus : 'ACTIVE'}"/>
                                    </span>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

        </main>
    </div>
<script defer src="${pageContext.request.contextPath}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
</body>
</html>
