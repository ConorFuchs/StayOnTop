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
import com.stayontop.backend.model.User;
import com.stayontop.backend.repository.ModuleRepo;
import org.springframework.test.util.ReflectionTestUtils;

//allows Mockito to use mock objs for tsts
@ExtendWith(MockitoExtension.class)
class AssignmentServiceTest {

    //creates a mock repo
    @Mock
    private AssignmentRepo assignmentRepo;
    private ModuleRepo moduleRepo;

    
    @InjectMocks
    private AssignmentService assignmentService;

    //create test user
    private User createUser(Long id){
        User user = new User("test@example.com", "hashpass");
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    //retrieve and return
    @Test
    void shouldReturnAllAssignments() {
        Assignment assignment = new Assignment(
                "project",
                "Complete project",
                LocalDate.of(2026, 12, 16),
                Assignment.Priority.HIGH
        );

        when(assignmentRepo.findByUserId(1L)).thenReturn(List.of(assignment));

        List<Assignment> result = assignmentService.getAllAssignments(1L);

        assertEquals(1, result.size());
        assertEquals("project", result.get(0).getTitle());

        verify(assignmentRepo).findByUserId(1L);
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

        Assignment result = assignmentService.createAssignment(assignment, 1L);

        assertEquals("test", result.getTitle());

        verify(assignmentRepo).save(assignment);
    }

    @Test 
    //check assignments can be retrieved by id
    void shouldReturnAssignmentById(){
        User user = createUser(1L);

        Assignment assignment = new Assignment(
            "DB work",
            "Complete DB work",
            LocalDate.of(2026, 12,15),
            Assignment.Priority.MEDIUM
        );
        assignment.setUser(user);
        when(assignmentRepo.findById(1L)).thenReturn(Optional.of(assignment));
        Assignment result = assignmentService.getAssignmentById(1L, 1L);
        assertEquals("DB work", result.getTitle());
    }

    //check errors returned if doesnt exist
    @Test
    void shouldThrowExceptionWhenAssignmentDoesNotExist(){
        when(assignmentRepo.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> assignmentService.getAssignmentById(99L, 1L));
    }

    //check assignemtns can be updated
    @Test
    void shouldUpdateAssignment(){
        User user = createUser(1L);

        Assignment existing = new Assignment(
            "Old", "Old",
            LocalDate.of(2026, 12, 15),
            Assignment.Priority.LOW
        );
        existing.setUser(user);

        Assignment updated = new Assignment(
            "New", "New",
            LocalDate.of(2026,12,16),
            Assignment.Priority.HIGH
        );

        when(assignmentRepo.findById(1L)).thenReturn(Optional.of(existing));
        when(assignmentRepo.save(existing)).thenReturn(existing);
        
        Assignment result = assignmentService.updateAssignment(1L, 1L, updated);
        assertEquals("New", result.getTitle());
        assertEquals(Assignment.Priority.HIGH, result.getPriority());
    }

    //checks assignments can be deleted by ID
    @Test 
    void shouldDeleteAssignment(){
        User user = createUser(1L);

        Assignment assignment = new Assignment(
            "Delete this",
            "Test delete",
            LocalDate.of(2026,12,16),
            Assignment.Priority.MEDIUM
        );

        assignment.setUser(user);

        when(assignmentRepo.findById(1L)).thenReturn(Optional.of(assignment));

        assignmentService.deleteAssignment(1L, 1L);
        verify(assignmentRepo).delete(assignment);

    }

    @Test 
    //check user cant get into another users assignments
    void shouldPreventUserAccessingAnotherUsersAssignment(){
        User owner = createUser(1L);
        Assignment assignment = new Assignment(
            "My work",
            "Someone elses work",
            LocalDate.of(2026,12,15),
            Assignment.Priority.HIGH
        );
        assignment.setUser(owner);
        when(assignmentRepo.findById(1L))
        .thenReturn(Optional.of(assignment));

        assertThrows(RuntimeException.class, () -> 
        assignmentService.getAssignmentById(1L, 2L));
    }
}
