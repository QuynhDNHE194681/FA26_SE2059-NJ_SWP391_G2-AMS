// Khoi tao kiem tra bieu mau tao template khi trang co form
(() => {
    "use strict";
    const form = document.getElementById("create-template-form");
    if (!form) return;
    const rows = document.getElementById("rubric-criteria");
    const totalOutput = document.getElementById("rubric-total");
    const totalError = document.getElementById("rubric-total-error");
    const fieldError = document.getElementById("rubric-field-error");
    const add = document.getElementById("add-criterion");
    let attempted = false;
    const touched = new WeakSet();
    // Kiem tra bang JavaScript de hien loi ngay duoi truong nhap
    form.noValidate = true;
    // Hien loi cho truong da roi con tro hoac sau lan bam luu dau tien
    function showFieldErrors() {
        form.querySelectorAll('input:not([type="hidden"]), textarea, select').forEach((input, index) => {
            let error = input.parentElement.querySelector(".template-field-error");
            if (!error) {
                error = document.createElement("span");
                error.className = "template-field-error";
                error.setAttribute("role", "alert");
                input.insertAdjacentElement("afterend", error);
            }
            // Gan thong bao voi o nhap de trinh doc man hinh doc duoc loi
            error.id = `template-field-error-${index}`;
            input.setAttribute("aria-describedby", error.id);
            let message = "";
            if (attempted || touched.has(input)) {
                if (input.validity.customError) message = input.validationMessage;
                else if (input.validity.badInput) message = "Enter a valid number.";
                else if (input.validity.valueMissing || !input.value.trim()) {
                    const requiredMessages = {
                        name: "Enter a template name.",
                        subjectId: "Select a subject.",
                        description: "Enter a description.",
                        status: "Select availability.",
                        criterionName: "Enter a criterion name.",
                        criterionPoints: "Enter criterion points.",
                    };
                    message = requiredMessages[input.name] || "This field is required.";
                } else if (input.validity.rangeUnderflow || input.validity.rangeOverflow || input.validity.stepMismatch)
                    message = "Enter points greater than 0 and at most 10, with up to two decimal places.";
                else if (input.validity.tooLong) message = `Enter no more than ${input.maxLength} characters.`;
            }
            error.textContent = message ? "* " + message : "";
            error.hidden = !message;
            input.setAttribute("aria-invalid", message ? "true" : "false");
        });
    }
    // Doi diem sang so nguyen theo don vi mot phan tram diem de cong tong chinh xac
    const pointsInHundredths = (value) =>
        /^(?:0|[1-9]\d?)(?:\.\d{1,2})?$/.test(value) ? Math.round(Number(value) * 100) : null;
    // Kiem tra ten tieu chi va diem tuy tung dong roi kiem tra tong bang 10
    function validateRubric() {
        let total = 0;
        let validPoints = true;
        const names = new Set();
        let message = "";
        rows.querySelectorAll(".rubric-row").forEach((row) => {
            const name = row.querySelector('[name="criterionName"]');
            const points = row.querySelector('[name="criterionPoints"]');
            name.setCustomValidity("");
            points.setCustomValidity("");
            const key = name.value.trim().toLowerCase();
            if (!key) name.setCustomValidity("Enter a criterion name.");
            else if (names.has(key)) {
                name.setCustomValidity("Criterion names must be unique.");
                message = "Criterion names must be unique.";
            }
            names.add(key);
            const amount = pointsInHundredths(points.value);
            if (amount === null || amount <= 0 || amount > 1000) {
                points.setCustomValidity("Enter points greater than 0 and at most 10, with up to two decimal places.");
                validPoints = false;
            }
            if (amount !== null) total += amount;
        });
        const validTotal = validPoints && total === 1000;
        totalOutput.textContent = `Total: ${Number((total / 100).toFixed(2))} / 10`;
        totalOutput.classList.toggle("rubric-error", attempted && !validTotal);
        totalError.hidden = !attempted || validTotal;
        totalError.textContent = totalError.hidden
            ? ""
            : "The total is incorrect. Please recalculate the points so the total equals 10.";
        fieldError.hidden = !attempted || !message;
        fieldError.textContent = message;
        // Giu so dong tieu chi tu 1 den 30
        add.disabled = rows.children.length >= 30;
        rows.querySelectorAll(".rubric-remove").forEach((button) => {
            button.disabled = rows.children.length <= 1;
        });
        return validTotal;
    }
    // Them dong tieu chi rong va dua con tro den dong moi
    add.addEventListener("click", () => {
        if (rows.children.length >= 30) return;
        const row = document.getElementById("rubric-row-template").content.cloneNode(true);
        rows.append(row);
        validateRubric();
        rows.lastElementChild.querySelector("input").focus();
    });
    // Xoa dong theo nut Remove ke ca voi cac dong vua them
    rows.addEventListener("click", (event) => {
        const button = event.target.closest(".rubric-remove");
        if (button && rows.children.length > 1) {
            button.closest(".rubric-row").remove();
            validateRubric();
        }
    });
    // Cap nhat tong diem va loi trong luc nguoi dung nhap
    form.addEventListener("input", () => {
        validateRubric();
        showFieldErrors();
    });
    // Kiem tra lai sau khi lua chon hoac gia tri thay doi
    form.addEventListener("change", () => {
        validateRubric();
        showFieldErrors();
    });
    // Danh dau truong da duoc tuong tac khi nguoi dung roi o de hien loi neu co
    form.addEventListener("focusout", (event) => {
        if (!event.target.matches('input:not([type="hidden"]), textarea, select')) return;
        touched.add(event.target);
        validateRubric();
        showFieldErrors();
    });
    // Khi bam Save Template kiem tra toan bo form va chan POST neu co loi
    form.addEventListener("submit", (event) => {
        attempted = true;
        const correctTotal = validateRubric();
        showFieldErrors();
        const invalid = form.querySelector('[aria-invalid="true"]');
        if (!correctTotal || invalid || !form.checkValidity()) {
            event.preventDefault();
            if (!correctTotal) totalOutput.scrollIntoView({ block: "center", behavior: "smooth" });
            else if (invalid) invalid.focus();
        }
    });
    // Hien tong diem ban dau tu cac tieu chi co san
    validateRubric();
})();
