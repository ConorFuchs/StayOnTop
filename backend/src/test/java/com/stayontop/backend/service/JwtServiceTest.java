package com.stayontop.backend.service;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import static org.junit.jupiter.api.Assertions.*;


public class JwtServiceTest {
    private JwtService jwtService;

    @BeforeEach 
    //create test only secret to use for these
    void setUp(){
        String testSecret = Base64.getEncoder()
        .encodeToString("12121212121212121212121212124343434343434343".getBytes(StandardCharsets.UTF_8)
    );

    jwtService = new JwtService(testSecret);
    }

    //test jwt generates token for email
    @Test 
    void shouldGenerateToken(){
        String token = jwtService.generateToken("test@example.com");

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    //test emails are stored in token and can be extracted
    @Test 
    void shouldExtractEmailFromToken(){
        String token = jwtService.generateToken("test@example.com");
        String email = jwtService.extractEmail(token);
        assertEquals("test@example.com", email);
    }

    @Test
    //test valid tokens are accepted
    void shouldValidateCorrectToken(){
        String token = jwtService.generateToken("test@example.com");

        assertTrue(jwtService.isTokenValid(token, "test@example.com"));

    }

    @Test 
    //test rejecting tokens if linked to diff email
    void shouldRejectTokenForDifferentEmail(){
        String token = jwtService.generateToken("test@example.com");
        assertFalse(jwtService.isTokenValid(token, "dsds@example.com"));
    }

    //test invalid tokens rejected
    @Test 
    void shouldRejectInvalidToken(){
        assertFalse(jwtService.isTokenValid("invalid-token", "test@example.com"));
    }
}
