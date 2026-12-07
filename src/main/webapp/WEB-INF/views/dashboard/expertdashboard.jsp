<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Expert Dashboard | AMS</title>
        <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css?v=sidebar-smooth-20261030">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/ams-sidebar.css?v=20261021">
        <link rel="stylesheet"
            href="${pageContext.request.contextPath}/static/css/expert-dashboard.css?v=layout-width-20261123">
        <script defer
            src="${pageContext.request.contextPath}/static/js/sidebar-toggle.js?v=sidebar-smooth-20261030"></script>
        <script defer src="${pageContext.request.contextPath}/static/js/expert-dashboard.js"></script>
    </head>
    <body class="expert-page">
        <div class="app-layout">
            <%@ include file="taskbarexpert.jsp" %>
            <div class="app-main">
                <%@ include file="headerexpert.jsp" %>
                <main class="page-container expert-content" id="main-content">
                    <div class="expert-page-heading">
                        <div>
                            <p class="expert-eyebrow">EXPERT WORKSPACE</p>
                            <h1>Dashboard</h1>
                        </div>
                        <span class="expert-date"><svg class="expert-icon" aria-hidden="true">
                                <use href="#ex-clock" />
                            </svg><c:out value="${expertToday}"/></span>
                    </div>
                    <section class="expert-welcome" aria-labelledby="expert-welcome-title">
                        <div><span class="expert-welcome-tag">SUBJECT EXPERT</span>
                            <h2 id="expert-welcome-title">Welcome back, <c:out value="${expertName}"/>!</h2>
                            <p>Keep track of your assigned subjects, classes, and templates.</p>
                            <div class="expert-welcome-meta"><span class="expert-online-dot"></span> Your workspace is
                                ready
                            </div>
                        </div>
                        <svg class="expert-welcome-illustration" viewBox="0 0 180 140" fill="none" aria-hidden="true">
                            <rect x="35" y="15" width="100" height="115" rx="12" fill="#fff" fill-opacity=".10"
                                stroke="#fff" stroke-opacity=".25" />
                            <rect x="54" y="1" width="73" height="18" rx="6" fill="#6da3fb" />
                            <path d="M55 45h60M55 65h60M55 85h35" stroke="#bdd6ff" stroke-width="7"
                                stroke-linecap="round" />
                            <circle cx="137" cy="102" r="27" fill="#3b82f6" />
                            <path d="m124 102 9 9 17-19" stroke="#fff" stroke-width="6" stroke-linecap="round"
                                stroke-linejoin="round" />
                        </svg>
                    </section>

                    <c:choose>
                        <c:when test="${not empty loadError}">
                            <div class="expert-message error" role="alert"><c:out value="${loadError}"/></div>
                            <a class="expert-button" href="${pageContext.request.contextPath}/expert/dashboard">Reload
                                dashboard</a>
                        </c:when>
                        <c:otherwise>
                            <%-- DashboardController.java nhận semesterId và subjectId, áp dụng chung cho mọi khối dữ liệu. --%>
                            <%@ include file="expert-overview-filters.jspf" %>
                            <p class="expert-filter-note">Templates are shared by subject. The semester filters subjects
                                with
                                classes; the Classes column shows where each template is used in that semester.</p>

                            <section class="stats-grid expert-stats" aria-label="Statistics for the selected filters">
                                <article class="stat-card">
                                    <div class="expert-stat-icon blue">
                                        <svg class="expert-icon" aria-hidden="true">
                                            <use href="#ex-book" />
                                        </svg>
                                    </div>
                                    <div>
                                        <p>Assigned subjects</p><strong><c:out value="${dashboard.subjectCount}"/></strong><small>In
                                            the selected semester</small>
                                    </div>
                                </article>
                                <article class="stat-card">
                                    <div class="expert-stat-icon green">
                                        <svg class="expert-icon" aria-hidden="true">
                                            <use href="#ex-users" />
                                        </svg>
                                    </div>
                                    <div>
                                        <p>Related classes</p><strong><c:out value="${dashboard.classCount}"/></strong><small>Across
                                            your assigned subjects</small>
                                    </div>
                                </article>
                                <article class="stat-card">
                                    <div class="expert-stat-icon purple">
                                        <svg class="expert-icon" aria-hidden="true">
                                            <use href="#ex-file" />
                                        </svg>
                                    </div>
                                    <div>
                                        <p>Total templates</p><strong><c:out value="${dashboard.templateCount}"/></strong><small>Templates
                                            you manage</small>
                                    </div>
                                </article>
                                <article class="stat-card">
                                    <div class="expert-stat-icon amber">
                                        <svg class="expert-icon" aria-hidden="true">
                                            <use href="#ex-clock" />
                                        </svg>
                                    </div>
                                    <div>
                                        <p>Templates to review</p><strong><c:out value="${dashboard.draftCount}"/></strong><small>Drafts
                                            to complete</small>
                                    </div>
                                </article>
                            </section>

                            <div class="expert-overview-grid">
                                <section class="expert-panel" aria-labelledby="expert-chart-title">
                                    <div class="expert-panel-heading">
                                        <div>
                                            <h2 id="expert-chart-title">Templates by subject</h2>
                                            <p>Template distribution for the selected filters</p>
                                        </div>
                                        <span class="expert-chart-legend"><i></i> Templates</span>
                                    </div>
                                    <c:choose>
                                        <c:when test="${dashboard.templateCount == 0}">
                                            <div class="expert-empty">
                                                <svg class="expert-icon" aria-hidden="true">
                                                    <use href="#ex-file" />
                                                </svg>
                                                <p>No templates for this semester or subject yet.</p>
                                            </div>
                                        </c:when>
                                        <c:otherwise>
                                            <div class="expert-chart">
                                                <div class="expert-chart-axis">
                                                    <span>${dashboard.chartMaximum}</span><span>
                                                        <fmt:formatNumber value="${dashboard.chartMaximum / 2}"
                                                            maxFractionDigits="1" />
                                                    </span><span>0</span>
                                                </div>
                                                <ul class="expert-chart-plot" aria-label="Template count by subject">
                                                    <c:forEach var="subject" items="${dashboard.chartSubjects}">
                                                        <li class="expert-chart-column" title="<c:out value='${subject.name}'/>">
                                                            <div class="expert-bar-space">
                                                                <div class="expert-bar"
                                                                    style="height: ${subject.templateCount * 100.0 / dashboard.chartMaximum}%">
                                                                    <span>${subject.templateCount}</span>
                                                                </div>
                                                            </div>
                                                            <strong><c:out value="${subject.code}"/></strong>
                                                        </li>
                                                    </c:forEach>
                                                </ul>
                                            </div>
                                        </c:otherwise>
                                    </c:choose>
                                </section>
                                <section class="expert-panel expert-shortcuts" aria-labelledby="expert-shortcuts-title">
                                    <div class="expert-panel-heading">
                                        <div>
                                            <h2 id="expert-shortcuts-title">Quick links</h2>
                                            <p>Continue your work</p>
                                        </div>
                                    </div>
                                    <c:url var="expertLibraryUrl" value="/expert/templates">
                                        <c:if test="${dashboard.semesterId > 0}">
                                            <c:param name="semesterId" value="${dashboard.semesterId}" />
                                        </c:if>
                                        <c:if test="${dashboard.subjectId > 0}">
                                            <c:param name="subjectId" value="${dashboard.subjectId}" />
                                        </c:if>
                                    </c:url>
                                    <a class="expert-shortcut" href="<c:out value='${expertLibraryUrl}'/>"><span
                                            class="expert-stat-icon blue"><svg class="expert-icon" aria-hidden="true">
                                                <use href="#ex-file" />
                                            </svg></span><span><strong>Manage templates</strong><small>View and edit
                                                your templates</small></span>
                                        <svg class="expert-icon" aria-hidden="true">
                                            <use href="#ex-arrow" />
                                        </svg>
                                    </a>
                                    <a class="expert-shortcut" href="#assigned-subjects"><span
                                            class="expert-stat-icon purple"><svg class="expert-icon" aria-hidden="true">
                                                <use href="#ex-book" />
                                            </svg></span><span><strong>Subjects &amp; classes</strong><small>View
                                                assignments for this semester</small></span>
                                        <svg class="expert-icon" aria-hidden="true">
                                            <use href="#ex-arrow" />
                                        </svg>
                                    </a>
                                    <div class="expert-tip"><strong>All your templates in one place</strong>
                                        <p>Complete your drafts and see which classes are using your templates.</p>
                                    </div>
                                </section>
                            </div>

                            <section class="expert-panel" id="assigned-subjects"
                                aria-labelledby="expert-subjects-title">
                                <div class="expert-panel-heading">
                                    <div>
                                        <h2 id="expert-subjects-title">Assigned subjects &amp; classes</h2>
                                        <p>Your assigned subjects with classes in the selected semester</p>
                                    </div>
                                </div>
                                <c:choose>
                                    <c:when test="${empty dashboard.chartSubjects}">
                                        <div class="expert-empty">
                                            <p>No assigned subjects have classes in this semester.</p>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="expert-subject-grid">
                                            <c:forEach var="subject" items="${dashboard.chartSubjects}">
                                                <article class="expert-subject-card"><span
                                                        class="expert-subject-code"><c:out
                                    value="${subject.code}"/></span>
                                                    <h3><c:out value="${subject.name}"/></h3>
                                                    <p>Classes: ${subject.classCount} · Templates:
                                                        ${subject.templateCount}</p>
                                                    <small><c:out value="${subject.classCodes}"/></small>
                                                </article>
                                            </c:forEach>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </section>
                        </c:otherwise>
                    </c:choose>
                    <footer class="expert-footer">AMS · Assignment Management System <span>Expert Workspace</span>
                    </footer>
                </main>
            </div>
        </div>
    </body>
</html>
