"use strict";

// Khoi tao nut an hien va kiem tra form doi mat khau
(function () {
    const form = document.getElementById("change-password-form");
    if (form === null) {
        return;
    }
    const current = document.getElementById("currentPassword");
    const password = document.getElementById("newPassword");
    const confirm = document.getElementById("confirmPassword");
    const fields = [current, password, confirm];

    // Lay thong bao loi dua tren quy tac cua tung o mat khau
    function messageFor(input) {
        const value = input.value;
        if (input === current) {
            if (value.length === 0) {
                return "Please enter your current password.";
            }
        } else if (input === password) {
            if (value.length === 0) {
                return "Please enter your new password.";
            }
            if (
                value.length < 8 ||
                value.length > 32 ||
                !/[A-Z]/.test(value) ||
                !/[a-z]/.test(value) ||
                !/[0-9]/.test(value) ||
                new TextEncoder().encode(value).length > 72
            ) {
                return "Password must be 8–32 characters, with uppercase, lowercase and digits; maximum 72 UTF-8 bytes.";
            }
            if (value === current.value) {
                return "New password must be different from current password.";
            }
        } else if (input === confirm) {
            if (value.length === 0) {
                return "Please re-enter your new password.";
            }
            if (value !== password.value) {
                return "Confirm password does not match.";
            }
        }
        return "";
    }

    /** Hien thi loi va cap nhat aria-invalid de ho tro trinh doc man hinh */
    // author: HuyLQ
    function validateField(input) {
        const message = messageFor(input);
        document.getElementById(input.id + "-error").textContent = message;
        if (message) {
            input.setAttribute("aria-invalid", "true");
            return false;
        }
        input.removeAttribute("aria-invalid");
        return true;
    }

    /** Gan nut xem/an cho tung o; mat khau chi doi cach hien thi, khong duoc luu vao noi khac */
    function setupToggle(button) {
        const input = document.getElementById(button.dataset.passwordTarget);
        button.hidden = false;
        // Doi cach hien thi cua o mat khau gan voi nut vua bam
        button.addEventListener("click", function () {
            if (input.type === "password") {
                input.type = "text";
                button.setAttribute("aria-pressed", "true");
                button.setAttribute("aria-label", "Hide " + button.dataset.passwordLabel);
            } else {
                input.type = "password";
                button.setAttribute("aria-pressed", "false");
                button.setAttribute("aria-label", "Show " + button.dataset.passwordLabel);
            }
        });
    }

    for (const button of form.querySelectorAll("[data-password-target]")) {
        setupToggle(button);
    }
    for (const input of fields) {
        // Kiem tra o da nhap khi nguoi dung roi khoi o
        input.addEventListener("blur", function () {
            if (input.value.length > 0) {
                validateField(input);
            }
        });
        // Xoa loi cu khi nguoi dung bat dau sua gia tri
        input.addEventListener("input", function () {
            document.getElementById(input.id + "-error").textContent = "";
            input.removeAttribute("aria-invalid");
        });
    }

    // Kiem tra tat ca cac o va chan POST neu du lieu sai
    form.addEventListener("submit", function (event) {
        let firstInvalid = null;
        for (const input of fields) {
            if (!validateField(input) && firstInvalid === null) {
                firstInvalid = input;
            }
        }
        if (firstInvalid !== null) {
            event.preventDefault();
            firstInvalid.focus();
        }
    });
})();
