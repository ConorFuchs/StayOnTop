package com.stayontop.backend.controller;
import com.stayontop.backend.model.User;
import com.stayontop.backend.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController 
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService = authService;
    }

    //need input required to reg
    public record RegisterRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 72) String password
    ){

    }
    //never return pass or hash
    public record UserResponse(Long id, String email){

    }

        public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password
    ){

    }

    public record LoginResponse(String token){}

    @PostMapping ("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request){
        User user = authService.registerUser(
            request.email(),
            request.password() 
        );
        return new UserResponse(user.getId(), user.getEmail());
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request){

        String token = authService.loginUser(request.email(), request.password()
    );

        return new LoginResponse(token);
    }



}
