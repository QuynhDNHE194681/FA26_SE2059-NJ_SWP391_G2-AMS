// Khoi tao nut thu gon sidebar va khoi phuc tuy chon da luu
(() => {
    const sidebar = document.querySelector(".app-sidebar, .admin-sidebar");
    if (!sidebar) return;

    const layout = sidebar.closest(".app-layout, .admin-shell");
    if (!layout) return;

    const storageKey = "ams.sidebar.collapsed";
    const isAdminSidebar = sidebar.classList.contains("admin-sidebar");
    const brand = sidebar.querySelector(isAdminSidebar ? ".admin-brand" : ".sidebar-brand");
    if (!brand) return;

    let collapsed = false;
    try {
        collapsed = localStorage.getItem(storageKey) === "true";
    } catch (error) {
        // Dung trang thai mac dinh neu khong doc duoc bo nho
    }

    const toggle = document.createElement("button");
    toggle.type = "button";
    toggle.className = "sidebar-toggle";
    toggle.innerHTML =
        '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="m15 18-6-6 6-6"/><path d="M20 12H9"/></svg>';
    brand.appendChild(toggle);

    // Gan tooltip tu nhan menu de van doc duoc ten khi sidebar thu gon
    const navItems = sidebar.querySelectorAll(isAdminSidebar ? ".admin-nav .admin-nav-item" : ".sidebar-nav .nav-item");
    navItems.forEach((item) => {
        const label = item.querySelector(":scope > span");
        if (label) item.title = label.textContent.trim();
    });

    // Cap nhat do rong menu con va nhan truy cap theo trang thai sidebar
    const applyState = (isCollapsed) => {
        layout.classList.toggle("sidebar-collapsed", isCollapsed);
        sidebar.querySelectorAll(".admin-subnav, .subnav").forEach((subnav) => {
            subnav.hidden = isCollapsed;
        });
        toggle.setAttribute("aria-expanded", String(!isCollapsed));
        toggle.setAttribute("aria-label", isCollapsed ? "Expand sidebar" : "Collapse sidebar");
        toggle.title = isCollapsed ? "Expand sidebar" : "Collapse sidebar";
    };

    // Khoi phuc do rong da luu truoc khi bat hieu ung dong mo
    layout.classList.add("sidebar-initializing");
    applyState(collapsed);
    requestAnimationFrame(() => layout.classList.remove("sidebar-initializing"));
    // Dao trang thai sidebar va luu tuy chon cho lan mo trang tiep theo
    toggle.addEventListener("click", () => {
        collapsed = !layout.classList.contains("sidebar-collapsed");
        applyState(collapsed);
        try {
            localStorage.setItem(storageKey, String(collapsed));
        } catch (error) {
            // Trang thai tren man hinh da cap nhat truoc khi luu
        }
    });
})();
