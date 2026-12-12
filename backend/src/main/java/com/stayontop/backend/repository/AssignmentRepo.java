package com.stayontop.backend.repository;

import com.stayontop.backend.model.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

//does db operations for the assignments 
@Repository
public interface AssignmentRepo extends JpaRepository<Assignment, Long> {
    List<Assignment> findByUserId(Long userId);

}
