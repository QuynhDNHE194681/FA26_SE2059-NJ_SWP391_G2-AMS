package com.example.ams.service;

import static org.junit.Assert.*;

import com.example.ams.dao.ExpertDashboardDAO;
import org.junit.Test;

public class ExpertTemplateServiceTest {

    @Test
    public void validatesFieldsBeforeCallingDAO() throws Exception {
        StubDAO dao = new StubDAO();
        ExpertTemplateService service = new ExpertTemplateService(dao);
        assertRejected(service, "  ", "", "", "DRAFT");
        assertRejected(service, "x".repeat(201), "", "", "DRAFT");
        assertRejected(service, "Template", "x".repeat(1001), "", "DRAFT");
        assertRejected(service, "Template", "", "x".repeat(5001), "DRAFT");
        assertRejected(service, "Template", "", "", "ADMIN");
        assertEquals(0, dao.calls);
    }

    @Test
    public void savesOnlyRequestedExpertTemplateAndNormalizesName() throws Exception {
        StubDAO dao = new StubDAO();
        assertTrue(
            new ExpertTemplateService(dao).updateTemplate(42, 7, "  Template  ", "Description", "Rubric", "ACTIVE")
        );
        assertEquals(1, dao.calls);
        assertEquals("Template", dao.name);
    }

    private void assertRejected(
        ExpertTemplateService service,
        String name,
        String description,
        String rubric,
        String status
    ) throws Exception {
        try {
            service.updateTemplate(42, 7, name, description, rubric, status);
            fail("Expected input validation failure");
        } catch (IllegalArgumentException expected) {
            assertNotNull(expected.getMessage());
        }
    }

    private static class StubDAO extends ExpertDashboardDAO {

        private int calls;
        private String name;

        @Override
        public boolean updateTemplate(
            int expertId,
            int templateId,
            String name,
            String description,
            String rubric,
            String status
        ) {
            assertEquals(42, expertId);
            assertEquals(7, templateId);
            assertEquals("ACTIVE", status);
            this.name = name;
            calls++;
            return true;
        }
    }
}
