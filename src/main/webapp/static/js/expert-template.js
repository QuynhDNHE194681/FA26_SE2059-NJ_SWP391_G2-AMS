"use strict";

// Theo doi thay doi chua luu tren form sua template
const templateEditForm = document.querySelector(".expert-edit-form");
if (templateEditForm !== null) {
    const templateFields = [
        document.getElementById("template-name"),
        document.getElementById("template-description"),
        document.getElementById("template-rubric"),
        document.getElementById("template-status"),
    ];
    const originalValues = [];
    const saveStatus = document.getElementById("template-save-status");
    let isSubmitting = false;
    let leaveWarningEnabled = false;

    // Luu gia tri ban dau de so sanh khi nguoi dung chinh sua
    for (let index = 0; index < templateFields.length; index++) {
        originalValues.push(templateFields[index].value);
    }

    // So sánh với dữ liệu lúc mở trang; sửa rồi đổi lại như cũ thì không còn cảnh báo.
    function hasUnsavedTemplateChanges() {
        for (let index = 0; index < templateFields.length; index++) {
            if (templateFields[index].value !== originalValues[index]) {
                return true;
            }
        }
        return false;
    }

    // Trình duyệt tự hiển thị hộp xác nhận khi đóng tab, tải lại hoặc chuyển trang.
    // Nội dung hộp xác nhận do trình duyệt quyết định, JavaScript không tự đặt được.
    function confirmTemplateLeave(event) {
        if (!isSubmitting && hasUnsavedTemplateChanges()) {
            event.preventDefault();
            event.returnValue = "";
        }
    }

    // Cap nhat thong bao chua luu va bat hoac tat canh bao roi trang
    function updateTemplateSaveStatus() {
        const changed = hasUnsavedTemplateChanges();
        if (changed) {
            saveStatus.textContent = "You have unsaved changes.";
        } else {
            saveStatus.textContent = "";
        }

        // Chỉ đăng ký cảnh báo khi cần, tránh làm phiền người dùng chưa sửa dữ liệu.
        if (changed && !isSubmitting && !leaveWarningEnabled) {
            window.addEventListener("beforeunload", confirmTemplateLeave);
            leaveWarningEnabled = true;
        } else if ((!changed || isSubmitting) && leaveWarningEnabled) {
            window.removeEventListener("beforeunload", confirmTemplateLeave);
            leaveWarningEnabled = false;
        }
    }

    for (let index = 0; index < templateFields.length; index++) {
        templateFields[index].addEventListener("input", updateTemplateSaveStatus);
        templateFields[index].addEventListener("change", updateTemplateSaveStatus);
    }

    // Tat canh bao roi trang khi form dang duoc gui
    templateEditForm.addEventListener("submit", function () {
        isSubmitting = true;
        updateTemplateSaveStatus();
    });

    // Khi quay lại bằng Back/Forward, kiểm tra lại trạng thái form mà trình duyệt phục hồi.
    window.addEventListener("pageshow", function () {
        isSubmitting = false;
        updateTemplateSaveStatus();
    });
}
