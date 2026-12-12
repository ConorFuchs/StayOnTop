package com.stayontop.backend.service;
import com.stayontop.backend.model.User;
import com.stayontop.backend.repository.UserRepo;

import io.jsonwebtoken.Jwt;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
    @Mock 
    private UserRepo userRepo;

    @Mock 
    private PasswordEncoder passwordEncoder;

    @Mock 
    private JwtService jwtService;

    @InjectMocks 
    private AuthService authService;

    @Test 
    //test user can reg successfully and encoded pass
    void shouldRegisterUserWithHashedPassword(){
        when(userRepo.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123!")).thenReturn("hashedPassword");

        when(userRepo.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = authService.registerUser("test@example.com", "Password123!");

        assertEquals("test@example.com", result.getEmail());
        assertEquals("hashedPassword", result.getPassword());
        verify(passwordEncoder).encode("Password123!");
        verify(userRepo).save(any(User.class));

    }

    @Test 
    //test system stops already registered emails being used
    void shouldRejectDuplicateEmail(){
        when(userRepo.existsByEmail("test@example.com")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class, () ->
            authService.registerUser("test@example.com", "Password123!")
        );
        
        assertEquals(409, exception.getStatusCode().value());
        verify(userRepo, never()).save(any(User.class));

    
    }
    //tests user can login with correct creds
    @Test
    void shouldLoginWithCorrectCredentials(){
        User user = new User("test@example.com", "hashedPassword");

        when(userRepo.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Password123!", "hashedPassword")).thenReturn(true);
        when(jwtService.generateToken("test@example.com")).thenReturn("test-jwt-token");

        String token = authService.loginUser("test@example.com", "Password123!");

        assertEquals("test-jwt-token", token);
        verify(jwtService).generateToken("test@example.com");
    }

    @Test 
    //tests logins rejected with incorrect pass
    void shouldRejectIncorrectPassword(){
        User user = new User("test@example.com", "hashedPassword");

        when(userRepo.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Wrong", "hashedPassword")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> 
        authService.loginUser("test@example.com", "Wrong"));

        verify(jwtService, never()).generateToken(anyString());
    }

    @Test 
    //test for emails that are unknown on db
    void shouldRejectLoginForUnknownEmail(){
        when(userRepo.findByEmail("idk@example.com")).thenReturn(Optional.empty());

        assertThrows(BadCredentialsException.class, () -> 
        authService.loginUser("idk@example.com", "Password123!"));

        verify(passwordEncoder, never()).matches(anyString(), anyString());
        verify(jwtService, never()).generateToken(anyString());
    }
}
