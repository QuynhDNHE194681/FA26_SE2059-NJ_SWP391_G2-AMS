/**
 * Dieu khien bieu mau dang ky, CAPTCHA va nut gui lai ma xac minh
 *
 * Tong quan: cac ham xu ly su kien an/hien mat khau, tao CAPTCHA moi
 * kiem tra du lieu bieu mau va cap nhat thoi gian cho gui lai ma
 */
"use strict";

/**
 * Doi trang thai hien thi mat khau cua nut vua bam
 *
 * Cac phan xu ly trong ham
 * - Doc o nhap theo data-toggle
 * - Doi password/text va cap nhat aria-label, aria-pressed
 */
// author: HuyLQ
function togglePassword(event) {
    const button = event.currentTarget;
    const inputId = button.dataset.toggle;
    const input = document.getElementById(inputId);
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

const toggleButtons = document.querySelectorAll("[data-toggle]");
// Gan cung cach an hien cho cac o mat khau tren trang
for (let index = 0; index < toggleButtons.length; index++) {
    toggleButtons[index].addEventListener("click", togglePassword);
}
const refresh = document.getElementById("refresh-captcha");

/**
 * Gui yeu cau lam moi CAPTCHA
 *
 * Cac phan xu ly trong ham
 * - Khoa nut, lay CSRF va gui POST toi URL trong data-url
 * - Phan hoi thanh cong: cap nhat CAPTCHA, xoa o nhap va loi cu
 * - Gui loi: hien thong bao; cuoi cung luon mo lai nut
 */
async function refreshCaptcha() {
    refresh.disabled = true;
    try {
        const csrfInput = document.querySelector("[name=csrfToken]");
        const requestBody = new URLSearchParams();
        requestBody.set("csrfToken", csrfInput.value);
        const requestOptions = {
            method: "POST",
            credentials: "same-origin",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: requestBody,
        };
        const response = await fetch(refresh.dataset.url, requestOptions);
        if (!response.ok) {
            throw new Error("Could not refresh CAPTCHA");
        }
        const newCaptcha = await response.text();
        document.getElementById("captcha-value").textContent = newCaptcha;
        document.getElementById("captcha").value = "";
        document.getElementById("captcha-error").textContent = "";
        document.getElementById("captcha").removeAttribute("aria-invalid");
    } catch (error) {
        document.getElementById("captcha-error").textContent = "Could not refresh CAPTCHA. Reload the page.";
    } finally {
        refresh.disabled = false;
    }
}
// CAPTCHA TAM TAT: bat lai listener nay cung khoi CAPTCHA trong JSP va Service
// if (refresh !== null) {
//     refresh.addEventListener("click", refreshCaptcha);
// }
const register = document.getElementById("register-form");
if (register !== null) {
    register.noValidate = true;
    const fullName = document.getElementById("fullName");
    const username = document.getElementById("username");
    const email = document.getElementById("email");
    const password = document.getElementById("password");
    const confirm = document.getElementById("confirmPassword");
    // const captcha = document.getElementById("captcha"); // CAPTCHA tạm tắt.
    const terms = register.elements.agreeTerms;
    // const fields = [fullName, username, email, password, confirm, captcha, terms];
    const fields = [fullName, username, email, password, confirm, terms];
    let submitted = false;

    /**
     * Kiem tra mot truong dang ky va tra thong bao loi
     *
     * Cac phan xu ly trong ham
     * - Ho ten: bat buoc, toi da 100 ky tu; username: 3–50 chu/so
     * - Email: Gmail hop le va khong qua 100 ky tu
     * - Mat khau: 8–32 ky tu, co hoa/thuong/so, toi da 72 byte; xac nhan phai khop
     * - Dieu khoan phai duoc chon; nhanh kiem tra CAPTCHA dang tam comment
     * - Truong hop le tra chuoi rong
     */
    // author: HuyLQ
    function messageFor(input) {
        const value = input.value;
        if (input === fullName) {
            const name = value.trim();
            if (name === "") {
                return "Enter your full name.";
            }
            if (name.length > 100) {
                return "Full name must be 100 characters or fewer.";
            }
        } else if (input === username) {
            if (value === "") {
                return "Enter a username.";
            }
            // Bieu thuc nay cho phep 3–50 chu cai tieng Anh hoac chu so
            const usernamePattern = /^[A-Za-z0-9]{3,50}$/;
            if (!usernamePattern.test(value)) {
                return "Use 3-50 English letters or numbers.";
            }
        } else if (input === email) {
            if (value === "") {
                return "Enter a Gmail address.";
            }
            // Kiem tra dinh dang Gmail, khong phan biet chu hoa/thuong
            const gmailPattern = /^[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*@gmail\.com$/i;
            if (value.length > 100 || !gmailPattern.test(value)) {
                return "Enter a valid Gmail address.";
            }
        } else if (input === password) {
            if (value === "") {
                return "Enter a password.";
            }
            // Giu cung quy tac voi Java: 8–32 ky tu, co chu thuong, chu hoa va so; toi da 72 byte UTF-8
            const passwordPattern = /^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9]).{8,32}$/s;
            const encoder = new TextEncoder();
            const passwordBytes = encoder.encode(value);
            if (!passwordPattern.test(value) || passwordBytes.length > 72) {
                return "Use 8-32 characters with uppercase, lowercase and a number.";
            }
        } else if (input === confirm) {
            if (value === "") {
                return "Confirm your password.";
            }
            if (value !== password.value) {
                return "Passwords do not match.";
            }
            // CAPTCHA TAM TAT: bo comment nhanh nay khi bat lai const captcha va fields cu
            // } else if (input === captcha) {
            //     if (value === "") {
            //         return "Enter the CAPTCHA.";
            //     }
            //     const captchaOutput = document.getElementById("captcha-value");
            //     const expectedCaptcha = captchaOutput.textContent.trim();
            //     if (value !== expectedCaptcha) {
            //         return "CAPTCHA does not match.";
            //     }
        } else if (!terms.checked) {
            return "Agree to the terms to continue.";
        }
        return "";
    }

    /**
     * Kiem tra va hien thi loi cho mot o nhap
     *
     * Cac phan xu ly trong ham
     * - Goi messageFor(), gan thong bao vao phan tu input.name + "-error".
     * - Co loi: dat aria-invalid va tra false; khong loi: xoa thuoc tinh va tra true
     */
    // author: HuyLQ
    function validateField(input) {
        const message = messageFor(input);
        const errorId = input.name + "-error";
        const errorElement = document.getElementById(errorId);
        errorElement.textContent = message;
        if (message !== "") {
            input.setAttribute("aria-invalid", "true");
            return false;
        } else {
            input.removeAttribute("aria-invalid");
            return true;
        }
    }

    /**
     * Kiem tra lai truong khi nguoi dung thay doi du lieu
     *
     * Cac phan xu ly trong ham
     * - Neu da submit hoac truong dang co loi thi validate lai
     * - Neu dang sua password va da nhap xac nhan thi kiem tra lai xac nhan
     */
    // author: HuyLQ
    function handleFieldChange(event) {
        const input = event.currentTarget;
        const errorId = input.name + "-error";
        const currentMessage = document.getElementById(errorId).textContent;
        if (submitted || currentMessage !== "") {
            validateField(input);
        }
        if (input === password && confirm.value !== "") {
            validateField(confirm);
        }
    }

    // Theo doi thay doi du lieu de kiem tra lai truong khi can
    for (let index = 0; index < fields.length; index++) {
        const input = fields[index];
        let eventName = "input";
        if (input === terms) {
            eventName = "change";
        }
        input.addEventListener(eventName, handleFieldChange);
    }

    /**
     * Kiem tra toan bo form truoc khi gui dang ky
     *
     * Cac phan xu ly trong ham
     * - Danh dau da submit, duyet cac truong va nho o loi dau tien
     * - Co loi: event.preventDefault() va focus o do
     * - Tat ca hop le: de trinh duyet tiep tuc gui POST theo form
     */
    // author: HuyLQ
    function handleRegisterSubmit(event) {
        submitted = true;
        let firstInvalidInput = null;
        // Kiem tra tung o, dong thoi ghi nho o loi dau tien de dua con tro ve do
        for (let index = 0; index < fields.length; index++) {
            const input = fields[index];
            const valid = validateField(input);
            if (!valid && firstInvalidInput === null) {
                firstInvalidInput = input;
            }
        }
        if (firstInvalidInput !== null) {
            event.preventDefault();
            firstInvalidInput.focus();
        }
    }
    // Chay kiem tra tat ca cac truong khi nguoi dung gui form
    register.addEventListener("submit", handleRegisterSubmit);
}
const resend = document.getElementById("resend");
// Chi dem nguoc tren trang co nut gui lai ma
if (resend !== null) {
    /**
     * Cap nhat dem nguoc cua nut Resend
     *
     * Cac phan xu ly trong ham
     * - Doc thoi diem cho gui lai va tinh so giay con cho, khong nho hon 0
     * - Con cho: khoa nut va hien so giay; het cho: mo nut Resend Code
     */
    // author: HuyLQ
    function update() {
        let resendAfter = 0;
        if (resend.dataset.until) {
            resendAfter = Number(resend.dataset.until);
        }
        const remainingMillis = resendAfter - Date.now();
        let seconds = Math.ceil(remainingMillis / 1000);
        if (seconds < 0) {
            seconds = 0;
        }
        if (seconds > 0) {
            resend.disabled = true;
            resend.textContent = "Resend after " + seconds + "s";
        } else {
            resend.disabled = false;
            resend.textContent = "Resend Code";
        }
    }
    update();
    setInterval(update, 1000);
}
