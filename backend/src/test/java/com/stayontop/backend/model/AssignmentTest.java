package com.stayontop.backend.model;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class AssignmentTest {
    //check assignments created with all details
    @Test
    void shouldCreateAssignmentWithCorrectDetails() {
        LocalDate deadline = LocalDate.of(2026, 12, 16);

        Assignment assignment = new Assignment(
                "First project",
                "Complete full project",
                deadline,
                Assignment.Priority.HIGH
        );

        assertEquals("First project", assignment.getTitle());
        assertEquals("Complete full project", assignment.getDescription());
        assertEquals(deadline, assignment.getDueDate());
        assertEquals(Assignment.Priority.HIGH, assignment.getPriority());
    }
    //check new assignments are incmplete as default
    @Test
    void shouldStartAsIncomplete() {
        Assignment assignment = new Assignment();

        assertFalse(assignment.isCompleted());
    }
    //check assignments medium prio
    @Test
    void shouldDefaultToMediumPriority() {
        Assignment assignment = new Assignment();

        assertEquals(Assignment.Priority.MEDIUM, assignment.getPriority());
    }
    //check completeion can change
    @Test
    void shouldAllowCompletionStatusToChange() {
        Assignment assignment = new Assignment();

        assignment.setCompleted(true);

        assertTrue(assignment.isCompleted());
    }
}
