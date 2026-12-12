package com.stayontop.backend.controller;
import com.stayontop.backend.model.Assignment;
import com.stayontop.backend.service.AssignmentService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {
    private final AssignmentService assignmentService;
    public AssignmentController(AssignmentService assignmentService){
        this.assignmentService = assignmentService;
    }
    
    //get all assignments
    @GetMapping 
    public List<Assignment> getAllAssignments(){
        return assignmentService.getAllAssignments();
    }

    //get assignment by id
    @GetMapping("/{id}")
    public Assignment getAssignmentById(@PathVariable Long id){
        return assignmentService.getAssignmentById(id);
    }

    //create assignment
    @PostMapping 
    public Assignment createAssignment(@RequestBody Assignment assignment){
        return assignmentService.createAssignment(assignment);
    }

    //update assignment
    @PutMapping("/{id}")
    public Assignment updateAssignment(
        @PathVariable Long id,
        @RequestBody Assignment assignment){
            return assignmentService.updateAssignment(id, assignment);
        }

    //delet assignment
    @DeleteMapping("/{id}")
    public void deleteAssignment(@PathVariable Long id){
        assignmentService.deleteAssignment(id);
    }
    
}
