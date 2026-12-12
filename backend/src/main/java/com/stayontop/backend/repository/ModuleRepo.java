package com.stayontop.backend.repository;
import com.stayontop.backend.model.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository 
public interface ModuleRepo extends JpaRepository<Module, Long> {
    //find modules for a user
    List<Module> findByUserId(Long userId);
    //find specfic mod that user has
    Optional<Module> findByIdAndUserId(Long id, Long userId);
    //check whether module codes in use
    boolean existsByCodeAndUserId(String code, Long userId);
}
