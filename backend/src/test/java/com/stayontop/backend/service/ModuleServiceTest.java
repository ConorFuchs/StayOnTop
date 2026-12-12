package com.stayontop.backend.service;
import com.stayontop.backend.model.Module;
import com.stayontop.backend.model.User;
import com.stayontop.backend.repository.ModuleRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class ModuleServiceTest {
    
    @Mock
    private ModuleRepo moduleRepo;

    @InjectMocks
    private ModuleService moduleService;

    //create test user
    private User createUser(Long id) {
        User user = new User("test@example.com", "hashedPassword");
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    //test auth users modules retrieved
    @Test
    void shouldReturnAllModulesForUser() {
        when(moduleRepo.findByUserId(1L))
                .thenReturn(List.of(new Module("Cloud Dev", "CA", "Cloud mod")));

        List<Module> result = moduleService.getAllModules(1L);

        assertEquals(1, result.size());
        assertEquals("Cloud Dev", result.get(0).getName());
        verify(moduleRepo).findByUserId(1L);
    }

    //test that a new modules saved if not in use
     @Test
        void shouldCreateModule() {
        Module module = new Module("Cloud Dev", "CA", "Cloud mod");

        when(moduleRepo.existsByCodeAndUserId("CA", 1L)).thenReturn(false);
        when(moduleRepo.save(module)).thenReturn(module);

        Module result = moduleService.createModule(module, 1L);

        assertEquals("Cloud Dev", result.getName());
        verify(moduleRepo).save(module);
    }

    //test dupe module codes rejected for user
    @Test
    void shouldRejectDuplicateModuleCode() {
        Module module = new Module("Cloud Dev", "CA", "Cloud mod");

        when(moduleRepo.existsByCodeAndUserId("CA", 1L)).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> moduleService.createModule(module, 1L)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(moduleRepo, never()).save(any(Module.class));
    }

    @Test
    //test mod can be retrieved using id and owner id
    void shouldReturnModuleById() {
        User user = createUser(1L);
        Module module = new Module("Cloud Dev", "CA", "Cloud mod");
        module.setUser(user);

        when(moduleRepo.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(module));

        Module result = moduleService.getModuleById(1L, 1L);

        assertEquals("Cloud Dev", result.getName());
    }

    //tes missing module or ones for other user return error
    @Test
    void shouldRejectAccessToMissingOrOtherUsersModule() {
        when(moduleRepo.findByIdAndUserId(1L, 2L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> moduleService.getModuleById(1L, 2L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    //tests existing modules can be updated
    @Test
        void shouldUpdateModule() {
        User user = createUser(1L);
        Module existingModule = new Module("Cloud Dev", "CA", "Old");
        existingModule.setUser(user);

        Module updatedModule = new Module(
                "New Cloud Dev", "CA", "New desc"
        );

        when(moduleRepo.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(existingModule));
        when(moduleRepo.save(existingModule)).thenReturn(existingModule);

        Module result = moduleService.updateModule(1L, 1L, updatedModule);

        assertEquals("New Cloud Dev", result.getName());
        assertEquals("New desc", result.getDescription());
        verify(moduleRepo).save(existingModule);
    }

    //test update cant change module to a used code
    @Test
    void shouldRejectDuplicateCodeDuringUpdate() {
        User user = createUser(1L);
        Module existingModule = new Module("Cloud Dev", "CA", "Cloud mod");
        existingModule.setUser(user);

        Module updatedModule = new Module("DB Dev", "DB", "DB mod");

        when(moduleRepo.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(existingModule));
        when(moduleRepo.existsByCodeAndUserId("DB", 1L)).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> moduleService.updateModule(1L, 1L, updatedModule)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(moduleRepo, never()).save(any(Module.class));
    }

    //tests module can be deleted by owner
    @Test
    void shouldDeleteModule() {
        User user = createUser(1L);
        Module module = new Module("Cloud Dev", "CA", "Cloud mod");
        module.setUser(user);

        when(moduleRepo.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(module));

        moduleService.deleteModule(1L, 1L);

        verify(moduleRepo).delete(module);
    }

}
