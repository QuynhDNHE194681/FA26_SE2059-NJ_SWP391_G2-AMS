package com.example.ams.service;

import static org.junit.Assert.*;

import com.example.ams.util.RubricUtil;
import org.junit.Test;

public class ExpertTemplateCreateServiceTest {

    @Test
    public void storesRubricInExistingEvaluationFormat() {
        var rubric = RubricUtil.parse(
            ExpertTemplateCreateService.rubric(
                new String[] { "Functionality", "Testing" },
                new String[] { "7.25", "2.75" }
            )
        );
        assertEquals(10, RubricUtil.max(rubric), 0);
        assertEquals("Functionality", rubric.get(0).criterionName());
        assertEquals("C1", rubric.get(0).criterionId());
    }

    @Test
    public void rejectsWrongTotalAndDuplicateNames() {
        assertThrows(IllegalArgumentException.class, () ->
            ExpertTemplateCreateService.rubric(new String[] { "A", "B" }, new String[] { "4", "5" })
        );
        assertThrows(IllegalArgumentException.class, () ->
            ExpertTemplateCreateService.rubric(new String[] { "A", "B" }, new String[] { "6", "5" })
        );
        assertThrows(IllegalArgumentException.class, () ->
            ExpertTemplateCreateService.rubric(new String[] { "A", " a " }, new String[] { "5", "5" })
        );
    }

    @Test
    public void rejectsInvalidOrNonPositivePoints() {
        for (String value : new String[] { "0", "-1", "NaN", "Infinity", "1e1", "10.001", "11", "" })
            assertThrows(IllegalArgumentException.class, () ->
                ExpertTemplateCreateService.rubric(new String[] { "A" }, new String[] { value })
            );
        assertThrows(IllegalArgumentException.class, () -> ExpertTemplateCreateService.rubric(null, null));
    }
}
