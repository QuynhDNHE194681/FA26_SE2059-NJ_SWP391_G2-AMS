<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="vi">

<head>
  <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
  <meta charset="UTF-8">
  <title>Create / Edit Assignment - AMS</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css?v=sidebar-smooth-20261030">
  <style>
    .form-hint {
      color: var(--text-muted);
      font-size: 12.5px;
      margin-top: 5px;
    }
  </style>
</head>

<body>
<div class="app-layout">
  <aside class="app-sidebar">
    <div class="sidebar-brand">
      <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
           stroke-linecap="round" stroke-linejoin="round">
        <path d="M22 10v6M2 10l10-5 10 5-10 5z" />
        <path d="M6 12v5c3 3 9 3 12 0v-5" />
      </svg>
      <span>AMS</span>
    </div>
    <nav class="sidebar-nav">
      <a href="${pageContext.request.contextPath}/dashboard" class="nav-item">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
             stroke-linejoin="round">
          <path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z" />
          <polyline points="9 22 9 12 15 12 15 22" />
        </svg>
        <span>Dashboard</span>
      </a>
      <a href="${pageContext.request.contextPath}/teacher/classes" class="nav-item">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
             stroke-linejoin="round">
          <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
          <circle cx="9" cy="7" r="4" />
          <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
          <path d="M16 3.13a4 4 0 0 1 0 7.75" />
        </svg>
        <span>Classes</span>
      </a>
      <a href="${pageContext.request.contextPath}/teacher/assignments" class="nav-item active">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
             stroke-linejoin="round">
          <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
          <polyline points="14 2 14 8 20 8" />
          <line x1="16" y1="13" x2="8" y2="13" />
          <line x1="16" y1="17" x2="8" y2="17" />
          <polyline points="10 9 9 9 8 9" />
        </svg>
        <span>Assignments</span>
      </a>

      <a href="${pageContext.request.contextPath}/curriculum" class="nav-item">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
             stroke-linejoin="round">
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
      <div class="page-header">
        <div class="page-title-group">
          <h1>${assignment.assignmentId != null ? 'Edit Assignment' : 'Create Assignment'}</h1>
          <p>Chọn lớp và đối tượng nhận bài trước khi nhập hướng dẫn, thời gian và trạng thái.</p>
        </div>
      </div>

      <c:if test="${not empty error}">
        <div class="alert-toast alert-error">
          <c:out value="${error}" />
        </div>
      </c:if>

      <div class="content-card" style="padding: 24px;">
        <form method="post" action="${pageContext.request.contextPath}/teacher/assignment/detail"
              id="assignmentForm" data-new-assignment="${assignment.assignmentId == null}">
          <input type="hidden" name="assignmentId" value="${assignment.assignmentId}">

          <div class="form-group">
            <label class="form-label" for="targetClassId">Lớp được giao *</label>
            <select name="targetClassId" id="targetClassId" required class="form-control">
              <option value="">-- Chọn lớp bạn được phân công --</option>
              <c:forEach var="cls" items="${classes}">
                <option value="${cls.classId}" ${selectedClassId==cls.classId ? 'selected' : '' }>
                  <c:out value="${cls.classCode}" /> -
                  <c:out value="${cls.className}" />
                </option>
              </c:forEach>
            </select>
            <div class="form-hint">Chỉ các lớp bạn được phân công giảng dạy mới xuất hiện.</div>
          </div>

          <div class="form-group">
            <label class="form-label" for="templateId">Assignment template *</label>
            <select name="templateId" id="templateId" required class="form-control" ${empty templates and empty
                    selectedTemplateId ? 'disabled' : '' }>
              <option value="">-- Chọn lớp trước để xem template --</option>
              <c:if test="${not empty selectedTemplateId and not selectedTemplateAvailable}">
                <option value="${selectedTemplateId}" selected>
                  Template ${selectedTemplateId} đã chọn (không khả dụng cho lớp này)
                </option>
              </c:if>
              <c:forEach var="template" items="${templates}">
                <option value="${template.templateId}" ${selectedTemplateId==template.templateId ? 'selected' : ''
                        }>
                  <c:out value="${template.templateName}" />
                </option>
              </c:forEach>
            </select>
            <c:if test="${not empty selectedClassId and empty templates}">
              <div class="form-hint">Lớp này chưa có template ACTIVE thuộc môn học được phân công.</div>
            </c:if>
          </div>

          <div class="form-group">
            <label class="form-label" for="title">Assignment title *</label>
            <input type="text" id="title" name="title" value="<c:out value='${assignment.title}'/>" required
                   maxlength="200" class="form-control">
            <div class="form-hint">Đặt tên ngắn gọn để sinh viên nhận biết bài tập.</div>
          </div>

          <div class="form-group">
            <label class="form-label" for="description">Description / instructions</label>
            <textarea id="description" name="description" rows="4" maxlength="1000"
                      class="form-control"><c:out value='${assignment.description}'/></textarea>
            <div class="form-hint">Mô tả yêu cầu, sản phẩm cần nộp và lưu ý cho sinh viên.</div>
          </div>

          <div style="display:flex; gap:16px;" class="form-group">
            <div style="flex:1;">
              <label class="form-label" for="startDate">Thời điểm bắt đầu *</label>
              <input type="datetime-local" id="startDate" name="startDate" value="${startDateValue}" required
                     class="form-control">
            </div>
            <div style="flex:1;">
              <label class="form-label" for="dueDate">Hạn nộp *</label>
              <input type="datetime-local" id="dueDate" name="dueDate" value="${dueDateValue}" required
                     class="form-control">
            </div>
          </div>

          <div class="form-group" style="margin-bottom: 24px;">
            <label class="form-label" for="scopeType">Đối tượng nhận bài *</label>
            <select name="scopeType" id="scopeType" required class="form-control">
              <option value="INDIVIDUAL" ${empty scopeTypeValue or scopeTypeValue=='INDIVIDUAL' ? 'selected' : ''
                      }>Tất cả sinh viên trong lớp — mỗi người nộp riêng (Cá nhân)</option>
              <option value="GROUP" ${scopeTypeValue=='GROUP' ? 'selected' : '' }>Bài tập theo nhóm — các nhóm
                trong lớp làm và nộp chung</option>
            </select>
            <div class="form-hint">Lựa chọn này quyết định sinh viên nhìn thấy bài và cách ghi nhận bài nộp.</div>
          </div>

          <div class="form-group" id="groupSelectWrap">
            <label class="form-label" for="targetGroupId">Chỉ định nhóm cụ thể (Tùy chọn)</label>
            <select name="targetGroupId" id="targetGroupId" class="form-control">
              <option value="">-- Áp dụng cho các nhóm của bài tập (phân chia nhóm tại Quản lý nhóm) --</option>
              <c:forEach var="group" items="${groups}">
                <option value="${group.groupId}" ${targetGroupIdValue==group.groupId ? 'selected' : '' }>
                  <c:out value="${group.groupName}" /> (${group.memberCount} thành viên)
                </option>
              </c:forEach>
            </select>
            <div class="form-hint">Để trống nếu bạn muốn tạo bài tập nhóm cho cả lớp rồi vào mục <strong>Quản lý
              nhóm</strong> để phân chia sinh viên vào các nhóm.</div>
          </div>

          <div style="display:flex; justify-content:flex-end; gap:12px;">
            <a href="${pageContext.request.contextPath}/teacher/assignments" class="btn btn-secondary">Cancel</a>
            <c:if test="${assignment.status ne 'CLOSED' and assignment.status ne 'COMPLETED'}">
              <button type="submit" name="status" value="DRAFT" class="btn btn-secondary">Save Draft</button>
              <button type="submit" name="status" value="PUBLISHED" class="btn btn-primary">Publish
                Assignment</button>
            </c:if>
          </div>
        </form>
        <c:if test="${assignment.status eq 'PUBLISHED' or assignment.status eq 'ACTIVE'}">
          <form method="post" action="${pageContext.request.contextPath}/teacher/assignment/close"
                onsubmit="return confirm('Đóng bài tập và các scope liên quan?');"
                style="display:flex; justify-content:flex-end; margin-top:12px;">
            <input type="hidden" name="id" value="${assignment.assignmentId}">
            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
            <button type="submit" class="btn btn-secondary">Close Assignment</button>
          </form>
        </c:if>
      </div>
    </main>
  </div>
</div>
<script>
  (function () {
    const form = document.getElementById('assignmentForm');
    const startDate = document.getElementById('startDate');
    const dueDate = document.getElementById('dueDate');
    const classSelect = document.getElementById('targetClassId');
    const scopeSelect = document.getElementById('scopeType');
    const groupSelect = document.getElementById('targetGroupId');
    const groupWrap = document.getElementById('groupSelectWrap');
    const isNewAssignment = form.dataset.newAssignment === 'true';

    classSelect.addEventListener('change', function () {
      const url = new URL(window.location.href);
      if (classSelect.value) url.searchParams.set('classId', classSelect.value);
      else url.searchParams.delete('classId');
      url.searchParams.set('title', form.elements.title.value);
      url.searchParams.set('description', form.elements.description.value);
      url.searchParams.set('startDate', startDate.value);
      url.searchParams.set('dueDate', dueDate.value);
      url.searchParams.set('scopeType', scopeSelect.value);
      url.searchParams.set('templateId', form.elements.templateId.value);
      window.location.assign(url.toString());
    });

    function updateGroupRequirement() {
      const isGroup = scopeSelect.value === 'GROUP';
      groupSelect.required = false;
      groupWrap.hidden = !isGroup;
    }

    function localDateTimeNow() {
      const now = new Date();
      return new Date(now.getTime() - now.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
    }

    function updateDueDateMinimum(adjustValue) {
      const minimum = isNewAssignment ? localDateTimeNow() : '';
      startDate.min = minimum;
      // HTML min is inclusive; backend checks strictly later than start.
      // Do not auto-correct bad values: show the user what needs fixing.
      dueDate.min = startDate.value && startDate.value > minimum ? startDate.value : minimum;
      if (dueDate.value && startDate.value && dueDate.value <= startDate.value) {
        dueDate.setCustomValidity('Hạn nộp phải sau thời điểm bắt đầu.');
      } else {
        dueDate.setCustomValidity('');
      }
    }

    updateDueDateMinimum(false);
    updateGroupRequirement();
    scopeSelect.addEventListener('change', updateGroupRequirement);
    startDate.addEventListener('input', function () { updateDueDateMinimum(true); });
    startDate.addEventListener('change', function () { updateDueDateMinimum(true); });
    dueDate.addEventListener('input', function () { updateDueDateMinimum(false); });
    form.addEventListener('submit', function (event) {
      updateDueDateMinimum(false);
      if (!form.reportValidity()) event.preventDefault();
    });
  })();
</script>
<script defer
        src="${pageContext.request.contextPath}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
</body>

</html>
