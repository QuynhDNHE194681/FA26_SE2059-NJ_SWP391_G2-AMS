<%@ page contentType="text/html;charset=UTF-8" %>
<%-- Sidebar Expert dùng cùng bố cục, biểu tượng AMS và kiểu menu với các vai trò khác. --%>
<svg class="expert-sprite" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
    <symbol id="ex-cap" viewBox="0 0 24 24">
        <path d="m2 9 10-5 10 5-10 5-10-5Z" />
        <path d="M6 11v6c4 3 8 3 12 0v-6M22 9v7" />
    </symbol>
    <symbol id="ex-home" viewBox="0 0 24 24">
        <rect x="3" y="3" width="7" height="7" rx="1.5" />
        <rect x="14" y="3" width="7" height="7" rx="1.5" />
        <rect x="3" y="14" width="7" height="7" rx="1.5" />
        <rect x="14" y="14" width="7" height="7" rx="1.5" />
    </symbol>
    <symbol id="ex-file" viewBox="0 0 24 24">
        <path d="M14 3H5v18h14V8l-5-5ZM14 3v6h5M8 13h8M8 17h6" />
    </symbol>
    <symbol id="ex-book" viewBox="0 0 24 24">
        <path d="M12 5C9 3 5 3 2 4v15c3-1 7-1 10 1 3-2 7-2 10-1V4c-3-1-7-1-10 1ZM12 5v15" />
    </symbol>
    <symbol id="ex-users" viewBox="0 0 24 24">
        <circle cx="9" cy="8" r="3" />
        <path d="M3 21v-3a6 6 0 0 1 12 0v3M16 5a3 3 0 0 1 0 6M18 15a5 5 0 0 1 3 4v2" />
    </symbol>
    <symbol id="ex-clock" viewBox="0 0 24 24">
        <circle cx="12" cy="12" r="9" />
        <path d="M12 7v5l3 2" />
    </symbol>
    <symbol id="ex-arrow" viewBox="0 0 24 24">
        <path d="M5 12h14m-6-6 6 6-6 6" />
    </symbol>
    <symbol id="ex-edit" viewBox="0 0 24 24">
        <path d="m15 4 5 5M4 20l4-1L20 7a3 3 0 0 0-4-4L4 15v5Z" />
    </symbol>
    <symbol id="ex-logout" viewBox="0 0 24 24">
        <path d="M9 4H4v16h5M9 12h12m-4-4 4 4-4 4" />
    </symbol>
</svg>
<aside class="app-sidebar" aria-label="Expert navigation">
    <div class="sidebar-brand">
        <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"
            stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M22 10v6M2 10l10-5 10 5-10 5z" />
            <path d="M6 12v5c3 3 9 3 12 0v-5" />
        </svg>
        <span>AMS</span>
    </div>
    <nav class="sidebar-nav">
        <%@ include file="expert-workspace-links.jspf" %>
        <%-- Giữ các lối vào quản lý lớp học và chương trình học của Expert. --%>
        <a href="${pageContext.request.contextPath}/classes" class="nav-item">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
                stroke-linejoin="round" aria-hidden="true">
                <path d="M22 10v6M2 10l10-5 10 5-10 5z" />
                <path d="M6 12v5c3 3 9 3 12 0v-5" />
            </svg>
            <span>Class Management</span>
        </a>
        <a href="${pageContext.request.contextPath}/curriculum" class="nav-item">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
                stroke-linejoin="round" aria-hidden="true">
                <rect x="3" y="4" width="18" height="18" rx="2" ry="2" />
                <line x1="16" y1="2" x2="16" y2="6" />
                <line x1="8" y1="2" x2="8" y2="6" />
                <line x1="3" y1="10" x2="21" y2="10" />
            </svg>
            <span>Curriculum</span>
        </a>
    </nav>
</aside>
