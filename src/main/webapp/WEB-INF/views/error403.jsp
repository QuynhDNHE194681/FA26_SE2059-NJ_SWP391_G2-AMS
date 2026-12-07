<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Access denied | AMS</title>
    <style>
        body {
            margin: 0;
            font-family: Arial, sans-serif;
            background: #f7f9fc;
            color: #132444;
        }

        main {
            max-width: 480px;
            margin: 12vh auto;
            padding: 40px 28px;
            text-align: center;
            background: white;
            border: 1px solid #dce4ef;
            border-radius: 16px;
        }

        .code {
            color: #2563eb;
            font-size: 64px;
            font-weight: bold;
            margin: 0;
        }

        p {
            line-height: 1.6;
        }

        a {
            display: inline-block;
            padding: 12px 20px;
            margin-top: 12px;
            background: #2563eb;
            color: white;
            border-radius: 8px;
            text-decoration: none;
        }

        @media (max-width: 560px) {
            main {
                margin: 12vh 16px;
            }
        }
    </style>
</head>
<body>
<%-- AuthenticationFilter / lỗi CSRF --> web.xml --> ErrorController --> trang 403.
     /dashboard tự chọn Dashboard phù hợp với vai trò hiện tại. --%>
<main>
    <p class="code">403</p>
    <h1>Access denied</h1>
    <p>You do not have permission to access this page, or your request could not be verified.</p>
    <p>Please return to your dashboard and try again.</p>
    <a href="${pageContext.request.contextPath}/dashboard">Back to Dashboard</a>
</main>
</body>
</html>
