package com.stayontop.backend.service;
import com.stayontop.backend.model.Assignment;
import com.stayontop.backend.repository.AssignmentRepo;
import org.springframework.stereotype.Service;
import java.util.List;

//logic for managing the assignments
@Service
public class AssignmentService {

    private final AssignmentRepo assignmentRepo;

    //constructor
    public AssignmentService(AssignmentRepo assignmentRepo) {
        this.assignmentRepo = assignmentRepo;
    }

    public List<Assignment> getAllAssignments() {
        return assignmentRepo.findAll();
    }

    public Assignment createAssignment(Assignment assignment) {
        return assignmentRepo.save(assignment);
    }

    public Assignment getAssignmentById(Long id){
        return assignmentRepo.findById(id).orElseThrow(() -> new RuntimeException("Assignment not found with ID: " + id));

    }

    public Assignment updateAssignment(Long id, Assignment updatedAssignment){
        Assignment existingAssignment = getAssignmentById(id);
        existingAssignment.setTitle(updatedAssignment.getTitle());
        existingAssignment.setDescription(updatedAssignment.getDescription());
        existingAssignment.setDueDate(updatedAssignment.getDueDate());
        existingAssignment.setPriority(updatedAssignment.getPriority());
        existingAssignment.setCompleted(updatedAssignment.isCompleted());

        return assignmentRepo.save(existingAssignment);
    }

    public void deleteAssignment(Long id){
        if(!assignmentRepo.existsById(id)){
            throw new RuntimeException("Assignment not found - ID: " + id);
        }
        assignmentRepo.deleteById(id);
    }
}
