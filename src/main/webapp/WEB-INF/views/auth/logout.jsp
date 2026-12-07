<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Log Out Confirmation | AMS</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/logout.css">
    </head>
    <body>
        <c:choose>
            <c:when test="${sessionScope.userRole eq 'ADMIN'}">
                <c:set var="returnPath" value="/admin/dashboard" />
            </c:when>
            <c:when test="${sessionScope.userRole eq 'TEACHER'}">
                <c:set var="returnPath" value="/teacher/classes" />
            </c:when>
            <c:when test="${sessionScope.userRole eq 'STUDENT'}">
                <c:set var="returnPath" value="/student" />
            </c:when>
            <c:otherwise>
                <c:set var="returnPath" value="/dashboard" />
            </c:otherwise>
        </c:choose>

        <main class="logout-overlay">
            <section class="logout-card" role="dialog" aria-modal="true" aria-labelledby="logout-title"
                aria-describedby="logout-description">
                <span class="logout-icon" aria-hidden="true">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                        stroke-linejoin="round">
                        <path d="M9 4H6a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h3" />
                        <path d="M13 8l4 4-4 4" />
                        <path d="M9 12h8" />
                    </svg>
                </span>
                <h1 id="logout-title">Log Out Confirmation</h1>
                <p id="logout-description">Are you sure you want to log out of AMS?</p>
                <p class="logout-detail">Any unsaved changes may be lost. You will need to sign in again.</p>

                <div class="logout-actions">
                    <a class="logout-cancel" href="${pageContext.request.contextPath}${returnPath}">Cancel</a>
                    <form method="post" action="${pageContext.request.contextPath}/auth/logout">
                        <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                        <input type="hidden" name="confirmLogout" value="yes">
                        <button class="logout-confirm" type="submit">Log Out</button>
                    </form>
                </div>
            </section>
        </main>
    </body>
</html>
