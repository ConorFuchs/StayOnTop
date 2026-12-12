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
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

    @Test 
    //check assignments can be retrieved by id
    void shouldReturnAssignmentById(){
        Assignment assignment = new Assignment(
            "DB work",
            "Complete DB work",
            LocalDate.of(2026, 12,15),
            Assignment.Priority.MEDIUM
        );
        when(assignmentRepo.findById(1L)).thenReturn(Optional.of(assignment));
        Assignment result = assignmentService.getAssignmentById(1L);
        assertEquals("DB work", result.getTitle());
    }

    //check errors returned if doesnt exist
    @Test
    void shouldThrowExceptionWhenAssignmentDoesNotExist(){
        when(assignmentRepo.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> assignmentService.getAssignmentById(99L));
    }

    //check assignemtns can be updated
    @Test
    void shouldUpdateAssignment(){
        Assignment existing = new Assignment(
            "Old", "Old",
            LocalDate.of(2026, 12, 15),
            Assignment.Priority.LOW
        );
        
        Assignment updated = new Assignment(
            "New", "New",
            LocalDate.of(2026,12,16),
            Assignment.Priority.HIGH
        );

        when(assignmentRepo.findById(1L)).thenReturn(Optional.of(existing));
        when(assignmentRepo.save(existing)).thenReturn(existing);
        
        Assignment result = assignmentService.updateAssignment(1L, updated);
        assertEquals("New", result.getTitle());
        assertEquals(Assignment.Priority.HIGH, result.getPriority());
    }

    //checks assignments can be deleted by ID
    @Test 
    void shouldDeleteAssignment(){
        when(assignmentRepo.existsById(1L)).thenReturn(true);
        assignmentService.deleteAssignment(1L);
        verify(assignmentRepo).deleteById(1L);
    }
}
