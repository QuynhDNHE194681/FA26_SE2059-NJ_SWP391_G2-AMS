"use strict";

// Tìm kiếm và lọc danh sách template ngay trên trang.
var searchInput = document.getElementById("template-search");
var subjectFilter = document.getElementById("template-subject-filter");
var statusFilter = document.getElementById("template-status-filter");
var templateRows = document.querySelectorAll(".template-list-row");
var noResults = document.getElementById("template-no-results");
var visibleCount = document.getElementById("template-result-count");
var filterButton = document.getElementById("template-filter-button");
var resetButton = document.getElementById("template-reset-button");

// Loc cac dong template theo tu khoa mon hoc va trang thai dang chon
function filterTemplates() {
    var searchText = searchInput.value.trim().toLowerCase();
    var selectedSubject = subjectFilter.value;
    var selectedStatus = statusFilter.value;
    var shown = 0;

    for (var i = 0; i < templateRows.length; i++) {
        var row = templateRows[i];
        var name = row.getAttribute("data-template-name").toLowerCase();
        var subject = row.getAttribute("data-subject");
        var status = row.getAttribute("data-status");
        var matches = name.indexOf(searchText) !== -1 || subject.toLowerCase().indexOf(searchText) !== -1;
        if (selectedSubject && subject !== selectedSubject) matches = false;
        if (selectedStatus && status !== selectedStatus) matches = false;
        row.hidden = !matches;
        if (matches) shown++;
    }
    visibleCount.textContent = shown;
    noResults.hidden = shown > 0;
}

// Loc lai khi nhap tu khoa doi lua chon hoac bam Filter
if (searchInput) searchInput.addEventListener("input", filterTemplates);
if (subjectFilter) subjectFilter.addEventListener("change", filterTemplates);
if (statusFilter) statusFilter.addEventListener("change", filterTemplates);
if (filterButton) filterButton.addEventListener("click", filterTemplates);
if (resetButton) {
    // Xoa bo loc va hien lai danh sach template
    resetButton.addEventListener("click", function () {
        searchInput.value = "";
        subjectFilter.value = "";
        statusFilter.value = "";
        filterTemplates();
    });
}

// Mở và đóng form tạo template.
var createDialog = document.getElementById("template-create-dialog");
var openDialogButton = document.getElementById("open-template-dialog");
var closeDialogButtons = document.querySelectorAll("[data-close-template-dialog]");

if (openDialogButton && createDialog) {
    // Mo hop thoai tao template neu trang co nut tuong ung
    openDialogButton.addEventListener("click", function () {
        createDialog.showModal();
    });
}
for (var j = 0; j < closeDialogButtons.length; j++) {
    // Dong hop thoai khi bam nut dong
    closeDialogButtons[j].addEventListener("click", function () {
        createDialog.close();
    });
}
if (createDialog) {
    // Dong hop thoai khi bam vao nen bao quanh noi dung
    createDialog.addEventListener("click", function (event) {
        if (event.target === createDialog) createDialog.close();
    });
}
