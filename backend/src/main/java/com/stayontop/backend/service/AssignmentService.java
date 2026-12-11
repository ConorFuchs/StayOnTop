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
}
