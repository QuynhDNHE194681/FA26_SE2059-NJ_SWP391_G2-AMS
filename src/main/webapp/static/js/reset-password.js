"use strict";

/**
 * Gan nut xem mat khau cho tung o tren trang dat mat khau moi
 * Cac phan xu ly trong ham
 * - Tim o nhap theo ID ma nut khai bao
 * - Bam nut de doi password thanh text hoac nguoc lai
 * - Cap nhat chu Show/Hide va trang thai ho tro trinh doc man hinh
 */
// author: HuyLQ
function setupPasswordToggle(button) {
    const input = document.getElementById(button.dataset.passwordTarget);
    if (input === null) {
        return;
    }

    button.hidden = false;
    // An hoac hien mat khau va doi nhan nut Show Hide
    button.addEventListener("click", function () {
        if (input.type === "password") {
            input.type = "text";
            button.textContent = "Hide";
            button.setAttribute("aria-label", "Hide " + button.dataset.passwordLabel);
            button.setAttribute("aria-pressed", "true");
        } else {
            input.type = "password";
            button.textContent = "Show";
            button.setAttribute("aria-label", "Show " + button.dataset.passwordLabel);
            button.setAttribute("aria-pressed", "false");
        }
    });
}

// Khoi tao nut an hien cho tung o mat khau tren trang
const passwordButtons = document.querySelectorAll("[data-password-target]");
for (const button of passwordButtons) {
    setupPasswordToggle(button);
}
