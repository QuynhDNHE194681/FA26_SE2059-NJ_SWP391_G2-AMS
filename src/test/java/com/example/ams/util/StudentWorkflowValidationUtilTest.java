package com.example.ams.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.Test;

public class StudentWorkflowValidationUtilTest {

    @Test
    public void positiveId_acceptsPositiveNumber() {
        assertEquals(12, StudentWorkflowValidationUtil.positiveId(" 12 ", "taskId"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void positiveId_rejectsZero() {
        StudentWorkflowValidationUtil.positiveId("0", "taskId");
    }

    @Test
    public void optionalPositiveId_acceptsBlankValue() {
        assertNull(StudentWorkflowValidationUtil.optionalPositiveId(" ", "scopeId"));
    }

    @Test
    public void filters_areNormalized() {
        assertEquals("IN_PROGRESS", StudentWorkflowValidationUtil.taskStatus("in_progress"));
        assertEquals("THIS_WEEK", StudentWorkflowValidationUtil.period("this_week"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void taskStatus_rejectsUnknownValue() {
        StudentWorkflowValidationUtil.taskStatus("CANCELLED");
    }

    @Test
    public void dateAndTime_useHtmlInputFormats() {
        assertEquals(LocalDate.of(2026, 11, 20), StudentWorkflowValidationUtil.date("2026-11-20", "Work date"));
        assertEquals(LocalTime.of(8, 30), StudentWorkflowValidationUtil.time("08:30", "Start time"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void keyword_rejectsMoreThanTwoHundredCharacters() {
        StudentWorkflowValidationUtil.keyword("a".repeat(201));
    }
}
