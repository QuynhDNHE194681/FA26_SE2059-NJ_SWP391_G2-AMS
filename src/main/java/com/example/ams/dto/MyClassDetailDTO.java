package com.example.ams.dto;

import com.example.ams.entity.ClassEntity;

import java.util.List;

public record MyClassDetailDTO(
        boolean accessible,
        String accessMessage,
        ClassEntity classItem,
        String groupName,
        List<GroupMemberDTO> groupMembers,
        List<MyClassAssignmentDTO> assignments,
        boolean readOnlyClass) {
}
