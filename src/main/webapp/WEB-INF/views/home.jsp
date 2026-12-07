<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/static/images/favicon.svg">
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>AMS - Assignment Management System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
    <style>
        /* =======================================================
           PREMIUM DARK-NAVY HOMELAND THEME
           Matching the deep sidebar hue (#0b142b ~ #0f1c3f)
           ======================================================= */
        :root {
            --hero-bg: #090e20;
            --hero-card-bg: rgba(255, 255, 255, 0.05);
            --hero-border: rgba(255, 255, 255, 0.1);
        }

        body {
            background-color: #0b1124;
            color: #f1f5f9;
        }

        /* Glassmorphic Navbar */
        .landing-navbar {
            background: rgba(9, 14, 32, 0.85);
            backdrop-filter: blur(16px);
            -webkit-backdrop-filter: blur(16px);
            border-bottom: 1px solid rgba(255, 255, 255, 0.08);
            position: sticky;
            top: 0;
            z-index: 1000;
        }

        .landing-nav-container {
            max-width: 1300px;
            margin: 0 auto;
            padding: 0 32px;
            height: 74px;
            display: flex;
            align-items: center;
            justify-content: space-between;
        }

        .landing-brand {
            display: flex;
            align-items: center;
            gap: 12px;
            text-decoration: none;
            color: #ffffff;
            font-size: 23px;
            font-weight: 800;
            letter-spacing: -0.5px;
        }

        .landing-brand svg {
            color: #3b82f6;
            filter: drop-shadow(0 0 10px rgba(59, 130, 246, 0.5));
        }

        .landing-brand span span {
            background: linear-gradient(135deg, #60a5fa 0%, #a78bfa 100%);
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
        }

        .landing-nav-links {
            display: flex;
            align-items: center;
            gap: 32px;
        }

        .landing-nav-links a.nav-link {
            text-decoration: none;
            color: #94a3b8;
            font-size: 14.5px;
            font-weight: 600;
            transition: color 0.2s;
        }

        .landing-nav-links a.nav-link:hover {
            color: #ffffff;
        }

        .btn-nav-login {
            background: rgba(255, 255, 255, 0.08);
            color: #ffffff;
            border: 1px solid rgba(255, 255, 255, 0.15);
            padding: 8px 20px;
            border-radius: var(--radius-md);
            font-size: 14px;
            font-weight: 600;
            text-decoration: none;
            transition: all 0.2s;
        }

        .btn-nav-login:hover {
            background: rgba(255, 255, 255, 0.15);
            border-color: rgba(255, 255, 255, 0.3);
        }

        .btn-nav-primary {
            background: linear-gradient(135deg, #2563eb 0%, #4f46e5 100%);
            color: #ffffff;
            padding: 8px 22px;
            border-radius: var(--radius-md);
            font-size: 14px;
            font-weight: 600;
            text-decoration: none;
            box-shadow: 0 4px 14px rgba(37, 99, 235, 0.4);
            transition: all 0.2s;
        }

        .btn-nav-primary:hover {
            transform: translateY(-1px);
            box-shadow: 0 6px 20px rgba(37, 99, 235, 0.6);
        }

        /* Hero Section */
        .hero-section {
            position: relative;
            padding: 100px 32px 120px;
            text-align: center;
            overflow: hidden;
            background: 
                radial-gradient(ellipse 80% 50% at 50% -20%, rgba(37, 99, 235, 0.25), transparent),
                radial-gradient(ellipse 60% 40% at 85% 40%, rgba(139, 92, 246, 0.18), transparent),
                radial-gradient(ellipse 50% 30% at 15% 60%, rgba(16, 185, 129, 0.12), transparent),
                #090e20;
        }

        /* Background Animated Grid Lines */
        .hero-section::before {
            content: '';
            position: absolute;
            inset: 0;
            background-image: 
                linear-gradient(rgba(255, 255, 255, 0.03) 1px, transparent 1px),
                linear-gradient(90deg, rgba(255, 255, 255, 0.03) 1px, transparent 1px);
            background-size: 60px 60px;
            mask-image: radial-gradient(ellipse 70% 60% at 50% 40%, black 20%, transparent 80%);
            -webkit-mask-image: radial-gradient(ellipse 70% 60% at 50% 40%, black 20%, transparent 80%);
            pointer-events: none;
        }

        .hero-badge {
            display: inline-flex;
            align-items: center;
            gap: 10px;
            background: rgba(37, 99, 235, 0.15);
            border: 1px solid rgba(59, 130, 246, 0.35);
            color: #93c5fd;
            padding: 7px 18px;
            border-radius: var(--radius-full);
            font-size: 13.5px;
            font-weight: 600;
            margin-bottom: 28px;
            backdrop-filter: blur(8px);
            box-shadow: 0 0 20px rgba(37, 99, 235, 0.25);
            position: relative;
            z-index: 2;
        }

        .hero-badge .pulse-dot {
            width: 8px;
            height: 8px;
            border-radius: 50%;
            background-color: #38bdf8;
            box-shadow: 0 0 10px #38bdf8;
            animation: pulseGlow 2s infinite;
        }

        .hero-title {
            font-size: 56px;
            font-weight: 800;
            color: #ffffff;
            line-height: 1.15;
            letter-spacing: -1.5px;
            max-width: 980px;
            margin: 0 auto 24px;
            position: relative;
            z-index: 2;
        }

        .hero-title .gradient-text {
            background: linear-gradient(135deg, #60a5fa 0%, #818cf8 50%, #c084fc 100%);
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
            display: block;
            margin-top: 6px;
            filter: drop-shadow(0 2px 20px rgba(129, 140, 248, 0.3));
        }

        .hero-subtitle {
            font-size: 18px;
            color: #94a3b8;
            max-width: 720px;
            margin: 0 auto 40px;
            line-height: 1.65;
            position: relative;
            z-index: 2;
        }

        .hero-actions {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 18px;
            flex-wrap: wrap;
            position: relative;
            z-index: 2;
            margin-bottom: 60px;
        }

        .btn-hero-glow {
            background: linear-gradient(135deg, #2563eb 0%, #4f46e5 100%);
            color: #ffffff;
            font-size: 16px;
            font-weight: 700;
            padding: 14px 34px;
            border-radius: var(--radius-md);
            text-decoration: none;
            box-shadow: 0 0 25px rgba(37, 99, 235, 0.5), inset 0 1px 1px rgba(255, 255, 255, 0.4);
            transition: all 0.25s ease;
            display: inline-flex;
            align-items: center;
            gap: 10px;
            border: 1px solid rgba(255, 255, 255, 0.2);
        }

        .btn-hero-glow:hover {
            transform: translateY(-2px);
            box-shadow: 0 0 35px rgba(37, 99, 235, 0.8), inset 0 1px 1px rgba(255, 255, 255, 0.6);
            background: linear-gradient(135deg, #1d4ed8 0%, #4338ca 100%);
        }

        .btn-hero-glass {
            background: rgba(255, 255, 255, 0.06);
            color: #ffffff;
            font-size: 16px;
            font-weight: 600;
            padding: 14px 30px;
            border-radius: var(--radius-md);
            text-decoration: none;
            border: 1px solid rgba(255, 255, 255, 0.15);
            backdrop-filter: blur(8px);
            transition: all 0.2s ease;
        }

        .btn-hero-glass:hover {
            background: rgba(255, 255, 255, 0.12);
            border-color: rgba(255, 255, 255, 0.3);
            transform: translateY(-2px);
        }

        /* Hero Live Dashboard Mockup Window */
        .hero-mockup-wrapper {
            max-width: 1040px;
            margin: 0 auto;
            position: relative;
            z-index: 2;
        }

        .hero-mockup-window {
            background: #0f172a;
            border: 1px solid rgba(255, 255, 255, 0.12);
            border-radius: 16px;
            box-shadow: 
                0 25px 60px -15px rgba(0, 0, 0, 0.7),
                0 0 50px rgba(37, 99, 235, 0.2);
            overflow: hidden;
            text-align: left;
        }

        .mockup-header {
            background: #1e293b;
            padding: 12px 18px;
            display: flex;
            align-items: center;
            gap: 10px;
            border-bottom: 1px solid rgba(255, 255, 255, 0.08);
        }

        .mockup-dots {
            display: flex;
            gap: 6px;
        }

        .mockup-dot {
            width: 10px;
            height: 10px;
            border-radius: 50%;
        }
        .dot-red { background: #ef4444; }
        .dot-yellow { background: #f59e0b; }
        .dot-green { background: #10b981; }

        .mockup-body {
            padding: 24px;
            background: #0b1329;
        }

        .mockup-stats-row {
            display: grid;
            grid-template-columns: repeat(4, 1fr);
            gap: 16px;
            margin-bottom: 20px;
        }

        .mockup-stat-item {
            background: rgba(255, 255, 255, 0.04);
            border: 1px solid rgba(255, 255, 255, 0.07);
            border-radius: 10px;
            padding: 14px 18px;
            display: flex;
            align-items: center;
            gap: 14px;
        }

        .mockup-stat-icon {
            width: 40px;
            height: 40px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
        }

        .mockup-stat-title {
            font-size: 11px;
            color: #94a3b8;
            font-weight: 500;
        }

        .mockup-stat-num {
            font-size: 20px;
            font-weight: 800;
            color: #ffffff;
        }

        /* Section Features with Dark Cards */
        .section-features {
            max-width: 1300px;
            margin: 90px auto 70px;
            padding: 0 32px;
        }

        .section-header {
            text-align: center;
            margin-bottom: 56px;
        }

        .section-tag {
            color: #60a5fa;
            font-size: 13px;
            font-weight: 800;
            text-transform: uppercase;
            letter-spacing: 1.5px;
            margin-bottom: 8px;
            display: inline-block;
            background: rgba(37, 99, 235, 0.12);
            padding: 4px 14px;
            border-radius: var(--radius-full);
            border: 1px solid rgba(59, 130, 246, 0.25);
        }

        .section-title {
            font-size: 36px;
            font-weight: 800;
            color: #ffffff;
            letter-spacing: -0.8px;
            margin-top: 10px;
        }

        .section-desc {
            color: #94a3b8;
            font-size: 16px;
            margin-top: 8px;
        }

        .features-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
            gap: 24px;
        }

        .feature-card {
            background: rgba(255, 255, 255, 0.03);
            border: 1px solid rgba(255, 255, 255, 0.08);
            border-radius: var(--radius-lg);
            padding: 32px 28px;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
            transition: all 0.3s ease;
            display: flex;
            flex-direction: column;
            position: relative;
            overflow: hidden;
        }

        .feature-card::before {
            content: '';
            position: absolute;
            top: 0;
            left: 0;
            right: 0;
            height: 2px;
            background: transparent;
            transition: background 0.3s;
        }

        .feature-card:hover {
            transform: translateY(-6px);
            background: rgba(255, 255, 255, 0.06);
            border-color: rgba(96, 165, 250, 0.4);
            box-shadow: 0 14px 35px -10px rgba(37, 99, 235, 0.3);
        }

        .feature-card:hover::before {
            background: linear-gradient(90deg, #3b82f6, #8b5cf6);
        }

        .feature-icon-wrap {
            width: 54px;
            height: 54px;
            border-radius: 12px;
            display: flex;
            align-items: center;
            justify-content: center;
            margin-bottom: 22px;
        }

        .feature-card h3 {
            font-size: 19px;
            font-weight: 700;
            color: #ffffff;
            margin-bottom: 12px;
        }

        .feature-card p {
            font-size: 14.5px;
            color: #94a3b8;
            line-height: 1.6;
        }

        /* User Personas Roles Section */
        .roles-section {
            background: #080d1d;
            border-top: 1px solid rgba(255, 255, 255, 0.08);
            border-bottom: 1px solid rgba(255, 255, 255, 0.08);
            padding: 90px 32px;
        }

        .roles-container {
            max-width: 1300px;
            margin: 0 auto;
        }

        .roles-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
            gap: 24px;
            margin-top: 48px;
        }

        .role-card {
            background: rgba(255, 255, 255, 0.03);
            border-radius: var(--radius-lg);
            padding: 28px 24px;
            border: 1px solid rgba(255, 255, 255, 0.07);
            transition: all 0.25s ease;
        }

        .role-card:hover {
            border-color: rgba(255, 255, 255, 0.2);
            background: rgba(255, 255, 255, 0.05);
            transform: translateY(-3px);
        }

        .role-badge {
            display: inline-block;
            padding: 4px 12px;
            border-radius: 6px;
            font-size: 11.5px;
            font-weight: 800;
            letter-spacing: 0.5px;
            text-transform: uppercase;
            margin-bottom: 14px;
        }

        .role-teacher { background: rgba(37, 99, 235, 0.2); color: #93c5fd; border: 1px solid rgba(59, 130, 246, 0.3); }
        .role-student { background: rgba(16, 185, 129, 0.2); color: #6ee7b7; border: 1px solid rgba(16, 185, 129, 0.3); }
        .role-expert  { background: rgba(139, 92, 246, 0.2); color: #c4b5fd; border: 1px solid rgba(139, 92, 246, 0.3); }
        .role-admin   { background: rgba(245, 158, 11, 0.2); color: #fcd34d; border: 1px solid rgba(245, 158, 11, 0.3); }

        /* Footer */
        .landing-footer {
            background: #060914;
            color: #64748b;
            padding: 50px 32px;
            text-align: center;
            font-size: 14px;
            border-top: 1px solid rgba(255, 255, 255, 0.05);
        }

        .landing-footer a {
            color: #94a3b8;
            text-decoration: none;
        }

        /* How It Works Strip */
        .how-it-works {
            background: #080d1d;
            border-top: 1px solid rgba(255,255,255,0.06);
            border-bottom: 1px solid rgba(255,255,255,0.06);
            padding: 40px 32px;
        }

        .hiw-container {
            max-width: 700px;
            margin: 0 auto;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 16px;
            flex-wrap: wrap;
        }

        .hiw-step {
            display: flex;
            align-items: center;
            gap: 10px;
        }

        .hiw-num {
            width: 32px;
            height: 32px;
            border-radius: 50%;
            background: rgba(37, 99, 235, 0.2);
            border: 1px solid rgba(59, 130, 246, 0.4);
            color: #93c5fd;
            font-size: 13px;
            font-weight: 800;
            display: flex;
            align-items: center;
            justify-content: center;
            flex-shrink: 0;
        }

        .hiw-label {
            font-size: 14px;
            font-weight: 600;
            color: #e2e8f0;
        }

        .hiw-arrow {
            color: #334155;
            font-size: 20px;
            font-weight: 300;
        }

        @keyframes pulseGlow {
            0%, 100% { opacity: 1; transform: scale(1); }
            50% { opacity: 0.4; transform: scale(0.85); }
        }

        @media (max-width: 768px) {
            .hero-title { font-size: 38px; }
            .mockup-stats-row { grid-template-columns: repeat(2, 1fr); }
            .landing-nav-links { gap: 14px; }
            .hiw-arrow { display: none; }
            .hiw-container { gap: 12px; }
        }
    </style>
</head>
<body>

    <!-- Navigation Header -->
    <header class="landing-navbar">
        <div class="landing-nav-container">
            <a href="${pageContext.request.contextPath}/home" class="landing-brand">
                <svg width="34" height="34" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M22 10v6M2 10l10-5 10 5-10 5z"/>
                    <path d="M6 12v5c3 3 9 3 12 0v-5"/>
                </svg>
                <span>AMS <span>Platform</span></span>
            </a>

            <nav class="landing-nav-links">
                <a href="#features" class="nav-link">Features</a>
                <a href="#roles" class="nav-link">Roles</a>
                <c:choose>
                    <c:when test="${not empty sessionScope.user}">
                        <a href="${pageContext.request.contextPath}/teacher/classes" class="btn-nav-primary">
                            <span>Open Dashboard &rarr;</span>
                        </a>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/auth/login" class="btn-nav-login">Sign In</a>
                    </c:otherwise>
                </c:choose>
            </nav>
        </div>
    </header>

    <!-- Hero Section -->
    <section class="hero-section">
        <div class="hero-badge">
            <span class="pulse-dot"></span>
            <span>Assignment Management System</span>
        </div>

        <h1 class="hero-title">
            Manage Assignments & Classes
            <span class="gradient-text">Simple. Accurate.</span>
        </h1>

        <p class="hero-subtitle">
            Assign work, track progress and grade with rubrics, for Teachers, Students and Experts.
        </p>

        <div class="hero-actions">
            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                    <a href="${pageContext.request.contextPath}/teacher/classes" class="btn-hero-glow">
                        <span>Go to My Classes</span>
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                            <line x1="5" y1="12" x2="19" y2="12"/>
                            <polyline points="12 5 19 12 12 19"/>
                        </svg>
                    </a>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/auth/login" class="btn-hero-glow">
                        <span>Sign In Now</span>
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                            <line x1="5" y1="12" x2="19" y2="12"/>
                            <polyline points="12 5 19 12 12 19"/>
                        </svg>
                    </a>
                    <a href="${pageContext.request.contextPath}/auth/register" class="btn-hero-glass">
                        <span>Create Account</span>
                    </a>
                </c:otherwise>
            </c:choose>
        </div>

        <!-- Dashboard Live Preview Window in Hero -->
        <div class="hero-mockup-wrapper">
            <div class="hero-mockup-window">
                <div class="mockup-header">
                    <div class="mockup-dots">
                        <span class="mockup-dot dot-red"></span>
                        <span class="mockup-dot dot-yellow"></span>
                        <span class="mockup-dot dot-green"></span>
                    </div>
                    <span style="font-size: 12px; color: #64748b; margin-left: 10px; font-weight: 500;">ams-platform.edu.vn / dashboard-preview</span>
                </div>
                <div class="mockup-body">
                    <div class="mockup-stats-row">
                        <div class="mockup-stat-item">
                            <div class="mockup-stat-icon" style="background: #2563eb; color: #fff;">
                                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/></svg>
                            </div>
                            <div>
                                <div class="mockup-stat-title">Total Accounts</div>
                                <div class="mockup-stat-num">120</div>
                            </div>
                        </div>
                        <div class="mockup-stat-item">
                            <div class="mockup-stat-icon" style="background: #10b981; color: #fff;">
                                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"/><path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"/></svg>
                            </div>
                            <div>
                                <div class="mockup-stat-title">Subjects</div>
                                <div class="mockup-stat-num">15</div>
                            </div>
                        </div>
                        <div class="mockup-stat-item">
                            <div class="mockup-stat-icon" style="background: #8b5cf6; color: #fff;">
                                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
                            </div>
                            <div>
                                <div class="mockup-stat-title">Active Classes</div>
                                <div class="mockup-stat-num">32</div>
                            </div>
                        </div>
                        <div class="mockup-stat-item">
                            <div class="mockup-stat-icon" style="background: #f59e0b; color: #fff;">
                                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/><line x1="16" y1="13" x2="8" y2="13"/><line x1="16" y1="17" x2="8" y2="17"/></svg>
                            </div>
                            <div>
                                <div class="mockup-stat-title">Assignments</div>
                                <div class="mockup-stat-num">48</div>
                            </div>
                        </div>
                    </div>
                    <p style="font-size: 11px; color: #475569; margin-top: 10px; text-align: right;">* Sample data.</p>
                </div>
            </div>
        </div>
    </section>

    <!-- Key Features Section -->
    <section class="section-features" id="features">
        <div class="section-header">
            <span class="section-tag">FEATURES</span>
            <h2 class="section-title">Everything for assigning and grading</h2>
            <p class="section-desc">One streamlined workflow for teachers and students.</p>
        </div>

        <div class="features-grid">
            <!-- Feature 1: Class Management -->
            <div class="feature-card">
                <div class="feature-icon-wrap" style="background: rgba(37, 99, 235, 0.15); color: #60a5fa;">
                    <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
                        <circle cx="9" cy="7" r="4"/>
                        <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
                        <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
                    </svg>
                </div>
                <h3>Class Management</h3>
                <p>Student lists with Excel import.</p>
            </div>

            <!-- Feature 2: Project Groups -->
            <div class="feature-card">
                <div class="feature-icon-wrap" style="background: rgba(139, 92, 246, 0.15); color: #c084fc;">
                    <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <polygon points="12 2 2 7 12 12 22 7 12 2"/>
                        <polyline points="2 17 12 22 22 17"/>
                        <polyline points="2 12 12 17 22 12"/>
                    </svg>
                </div>
                <h3>Project Groups</h3>
                <p>Organize students into groups and assign work by group.</p>
            </div>

            <!-- Feature 3: Rubric Grading -->
            <div class="feature-card">
                <div class="feature-icon-wrap" style="background: rgba(16, 185, 129, 0.15); color: #34d399;">
                    <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                        <polyline points="14 2 14 8 20 8"/>
                        <line x1="16" y1="13" x2="8" y2="13"/>
                        <line x1="16" y1="17" x2="8" y2="17"/>
                    </svg>
                </div>
                <h3>Rubric Grading</h3>
                <p>Clear criteria with feedback sent by email.</p>
            </div>

            <!-- Feature 4: Progress Tracking -->
            <div class="feature-card">
                <div class="feature-icon-wrap" style="background: rgba(245, 158, 11, 0.15); color: #fbbf24;">
                    <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <circle cx="12" cy="12" r="10"/>
                        <polyline points="12 6 12 12 16 14"/>
                    </svg>
                </div>
                <h3>Progress Tracking</h3>
                <p>Tasks, time logs and deadlines in one dashboard.</p>
            </div>
        </div>
    </section>

    <!-- How It Works Strip -->
    <section class="how-it-works">
        <div class="hiw-container">
            <div class="hiw-step">
                <span class="hiw-num">1</span>
                <span class="hiw-label">Create template</span>
            </div>
            <span class="hiw-arrow">&rarr;</span>
            <div class="hiw-step">
                <span class="hiw-num">2</span>
                <span class="hiw-label">Assign</span>
            </div>
            <span class="hiw-arrow">&rarr;</span>
            <div class="hiw-step">
                <span class="hiw-num">3</span>
                <span class="hiw-label">Work &amp; submit</span>
            </div>
            <span class="hiw-arrow">&rarr;</span>
            <div class="hiw-step">
                <span class="hiw-num">4</span>
                <span class="hiw-label">Grade</span>
            </div>
        </div>
    </section>

    <!-- Roles Section -->
    <section class="roles-section" id="roles">
        <div class="roles-container">
            <div class="section-header">
                <span class="section-tag">ROLES</span>
                <h2 class="section-title">Built for every role</h2>
            </div>

            <div class="roles-grid">
                <div class="role-card">
                    <span class="role-badge role-teacher">Teacher</span>
                    <h4 style="font-size: 18px; font-weight: 700; margin-bottom: 8px; color: #fff;">Teacher</h4>
                    <p style="font-size: 14px; color: #94a3b8; line-height: 1.6;">
                        Manage classes and groups, assign work and grade.
                    </p>
                </div>

                <div class="role-card">
                    <span class="role-badge role-student">Student</span>
                    <h4 style="font-size: 18px; font-weight: 700; margin-bottom: 8px; color: #fff;">Student</h4>
                    <p style="font-size: 14px; color: #94a3b8; line-height: 1.6;">
                        View assignments, complete tasks, submit and see results.
                    </p>
                </div>

                <div class="role-card">
                    <span class="role-badge role-expert">Subject Expert</span>
                    <h4 style="font-size: 18px; font-weight: 700; margin-bottom: 8px; color: #fff;">Subject Expert</h4>
                    <p style="font-size: 14px; color: #94a3b8; line-height: 1.6;">
                        Design assignment templates with standard rubrics.
                    </p>
                </div>

                <div class="role-card">
                    <span class="role-badge role-admin">Administrator</span>
                    <h4 style="font-size: 18px; font-weight: 700; margin-bottom: 8px; color: #fff;">Administrator</h4>
                    <p style="font-size: 14px; color: #94a3b8; line-height: 1.6;">
                        Manage accounts, subjects and system audit logs.
                    </p>
                </div>
            </div>
        </div>
    </section>

    <!-- Footer -->
    <footer class="landing-footer">
        <p>&copy; 2026 AMS &middot; SWP391 Project, FPT University</p>
    </footer>

</body>
</html>
