package com.stayontop.backend.service;
import com.stayontop.backend.model.Module;
import com.stayontop.backend.repository.ModuleRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class ModuleService {
    private final ModuleRepo moduleRepo;
    
    public ModuleService(ModuleRepo moduleRepo) {
        this.moduleRepo = moduleRepo;
    }

    //return modules to user
    public List<Module> getAllModules(Long userId) {
        return moduleRepo.findByUserId(userId);
    }

    //create new module but check dupes
    public Module createModule(Module module, Long userId) {
        if (moduleRepo.existsByCodeAndUserId(module.getCode(), userId)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Module code already exists"
            );
        }

        return moduleRepo.save(module);
    }

    //find module if it belongs to user
    public Module getModuleById(Long id, Long userId) {
        return moduleRepo.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Module not found"
            ));
    }

    //updates module
    public Module updateModule(Long id, Long userId, Module updatedModule) {
        Module existingModule = getModuleById(id, userId);

        if (!existingModule.getCode().equals(updatedModule.getCode())
                && moduleRepo.existsByCodeAndUserId(updatedModule.getCode(), userId)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Module code already exists"
            );
        }

        existingModule.setName(updatedModule.getName());
        existingModule.setCode(updatedModule.getCode());
        existingModule.setDescription(updatedModule.getDescription());

        return moduleRepo.save(existingModule);
    }

    //deletes module
    public void deleteModule(Long id, Long userId) {
        Module module = getModuleById(id, userId);
        moduleRepo.delete(module);
    }

}
