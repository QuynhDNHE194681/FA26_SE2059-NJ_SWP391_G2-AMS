<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
    <title>Error - AMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
    <style>
        .error-container {
            display: flex;
            align-items: center;
            justify-content: center;
            min-height: 80vh;
            padding: 24px;
        }
        .error-card {
            background: #fff;
            border-radius: var(--radius-lg, 12px);
            padding: 40px;
            max-width: 520px;
            width: 100%;
            text-align: center;
            box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.05), 0 8px 10px -6px rgba(0, 0, 0, 0.01);
            border: 1px solid var(--border-color, #e2e8f0);
        }
        .error-icon {
            width: 64px;
            height: 64px;
            border-radius: 50%;
            background: #fee2e2;
            color: #dc2626;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            margin-bottom: 20px;
        }
        .error-title {
            font-size: 20px;
            font-weight: 700;
            color: var(--text-primary, #1e293b);
            margin: 0 0 10px 0;
        }
        .error-desc {
            font-size: 14px;
            color: var(--text-muted, #64748b);
            margin-bottom: 24px;
            line-height: 1.6;
            word-break: break-word;
        }
    </style>
</head>
<body>
<div class="error-container">
    <div class="error-card">
        <div class="error-icon">
            <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="10"/>
                <line x1="12" y1="8" x2="12" y2="12"/>
                <line x1="12" y1="16" x2="12.01" y2="16"/>
            </svg>
        </div>
        <h1 class="error-title">Something went wrong</h1>
        <p class="error-desc">
            <c:choose>
                <c:when test="${not empty error}">
                    <c:out value="${error}"/>
                </c:when>
                <c:when test="${not empty pageContext.exception}">
                    <c:out value="${pageContext.exception.message}"/>
                </c:when>
                <c:otherwise>
                    An unexpected error occurred while processing your request. Please try again later.
                </c:otherwise>
            </c:choose>
        </p>
        <div style="display:flex;gap:10px;justify-content:center;">
            <a href="javascript:history.back()" class="btn btn-secondary">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="15 18 9 12 15 6"/></svg>
                Go Back
            </a>
            <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary">
                Dashboard
            </a>
        </div>
    </div>
</div>
</body>
</html>
