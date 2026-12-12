package com.stayontop.backend.controller;
import com.stayontop.backend.model.Module;
import com.stayontop.backend.model.User;
import com.stayontop.backend.repository.UserRepo;
import com.stayontop.backend.service.ModuleService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController 
@RequestMapping("/api/modules")
public class ModuleController {

    private final ModuleService moduleService;
    private final UserRepo userRepo;

    public ModuleController(ModuleService moduleService, UserRepo userRepo) {
        this.moduleService = moduleService;
        this.userRepo = userRepo;
    }

    //retrieve auth user from db
    private User getAuthenticatedUser(Authentication authentication) {
        return userRepo.findByEmail(authentication.getName())
            .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                HttpStatus.NOT_FOUND, "User not found"
            ));
    }

    //retrieve all modules for user
    @GetMapping
    public List<Module> getAllModules(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return moduleService.getAllModules(user.getId());
    }

    //retrieve one module
    @GetMapping("/{id}")
    public Module getModuleById(
            @PathVariable Long id, Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return moduleService.getModuleById(id, user.getId());
    }

    //create module
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Module createModule(
            @RequestBody Module module, Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        module.setUser(user);
        return moduleService.createModule(module, user.getId());
    }

    //update module
    @PutMapping("/{id}")
    public Module updateModule(
            @PathVariable Long id,
            @RequestBody Module module,
            Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        return moduleService.updateModule(id, user.getId(), module);
    }

    //delete module
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteModule(
            @PathVariable Long id, Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        moduleService.deleteModule(id, user.getId());
    }
}
