"use strict";

// Trinh duyet mo menu details khi nguoi dung kich hoat summary
(function () {
    // Chi dang ky su kien mot lan neu header nap script nhieu lan
    if (window.amsAccountMenuReady) {
        return;
    }
    window.amsAccountMenuReady = true;

    // Dong menu tai khoan khi bam ra ngoai
    document.addEventListener("click", function (event) {
        const menus = document.querySelectorAll(".ams-account-menu[open]");
        for (const menu of menus) {
            if (!menu.contains(event.target)) {
                menu.open = false;
            }
        }
    });

    // Bam Escape de dong menu va tra focus ve nut mo menu
    document.addEventListener("keydown", function (event) {
        if (event.key !== "Escape") {
            return;
        }
        const menus = document.querySelectorAll(".ams-account-menu[open]");
        for (const menu of menus) {
            menu.open = false;
            menu.querySelector("summary").focus();
        }
    });
})();
