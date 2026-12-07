<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>

<!-- ============================================================ -->
<!-- MODAL: AUTO-GENERATE MULTIPLE GROUPS (RANDOM BATCH CREATION) -->
<!-- ============================================================ -->
<div class="modal-overlay" id="autoGroupModal" style="z-index: 1050;">
    <div class="modal-dialog" style="max-width: 820px; width: 95vw; max-height: 90vh; display: flex; flex-direction: column;">
        <div class="modal-header" style="background:#f8fafc; border-bottom: 1px solid #e2e8f0; padding: 18px 24px;">
            <div style="display: flex; align-items: center; gap: 12px;">
                <div style="width: 38px; height: 38px; border-radius: 8px; background: #e0e7ff; color: #4338ca; display: flex; align-items: center; justify-content: center;">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/>
                    </svg>
                </div>
                <div>
                    <h3 style="margin: 0; font-size: 17px; font-weight: 700; color: #1e293b;">
                        Auto-Generate Multiple Groups
                    </h3>
                    <p style="margin: 2px 0 0 0; font-size: 13px; color: #64748b;">
                        Automatically distribute unassigned students into groups for this assignment.
                    </p>
                </div>
            </div>
            <button type="button" class="modal-close" onclick="closeAutoGroupModal()" style="background: none; border: none; font-size: 24px; cursor: pointer; color: #94a3b8;">&times;</button>
        </div>

        <div class="modal-body" style="padding: 20px 24px; overflow-y: auto; flex: 1; display: flex; flex-direction: column; gap: 20px;">
            <form id="autoGroupForm" method="post" action="${pageContext.request.contextPath}/groups" style="display:none;">
                <input type="hidden" name="classId" value="${not empty classId ? classId : classItem.classId}">
                <input type="hidden" name="action" value="auto_generate">
                <input type="hidden" name="assignmentId" id="autoFormAssignmentId">
                <input type="hidden" name="groupsJson" id="autoFormGroupsJson">
            </form>

            <!-- Configuration Card -->
            <div style="background: #ffffff; border: 1px solid #e2e8f0; border-radius: 10px; padding: 16px 20px;">
                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-bottom: 16px;">
                    <div>
                        <label style="display: block; font-size: 13px; font-weight: 600; color: #334155; margin-bottom: 6px;">
                            Assignment Scope *
                        </label>
                        <select id="autoAsgSelect" class="form-control-select" onchange="onAutoAsgChanged()" style="width: 100%; padding: 8px 12px; border-radius: 6px; border: 1px solid #cbd5e1; font-size: 13.5px;" ${empty activeAssignments ? 'disabled' : ''}>
                            <option value="">-- Select Group Assignment * --</option>
                            <c:forEach var="asg" items="${activeAssignments != null ? activeAssignments : assignments}">
                                <option value="${asg.assignmentId}" ${selectedAssignmentId == asg.assignmentId && (empty expiredAssignmentIds || !expiredAssignmentIds.contains(asg.assignmentId)) ? 'selected' : ''}>
                                    <c:out value="${asg.title}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div>
                        <label style="display: block; font-size: 13px; font-weight: 600; color: #334155; margin-bottom: 6px;">
                            Group Name Prefix
                        </label>
                        <input type="text" id="autoGroupPrefix" value="Group " placeholder="e.g. Group " style="width: 100%; padding: 8px 12px; border-radius: 6px; border: 1px solid #cbd5e1; font-size: 13.5px; box-sizing: border-box;" ${empty activeAssignments ? 'disabled' : ''}>
                    </div>
                </div>

                <c:if test="${empty activeAssignments}">
                    <div style="background: #fffbeb; border: 1px solid #fef3c7; border-left: 4px solid #f59e0b; padding: 10px 14px; border-radius: 8px; font-size: 13px; color: #92400e; margin-bottom: 16px;">
                        ⚠️ No active group assignment is available to form groups. All group assignments have expired or none were created.
                    </div>
                </c:if>

                <!-- Available Student Summary Banner -->
                <div id="autoStudentSummaryBox" style="background: #eff6ff; border: 1px solid #bfdbfe; border-radius: 8px; padding: 10px 14px; font-size: 13px; color: #1e40af; display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px;">
                    <div>
                        <strong>Available students:</strong> <span id="autoAvailableCountText">0</span> unassigned in this assignment
                    </div>
                    <span id="autoTotalClassText" style="font-size: 12px; color: #3b82f6;">(Class total: ${students.size()})</span>
                </div>

                <!-- Split Options -->
                <div style="margin-bottom: 16px;">
                    <div style="font-size: 13px; font-weight: 600; color: #334155; margin-bottom: 8px;">
                        Split Mode:
                    </div>
                    <div style="display: flex; gap: 24px; flex-wrap: wrap;">
                        <label style="display: flex; align-items: center; gap: 8px; font-size: 13px; color: #334155; cursor: pointer;">
                            <input type="radio" name="autoSplitMode" value="BY_GROUP_COUNT" checked onchange="onAutoModeChanged()">
                            <span>By number of groups:</span>
                            <input type="number" id="autoNumGroupsInput" min="1" max="50" value="4" style="width: 60px; padding: 4px 8px; border: 1px solid #cbd5e1; border-radius: 6px; text-align: center; font-weight: 600;">
                            <span>groups</span>
                        </label>
                        <label style="display: flex; align-items: center; gap: 8px; font-size: 13px; color: #334155; cursor: pointer;">
                            <input type="radio" name="autoSplitMode" value="BY_STUDENTS_PER_GROUP" onchange="onAutoModeChanged()">
                            <span>By students per group:</span>
                            <input type="number" id="autoStudentsPerGroupInput" min="1" max="50" value="5" disabled style="width: 60px; padding: 4px 8px; border: 1px solid #cbd5e1; border-radius: 6px; text-align: center; font-weight: 600;">
                            <span>students/group</span>
                        </label>
                    </div>
                </div>

                <div style="display: flex; justify-content: flex-end;">
                    <button type="button" class="btn btn-primary" onclick="generateAutoGroupsPreview()" style="display: inline-flex; align-items: center; gap: 6px; padding: 8px 18px; font-weight: 600;">
                        Shuffle & Preview
                    </button>
                </div>
            </div>

            <!-- Preview Container -->
            <div id="autoPreviewArea" style="display: none;">
                <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px;">
                    <h4 style="margin: 0; font-size: 15px; font-weight: 700; color: #1e293b;">
                        Generated Groups (<span id="previewGroupCount">0</span> groups)
                    </h4>
                    <button type="button" class="btn btn-secondary btn-sm" onclick="generateAutoGroupsPreview()" style="display: inline-flex; align-items: center; gap: 4px; color: #4338ca; background: #eef2ff;">
                        Re-shuffle
                    </button>
                </div>
                <div id="autoGroupsPreviewGrid" style="display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: 14px; max-height: 280px; overflow-y: auto; padding: 4px;">
                    <!-- Rendered by JS -->
                </div>
            </div>
        </div>

        <div class="modal-footer" style="background:#f8fafc; border-top: 1px solid #e2e8f0; padding: 14px 24px; display: flex; justify-content: flex-end; gap: 10px;">
            <button type="button" class="btn btn-secondary" onclick="closeAutoGroupModal()">Cancel</button>
            <button type="button" class="btn btn-primary" id="btnConfirmAutoGroups" onclick="submitAutoGroups()" style="padding: 8px 20px; font-weight: 600;">
                Confirm & Save All Groups
            </button>
        </div>
    </div>
</div>

<script type="application/json" id="autoModalStudentsData">
<c:out value="${studentsJson}" escapeXml="false"/>
</script>
<script type="application/json" id="autoModalAsgGroupMapData">
<c:out value="${asgStudentGroupMapJson}" escapeXml="false"/>
</script>
<script type="application/json" id="autoModalExistingGroupNamesData">
<c:out value="${assignmentExistingGroupNamesJson}" escapeXml="false"/>
</script>

<script>
    const autoModalStudents = (function() {
        try {
            var raw = JSON.parse(document.getElementById('autoModalStudentsData').textContent || '[]');
            return raw.map(function(s) {
                return {
                    id: s.studentId,
                    name: s.fullName || s.username,
                    username: s.username,
                    email: s.email || ''
                };
            });
        } catch (e) {
            console.error('Error parsing students json', e);
            return [];
        }
    })();

    const autoModalAsgGroupMap = (function() {
        try {
            return JSON.parse(document.getElementById('autoModalAsgGroupMapData').textContent || '{}');
        } catch (e) {
            console.error('Error parsing asgGroupMap json', e);
            return {};
        }
    })();

    const autoModalExistingGroupNames = (function() {
        try {
            var raw = document.getElementById('autoModalExistingGroupNamesData');
            return raw ? JSON.parse(raw.textContent || '{}') : {};
        } catch (e) {
            console.error('Error parsing existing group names json', e);
            return {};
        }
    })();

    let generatedGroupsData = [];

    function openAutoGroupModal(defaultAsgId) {
        var modal = document.getElementById('autoGroupModal');
        if (!modal) return;
        var asgSelect = document.getElementById('autoAsgSelect');
        if (asgSelect) {
            var matched = false;
            if (defaultAsgId) {
                var targetOpt = asgSelect.querySelector('option[value="' + defaultAsgId + '"]');
                if (targetOpt) {
                    asgSelect.value = defaultAsgId;
                    matched = true;
                }
            }
            if (!matched) {
                var firstOpt = asgSelect.querySelector('option[value]:not([value=""])');
                asgSelect.value = firstOpt ? firstOpt.value : "";
            }
        }
        onAutoAsgChanged();
        modal.classList.add('open');
    }

    function closeAutoGroupModal() {
        var modal = document.getElementById('autoGroupModal');
        if (modal) modal.classList.remove('open');
    }

    function onAutoModeChanged() {
        var mode = document.querySelector('input[name="autoSplitMode"]:checked').value;
        var numInput = document.getElementById('autoNumGroupsInput');
        var perInput = document.getElementById('autoStudentsPerGroupInput');
        if (mode === 'BY_GROUP_COUNT') {
            numInput.disabled = false;
            perInput.disabled = true;
        } else {
            numInput.disabled = true;
            perInput.disabled = false;
        }
    }

    function getEligibleStudentsForAsg(asgId) {
        if (!asgId) return [];
        var assignedMap = autoModalAsgGroupMap[asgId] || {};
        return autoModalStudents.filter(function(stu) {
            return !assignedMap[stu.id];
        });
    }

    function onAutoAsgChanged() {
        var asgId = document.getElementById('autoAsgSelect').value;
        var countText = document.getElementById('autoAvailableCountText');
        var previewArea = document.getElementById('autoPreviewArea');

        if (!asgId) {
            countText.innerText = '0';
            if (previewArea) previewArea.style.display = 'none';
            generatedGroupsData = [];
            return;
        }

        var eligible = getEligibleStudentsForAsg(asgId);
        countText.innerText = eligible.length;
        if (previewArea) previewArea.style.display = 'none';
        generatedGroupsData = [];
    }

    function generateAutoGroupsPreview() {
        var asgId = document.getElementById('autoAsgSelect').value;
        if (!asgId) {
            alert('Please select an assignment scope.');
            return false;
        }

        var eligible = getEligibleStudentsForAsg(asgId);
        if (eligible.length === 0) {
            alert('No eligible unassigned students found for this assignment.');
            return false;
        }

        var rawPrefix = document.getElementById('autoGroupPrefix').value;
        var prefix = (rawPrefix !== null && rawPrefix !== undefined && rawPrefix.length > 0) ? rawPrefix : 'Group ';
        if (prefix.trim() === '') {
            prefix = 'Group ';
        } else {
            // If prefix ends without space, hyphen or underscore, add a trailing space for clean numbering (e.g. "Group " -> "Group 1")
            if (!prefix.endsWith(' ') && !prefix.endsWith('-') && !prefix.endsWith('_')) {
                prefix = prefix + ' ';
            }
        }
        var mode = document.querySelector('input[name="autoSplitMode"]:checked').value;
        var numGroups = 1;

        if (mode === 'BY_GROUP_COUNT') {
            numGroups = parseInt(document.getElementById('autoNumGroupsInput').value, 10);
            if (isNaN(numGroups) || numGroups < 1) {
                alert('Please enter a valid group count (>= 1).');
                return false;
            }
            if (numGroups > eligible.length) {
                numGroups = eligible.length;
            }
        } else {
            var perGroup = parseInt(document.getElementById('autoStudentsPerGroupInput').value, 10);
            if (isNaN(perGroup) || perGroup < 1) {
                alert('Please enter a valid group size (>= 1).');
                return false;
            }
            numGroups = Math.max(1, Math.ceil(eligible.length / perGroup));
        }

        // Shuffle eligible students using Fisher-Yates
        var shuffled = eligible.slice();
        for (var i = shuffled.length - 1; i > 0; i--) {
            var j = Math.floor(Math.random() * (i + 1));
            var temp = shuffled[i];
            shuffled[i] = shuffled[j];
            shuffled[j] = temp;
        }

        // Find existing group names for this assignment to avoid duplicates
        var existingNames = [];
        if (typeof autoModalExistingGroupNames !== 'undefined' && autoModalExistingGroupNames[asgId]) {
            existingNames = autoModalExistingGroupNames[asgId].slice();
        }
        if (typeof autoModalAsgGroupMap !== 'undefined' && autoModalAsgGroupMap[asgId]) {
            Object.values(autoModalAsgGroupMap[asgId]).forEach(function(gName) {
                if (gName && !existingNames.includes(gName)) {
                    existingNames.push(gName);
                }
            });
        }
        if (typeof groupsData !== 'undefined' && Array.isArray(groupsData)) {
            groupsData.forEach(function(g) {
                if (String(g.assignmentId) === String(asgId) && g.groupName) {
                    if (!existingNames.includes(g.groupName)) {
                        existingNames.push(g.groupName);
                    }
                }
            });
        }

        function isNameCollision(candidate, nameList) {
            var cNorm = candidate.toLowerCase().replace(/\s+/g, '');
            var cExact = candidate.toLowerCase().trim();
            return nameList.some(function(ex) {
                if (!ex) return false;
                var exNorm = ex.toLowerCase().replace(/\s+/g, '');
                var exExact = ex.toLowerCase().trim();
                return cNorm === exNorm || cExact === exExact;
            });
        }

        // Distribute round-robin or balanced into numGroups with collision-free naming
        var groups = [];
        var groupIdx = 1;
        for (var g = 0; g < numGroups; g++) {
            var gName = prefix + groupIdx;
            while (isNameCollision(gName, existingNames)) {
                groupIdx++;
                gName = prefix + groupIdx;
            }
            existingNames.push(gName);
            groupIdx++;

            groups.push({
                name: gName,
                students: [],
                studentIds: []
            });
        }

        for (var s = 0; s < shuffled.length; s++) {
            var targetGroupIdx = s % numGroups;
            groups[targetGroupIdx].students.push(shuffled[s]);
            groups[targetGroupIdx].studentIds.push(shuffled[s].id);
        }

        generatedGroupsData = groups;

        // Render preview
        var grid = document.getElementById('autoGroupsPreviewGrid');
        grid.innerHTML = '';
        groups.forEach(function(grp) {
            var card = document.createElement('div');
            card.style.cssText = 'background:#f8fafc; border:1px solid #e2e8f0; border-radius:8px; padding:12px; display:flex; flex-direction:column; gap:8px;';

            var head = document.createElement('div');
            head.style.cssText = 'display:flex; justify-content:space-between; align-items:center; border-bottom:1px solid #e2e8f0; padding-bottom:6px;';
            head.innerHTML = '<strong style="color:#1e293b; font-size:13.5px;">' + grp.name + '</strong>' +
                '<span class="badge" style="background:#e0e7ff; color:#3730a3; font-size:11px; font-weight:600;">' + grp.students.length + ' members</span>';
            card.appendChild(head);

            var list = document.createElement('div');
            list.style.cssText = 'display:flex; flex-direction:column; gap:4px; max-height:120px; overflow-y:auto; font-size:12px;';
            grp.students.forEach(function(stu) {
                var item = document.createElement('div');
                item.style.cssText = 'display:flex; align-items:center; gap:6px; color:#475569;';
                item.innerHTML = '<span style="width:6px; height:6px; border-radius:50%; background:#3b82f6; display:inline-block;"></span>' +
                    '<span style="font-weight:600; color:#1e293b;">' + stu.name + '</span>' +
                    '<span style="color:#94a3b8; font-size:11px;">(' + stu.username + ')</span>';
                list.appendChild(item);
            });
            card.appendChild(list);

            grid.appendChild(card);
        });

        document.getElementById('previewGroupCount').innerText = groups.length;
        document.getElementById('autoPreviewArea').style.display = 'block';
        return true;
    }

    function submitAutoGroups() {
        var asgId = document.getElementById('autoAsgSelect').value;
        if (!asgId) {
            alert('Please select an assignment scope.');
            return;
        }

        // If preview has not been generated yet, generate preview automatically first
        if (!generatedGroupsData || generatedGroupsData.length === 0) {
            var ok = generateAutoGroupsPreview();
            if (!ok || !generatedGroupsData || generatedGroupsData.length === 0) {
                return;
            }
        }

        var payload = generatedGroupsData.map(function(g) {
            return {
                name: g.name,
                studentIds: g.studentIds
            };
        });

        var form = document.getElementById('autoGroupForm');
        if (!form) {
            form = document.createElement('form');
            form.id = 'autoGroupForm';
            form.method = 'POST';
            form.action = '${pageContext.request.contextPath}/groups';
            document.body.appendChild(form);

            var inClass = document.createElement('input');
            inClass.type = 'hidden';
            inClass.name = 'classId';
            inClass.value = '${not empty classId ? classId : classItem.classId}';
            form.appendChild(inClass);

            var inAction = document.createElement('input');
            inAction.type = 'hidden';
            inAction.name = 'action';
            inAction.value = 'auto_generate';
            form.appendChild(inAction);

            var inAsg = document.createElement('input');
            inAsg.type = 'hidden';
            inAsg.name = 'assignmentId';
            inAsg.id = 'autoFormAssignmentId';
            form.appendChild(inAsg);

            var inJson = document.createElement('input');
            inJson.type = 'hidden';
            inJson.name = 'groupsJson';
            inJson.id = 'autoFormGroupsJson';
            form.appendChild(inJson);
        }

        var asgInput = document.getElementById('autoFormAssignmentId');
        if (asgInput) asgInput.value = asgId;
        var jsonInput = document.getElementById('autoFormGroupsJson');
        if (jsonInput) jsonInput.value = JSON.stringify(payload);

        var confirmBtn = document.getElementById('btnConfirmAutoGroups');
        if (confirmBtn) {
            confirmBtn.disabled = true;
            confirmBtn.innerText = 'Saving groups...';
        }

        form.submit();
    }
</script>
