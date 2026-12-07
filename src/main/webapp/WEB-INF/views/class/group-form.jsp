<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
        <c:set var="ctx" value="${pageContext.request.contextPath}" />
        <c:set var="classesUrl"
            value="${sessionScope.userRole == 'EXPERT' ? pageContext.request.contextPath.concat('/classes') : pageContext.request.contextPath.concat('/teacher/classes')}" />
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <link rel="icon" type="image/svg+xml" href="${ctx}/static/images/favicon.svg">
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>
                <c:choose>
                    <c:when test="${isEdit}">Edit Group:
                        <c:out value="${group.groupName}" /> - AMS
                    </c:when>
                    <c:otherwise>Create New Group - AMS</c:otherwise>
                </c:choose>
            </title>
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

                .group-form-grid {
                    display: grid;
                    grid-template-columns: 380px 1fr;
                    gap: 24px;
                    max-width: 1200px;
                    margin: 0 auto 36px auto;
                }

                @media (max-width: 950px) {
                    .group-form-grid {
                        grid-template-columns: 1fr;
                    }
                }

                .form-card {
                    background: #fff;
                    border: 1px solid var(--border-color);
                    border-radius: var(--radius-lg);
                    padding: 24px;
                    box-shadow: var(--shadow-sm);
                    height: fit-content;
                }

                .form-card-title {
                    font-size: 16px;
                    font-weight: 700;
                    color: var(--text-primary);
                    margin: 0 0 16px 0;
                    padding-bottom: 12px;
                    border-bottom: 1px solid var(--border-light);
                    display: flex;
                    align-items: center;
                    justify-content: space-between;
                }

                .form-group {
                    margin-bottom: 16px;
                }

                .form-group label {
                    display: block;
                    font-size: 13px;
                    font-weight: 600;
                    color: #334155;
                    margin-bottom: 6px;
                }

                .form-control-input,
                .form-control-select,
                .form-control-textarea {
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

                .form-control-input:focus,
                .form-control-select:focus,
                .form-control-textarea:focus {
                    outline: none;
                    border-color: #2563eb;
                    box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
                }

                .form-control-textarea {
                    min-height: 110px;
                    line-height: 1.6;
                    resize: vertical;
                }

                .students-card {
                    background: #fff;
                    border: 1px solid var(--border-color);
                    border-radius: var(--radius-lg);
                    padding: 24px;
                    box-shadow: var(--shadow-sm);
                    display: flex;
                    flex-direction: column;
                }

                .students-toolbar {
                    display: flex;
                    align-items: center;
                    justify-content: space-between;
                    gap: 12px;
                    margin-bottom: 16px;
                    flex-wrap: wrap;
                }

                .search-box-input {
                    flex: 1;
                    min-width: 220px;
                    padding: 8px 12px;
                    border: 1px solid #cbd5e1;
                    border-radius: 6px;
                    font-size: 13.5px;
                }

                .students-table-wrap {
                    max-height: 480px;
                    overflow-y: auto;
                    border: 1px solid var(--border-color);
                    border-radius: 8px;
                }

                .students-table {
                    width: 100%;
                    border-collapse: collapse;
                    font-size: 13px;
                }

                .students-table th {
                    position: sticky;
                    top: 0;
                    background: #f8fafc;
                    padding: 10px 12px;
                    text-align: left;
                    font-weight: 600;
                    color: #475569;
                    border-bottom: 1px solid #e2e8f0;
                    z-index: 2;
                }

                .students-table td {
                    padding: 10px 12px;
                    border-bottom: 1px solid #f1f5f9;
                    color: #334155;
                    vertical-align: middle;
                }

                .students-table tr:hover td {
                    background: #f8fafc;
                }

                .student-item-active td {
                    background: #eff6ff !important;
                }

                .status-pill {
                    font-size: 11px;
                    font-weight: 600;
                    padding: 2px 8px;
                    border-radius: 12px;
                    display: inline-block;
                }

                .pill-unassigned {
                    background: #ecfdf5;
                    color: #047857;
                }

                .pill-assigned {
                    background: #fef3c7;
                    color: #92400e;
                }

                .pill-current {
                    background: #dbeafe;
                    color: #1e40af;
                }

                .selected-counter {
                    font-size: 13px;
                    font-weight: 600;
                    color: #2563eb;
                    background: #eff6ff;
                    padding: 4px 10px;
                    border-radius: 16px;
                }
            </style>
        </head>

        <body>
            <div class="app-layout">
                <!-- Sidebar -->
                <aside class="app-sidebar">
                    <div class="sidebar-brand">
                        <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                            stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M22 10v6M2 10l10-5 10 5-10 5z" />
                            <path d="M6 12v5c3 3 9 3 12 0v-5" />
                        </svg>
                        <span>AMS</span>
                    </div>
                    <nav class="sidebar-nav">
                        <a href="${ctx}/dashboard" class="nav-item">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
                                stroke-linecap="round" stroke-linejoin="round">
                                <path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z" />
                                <polyline points="9 22 9 12 15 12 15 22" />
                            </svg>
                            <span>Dashboard</span>
                        </a>
                        <a href="${classesUrl}" class="nav-item active">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
                                stroke-linecap="round" stroke-linejoin="round">
                                <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
                                <circle cx="9" cy="7" r="4" />
                                <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
                                <path d="M16 3.13a4 4 0 0 1 0 7.75" />
                            </svg>
                            <span>Classes</span>
                        </a>
                        <a href="${ctx}/teacher/assignments" class="nav-item">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
                                stroke-linecap="round" stroke-linejoin="round">
                                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
                                <polyline points="14 2 14 8 20 8" />
                                <line x1="16" y1="13" x2="8" y2="13" />
                                <line x1="16" y1="17" x2="8" y2="17" />
                                <polyline points="10 9 9 9 8 9" />
                            </svg>
                            <span>Assignments</span>
                        </a>
                        <a href="${ctx}/curriculum" class="nav-item">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
                                stroke-linecap="round" stroke-linejoin="round">
                                <rect x="3" y="4" width="18" height="18" rx="2" ry="2" />
                                <line x1="16" y1="2" x2="16" y2="6" />
                                <line x1="8" y1="2" x2="8" y2="6" />
                                <line x1="3" y1="10" x2="21" y2="10" />
                            </svg>
                            <span>Curriculum</span>
                        </a>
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
                            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                stroke-width="2">
                                <polyline points="9 18 15 12 9 6" />
                            </svg>
                            <a href="${ctx}/teacher/class/detail?id=${classItem.classId}">
                                <c:out value="${classItem.classCode}" />
                            </a>
                            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                stroke-width="2">
                                <polyline points="9 18 15 12 9 6" />
                            </svg>
                            <a href="${ctx}/groups?classId=${classId}">Groups</a>
                            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                stroke-width="2">
                                <polyline points="9 18 15 12 9 6" />
                            </svg>
                            <span>
                                <c:choose>
                                    <c:when test="${isEdit}">Edit Group</c:when>
                                    <c:otherwise>Create Group</c:otherwise>
                                </c:choose>
                            </span>
                        </div>

                        <!-- Page Header -->
                        <div class="page-header" style="margin-bottom:24px;">
                            <div class="page-title-group">
                                <h1>
                                    <c:choose>
                                        <c:when test="${isEdit}">Edit Group:
                                            <c:out value="${group.groupName}" />
                                        </c:when>
                                        <c:otherwise>Create New Group</c:otherwise>
                                    </c:choose>
                                </h1>
                                <p>Class: <strong>
                                        <c:out value="${classItem.classCode} - ${classItem.className}" />
                                    </strong></p>
                            </div>
                            <div>
                                <a href="${ctx}/groups?classId=${classId}" class="btn btn-secondary">
                                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                        stroke-width="2">
                                        <polyline points="15 18 9 12 15 6" />
                                    </svg>
                                    Back to Groups
                                </a>
                            </div>
                        </div>

                        <!-- Flash Notifications -->
                        <c:if test="${not empty flashSuccess}">
                            <div class="alert-toast alert-success" style="margin-bottom:20px;"><span>&#10003;
                                    <c:out value="${flashSuccess}" />
                                </span></div>
                        </c:if>
                        <c:if test="${not empty flashError}">
                            <div class="alert-toast alert-error" style="margin-bottom:20px;"><span>&#10005;
                                    <c:out value="${flashError}" />
                                </span></div>
                        </c:if>

                        <form method="post" action="${ctx}/groups" id="groupMainForm">
                            <input type="hidden" name="classId" value="${classId}">
                            <input type="hidden" name="action" value="${isEdit ? 'edit' : 'create'}">
                            <c:if test="${isEdit}">
                                <input type="hidden" name="groupId" value="${group.groupId}">
                            </c:if>

                            <div class="group-form-grid">
                                <!-- Left Column: Group Details -->
                                <div class="form-card">
                                    <div class="form-card-title">
                                        <span>Group Profile</span>
                                    </div>

                                    <c:if test="${empty assignments && !isEdit}">
                                        <div
                                            style="background:#fffbeb; border:1px solid #fef3c7; border-left:4px solid #f59e0b; padding:14px; border-radius:6px; margin-bottom:16px;">
                                            <div
                                                style="font-weight:600; color:#92400e; margin-bottom:4px; font-size:13.5px;">
                                                ⚠️ No Active Group Assignment Available</div>
                                            <div
                                                style="font-size:12.5px; color:#b45309; line-height:1.5; margin-bottom:10px;">
                                                No active (unexpired) group assignment exists in this class. Expired assignments cannot be used to form groups. Please create an active group assignment before forming teams.
                                            </div>
                                            <a href="${pageContext.request.contextPath}/teacher/assignment/detail?targetClassId=${classId}&scopeType=GROUP"
                                                class="btn btn-primary btn-sm"
                                                style="font-size:12px; padding:4px 10px; display:inline-flex; align-items:center; gap:4px; text-decoration:none;">
                                                Create Group Assignment
                                            </a>
                                        </div>
                                    </c:if>

                                    <div class="form-group">
                                        <label for="groupName">Group Name *</label>
                                        <input type="text" id="groupName" name="groupName" class="form-control-input"
                                            placeholder="e.g. Group 1 - FinTech" value="<c:out value="
                                            ${group.groupName}" />" required autofocus>
                                    </div>

                        <div class="form-group">
                            <label for="assignmentId">Assignment Scope *</label>
                            <select id="assignmentId" name="assignmentId" class="form-control-select" required onchange="syncAssignmentSelection()" ${empty assignments && !isEdit ? 'disabled' : ''}>
                                <option value="">-- Select Group Assignment * --</option>
                                <c:forEach var="asg" items="${assignments}">
                                    <option value="${asg.assignmentId}"
                                        ${selectedAssignmentId==asg.assignmentId ? 'selected' : '' }>
                                        <c:out value="${asg.title}" />
                                    </option>
                                </c:forEach>
                            </select>
                            <span
                                    style="font-size:12px; color:#64748b; margin-top:4px; display:block;">
                                            Each assignment has its own groups. Groups can only be modified before work begins.
                                        </span>
                                    </div>


                                    <div class="form-group">
                                        <label for="description">Project Description / Topic</label>
                                        <textarea id="description" name="description" class="form-control-textarea"
                                            rows="4"
                                            placeholder="Topic overview, repository link, team goals..."><c:out value="${group.description}"/></textarea>
                                    </div>

                                    <div
                                        style="display:flex; justify-content:flex-end; gap:10px; margin-top:24px; padding-top:16px; border-top:1px solid var(--border-light);">
                                        <a href="${ctx}/groups?classId=${classId}" class="btn btn-secondary">Cancel</a>
                                        <button type="submit" class="btn btn-primary" style="padding:10px 22px;"
                                            ${group.status=='COMPLETED' || hasStartedWork || (empty assignments &&
                                            !isEdit) ? 'disabled title="Group assignment required"' : '' }>
                                            <c:choose>
                                                <c:when test="${isEdit}">Save Changes</c:when>
                                                <c:otherwise>Create Group</c:otherwise>
                                            </c:choose>
                                        </button>
                                    </div>
                                </div>

                                <!-- Right Column: Student Allocation -->
                                <div class="students-card">
                                    <div class="form-card-title">
                                        <span>Assign Students to Group</span>
                                        <span class="selected-counter" id="memberCounter">0 selected</span>
                                    </div>

                                    <c:if test="${group.status == 'COMPLETED'}">
                                        <div
                                            style="background:#f1f5f9;border:1px solid #cbd5e1;border-left:4px solid #64748b;padding:10px 14px;border-radius:6px;margin-bottom:14px;font-size:13px;color:#334155;line-height:1.5;">
                                            <strong>ℹ️ Group Completed:</strong> This group is marked as COMPLETED and
                                            cannot be edited.
                                        </div>
                                    </c:if>
                                    <c:if test="${hasStartedWork}">
                                        <div
                                            style="background:#fffbeb;border:1px solid #fef3c7;border-left:4px solid #f59e0b;padding:10px 14px;border-radius:6px;margin-bottom:14px;font-size:13px;color:#92400e;line-height:1.5;">
                                            <strong>⚠️ Group Locked:</strong> This group cannot be modified because the
                                            linked assignment has started or is completed.
                                        </div>
                                    </c:if>

                        <div class="students-toolbar">
                            <input type="text" id="studentSearch" class="search-box-input"
                                   placeholder="Search by name, student ID, or email..."
                                   onkeyup="filterStudents()">
                            <div style="display:flex; gap:8px;">
                                <button type="button" class="btn btn-secondary btn-sm"
                                        onclick="selectAllVisible(true)">Select Visible</button>
                                <button type="button" class="btn btn-secondary btn-sm"
                                        onclick="selectAllVisible(false)">Clear Visible</button>
                            </div>
                            <div style="display:flex; align-items:center; justify-content:space-between; gap:8px; flex-wrap:wrap; background:#f8fafc; padding:8px 12px; border:1px solid #e2e8f0; border-radius:8px; width:100%; margin-top:6px;">
                                <div style="display:flex; align-items:center; gap:8px; flex-wrap:wrap;">
                                    <span style="font-size:12.5px; font-weight:600; color:#334155; display:inline-flex; align-items:center; gap:4px;">
                                        Random Pick:
                                    </span>
                                    <label style="font-size:12.5px; color:#475569; display:inline-flex; align-items:center; gap:4px; margin:0;">
                                        Count:
                                        <input type="number" id="randomCountInput" min="1" max="${empty students ? 1 : students.size()}" value="3" style="width:60px; padding:3px 6px; border:1px solid #cbd5e1; border-radius:6px; font-size:13px; font-weight:600; text-align:center;">
                                    </label>
                                    <button type="button" class="btn btn-secondary btn-sm" onclick="randomSelectStudents()" style="display:inline-flex; align-items:center; gap:4px; font-weight:600; color:#4338ca; background:#eef2ff; border-color:#c7d2fe;">
                                        Pick Now
                                    </button>
                                </div>
                                <c:if test="${!isEdit}">
                                    <div>
                                        <button type="button" class="btn btn-secondary btn-sm" onclick="openAutoGroupModal(document.getElementById('assignmentId').value)" style="display:inline-flex; align-items:center; gap:4px; font-weight:600; color:#1d4ed8; background:#eff6ff; border-color:#bfdbfe;">
                                            Auto-Generate Groups
                                        </button>
                                    </div>
                                </c:if>
                            </div>
                        </div>

                        <div class="students-table-wrap">
                            <table class="students-table" id="studentsTable">
                                <thead>
                                <tr>
                                    <th style="width:40px; text-align:center;">
                                        <input type="checkbox" id="checkAllBox"
                                               onchange="toggleAllCheckboxes(this)">
                                    </th>
                                    <th>Student ID / Name</th>
                                    <th>Email</th>
                                    <th style="width:170px;">Assignment Status</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="stu" items="${students}">
                                    <%-- isMember: check by studentId (user_id) --%>
                                    <c:set var="isMember"
                                           value="${isEdit && memberStudentIds != null && memberStudentIds.contains(stu.studentId)}" />
                                    <tr
                                            class="student-row ${isMember ? 'student-item-active' : ''}"
                                            data-student-id="${stu.studentId}"
                                            data-is-member="${isMember}">
                                        <td style="text-align:center;">
                                                <%-- Submit studentId (user_id) — matches group_students.user_id --%>
                                            <c:choose>
                                                <c:when test="${hasStartedWork && isMember}">
                                                    <input type="checkbox" checked disabled class="stu-checkbox" title="Member has started work — cannot be removed">
                                                    <input type="hidden" name="studentIds" value="${stu.studentId}">
                                                </c:when>
                                                <c:otherwise>
                                                    <input type="checkbox" name="studentIds"
                                                           value="${stu.studentId}"
                                                           class="stu-checkbox" ${isMember ? 'checked' : ''}
                                                           onchange="onStudentCheckedChange(this)">
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <div style="font-weight:600; color:#1e293b;">
                                                <c:out
                                                        value="${stu.fullName != null ? stu.fullName : stu.username}" />
                                            </div>
                                            <div style="font-size:12px; color:#64748b;">
                                                <c:out value="${stu.username}" />
                                            </div>
                                        </td>
                                        <td style="color:#475569;">
                                            <c:out value="${stu.email}" />
                                        </td>
                                        <td class="status-cell">
                                            <c:choose>
                                                <c:when test="${isMember}">
                                                    <span class="status-pill pill-current">In this group</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="status-pill pill-unassigned">Available</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty students}">
                                    <tr>
                                        <td colspan="4"
                                            style="text-align:center; padding:32px; color:#94a3b8;">
                                            No students enrolled in this class yet.
                                        </td>
                                    </tr>
                                </c:if>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </form>
        </div>

<jsp:include page="/WEB-INF/views/class/auto-generate-modal.jsp" />

<script>
    const asgStudentGroupMap = {
        <c:forEach var="asgEntry" items="${asgStudentGroupMap}">
        "${asgEntry.key}": {
            <c:forEach var="stuEntry" items="${asgEntry.value}">
            "${stuEntry.key}": "<c:out value="${stuEntry.value}"/>",
            </c:forEach>
        },
        </c:forEach>
    };

    const asgScheduleMap = {
        <c:forEach var="asg" items="${assignments}">
        "${asg.assignmentId}": {
            startDate: "${asg.startDate}",
            dueDate: "${asg.dueDate}",
            status: "<c:out value="${asg.status}"/>"
        },
        </c:forEach>
    };

    const isEdit = ${isEdit ? 'true' : 'false'};
    const currentGroupName = "<c:out value="${group.groupName}"/>";
    const hasStartedWork = ${hasStartedWork ? 'true' : 'false'};

    function escapeHtml(text) {
        if (!text) return '';
        return text.replace(/&/g, "&amp;")
                   .replace(/</g, "&lt;")
                   .replace(/>/g, "&gt;")
                   .replace(/"/g, "&quot;")
                   .replace(/'/g, "&#039;");
    }

    function syncAssignmentSelection() {
        var asgSelect = document.getElementById('assignmentId');
        var selectedAsgId = asgSelect ? asgSelect.value : '';
        var studentRows = document.querySelectorAll('.student-row');
        var currentGroupInAsg = asgStudentGroupMap[selectedAsgId] || {};

        studentRows.forEach(function(row) {
            var stuId = row.getAttribute('data-student-id');
            var isInitialMember = row.getAttribute('data-is-member') === 'true';
            var cb = row.querySelector('.stu-checkbox');
            var statusCell = row.querySelector('.status-cell');
            if (!cb || !statusCell) return;

            if (!selectedAsgId) {
                if (!isInitialMember) {
                    cb.disabled = true;
                    cb.checked = false;
                    row.classList.remove('student-item-active');
                }
                cb.title = "Please select an assignment scope first";
                statusCell.innerHTML = '<span class="status-pill" style="background:#f1f5f9;color:#64748b;">No Assignment</span>';
                row.style.opacity = '0.65';
                return;
            }

            var assignedGroupName = currentGroupInAsg[stuId];

            if (assignedGroupName) {
                if (isEdit && isInitialMember && assignedGroupName === currentGroupName) {
                    cb.disabled = hasStartedWork;
                    cb.title = hasStartedWork ? "Locked: Assignment work has started" : "";
                    statusCell.innerHTML = '<span class="status-pill pill-current">In this group</span>';
                    row.style.opacity = '1';
                } else {
                    cb.disabled = true;
                    cb.checked = false;
                    cb.title = "Already in group " + assignedGroupName + " for this assignment";
                    statusCell.innerHTML = '<span class="status-pill pill-assigned" title="Already in group for this assignment">In ' + escapeHtml(assignedGroupName) + '</span>';
                    row.classList.remove('student-item-active');
                    row.style.opacity = '0.6';
                }
            } else {
                cb.disabled = false;
                cb.title = "";
                statusCell.innerHTML = '<span class="status-pill pill-unassigned">Available</span>';
                row.style.opacity = '1';
            }
        });

        updateCounter();


    }

    function updateCounter() {
        var checked = document.querySelectorAll('.stu-checkbox:checked').length;
        document.getElementById('memberCounter').innerText = checked + ' selected';
    }

                function onStudentCheckedChange(cb) {
                    var tr = cb.closest('tr');
                    if (cb.checked) {
                        tr.classList.add('student-item-active');
                    } else {
                        tr.classList.remove('student-item-active');
                    }
                    updateCounter();
                }

                function toggleAllCheckboxes(master) {
                    var visibleRows = document.querySelectorAll('.student-row');
                    visibleRows.forEach(function (row) {
                        if (row.style.display !== 'none') {
                            var cb = row.querySelector('.stu-checkbox');
                            if (cb && !cb.disabled) {
                                cb.checked = master.checked;
                                onStudentCheckedChange(cb);
                            }
                        }
                    });
                    updateCounter();
                }

                function selectAllVisible(select) {
                    var visibleRows = document.querySelectorAll('.student-row');
                    visibleRows.forEach(function (row) {
                        if (row.style.display !== 'none') {
                            var cb = row.querySelector('.stu-checkbox');
                            if (cb && !cb.disabled) {
                                cb.checked = select;
                                onStudentCheckedChange(cb);
                            }
                        }
                    });
                    updateCounter();
                }

                function filterStudents() {
                    var query = document.getElementById('studentSearch').value.toLowerCase();
                    var rows = document.querySelectorAll('.student-row');
                    rows.forEach(function (row) {
                        var text = row.innerText.toLowerCase();
                        if (text.indexOf(query) !== -1) {
                            row.style.display = '';
                        } else {
                            row.style.display = 'none';
                        }
                    });
                }

    function randomSelectStudents() {
        var asgSelect = document.getElementById('assignmentId');
        if (!asgSelect || !asgSelect.value) {
            alert('Please select an assignment scope first.');
            return;
        }

        var countInput = document.getElementById('randomCountInput');
        var count = parseInt(countInput ? countInput.value : '0', 10);
        if (isNaN(count) || count < 1) {
            alert('Please enter a valid count (> 0).');
            return;
        }

        var rows = Array.from(document.querySelectorAll('.student-row'));

        // Filter available students (checkbox is NOT disabled)
        var candidates = rows.filter(function (row) {
            var cb = row.querySelector('.stu-checkbox');
            return cb && !cb.disabled;
        });

        if (candidates.length === 0) {
            alert('No eligible students available for random selection.');
            return;
        }

        if (count > candidates.length) {
            alert('Requested count (' + count + ') exceeds available students (' + candidates.length + '). Selecting all.');
            count = candidates.length;
        }

                    // Deselect unlocked checkboxes before new random pick
                    rows.forEach(function (row) {
                        var cb = row.querySelector('.stu-checkbox');
                        if (cb && !cb.disabled && cb.checked) {
                            cb.checked = false;
                            onStudentCheckedChange(cb);
                        }
                    });

                    // Fisher-Yates shuffle algorithm
                    for (var i = candidates.length - 1; i > 0; i--) {
                        var j = Math.floor(Math.random() * (i + 1));
                        var tmp = candidates[i];
                        candidates[i] = candidates[j];
                        candidates[j] = tmp;
                    }

                    // Select exactly 'count' students
                    for (var k = 0; k < count; k++) {
                        var cb = candidates[k].querySelector('.stu-checkbox');
                        if (cb && !cb.disabled) {
                            cb.checked = true;
                            onStudentCheckedChange(cb);
                        }
                    }

                    updateCounter();
                }

    document.addEventListener('DOMContentLoaded', function () {
        syncAssignmentSelection();
        updateCounter();
    });
</script>
<script defer src="${ctx}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
</body>

        </html>