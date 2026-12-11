package com.stayontop.backend.service;
import com.stayontop.backend.model.Assignment;
import com.stayontop.backend.repository.AssignmentRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

//allows Mockito to use mock objs for tsts
@ExtendWith(MockitoExtension.class)
class AssignmentServiceTest {

    //creates a mock repo
    @Mock
    private AssignmentRepo assignmentRepo;

    
    @InjectMocks
    private AssignmentService assignmentService;

    //retrieve and return
    @Test
    void shouldReturnAllAssignments() {
        Assignment assignment = new Assignment(
                "project",
                "Complete project",
                LocalDate.of(2026, 12, 16),
                Assignment.Priority.HIGH
        );

        when(assignmentRepo.findAll()).thenReturn(List.of(assignment));

        List<Assignment> result = assignmentService.getAllAssignments();

        assertEquals(1, result.size());
        assertEquals("project", result.get(0).getTitle());

        verify(assignmentRepo).findAll();
    }

    // send new assignment to repo
    @Test
    void shouldCreateAssignment() {
        Assignment assignment = new Assignment(
                "test",
                "assign test",
                LocalDate.of(2026, 12, 15),
                Assignment.Priority.MEDIUM
        );

        when(assignmentRepo.save(assignment)).thenReturn(assignment);

        Assignment result = assignmentService.createAssignment(assignment);

        assertEquals("test", result.getTitle());

        verify(assignmentRepo).save(assignment);
    }
}
