package com.stayontop.backend.repository;

import com.stayontop.backend.model.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

//does db operations for the assignments 
@Repository
public interface AssignmentRepo extends JpaRepository<Assignment, Long> {

}
