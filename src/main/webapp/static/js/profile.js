"use strict";

// Khoi tao che do sua ho ten va kiem tra du lieu tren trang ho so
(function () {
    const form = document.getElementById("profile-form");
    if (form === null) {
        return;
    }
    const input = document.getElementById("profile-full-name");
    const error = document.getElementById("profile-full-name-error");
    const edit = document.getElementById("profile-edit");
    const cancel = document.getElementById("profile-cancel");
    const actions = document.getElementById("profile-actions");

    // Kiem tra ho ten va hien loi ngay duoi o nhap
    function validateName() {
        const name = input.value.trim();
        let message = "";
        if (name.length === 0) {
            message = "Please enter your full name.";
        } else if (name.length > 100) {
            message = "Full name cannot exceed 100 characters.";
        } else if (/[\u0000-\u001f\u007f-\u009f]/.test(name)) {
            message = "Full name cannot contain newline or control characters.";
        }
        error.textContent = message;
        if (message) {
            input.setAttribute("aria-invalid", "true");
            return false;
        }
        input.removeAttribute("aria-invalid");
        return true;
    }

    // Mo che do sua ho ten va hien cac nut thao tac
    edit.addEventListener("click", function (event) {
        event.preventDefault();
        input.readOnly = false;
        actions.hidden = false;
        edit.hidden = true;
        const notice = document.getElementById("profile-notice");
        if (notice !== null) {
            notice.hidden = true;
        }
        input.focus();
    });

    // Huy thay doi va khoi phuc ho ten luc mo trang
    cancel.addEventListener("click", function (event) {
        event.preventDefault();
        input.value = input.dataset.originalName;
        input.readOnly = true;
        input.removeAttribute("aria-invalid");
        error.textContent = "";
        actions.hidden = true;
        edit.hidden = false;
        edit.focus();
    });

    // Xoa thong bao loi cu khi nguoi dung sua ho ten
    input.addEventListener("input", function () {
        error.textContent = "";
        input.removeAttribute("aria-invalid");
    });

    // Chan POST neu chua bat che do sua hoac ho ten sai
    form.addEventListener("submit", function (event) {
        if (input.readOnly || !validateName()) {
            event.preventDefault();
            input.focus();
            return;
        }
        input.value = input.value.trim();
    });
})();
