package com.stayontop.backend.controller;
import com.stayontop.backend.model.Assignment;
import com.stayontop.backend.service.AssignmentService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.stayontop.backend.model.User;
import com.stayontop.backend.repository.UserRepo;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;


@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {
    private final AssignmentService assignmentService;
    private final UserRepo userRepo;

    public AssignmentController(AssignmentService assignmentService, UserRepo userRepo){
        this.assignmentService = assignmentService;
        this.userRepo = userRepo;
    }

    //find user by email
    private User getAuthenticatedUser(Authentication authentication){
        return userRepo.findByEmail(authentication.getName())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    
    //get users assignments
    @GetMapping 
    public List<Assignment> getAllAssignments(Authentication authentication){
        User user = getAuthenticatedUser(authentication);
        return assignmentService.getAllAssignments(user.getId());
    }

    //get assignment by id
    @GetMapping("/{id}")
    public Assignment getAssignmentById(@PathVariable Long id, Authentication authentication){
        User user = getAuthenticatedUser(authentication);
        return assignmentService.getAssignmentById(id, user.getId());
    }

    //create assignment
    @PostMapping 
    public Assignment createAssignment(@RequestBody Assignment assignment, Authentication authentication){
        User user = getAuthenticatedUser(authentication);
        assignment.setUser(user);
        return assignmentService.createAssignment(assignment, user.getId());
    }

    //update assignment
    @PutMapping("/{id}")
    public Assignment updateAssignment(
        @PathVariable Long id,
        @RequestBody Assignment assignment,
        Authentication authentication){
            User user = getAuthenticatedUser(authentication);
            return assignmentService.updateAssignment(id, user.getId(), assignment);
        }

    //delet assignment
    @DeleteMapping("/{id}")
    public void deleteAssignment(@PathVariable Long id, Authentication authentication){
        User user = getAuthenticatedUser(authentication);
        assignmentService.deleteAssignment(id, user.getId());
    }
    
}
