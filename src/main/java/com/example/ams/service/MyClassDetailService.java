package com.example.ams.service;

import com.example.ams.dao.SubmissionFlowDAO;
import com.example.ams.dto.GroupMemberDTO;
import com.example.ams.dto.MyClassAssignmentDTO;
import com.example.ams.dto.MyClassDetailDTO;
import com.example.ams.entity.ClassEntity;
import com.example.ams.util.SubmissionRules;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class MyClassDetailService {
    private final SubmissionFlowDAO flowDAO;
    private final ClassService classService;

    public MyClassDetailService() {
        this(new SubmissionFlowDAO(), new ClassService());
    }

    MyClassDetailService(SubmissionFlowDAO flowDAO, ClassService classService) {
        this.flowDAO = flowDAO;
        this.classService = classService;
    }

    public MyClassDetailDTO load(int classId, int studentId) throws SQLException {
        String enrollment = flowDAO.findEnrollmentStatus(classId, studentId);
        if (!SubmissionRules.canViewClass(enrollment)) {
            return new MyClassDetailDTO(false, SubmissionRules.classAccessMessage(enrollment),
                    null, null, List.of(), List.of(), false);
        }

        ClassEntity classItem = classService.getClassDetail(classId);
        if (classItem == null) {
            return new MyClassDetailDTO(false, "Class not found.", null, null, List.of(), List.of(), false);
        }

        List<MyClassAssignmentDTO> assignments = flowDAO.findAssignmentsForClass(classId, studentId);
        LocalDateTime now = LocalDateTime.now();
        for (MyClassAssignmentDTO assignment : assignments) {
            assignment.setDisplayStatus(SubmissionRules.displayStatus(
                    assignment.getAssignmentStatus(), assignment.getStartDate(), assignment.getDueDate(),
                    assignment.getSubmissionStatus(), now));
        }

        // Each assignment has its own independent group allocation. Never show a
        // class-wide group, which would be ambiguous when the student has several assignments.
        for (MyClassAssignmentDTO assignment : assignments) {
            Integer groupId = flowDAO.findMyGroupIdForAssignment(
                    classId, assignment.getAssignmentId(), studentId);
            if (groupId != null) {
                assignment.setGroupId(groupId);
                assignment.setGroupName(flowDAO.findGroupNameById(groupId));
                assignment.setGroupMembers(flowDAO.findMembersByGroup(classId, groupId, studentId));
            }
        }
        boolean readOnly = SubmissionRules.isReadOnlyEnrollment(enrollment);
        return new MyClassDetailDTO(true, null, classItem, null, List.of(), assignments, readOnly);
    }
}
