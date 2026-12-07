// Quan ly cac dong noi dung trong tung muc scope
(() => {
    const sections = [...document.querySelectorAll(".scope-item-section")];
    // Doc ten muc de dat nhan ho tro trinh doc man hinh
    const titleFor = (section) => section.querySelector("h3").textContent;
    // Hien hoac an thong bao loi cua tung muc
    const showError = (section, message) => {
        const output = section.querySelector(".scope-item-error");
        output.textContent = message;
        output.hidden = !message;
    };
    // Cap nhat so thu tu va nhan o nhap sau khi them hoac xoa dong
    const renumber = (section) => {
        section.querySelectorAll(".scope-item-row").forEach((row, index) => {
            row.querySelector(".scope-item-number").textContent = `${index + 1}.`;
            row.querySelector("input").setAttribute("aria-label", `${titleFor(section)} item ${index + 1}`);
        });
    };
    // Kiem tra so dong gioi han do dai va cac dong bo trong trong tung muc
    const validate = (section) => {
        const inputs = [...section.querySelectorAll("input")];
        inputs.forEach((input) => input.removeAttribute("aria-invalid"));
        const optionalEmpty = inputs.length <= 1 && inputs.every((input) => !input.value.trim());
        const blank = optionalEmpty ? null : inputs.find((input) => !input.value.trim());
        const length = inputs.map((input) => input.value.trim()).join("\n").length;
        let error = "";
        if (inputs.length > 50) error = "You can add up to 50 items.";
        else if (blank) {
            blank.setAttribute("aria-invalid", "true");
            error = "Enter text for each item or remove the empty item.";
        } else if (length > Number(section.dataset.max)) {
            error = `Total content must not exceed ${section.dataset.max} characters.`;
        }
        showError(section, error);
        return !error;
    };
    sections.forEach((section) => {
        // Tao dong nhap moi va gan ten bien de form gui dung danh sach
        section.querySelector(".scope-add-item").addEventListener("click", () => {
            if (section.querySelectorAll("input").length >= 50) {
                showError(section, "You can add up to 50 items.");
                return;
            }
            const row = document.createElement("div");
            row.className = "scope-item-row";
            const number = document.createElement("span");
            number.className = "scope-item-number";
            const input = document.createElement("input");
            input.type = "text";
            input.name = section.dataset.items;
            input.maxLength = Number(section.dataset.max);
            const remove = document.createElement("button");
            remove.type = "button";
            remove.className = "btn btn-secondary scope-remove-item";
            remove.setAttribute("aria-label", "Remove item");
            remove.textContent = "×";
            row.append(number, input, remove);
            section.querySelector(".scope-item-list").append(row);
            renumber(section);
            input.focus();
        });
        // Xoa dong vua chon roi danh so va kiem tra lai muc
        section.addEventListener("click", (event) => {
            const remove = event.target.closest(".scope-remove-item");
            if (!remove) return;
            remove.closest(".scope-item-row").remove();
            renumber(section);
            validate(section);
        });
        // Kiem tra lai trong luc sua neu muc dang hien loi
        section.addEventListener("input", () => {
            if (!section.querySelector(".scope-item-error").hidden) validate(section);
        });
    });
    if (sections.length) {
        // Chan POST va dua focus den muc loi dau tien neu co muc khong hop le
        sections[0].closest("form").addEventListener("submit", (event) => {
            const results = sections.map(validate);
            if (results.some((valid) => !valid)) {
                event.preventDefault();
                sections[results.indexOf(false)].querySelector('[aria-invalid="true"], input, button')?.focus();
            }
        });
    }
})();
