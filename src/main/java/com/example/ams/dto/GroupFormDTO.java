package com.example.ams.dto;
import java.util.List;
public record GroupFormDTO(Integer groupId, Integer classId, String groupName, String description, String status, List<Integer> classStudentIds) {}
