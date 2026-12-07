"use strict";

const forgotForm = document.getElementById("forgot-form");
if (forgotForm !== null) {
    let sending = false;

    /**
     * Hien thi trang thai gui ma va ngan gui form lap
     *
     * Cac phan xu ly trong ham
     * - Neu dang gui thi preventDefault() va dung
     * - Neu chua gui: dat trang thai busy, khoa nut, doi chu thanh Sending va hien tien trinh
     */
    // author: HuyLQ
    function handleForgotSubmit(event) {
        if (sending) {
            event.preventDefault();
            return;
        }
        sending = true;
        forgotForm.setAttribute("aria-busy", "true");
        const button = document.getElementById("forgot-submit");
        button.disabled = true;
        button.textContent = "Sending...";
        document.getElementById("forgot-status").textContent = "Sending verification code...";
    }

    // Chay xu ly khoa nut khi form bat dau gui yeu cau
    forgotForm.addEventListener("submit", handleForgotSubmit);
}
