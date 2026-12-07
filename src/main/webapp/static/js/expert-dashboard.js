"use strict";

const expertFilters = document.getElementById("expert-filters");
if (expertFilters !== null) {
    const semester = document.getElementById("expert-semester");
    const subject = document.getElementById("expert-subject");
    // Gui lai bo loc khi nguoi dung chon ky hoc khac
    semester.addEventListener("change", function () {
        // Khi doi ky, bo mon cu va tai lai danh sach mon cua ky moi tu server
        subject.value = "";
        expertFilters.requestSubmit();
    });
}
