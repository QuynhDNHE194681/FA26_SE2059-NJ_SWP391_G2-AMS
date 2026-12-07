package com.example.ams.controller;

import com.example.ams.dto.ClassStudentDTO;
import com.example.ams.dto.GroupFormDTO;
import com.example.ams.dto.SessionUserDTO;
import com.example.ams.entity.ClassEntity;
import com.example.ams.entity.Group;
import com.example.ams.entity.User;
import com.example.ams.service.ClassService;
import com.example.ams.service.GroupService;
import com.example.ams.service.StudentService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

/**
 * Quản lý nhóm của một lớp và thành viên được phân vào từng nhóm.
 * 
 * @author QuynhDNHE194681
 */
@WebServlet(urlPatterns = {"/groups", "/groups/*"})
public class GroupController extends HttpServlet {

    private final GroupService groupService = new GroupService();
    private final ClassService classService = new ClassService();
    private final StudentService studentService = new StudentService();
    private final com.example.ams.dao.AssignmentScopeDAO assignmentScopeDAO = new com.example.ams.dao.AssignmentScopeDAO();

    /**
     * Lấy ID giảng viên từ thông tin session người dùng.
     * 
     * @author QuynhDNHE194681
     */
    private int getTeacherId(HttpServletRequest request) {
        Object userIdObj = request.getSession().getAttribute("userId");
        if (userIdObj instanceof Integer) {
            return (Integer) userIdObj;
        }
        Object userObj = request.getSession().getAttribute("user");
        if (userObj instanceof SessionUserDTO safeUser) {
            return safeUser.getId();
        } else if (userObj instanceof User u && u.getId() != null) {
            return u.getId();
        }
        return 0;
    }

    /**
     * Kiểm tra người dùng có quyền quản lý nhóm (tạo, sửa, xóa, gán thành viên) hay không.
     * 
     * @author QuynhDNHE194681
     */
    private boolean canManageGroups(HttpServletRequest request, int classId, int teacherId) {
        String role = (String) request.getSession().getAttribute("userRole");
        // Expert chỉ được XEM nhóm, không được tạo/sửa/xóa (chỉ Teacher phụ trách mới quản lý)
        if ("TEACHER".equalsIgnoreCase(role)) {
            return classService.isTeacherAssignedToClass(classId, teacherId);
        }
        return false;
    }

    /**
     * Kiểm tra người dùng có quyền xem danh sách nhóm của lớp hay không.
     * 
     * @author QuynhDNHE194681
     */
    private boolean canViewGroups(HttpServletRequest request, int classId, int teacherId) {
        String role = (String) request.getSession().getAttribute("userRole");
        if ("EXPERT".equalsIgnoreCase(role)) {
            return true;
        }
        if ("TEACHER".equalsIgnoreCase(role)) {
            return classService.isTeacherAssignedToClass(classId, teacherId);
        }
        if ("STUDENT".equalsIgnoreCase(role)) {
            return classService.isStudentEnrolled(classId, teacherId);
        }
        return false;
    }

    /**
     * Kiểm tra xem bài Assignment đã hết hạn hay chưa (quá due_date hoặc trạng thái CLOSED/COMPLETED).
     */
    public static boolean isAssignmentExpired(com.example.ams.entity.Assignment asg, java.time.LocalDateTime now) {
        if (asg == null) return false;
        if (asg.getDueDate() != null && now.isAfter(asg.getDueDate())) {
            return true;
        }
        String st = asg.getStatus();
        return "COMPLETED".equalsIgnoreCase(st) || "CLOSED".equalsIgnoreCase(st);
    }

    /**
     * Tải thông tin lớp, nhóm, sinh viên và thống kê phân nhóm để hiển thị giao diện danh sách nhóm.
     * 
     * @author QuynhDNHE194681
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        String actionParam = req.getParameter("action");
        if ((pathInfo != null && (pathInfo.equals("/form") || pathInfo.equals("/create") || pathInfo.equals("/edit")))
                || "form".equals(actionParam) || "create".equals(actionParam) || "edit".equals(actionParam)) {
            handleGroupForm(req, resp);
            return;
        }

        String classIdParam = req.getParameter("classId");
        if (classIdParam == null || classIdParam.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/teacher/classes");
            return;
        }

        try {
            int classId = Integer.parseInt(classIdParam.trim());
            ClassEntity classItem = classService.getClassDetail(classId);
            if (classItem == null) {
                resp.sendRedirect(req.getContextPath() + "/teacher/classes");
                return;
            }

            int teacherId = getTeacherId(req);
            if (!canViewGroups(req, classId, teacherId)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "You do not have permission to access groups of this class.");
                return;
            }
            req.setAttribute("canManageGroups", canManageGroups(req, classId, teacherId));

            List<Group> groups = groupService.listGroups(classId);
            List<ClassStudentDTO> students = studentService.listClassStudents(classId, null);
            Map<Integer, List<String>> studentGroupMap = groupService.getStudentGroupMap(classId);
            Map<Integer, Map<Integer, String>> asgStudentGroupMap = groupService.getAssignmentStudentGroupMap(classId);

            // Tải danh sách Assignment nhóm của lớp để phục vụ chia nhóm theo từng Assignment
            List<com.example.ams.entity.Assignment> assignments = assignmentScopeDAO.findGroupAssignmentsByClassId(classId);
            Map<Integer, String> groupAssignmentNameMap = assignmentScopeDAO.getGroupAssignmentNameMap(classId);
            Map<Integer, Integer> groupAssignmentIdMap = assignmentScopeDAO.getGroupAssignmentIdMap(classId);

            // Build assignment lookup map (assignmentId -> Assignment) for status calculation
            Map<Integer, com.example.ams.entity.Assignment> assignmentByIdMap = new HashMap<>();
            for (com.example.ams.entity.Assignment a : assignments) {
                assignmentByIdMap.put(a.getAssignmentId(), a);
            }

            java.time.LocalDateTime now = java.time.LocalDateTime.now();

            // Filter active (unexpired) assignments for group formation/generation
            List<com.example.ams.entity.Assignment> activeAssignments = new ArrayList<>();
            Set<Integer> expiredAssignmentIds = new HashSet<>();
            for (com.example.ams.entity.Assignment a : assignments) {
                if (isAssignmentExpired(a, now)) {
                    expiredAssignmentIds.add(a.getAssignmentId());
                } else {
                    activeAssignments.add(a);
                }
            }

            String asgFilterParam = req.getParameter("assignmentId");
            Integer selectedAssignmentId = (asgFilterParam != null && !asgFilterParam.isBlank()) ? Integer.valueOf(asgFilterParam.trim()) : null;

            boolean isCurrentAsgExpired = selectedAssignmentId != null && expiredAssignmentIds.contains(selectedAssignmentId);

            // Collect all existing group names per assignment across the whole class
            Map<Integer, List<String>> assignmentExistingGroupNamesMap = new HashMap<>();
            for (Group g : groups) {
                Integer asgId = groupAssignmentIdMap.get(g.getGroupId());
                if (asgId != null && g.getGroupName() != null && !g.getGroupName().isBlank()) {
                    assignmentExistingGroupNamesMap.computeIfAbsent(asgId, k -> new ArrayList<>()).add(g.getGroupName().trim());
                }
            }

            // Filter groups if a specific assignment is selected
            if (selectedAssignmentId != null) {
                groups = groups.stream()
                        .filter(g -> Objects.equals(groupAssignmentIdMap.get(g.getGroupId()), selectedAssignmentId))
                        .toList();
            }

            // Compute effective display status for each group based on its assignment's dates.
            // Rules: due_date past → COMPLETED; start_date in future → PLANNED; otherwise → ACTIVE.
            Map<Integer, String> groupDisplayStatusMap = new HashMap<>();
            for (Group g : groups) {
                Integer asgId = groupAssignmentIdMap.get(g.getGroupId());
                com.example.ams.entity.Assignment asg = (asgId != null) ? assignmentByIdMap.get(asgId) : null;
                String displayStatus;
                if (asg != null) {
                    if (isAssignmentExpired(asg, now)) {
                        displayStatus = "COMPLETED";
                    } else if ((asg.getStartDate() != null && now.isBefore(asg.getStartDate()))
                            || "PLANNED".equalsIgnoreCase(asg.getStatus())
                            || "UPCOMING".equalsIgnoreCase(asg.getStatus())) {
                        displayStatus = "PLANNED";
                    } else {
                        displayStatus = "ACTIVE";
                    }
                } else {
                    // No assignment linked – fall back to stored status
                    displayStatus = g.getStatus() != null ? g.getStatus() : "ACTIVE";
                }
                g.setStatus(displayStatus);
                groupDisplayStatusMap.put(g.getGroupId(), displayStatus);
            }

            // Calculate unique assigned student count based on the displayed groups
            Set<Integer> assignedClassStudentIds = new HashSet<>();
            for (Group g : groups) {
                if (g.getMembers() != null) {
                    for (ClassStudentDTO m : g.getMembers()) {
                        assignedClassStudentIds.add(m.getClassStudentId());
                    }
                }
            }

            int totalGroups = groups.size();
            int totalStudents = students.size();
            int assignedStudentCount = assignedClassStudentIds.size();
            int unassignedStudentCount = Math.max(0, totalStudents - assignedStudentCount);

            Set<Integer> startedWorkGroupIds = groupService.getGroupIdsWithStartedWork(classId);
            req.setAttribute("startedWorkGroupIds", startedWorkGroupIds);

            req.setAttribute("classItem", classItem);
            req.setAttribute("classId", classId);
            req.setAttribute("groups", groups);
            req.setAttribute("students", students);
            req.setAttribute("studentGroupMap", studentGroupMap);
            req.setAttribute("asgStudentGroupMap", asgStudentGroupMap);
            req.setAttribute("assignments", assignments);
            req.setAttribute("activeAssignments", activeAssignments);
            req.setAttribute("expiredAssignmentIds", expiredAssignmentIds);
            req.setAttribute("isCurrentAsgExpired", isCurrentAsgExpired);
            req.setAttribute("groupAssignmentNameMap", groupAssignmentNameMap);
            req.setAttribute("groupAssignmentIdMap", groupAssignmentIdMap);
            req.setAttribute("groupDisplayStatusMap", groupDisplayStatusMap);
            req.setAttribute("selectedAssignmentId", selectedAssignmentId);
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            req.setAttribute("studentsJson", mapper.writeValueAsString(students));
            req.setAttribute("asgStudentGroupMapJson", mapper.writeValueAsString(asgStudentGroupMap));
            req.setAttribute("assignmentExistingGroupNamesJson", mapper.writeValueAsString(assignmentExistingGroupNamesMap));
            req.setAttribute("totalGroups", totalGroups);
            req.setAttribute("totalStudents", totalStudents);
            req.setAttribute("assignedStudentCount", assignedStudentCount);
            req.setAttribute("unassignedStudentCount", unassignedStudentCount);

            Object fSuccess = req.getSession().getAttribute("flashSuccess");
            if (fSuccess != null) {
                req.setAttribute("flashSuccess", fSuccess);
                req.getSession().removeAttribute("flashSuccess");
            }
            Object fError = req.getSession().getAttribute("flashError");
            if (fError != null) {
                req.setAttribute("flashError", fError);
                req.getSession().removeAttribute("flashError");
            }

            req.getRequestDispatcher("/WEB-INF/views/class/grouplist.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/teacher/classes");
        } catch (Exception e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
        }
    }

    /**
     * Xử lý tạo/sửa/xóa nhóm hoặc thêm/xóa thành viên sau khi kiểm tra quyền lớp.
     * 
     * @author QuynhDNHE194681
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String classIdParam = req.getParameter("classId");
        if (classIdParam == null || classIdParam.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/teacher/classes");
            return;
        }

        int classId;
        try {
            classId = Integer.parseInt(classIdParam.trim());
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/teacher/classes");
            return;
        }

        try {
            ClassEntity classItem = classService.getClassDetail(classId);
            if (classItem == null) {
                resp.sendRedirect(req.getContextPath() + "/teacher/classes");
                return;
            }

            int teacherId = getTeacherId(req);
            if (!canManageGroups(req, classId, teacherId)) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "You do not have permission to modify groups in this class.");
                return;
            }

            String action = req.getParameter("action");
            if (action == null || action.isBlank()) {
                String gId = req.getParameter("groupId");
                action = (gId == null || gId.isBlank()) ? "create" : "edit";
            }

            switch (action) {
                case "delete" -> {
                    int groupId = Integer.parseInt(req.getParameter("groupId"));
                    Group existing = groupService.getGroup(groupId);
                    if (existing != null && "COMPLETED".equalsIgnoreCase(existing.getStatus())) {
                        throw new IllegalStateException("Completed groups cannot be deleted.");
                    }
                    groupService.deleteGroup(groupId);
                    req.getSession().setAttribute("flashSuccess", "Group deleted successfully.");
                }
                case "remove_member" -> {
                    int groupId = Integer.parseInt(req.getParameter("groupId"));
                    Group existing = groupService.getGroup(groupId);
                    if (existing != null && "COMPLETED".equalsIgnoreCase(existing.getStatus())) {
                        throw new IllegalStateException("Members cannot be removed from completed groups.");
                    }
                    // Accept studentId (user_id) — fallback to classStudentId for compatibility
                    String sidParam = req.getParameter("studentId");
                    if (sidParam == null) sidParam = req.getParameter("classStudentId");
                    int studentId = Integer.parseInt(sidParam);
                    groupService.removeMember(groupId, studentId);
                    req.getSession().setAttribute("flashSuccess", "Student removed from group.");
                }
                case "add_member" -> {
                    int groupId = Integer.parseInt(req.getParameter("groupId"));
                    Group existing = groupService.getGroup(groupId);
                    if (existing != null && "COMPLETED".equalsIgnoreCase(existing.getStatus())) {
                        throw new IllegalStateException("Members cannot be added to completed groups.");
                    }
                    if (groupService.hasGroupStartedWork(groupId)) {
                        throw new IllegalStateException("Cannot add member: group work has started.");
                    }
                    String sidParam = req.getParameter("studentId");
                    if (sidParam == null) sidParam = req.getParameter("classStudentId");
                    int studentId = Integer.parseInt(sidParam);
                    groupService.addMember(groupId, studentId);
                    req.getSession().setAttribute("flashSuccess", "Student added to group.");
                }
                case "create", "edit" -> {
                    Set<Integer> studentIds = new LinkedHashSet<>();
                    // Accept both "studentIds" (new name) and "classStudentIds" (legacy)
                    String[] checkboxValues = req.getParameterValues("studentIds");
                    if (checkboxValues == null) checkboxValues = req.getParameterValues("classStudentIds");
                    if (checkboxValues != null) {
                        for (String val : checkboxValues) {
                            if (!val.isBlank()) {
                                studentIds.add(Integer.parseInt(val.trim()));
                            }
                        }
                    }
                    String commaIds = req.getParameter("studentIdsCsv");
                    if (commaIds == null) commaIds = req.getParameter("classStudentIdsCsv");
                    if (commaIds != null && !commaIds.isBlank()) {
                        for (String val : commaIds.split(",")) {
                            if (!val.trim().isBlank()) {
                                studentIds.add(Integer.parseInt(val.trim()));
                            }
                        }
                    }

                    String groupIdParam = req.getParameter("groupId");
                    Integer groupId = (groupIdParam != null && !groupIdParam.isBlank())
                            ? Integer.valueOf(groupIdParam.trim()) : null;

                    String assignmentIdParam = req.getParameter("assignmentId");
                    Integer assignmentId = (assignmentIdParam != null && !assignmentIdParam.isBlank())
                            ? Integer.valueOf(assignmentIdParam.trim()) : null;

                    String statusParam = req.getParameter("status");
                    String normalizedStatus = "ACTIVE";
                    if (statusParam == null || statusParam.isBlank()) {
                        if (assignmentId != null && assignmentId > 0) {
                            normalizedStatus = groupService.resolveInitialGroupStatus(assignmentId);
                        }
                    } else if ("PLANNED".equalsIgnoreCase(statusParam) || "UPCOMING".equalsIgnoreCase(statusParam)) {
                        normalizedStatus = "PLANNED";
                    } else if (groupId != null && "COMPLETED".equalsIgnoreCase(statusParam)) {
                        Group existing = groupService.getGroup(groupId);
                        if (existing != null && "COMPLETED".equalsIgnoreCase(existing.getStatus())) {
                            normalizedStatus = "COMPLETED";
                        }
                    }

                    GroupFormDTO dto = new GroupFormDTO(
                            groupId,
                            classId,
                            req.getParameter("groupName"),
                            req.getParameter("description"),
                            normalizedStatus,
                            new ArrayList<>(studentIds)
                    );

                    com.example.ams.dao.AssignmentScopeDAO scopeDAO = assignmentScopeDAO;
                    if (groupId == null || "create".equals(action)) {
                        if (assignmentId == null || assignmentId <= 0) {
                            throw new IllegalArgumentException("Please select an assignment scope.");
                        }
                        com.example.ams.entity.Assignment asg = new com.example.ams.dao.AssignmentDAO().findById(assignmentId);
                        if (asg == null) {
                            throw new IllegalArgumentException("Please select an assignment scope.");
                        }
                        if (isAssignmentExpired(asg, java.time.LocalDateTime.now())) {
                            throw new IllegalStateException("Cannot create group: this assignment has expired.");
                        }
                        // Validate: no duplicate in same assignment (if assignment is specified)
                        groupService.validateStudentAssignmentsForAssignment(classId, null, assignmentId, new ArrayList<>(studentIds));
                        Group saved = groupService.createGroup(dto, assignmentId);
                        scopeDAO.linkGroupToAssignment(saved.getGroupId(), classId, assignmentId);
                        groupService.getGroupDAO().syncGroupStatusesWithAssignments(classId, saved.getGroupId());
                        req.getSession().setAttribute("flashSuccess", "Group created successfully.");
                    } else {
                        if (groupId != null) {
                            Group existing = groupService.getGroup(groupId);
                            if (existing != null && "COMPLETED".equalsIgnoreCase(existing.getStatus())) {
                                throw new IllegalStateException("Completed groups cannot be edited.");
                            }
                            if (groupService.hasGroupStartedWork(groupId)) {
                                throw new IllegalStateException("Cannot edit group: group work has started.");
                            }
                        }
                        // Validate: no duplicate in same assignment (if assignment is specified)
                        groupService.validateStudentAssignmentsForAssignment(classId, groupId, assignmentId, new ArrayList<>(studentIds));
                        Group saved = groupService.updateGroup(dto, assignmentId);
                        scopeDAO.linkGroupToAssignment(saved.getGroupId(), classId, assignmentId);
                        groupService.getGroupDAO().syncGroupStatusesWithAssignments(classId, saved.getGroupId());
                        req.getSession().setAttribute("flashSuccess", "Group updated successfully.");
                    }
                }
                case "auto_generate" -> {
                    String assignmentIdParam = req.getParameter("assignmentId");
                    if (assignmentIdParam == null || assignmentIdParam.isBlank()) {
                        throw new IllegalArgumentException("Please select an assignment scope.");
                    }
                    int assignmentId = Integer.parseInt(assignmentIdParam.trim());
                    com.example.ams.entity.Assignment asg = new com.example.ams.dao.AssignmentDAO().findById(assignmentId);
                    if (asg == null) {
                        throw new IllegalArgumentException("Please select an assignment scope.");
                    }
                    if (isAssignmentExpired(asg, java.time.LocalDateTime.now())) {
                        throw new IllegalStateException("Cannot generate groups: this assignment has expired.");
                    }
                    String groupsJson = req.getParameter("groupsJson");
                    if (groupsJson == null || groupsJson.isBlank()) {
                        throw new IllegalArgumentException("No group data provided.");
                    }

                    com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                    com.fasterxml.jackson.databind.JsonNode rootNode = mapper.readTree(groupsJson);
                    if (!rootNode.isArray() || rootNode.isEmpty()) {
                        throw new IllegalArgumentException("Invalid group data.");
                    }

                    List<GroupFormDTO> groupsList = new ArrayList<>();
                    String initialStatus = groupService.resolveInitialGroupStatus(assignmentId);
                    for (com.fasterxml.jackson.databind.JsonNode node : rootNode) {
                        String groupName = node.has("name") ? node.get("name").asText().trim() : "";
                        String desc = node.has("description") ? node.get("description").asText().trim() : null;
                        List<Integer> memberIds = new ArrayList<>();
                        if (node.has("studentIds") && node.get("studentIds").isArray()) {
                            for (com.fasterxml.jackson.databind.JsonNode idNode : node.get("studentIds")) {
                                memberIds.add(idNode.asInt());
                            }
                        }
                        groupsList.add(new GroupFormDTO(null, classId, groupName, desc, initialStatus, memberIds));
                    }

                    int count = groupService.createMultipleGroups(classId, assignmentId, groupsList);
                    req.getSession().setAttribute("flashSuccess", "Created " + count + " groups successfully.");
                    resp.sendRedirect(req.getContextPath() + "/groups?classId=" + classId + "&assignmentId=" + assignmentId);
                    return;
                }
                default -> req.getSession().setAttribute("flashError", "Unknown action: " + action);
            }
        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            req.getSession().setAttribute("flashError",
                    "Cannot delete this group because it has linked submission records.");
        } catch (java.sql.SQLException e) {
            String msg = e.getMessage();
            if (msg != null && (msg.contains("uq_groups_class_name") || (msg.contains("groups") && msg.contains("group_name") && msg.contains("duplicate key")))) {
                req.getSession().setAttribute("flashError", "Group name already exists in this assignment.");
            } else if (msg != null && msg.contains("submissions_group_id_fkey")) {
                req.getSession().setAttribute("flashError",
                        "Cannot delete this group because it has linked submission records.");
            } else if (msg != null && msg.contains("uq_assignment_scopes_one_assignment_per_group")) {
                req.getSession().setAttribute("flashError", "This group is already assigned to an assignment.");
            } else {
                String clean = msg != null ? msg.replaceFirst("^(?i)ERROR:\\s*", "") : "Database error";
                int detailIdx = clean.indexOf(" Detail:");
                if (detailIdx != -1) {
                    clean = clean.substring(0, detailIdx);
                }
                req.getSession().setAttribute("flashError", clean.trim());
            }
        } catch (Exception e) {
            req.getSession().setAttribute("flashError", e.getMessage());
        }

        String redirectUrl = req.getContextPath() + "/groups?classId=" + classId;
        String customReturn = req.getParameter("returnUrl");
        if (customReturn != null && !customReturn.isBlank()) {
            redirectUrl = customReturn.trim();
        } else {
            String asgParam = req.getParameter("assignmentId");
            if (asgParam != null && !asgParam.isBlank()) {
                redirectUrl += "&assignmentId=" + asgParam.trim();
            }
        }
        resp.sendRedirect(redirectUrl);
    }

    /**
     * Màn hình tạo mới / chỉnh sửa nhóm (Full Page).
     * 
     * @author QuynhDNHE194681
     */
    private void handleGroupForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String classIdParam = req.getParameter("classId");
        if (classIdParam == null || classIdParam.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/teacher/classes");
            return;
        }

        try {
            int classId = Integer.parseInt(classIdParam.trim());
            ClassEntity classItem = classService.getClassDetail(classId);
            if (classItem == null) {
                resp.sendRedirect(req.getContextPath() + "/teacher/classes");
                return;
            }

            int teacherId = getTeacherId(req);
            if (!canManageGroups(req, classId, teacherId)) {
                req.getSession().setAttribute("flashError", "Only the assigned teacher can create or edit groups in this class.");
                resp.sendRedirect(req.getContextPath() + "/groups?classId=" + classId);
                return;
            }
            req.setAttribute("canManageGroups", true);

            List<ClassStudentDTO> students = studentService.listClassStudents(classId, null);
            Map<Integer, List<String>> studentGroupMap = groupService.getStudentGroupMap(classId);
            Map<Integer, Map<Integer, String>> asgStudentGroupMap = groupService.getAssignmentStudentGroupMap(classId);

            com.example.ams.dao.AssignmentScopeDAO scopeDAO = assignmentScopeDAO;
            List<com.example.ams.entity.Assignment> allGroupAssignments = scopeDAO.findGroupAssignmentsByClassId(classId);
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            List<com.example.ams.entity.Assignment> activeAssignments = allGroupAssignments.stream()
                    .filter(a -> !isAssignmentExpired(a, now))
                    .toList();
            Map<Integer, Integer> groupAssignmentIdMap = scopeDAO.getGroupAssignmentIdMap(classId);
            List<Group> groups = groupService.listGroups(classId);
            req.setAttribute("groups", groups);

            Map<Integer, List<String>> assignmentExistingGroupNamesMap = new HashMap<>();
            for (Group g : groups) {
                Integer asgId = groupAssignmentIdMap.get(g.getGroupId());
                if (asgId != null && g.getGroupName() != null && !g.getGroupName().isBlank()) {
                    assignmentExistingGroupNamesMap.computeIfAbsent(asgId, k -> new ArrayList<>()).add(g.getGroupName().trim());
                }
            }

            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            req.setAttribute("studentsJson", mapper.writeValueAsString(students));
            req.setAttribute("asgStudentGroupMapJson", mapper.writeValueAsString(asgStudentGroupMap));
            req.setAttribute("assignmentExistingGroupNamesJson", mapper.writeValueAsString(assignmentExistingGroupNamesMap));

            String groupIdParam = req.getParameter("groupId");
            Group group = null;
            // memberStudentIds: set of studentId (user_id) for pre-checking boxes in edit mode
            Set<Integer> memberStudentIds = new HashSet<>();
            Integer selectedAssignmentId = null;
            boolean isEdit = false;

            if (groupIdParam != null && !groupIdParam.isBlank()) {
                int groupId = Integer.parseInt(groupIdParam.trim());
                group = groupService.getGroup(groupId);
                if (group != null) {
                    if ("COMPLETED".equalsIgnoreCase(group.getStatus())) {
                        req.getSession().setAttribute("flashError", "Completed groups cannot be edited.");
                        resp.sendRedirect(req.getContextPath() + "/groups?classId=" + classId);
                        return;
                    }
                    if (groupService.hasGroupStartedWork(groupId)) {
                        req.getSession().setAttribute("flashError", "Cannot edit: group work has started.");
                        resp.sendRedirect(req.getContextPath() + "/groups?classId=" + classId);
                        return;
                    }
                    isEdit = true;
                    selectedAssignmentId = groupAssignmentIdMap.get(groupId);
                    if (group.getMembers() != null) {
                        for (ClassStudentDTO m : group.getMembers()) {
                            // group_students uses user_id — stored in studentId field
                            memberStudentIds.add(m.getStudentId());
                        }
                    }
                }
            }

            if (!isEdit) {
                String asgParam = req.getParameter("assignmentId");
                if (asgParam != null && !asgParam.isBlank()) {
                    try {
                        int parsed = Integer.parseInt(asgParam.trim());
                        if (activeAssignments.stream().anyMatch(a -> a.getAssignmentId() == parsed)) {
                            selectedAssignmentId = parsed;
                        }
                    } catch (Exception ignored) {}
                }
            }

            boolean hasStartedWork = false;
            if (group != null && group.getGroupId() != null) {
                hasStartedWork = groupService.hasGroupStartedWork(group.getGroupId());
            }

            req.setAttribute("classItem", classItem);
            req.setAttribute("classId", classId);
            req.setAttribute("isEdit", isEdit);
            req.setAttribute("hasStartedWork", hasStartedWork);
            req.setAttribute("group", group);
            req.setAttribute("students", students);
            req.setAttribute("studentGroupMap", studentGroupMap);
            // Các bài tập đã hết hạn không hiện để chia nhóm
            req.setAttribute("assignments", activeAssignments);
            req.setAttribute("activeAssignments", activeAssignments);
            req.setAttribute("selectedAssignmentId", selectedAssignmentId);
            req.setAttribute("memberStudentIds", memberStudentIds);
            req.setAttribute("asgStudentGroupMap", asgStudentGroupMap);

            Object fSuccess = req.getSession().getAttribute("flashSuccess");
            if (fSuccess != null) {
                req.setAttribute("flashSuccess", fSuccess);
                req.getSession().removeAttribute("flashSuccess");
            }
            Object fError = req.getSession().getAttribute("flashError");
            if (fError != null) {
                req.setAttribute("flashError", fError);
                req.getSession().removeAttribute("flashError");
            }

            req.getRequestDispatcher("/WEB-INF/views/class/group-form.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/teacher/classes");
        } catch (Exception e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(req, resp);
        }
    }
}
