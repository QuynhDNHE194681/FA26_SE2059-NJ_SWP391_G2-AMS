/**
 * Dieu khien hien thi mat khau tren bieu mau dang nhap
 *
 * Tong quan: togglePassword doi kieu o mat khau va cap nhat trang thai nut
 * trinh xu ly su kien goi ham khi nguoi dung nhan nut
 */
"use strict";

/**
 * An hoac hien mat khau dang nhap
 *
 * Cac phan xu ly trong ham
 * - Doc password va nut toggle-password
 * - Doi kieu o nhap va cap nhat nhan/trang thai nut, khong doi gia tri mat khau
 */
// author: HuyLQ
function togglePassword() {
    const input = document.getElementById("password");
    const button = document.getElementById("toggle-password");
    if (input.type === "password") {
        input.type = "text";
        button.setAttribute("aria-label", "Hide password");
        button.setAttribute("aria-pressed", "true");
    } else {
        input.type = "password";
        button.setAttribute("aria-label", "Show password");
        button.setAttribute("aria-pressed", "false");
    }
}

const toggleButton = document.getElementById("toggle-password");
if (toggleButton !== null) {
    // Goi ham an hien mat khau khi nguoi dung bam nut
    toggleButton.addEventListener("click", togglePassword);
}
