<%--
// Hien thi du lieu tu Controller: fullName, username, email, CAPTCHA, csrfToken va loi
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Sign Up | AMS</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/register.css?v=20261008-1">
        <script defer src="${pageContext.request.contextPath}/static/js/register.js?v=20261028-captcha-off"></script>
    </head>
    <body>
        <%@ include file="/WEB-INF/views/common/header.jspf" %>
        <main class="card signup-card">
            <div class="signup-brand">
                <span class="signup-brand-icon" aria-hidden="true">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"
                        stroke-linejoin="round">
                        <path
                            d="M12 5.5c-2.3-1.4-4.8-1.5-8-1v13c3.2-.5 5.7-.4 8 1 2.3-1.4 4.8-1.5 8-1v-13c-3.2-.5-5.7-.4-8 1Z" />
                        <path d="M12 5.5v13" />
                    </svg>
                </span>
                <span class="signup-brand-text"><strong>AMS</strong><small>Assignment Management System</small></span>
            </div>

            <div class="tabs signup-tabs">
                <a href="${pageContext.request.contextPath}/auth/login">Sign In</a>
                <span class="active">Sign Up</span>
            </div>

            <div class="content signup-content">
                <c:if test="${not empty error}">
                    <p class="alert error" role="alert"><c:out value="${error}"/></p>
                </c:if>
                <%--
        // Gui gia tri cac input theo thuoc tinh name bang HTTP POST
        --%>
                <form id="register-form" method="post" action="${pageContext.request.contextPath}/auth/register">
                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                    <div class="signup-grid">
                        <div class="signup-field">
                            <label for="fullName">Full Name</label>
                            <input id="fullName" name="fullName" autocomplete="name" maxlength="100"
                                aria-describedby="fullName-error" required placeholder="Enter full name"
                                value="<c:out value='${fullName}'/>">
                            <p id="fullName-error" class="signup-field-error" role="alert"></p>
                        </div>
                        <div class="signup-field">
                            <label for="username">Username</label>
                            <input id="username" name="username" autocomplete="username" minlength="3" maxlength="50"
                                aria-describedby="username-error" pattern="[A-Za-z0-9]{3,50}"
                                title="3–50 English letters or numbers" required placeholder="Choose username"
                                value="<c:out value='${username}'/>">
                            <p id="username-error" class="signup-field-error" role="alert"></p>
                        </div>
                        <div class="signup-field">
                            <label for="email">Gmail Address</label>
                            <input id="email" name="email" type="email" autocomplete="email" maxlength="100"
                                aria-describedby="email-error" required placeholder="Enter Gmail address"
                                value="<c:out value='${email}'/>">
                            <p id="email-error" class="signup-field-error" role="alert"></p>
                        </div>
                        <div class="signup-field">
                            <label for="password">Password</label>
                            <div class="password">
                                <input id="password" name="password" type="password" autocomplete="new-password"
                                    minlength="8" maxlength="32" aria-describedby="password-help password-error"
                                    required placeholder="Create password">
                                <button type="button" data-toggle="password" aria-label="Show password">◉</button>
                            </div>
                            <small id="password-help" class="signup-visually-hidden">8–32 characters with uppercase,
                                lowercase
                                and a number.</small>
                            <p id="password-error" class="signup-field-error" role="alert"></p>
                        </div>
                        <div class="signup-field">
                            <label for="confirmPassword">Confirm Password</label>
                            <div class="password">
                                <input id="confirmPassword" name="confirmPassword" type="password"
                                    autocomplete="new-password" aria-describedby="confirmPassword-error" required
                                    placeholder="Re-enter password">
                                <button type="button" data-toggle="confirmPassword"
                                    aria-label="Show confirmed password">◉
                                </button>
                            </div>
                            <p id="confirmPassword-error" class="signup-field-error" role="alert"></p>
                        </div>
                        <%-- CAPTCHA TAM TAT: bo khoi comment nay khi bat lai CAPTCHA o JS va Service
                <div class="signup-captcha-challenge">
                    <output id="captcha-value" aria-live="polite"><c:out value="${captcha}"/></output>
                    <button id="refresh-captcha" type="button"
                            data-url="${pageContext.request.contextPath}/auth/captcha">Refresh CAPTCHA</button>
                </div>
                <div class="signup-field">
                    <label for="captcha">CAPTCHA</label>
                    <input id="captcha" name="captcha" minlength="6" maxlength="6" autocomplete="off"
                           aria-describedby="captcha-error" placeholder="Enter CAPTCHA" required>
                    <p id="captcha-error" class="signup-field-error" role="alert"></p>
                </div>
                --%>

                    </div>

                    <label class="terms signup-terms">
                        <input name="agreeTerms" type="checkbox" aria-describedby="agreeTerms-error" required>
                        <span>I agree to the <span class="signup-policy">Terms of Service</span> and <span
                                class="signup-policy">Privacy Policy</span>.</span>
                    </label>
                    <p id="agreeTerms-error" class="signup-field-error" role="alert"></p>
                    <button class="primary signup-submit" type="submit">Sign Up</button>
                </form>

                <div class="signup-footer">
                    <span>Already have an account?</span>
                    <a href="${pageContext.request.contextPath}/auth/login">Sign In</a>
                </div>
                <%--
        // Mo trang tiep tuc xac minh tai khoan da dang ky
        --%>
                <a class="signup-recover" href="${pageContext.request.contextPath}/auth/recover">Registered but not
                    verified?
                    Continue verification</a>
            </div>
        </main>
    </body>
</html>
