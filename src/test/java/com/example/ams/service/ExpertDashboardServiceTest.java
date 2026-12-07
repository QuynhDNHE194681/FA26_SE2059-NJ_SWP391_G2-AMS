package com.example.ams.service;

import static org.junit.Assert.*;

import com.example.ams.dao.ExpertDashboardDAO;
import com.example.ams.dto.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

public class ExpertDashboardServiceTest {

    private final ExpertSemesterDTO semester = new ExpertSemesterDTO(
        3,
        "Fall 2026",
        LocalDate.of(2026, 9, 1),
        LocalDate.of(2026, 12, 31)
    );

    @Test
    public void subjectFilterAppliesToCardsChartAndTableTogether() throws Exception {
        StubDAO dao = new StubDAO();
        ExpertDashboardService service = new ExpertDashboardService(dao);
        ExpertDashboardDTO all = service.loadDashboard(42, "3", null);
        assertEquals(42, dao.expertId);
        assertEquals(2, all.getSubjectCount());
        assertEquals(5, all.getClassCount());
        assertEquals(3, all.getTemplateCount());
        assertEquals(1, all.getDraftCount());
        ExpertDashboardDTO filtered = service.loadDashboard(42, "3", "10");
        assertEquals(2, filtered.getSubjects().size());
        assertEquals(1, filtered.getSubjectCount());
        assertEquals(2, filtered.getClassCount());
        assertEquals(2, filtered.getTemplateCount());
        assertEquals(1, filtered.getDraftCount());
        for (ExpertTemplateDTO template : filtered.getTemplates()) {
            assertEquals(10, template.getSubjectId());
        }
        assertEquals(10, filtered.getChartSubjects().get(0).getId());
    }

    @Test(expected = IllegalArgumentException.class)
    public void cannotSelectSubjectOutsideExpertAssignment() throws Exception {
        new ExpertDashboardService(new StubDAO()).loadDashboard(42, "3", "999");
    }

    @Test(expected = IllegalArgumentException.class)
    public void invalidSemesterIsRejected() throws Exception {
        new ExpertDashboardService(new StubDAO()).loadDashboard(42, "999", null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void malformedFilterIsRejectedBeforeDAOQuery() throws Exception {
        new ExpertDashboardService(new StubDAO()).loadDashboard(42, "3 OR 1=1", null);
    }

    @Test
    public void choosesCurrentSemesterBeforeLatestSemester() {
        ExpertDashboardService service = new ExpertDashboardService(new StubDAO());
        ExpertSemesterDTO future = new ExpertSemesterDTO(
            4,
            "Spring 2027",
            LocalDate.of(2027, 1, 1),
            LocalDate.of(2027, 4, 30)
        );
        assertEquals(3, service.chooseSemester(List.of(future, semester), LocalDate.of(2026, 10, 18)));
        assertEquals(4, service.chooseSemester(List.of(future, semester), LocalDate.of(2028, 1, 1)));
    }

    @Test
    public void semesterWithNoAssignmentsReturnsEmptyDashboard() throws Exception {
        StubDAO dao = new StubDAO();
        dao.snapshot = new ExpertDashboardSnapshot(List.of(), List.of());
        ExpertDashboardDTO dashboard = new ExpertDashboardService(dao).loadDashboard(42, "3", null);
        assertEquals(0, dashboard.getSubjectCount());
        assertEquals(0, dashboard.getTemplateCount());
        assertEquals(0, dashboard.getClassCount());
        assertEquals(0, dashboard.getDraftCount());
        assertEquals(1, dashboard.getChartMaximum());
    }

    @Test
    public void noSemesterReturnsSafeEmptyModel() throws Exception {
        StubDAO dao = new StubDAO();
        dao.semesters = List.of();
        ExpertDashboardDTO dashboard = new ExpertDashboardService(dao).loadDashboard(42, null, null);
        assertTrue(dashboard.getSemesters().isEmpty());
        assertTrue(dashboard.getTemplates().isEmpty());
    }

    @Test
    public void recentTableIsLimitedWithoutChangingTotalOrLibrary() {
        List<ExpertTemplateDTO> templates = new ArrayList<>();
        for (int id = 12; id > 0; id--) {
            templates.add(template(id, 10));
        }
        ExpertDashboardDTO dashboard = new ExpertDashboardDTO(
            List.of(semester),
            List.of(),
            List.of(),
            templates,
            3,
            0,
            "Fall"
        );
        assertEquals(12, dashboard.getTemplateCount());
        assertEquals(8, dashboard.getRecentTemplates().size());
        assertEquals(12, dashboard.getRecentTemplates().get(0).getId());
    }

    private ExpertTemplateDTO template(int id, int subjectId) {
        return new ExpertTemplateDTO(
            id,
            subjectId,
            "SWP391",
            "Software Project",
            "Template " + id,
            "Description",
            "Rubric",
            "ACTIVE",
            "SE2059",
            LocalDateTime.of(2026, 10, 18, 8, 0)
        );
    }

    private class StubDAO extends ExpertDashboardDAO {

        private int expertId;
        private List<ExpertSemesterDTO> semesters = List.of(semester);
        private ExpertDashboardSnapshot snapshot = new ExpertDashboardSnapshot(
            List.of(
                new ExpertSubjectDTO(10, "SWP391", "Software Project", 2, 2, 1, "SE01, SE02"),
                new ExpertSubjectDTO(20, "PRJ301", "Java Web", 3, 1, 0, "SE03")
            ),
            List.of(template(3, 10), template(2, 20), template(1, 10))
        );

        @Override
        public List<ExpertSemesterDTO> findSemesters() {
            return semesters;
        }

        @Override
        public ExpertDashboardSnapshot loadSnapshot(int expertId, int semesterId) {
            this.expertId = expertId;
            assertEquals(3, semesterId);
            return snapshot;
        }
    }
}
