package com.stayontop.backend.service;
import com.stayontop.backend.model.Assignment;
import com.stayontop.backend.repository.AssignmentRepo;
import org.springframework.stereotype.Service;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.stayontop.backend.repository.ModuleRepo;
import com.stayontop.backend.model.Module;

//logic for managing the assignments
@Service
public class AssignmentService {

    private final AssignmentRepo assignmentRepo;
    private final ModuleRepo moduleRepo;

    //constructor
    public AssignmentService(AssignmentRepo assignmentRepo, ModuleRepo moduleRepo) {
        this.assignmentRepo = assignmentRepo;
        this.moduleRepo = moduleRepo;
    }

    public List<Assignment> getAllAssignments(Long userId) {
        return assignmentRepo.findByUserId(userId);
    }

    public Assignment createAssignment(Assignment assignment, Long userId) {
        assignment.setModule(getUserModule(
            assignment.getModule() != null ? assignment.getModule().getId() : null, userId)
        );
        return assignmentRepo.save(assignment);
    }
    //make sure assignment belongs to user
    public Assignment getAssignmentById(Long id, Long userId){
        return assignmentRepo.findById(id)
        .filter(assignment -> assignment.getUser().getId().equals(userId))
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Assignment not found"));

    }

    public Assignment updateAssignment(Long id, Long userId, Assignment updatedAssignment){
        Assignment existingAssignment = getAssignmentById(id, userId);
        existingAssignment.setTitle(updatedAssignment.getTitle());
        existingAssignment.setDescription(updatedAssignment.getDescription());
        existingAssignment.setDueDate(updatedAssignment.getDueDate());
        existingAssignment.setPriority(updatedAssignment.getPriority());
        existingAssignment.setCompleted(updatedAssignment.isCompleted());

        //check module belongs to user
        existingAssignment.setModule(getUserModule(
        updatedAssignment.getModule() != null
            ? updatedAssignment.getModule().getId()
            : null,
        userId
    ));

        return assignmentRepo.save(existingAssignment);
    }
    //making it so deletes only for specific users
    public void deleteAssignment(Long id, Long userId){
        Assignment assignment = getAssignmentById(id, userId);
        assignmentRepo.delete(assignment);
    }

    //check modules belong to user
    private Module getUserModule(Long moduleId, Long userId) {
    if (moduleId == null) {
        return null;
    }

    return moduleRepo.findByIdAndUserId(moduleId, userId)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "Module not found"
        ));
}
}
