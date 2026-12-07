/* Phân trang phía trình duyệt cho các bảng danh sách đang hiển thị trong ứng dụng. */
(function () {
    const pageSize = 10;
    const tableConfigs = [
        { table: '#logTable', search: '#logSearchInput', label: 'work logs', filters: [{ selector: '#taskFilter', attribute: 'data-task', all: 'ALL' }] },
        { table: '#classDirectoryTable', search: 'form.filter-bar input[name="keyword"]', label: 'classes' },
        { table: '#studentsTable', search: '#studentSearch', label: 'students' },
        { table: '#groupsTable', search: '#groupSearchInput', label: 'groups', filters: [{ selector: '#statusFilterSelect', attribute: 'data-status', all: '' }] },
        { table: '#groupsTable', search: '#groupSearch', label: 'groups' },
        { table: '#scopeTable', search: '#scopeSearchInput', label: 'scopes', filters: [{ selector: '#scopeTypeFilter', attribute: 'data-type', all: 'ALL' }, { selector: '#scopeStatusFilter', attribute: 'data-status', all: 'ALL' }] },
        { table: '#scopeDetailTasksTable', label: 'tasks' },
        { table: '#assignmentTable', search: 'form.filter-bar input[name="search"]', label: 'assignments' },
        { table: '#submissionTable', label: 'submissions' },
        { table: '#taskTable', search: '#taskSearchInput', label: 'tasks' },
        { table: '#semestersTable', label: 'semesters' },
        { table: '#subjectsTable', search: '#subjectFilterInput', label: 'subjects' },
        { table: '.activity-table', label: 'activities' }
    ];

    function isPlaceholderRow(row) {
        return Array.from(row.cells).some(function (cell) {
            return cell.colSpan > 1;
        });
    }

    function createButton(page, currentPage, onClick) {
        const button = document.createElement('button');
        button.type = 'button';
        button.textContent = String(page);
        button.setAttribute('aria-label', 'Page ' + page);
        if (page === currentPage) button.setAttribute('aria-current', 'page');
        button.style.cssText = 'min-width:32px;height:32px;padding:0 8px;border:1px solid var(--border-color);border-radius:6px;background:' + (page === currentPage ? 'var(--color-blue)' : 'white') + ';color:' + (page === currentPage ? 'white' : 'var(--text-primary)') + ';cursor:pointer;';
        button.addEventListener('click', onClick);
        return button;
    }

    function install(config) {
        const table = document.querySelector(config.table);
        if (!table || !table.tBodies.length) return;
        if (table.dataset.paginated === 'true') return;
        table.dataset.paginated = 'true';

        const tbody = table.tBodies[0];
        const allRows = Array.from(tbody.rows);
        const dataRows = allRows.filter(function (row) { return !isPlaceholderRow(row); });
        const placeholderRows = allRows.filter(isPlaceholderRow);
        const input = config.search ? document.querySelector(config.search) : null;
        let currentPage = 1;

        const footer = document.createElement('div');
        footer.className = 'table-pagination-footer';
        footer.style.cssText = 'padding:16px 24px;border-top:1px solid var(--border-color);display:flex;align-items:center;justify-content:space-between;gap:12px;font-size:13.5px;color:var(--text-muted);';

        const total = document.createElement('span');
        total.innerHTML = 'Total <strong style="color:var(--text-primary);">' + dataRows.length + '</strong> records';
        const right = document.createElement('div');
        right.style.cssText = 'display:flex;align-items:center;justify-content:flex-end;gap:14px;flex-wrap:wrap;';
        const summary = document.createElement('span');
        const navigation = document.createElement('nav');
        navigation.setAttribute('aria-label', 'Table pages');
        navigation.style.cssText = 'display:flex;align-items:center;gap:4px;';
        right.append(summary, navigation);
        footer.append(total, right);

        const noResultsRow = document.createElement('tr');
        noResultsRow.style.display = 'none';
        noResultsRow.innerHTML = '<td colspan="' + Math.max(1, table.tHead ? table.tHead.rows[0].cells.length : 1) + '" style="text-align:center;padding:40px;color:var(--text-muted);">No records match the current filters.</td>';
        if (dataRows.length > 0) tbody.appendChild(noResultsRow);

        const responsive = table.closest('.table-responsive');
        if (responsive) responsive.insertAdjacentElement('afterend', footer);
        else table.insertAdjacentElement('afterend', footer);

        function render(resetPage) {
            if (resetPage) currentPage = 1;
            const query = input ? input.value.trim().toLocaleLowerCase() : '';
            const matchingRows = dataRows.filter(function (row) {
                const matchesQuery = query === '' || row.textContent.toLocaleLowerCase().includes(query);
                const matchesFilters = (config.filters || []).every(function (filter) {
                    const control = document.querySelector(filter.selector);
                    return !control || control.value === filter.all || (row.getAttribute(filter.attribute) || '') === control.value;
                });
                return matchesQuery && matchesFilters;
            });
            const pageCount = Math.max(1, Math.ceil(matchingRows.length / pageSize));
            currentPage = Math.min(currentPage, pageCount);
            const start = (currentPage - 1) * pageSize;

            dataRows.forEach(function (row) { row.style.display = 'none'; });
            matchingRows.slice(start, start + pageSize).forEach(function (row) { row.style.display = ''; });
            placeholderRows.forEach(function (row) { row.style.display = dataRows.length === 0 ? '' : 'none'; });
            noResultsRow.style.display = dataRows.length > 0 && matchingRows.length === 0 ? '' : 'none';

            if (matchingRows.length === 0 && dataRows.length > 0) {
                summary.textContent = 'Showing 0 of ' + dataRows.length + ' ' + config.label;
            } else if (matchingRows.length === 0) {
                summary.textContent = 'Showing all available ' + config.label;
            } else {
                summary.textContent = 'Showing ' + (start + 1) + '–' + Math.min(start + pageSize, matchingRows.length) + ' of ' + matchingRows.length + ' ' + config.label;
            }

            navigation.replaceChildren();
            if (pageCount > 1) {
                for (let page = 1; page <= pageCount; page++) {
                    navigation.appendChild(createButton(page, currentPage, function () {
                        currentPage = page;
                        render(false);
                    }));
                }
            }
        }

        if (input) input.addEventListener('input', function () { render(true); });
        (config.filters || []).forEach(function (filter) {
            const control = document.querySelector(filter.selector);
            if (control) control.addEventListener('change', function () { render(true); });
        });
        render(false);
    }

    function initialize() {
        tableConfigs.forEach(install);
    }
    window.reinitTablePagination = initialize;

    if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', initialize);
    else initialize();
})();
