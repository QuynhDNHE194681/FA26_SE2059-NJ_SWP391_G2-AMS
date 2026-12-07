package com.example.ams.service;

import com.example.ams.dao.AssignmentScopeDAO;
import com.example.ams.dao.GroupDAO;
import com.example.ams.dto.GroupFormDTO;
import com.example.ams.entity.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

/**
 * Service xử lý các nghiệp vụ quản lý nhóm sinh viên (Group Management) trong lớp học.
 *
 * @author QuynhDNHE194681
 */
public class GroupService {

    private final GroupDAO groupDAO = new GroupDAO();
    private final AssignmentScopeDAO assignmentScopeDAO = new AssignmentScopeDAO();
    private final com.example.ams.dao.AssignmentDAO assignmentDAO = new com.example.ams.dao.AssignmentDAO();

    /**
     * Xác định trạng thái ban đầu của nhóm dựa vào thời hạn của Assignment:
     * - Quá hạn hoặc Assignment đã COMPLETED/CLOSED -> COMPLETED
     * - Chưa tới ngày bắt đầu hoặc Assignment PLANNED/UPCOMING -> PLANNED
     * - Đang diễn ra -> ACTIVE
     */
    public String resolveInitialGroupStatus(int assignmentId) {
        if (assignmentId <= 0) return "ACTIVE";
        try {
            Assignment asg = assignmentDAO.findById(assignmentId);
            if (asg != null) {
                java.time.LocalDateTime now = java.time.LocalDateTime.now();
                if ((asg.getDueDate() != null && now.isAfter(asg.getDueDate()))
                        || "COMPLETED".equalsIgnoreCase(asg.getStatus())
                        || "CLOSED".equalsIgnoreCase(asg.getStatus())) {
                    return "COMPLETED";
                } else if ((asg.getStartDate() != null && now.isBefore(asg.getStartDate()))
                        || "PLANNED".equalsIgnoreCase(asg.getStatus())
                        || "UPCOMING".equalsIgnoreCase(asg.getStatus())) {
                    return "PLANNED";
                }
            }
        } catch (Exception ignored) {}
        return "ACTIVE";
    }

    /**
     * Lấy danh sách các nhóm trong một lớp kèm thông tin thành viên của từng nhóm.
     *
     * @author QuynhDNHE194681
     */
    public List<Group> listGroups(int classId) throws SQLException {
        List<Group> list = groupDAO.findByClass(classId);
        for (Group g : list) {
            if (g.getGroupId() != null) {
                g.setMembers(groupDAO.findStudentsByGroup(g.getGroupId()));
            }
        }
        return list;
    }

    /**
     * Lấy thông tin chi tiết một nhóm theo groupId kèm danh sách thành viên.
     *
     * @author QuynhDNHE194681
     */
    public Group getGroup(int groupId) throws SQLException {
        Group g = groupDAO.findById(groupId);
        if (g != null) {
            g.setMembers(groupDAO.findStudentsByGroup(groupId));
        }
        return g;
    }

    /**
     * Lấy ánh xạ studentId (user_id) -> danh sách tên các nhóm mà sinh viên thuộc về trong lớp.
     *
     * @author QuynhDNHE194681
     */
    public java.util.Map<Integer, java.util.List<String>> getStudentGroupMap(int classId) throws SQLException {
        return groupDAO.findStudentGroupMapByClass(classId);
    }

    public java.util.Map<Integer, java.util.Map<Integer, String>> getAssignmentStudentGroupMap(int classId) throws SQLException {
        return groupDAO.findAssignmentStudentGroupMap(classId);
    }

    /**
     * Xóa nhóm theo groupId. Chỉ xóa được khi nhóm chưa bắt đầu làm việc.
     *
     * @author QuynhDNHE194681
     */
    public void deleteGroup(int groupId) throws SQLException {
        if (groupDAO.hasGroupStartedWork(groupId)) {
            throw new IllegalStateException("Cannot delete: group work has started.");
        }
        groupDAO.delete(groupId);
    }

    /**
     * Xóa thành viên khỏi nhóm. Chỉ thực hiện được khi nhóm chưa bắt đầu làm việc.
     *
     * @author QuynhDNHE194681
     */
    public void removeMember(int groupId, int classStudentId) throws SQLException {
        if (groupDAO.hasGroupStartedWork(groupId)) {
            throw new IllegalStateException("Cannot remove member: group work has started.");
        }
        groupDAO.removeGroupStudent(groupId, classStudentId);
    }

    /**
     * Kiểm tra xem nhóm đã bắt đầu làm việc hay chưa.
     *
     * @author QuynhDNHE194681
     */
    public boolean hasGroupStartedWork(int groupId) {
        return groupDAO.hasGroupStartedWork(groupId);
    }

    /**
     * Lấy tập hợp các ID nhóm trong lớp đã bắt đầu làm việc.
     *
     * @author QuynhDNHE194681
     */
    public Set<Integer> getGroupIdsWithStartedWork(int classId) {
        return groupDAO.findGroupIdsWithStartedWork(classId);
    }

    /**
     * Thêm sinh viên vào nhóm.
     *
     * @author QuynhDNHE194681
     */
    public void addMember(int groupId, int studentId) throws SQLException {
        if (groupDAO.hasGroupStartedWork(groupId)) {
            throw new IllegalStateException("Cannot add member: group work has started.");
        }
        Group group = getGroup(groupId);
        if (group == null) {
            throw new IllegalArgumentException("Group not found: " + groupId);
        }
        if ("COMPLETED".equalsIgnoreCase(group.getStatus())) {
            throw new IllegalStateException("Members cannot be added to completed groups.");
        }
        GroupStudent gs = new GroupStudent();
        gs.setGroupId(groupId);
        gs.setClassStudentId(studentId);  // studentId = user_id
        gs.setStatus("ACTIVE");
        groupDAO.saveGroupStudent(gs);
    }

    /**
     * Tạo nhóm mới trong lớp học kèm gán danh sách thành viên ban đầu.
     *
     * @author QuynhDNHE194681
     */
    public Group createGroup(GroupFormDTO dto, int assignmentId) throws SQLException {

        validateGroupForAssignment(dto, assignmentId);
        Assignment asg = assignmentDAO.findById(assignmentId);
        if (asg != null) {
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            if ((asg.getDueDate() != null && now.isAfter(asg.getDueDate()))
                    || "COMPLETED".equalsIgnoreCase(asg.getStatus())
                    || "CLOSED".equalsIgnoreCase(asg.getStatus())) {
                throw new IllegalStateException("Cannot create group: this assignment has expired.");
            }
        }
        validateStudentAssignments(dto.classId(), null, dto.classStudentIds());

        Group g = new Group();

        g.setClassId(dto.classId());
        g.setGroupName(dto.groupName().trim());
        g.setDescription(dto.description() != null ? dto.description().trim() : null);
        String initialStatus = dto.status();
        if (initialStatus == null || initialStatus.isBlank() || "ACTIVE".equalsIgnoreCase(initialStatus.trim())) {
            initialStatus = resolveInitialGroupStatus(assignmentId);
        }
        g.setStatus(initialStatus);

        g.setGroupId(groupDAO.save(g));

        assignStudents(g.getGroupId(), dto.classStudentIds());

        return g;
    }

    /**
     * Cập nhật thông tin nhóm và đồng bộ danh sách thành viên theo cơ chế diff trong Transaction.
     *
     * @author QuynhDNHE194681
     */
    public Group updateGroup(GroupFormDTO dto, int assignmentId) throws SQLException {
        if (dto.groupId() == null) {
            throw new IllegalArgumentException("Group id required");
        }
        if (groupDAO.hasGroupStartedWork(dto.groupId())) {
            throw new IllegalStateException("Cannot edit group: group work has started.");
        }

        validateGroupForAssignment(dto, assignmentId);
        validateStudentAssignments(dto.classId(), dto.groupId(), dto.classStudentIds());

        Group g = new Group();
        g.setGroupId(dto.groupId());
        g.setClassId(dto.classId());
        g.setGroupName(dto.groupName().trim());
        g.setDescription(dto.description() != null ? dto.description().trim() : null);
        // Status is auto-resolved from assignment timeline; ignore any submitted status value
        g.setStatus(resolveInitialGroupStatus(assignmentId));

        List<Integer> targetMemberIds = dto.classStudentIds() != null
                ? dto.classStudentIds().stream().filter(id -> id != null && id > 0).distinct().toList()
                : List.of();

        // Transactional diff-based synchronization:
        // Preserves membership history (created_at) and only removes unassigned or adds newly assigned students.
        try (java.sql.Connection conn = groupDAO.getConnection()) {
            conn.setAutoCommit(false);
            try {
                groupDAO.update(g, conn);

                List<Integer> currentMemberIds = groupDAO.findMemberUserIds(g.getGroupId(), conn);

                Set<Integer> toRemove = new HashSet<>(currentMemberIds);
                toRemove.removeAll(targetMemberIds);

                if (!toRemove.isEmpty() && groupDAO.hasGroupStartedWork(g.getGroupId())) {
                    throw new IllegalStateException("Cannot change members: group work has started.");
                }

                Set<Integer> toAdd = new HashSet<>(targetMemberIds);
                toAdd.removeAll(currentMemberIds);

                for (Integer studentId : toRemove) {
                    groupDAO.removeGroupStudent(g.getGroupId(), studentId, conn);
                }

                for (Integer studentId : toAdd) {
                    groupDAO.saveGroupStudent(g.getGroupId(), studentId, "ACTIVE", conn);
                }

                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }

        return g;
    }

    /**
     * Kiểm tra tính hợp lệ của thông tin nhóm (classId, tên nhóm không được trùng trong lớp).
     *
     * @author QuynhDNHE194681
     */
    public void validateGroup(GroupFormDTO dto) throws SQLException {

        if (dto.classId() == null
                || dto.groupName() == null
                || dto.groupName().isBlank()) {

            throw new IllegalArgumentException(
                    "Class and group name are required"
            );
        }

        Group existing =
                groupDAO.findByNameAndClass(
                        dto.groupName().trim(),
                        dto.classId()
                );

        if (existing != null
                && !Objects.equals(
                existing.getGroupId(),
                dto.groupId())) {

            throw new IllegalArgumentException(
                    "Group name must be unique within the class"
            );
        }
    }

    /** Assignment-scoped uniqueness: Group 1 can exist again for another assignment. */
    public void validateGroupForAssignment(GroupFormDTO dto, int assignmentId) throws SQLException {
        if (dto.classId() == null || dto.groupName() == null || dto.groupName().isBlank()
                || assignmentId <= 0) {
            throw new IllegalArgumentException("Class, Assignment and Group name are required.");
        }
        if (groupDAO.existsGroupNameInAssignment(dto.classId(), assignmentId,
                dto.groupName().trim(), dto.groupId())) {
            throw new IllegalArgumentException("Group name '" + dto.groupName().trim() + "' already exists in this Assignment.");
        }
    }

    /**
     * Gán danh sách sinh viên vào nhóm.
     *
     * @author QuynhDNHE194681
     */
    public void assignStudents(int groupId, List<Integer> ids)
            throws SQLException {

        if (ids == null) {
            return;
        }

        for (Integer id : ids) {
            if (id == null || id <= 0) continue;

            GroupStudent gs = new GroupStudent();
            gs.setGroupId(groupId);
            gs.setClassStudentId(id);  // id here is the user_id (studentId)
            gs.setStatus("ACTIVE");

            groupDAO.saveGroupStudent(gs);
        }
    }

    /**
     * Kiểm tra danh sách sinh viên được gán vào nhóm để tránh trùng lặp trong cùng danh sách.
     *
     * @author QuynhDNHE194681
     */
    public void validateStudentAssignments(int classId, Integer currentGroupId, List<Integer> studentIds)
            throws SQLException {
        if (studentIds == null || studentIds.isEmpty()) {
            return;
        }
        // Check for duplicate selections within the submitted list
        Set<Integer> seen = new HashSet<>();
        for (Integer id : studentIds) {
            if (id == null) continue;
            if (!seen.add(id)) {
                throw new IllegalArgumentException("Duplicate student selected in the member list.");
            }
        }
        // Note: A student CAN belong to multiple groups as long as each group is for a different assignment.
        // The assignment-scoping is managed separately via AssignmentScopeDAO.
        // No cross-group duplication check here — assignment filter on the UI prevents conflicts.
    }

    /**
     * Kiểm tra đảm bảo không có sinh viên nào bị trùng lặp nhóm trong cùng một Assignment.
     *
     * @author QuynhDNHE194681
     */
    public void validateStudentAssignmentsForAssignment(int classId, Integer currentGroupId,
                                                        Integer assignmentId, List<Integer> studentIds)
            throws SQLException {
        if (studentIds == null || studentIds.isEmpty() || assignmentId == null) {
            return;
        }
        Set<Integer> seen = new HashSet<>();
        for (Integer id : studentIds) {
            if (id == null) continue;
            if (!seen.add(id)) {
                throw new IllegalArgumentException("Duplicate student selected in the member list.");
            }
        }
        // Check conflicts only within the same assignment
        Map<Integer, String> conflictsInAssignment =
                groupDAO.findOtherGroupMembershipsForAssignment(classId, currentGroupId, assignmentId);
        for (Integer id : seen) {
            if (conflictsInAssignment.containsKey(id)) {
                String groupName = conflictsInAssignment.get(id);
                throw new IllegalArgumentException(
                        "Student is already in group '" + groupName + "' for this assignment. " +
                                "A student can only belong to one group per assignment.");
            }
        }
    }

    /**
     * Lấy danh sách nhóm (kèm thông tin assignment) của một sinh viên trong lớp.
     * Dùng để hiển thị nhóm phân theo bài Assignment ở student-detail.
     *
     * @author QuynhDNHE194681
     */
    public List<Map<String, Object>> getGroupsOfStudentInClass(int classId, int studentId) {
        try {
            return groupDAO.findGroupsOfStudentInClass(classId, studentId);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    /**
     * Tạo nhiều nhóm hàng loạt (tính năng Auto-Generate Groups / Random theo lô) cho một Assignment trong 1 Transaction.
     */
    public int createMultipleGroups(int classId, int assignmentId, List<GroupFormDTO> groupsList) throws SQLException {
        if (groupsList == null || groupsList.isEmpty()) {
            throw new IllegalArgumentException("No groups to create.");
        }
        if (assignmentId <= 0) {
            throw new IllegalArgumentException("Please select an assignment scope.");
        }
        Assignment asg = assignmentDAO.findById(assignmentId);
        if (asg != null) {
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            if ((asg.getDueDate() != null && now.isAfter(asg.getDueDate()))
                    || "COMPLETED".equalsIgnoreCase(asg.getStatus())
                    || "CLOSED".equalsIgnoreCase(asg.getStatus())) {
                throw new IllegalStateException("Cannot generate groups: this assignment has expired.");
            }
        }

        Set<String> newGroupNames = new HashSet<>();
        Set<String> newGroupNamesNorm = new HashSet<>();
        Set<Integer> allAssignedStudentIds = new HashSet<>();

        for (GroupFormDTO dto : groupsList) {
            String name = dto.groupName() != null ? dto.groupName().trim() : "";
            if (name.isBlank()) {
                throw new IllegalArgumentException("Group name is required.");
            }
            String norm = name.toLowerCase().replaceAll("\\s+", "");
            if (!newGroupNames.add(name.toLowerCase()) || !newGroupNamesNorm.add(norm)) {
                throw new IllegalArgumentException("Duplicate group name: '" + name + "'.");
            }
            if (groupDAO.existsGroupNameInAssignment(classId, assignmentId, name, null)) {
                throw new IllegalArgumentException("Group '" + name + "' already exists for this assignment.");
            }
            if (dto.classStudentIds() != null) {
                for (Integer sid : dto.classStudentIds()) {
                    if (sid != null && sid > 0) {
                        if (!allAssignedStudentIds.add(sid)) {
                            throw new IllegalArgumentException("Student ID " + sid + " is assigned to multiple groups.");
                        }
                    }
                }
            }
        }

        Map<Integer, String> conflicts = groupDAO.findOtherGroupMembershipsForAssignment(classId, null, assignmentId);
        for (Integer sid : allAssignedStudentIds) {
            if (conflicts.containsKey(sid)) {
                throw new IllegalArgumentException("Student already in group '" + conflicts.get(sid) + "'.");
            }
        }

        String initialStatus = resolveInitialGroupStatus(assignmentId);

        try (Connection conn = groupDAO.getConnection()) {
            conn.setAutoCommit(false);
            try {
                for (GroupFormDTO dto : groupsList) {
                    Group g = new Group();
                    g.setClassId(classId);
                    g.setGroupName(dto.groupName().trim());
                    g.setDescription(dto.description() != null ? dto.description().trim() : null);
                    g.setStatus(initialStatus);

                    int gid = groupDAO.save(g, conn);
                    g.setGroupId(gid);

                    assignmentScopeDAO.linkGroupToAssignment(gid, classId, assignmentId, conn);

                    if (dto.classStudentIds() != null) {
                        for (Integer sid : dto.classStudentIds()) {
                            if (sid != null && sid > 0) {
                                groupDAO.saveGroupStudent(gid, sid, "ACTIVE", conn);
                            }
                        }
                    }
                }
                conn.commit();
                groupDAO.syncGroupStatusesWithAssignments(classId, null);
                return groupsList.size();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public GroupDAO getGroupDAO() {
        return groupDAO;
    }

    public void syncGroupStatuses(Integer classId, Integer groupId) {
        groupDAO.syncGroupStatusesWithAssignments(classId, groupId);
    }
}
