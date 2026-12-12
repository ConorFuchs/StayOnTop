package com.stayontop.backend.service;
import com.stayontop.backend.model.User;
import com.stayontop.backend.repository.UserRepo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class AuthService {
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepo userRepo, PasswordEncoder passwordEncoder, JwtService jwtService){
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    //register user
    public User registerUser(String email, String password){
        if(userRepo.existsByEmail(email)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered)");

        }
        //hash pass then save
        String hashedPassword = passwordEncoder.encode(password);
        User user = new User(email, hashedPassword);

        return userRepo.save(user);
    }

    //authenticate users and gen a JWT
    public String loginUser(String email, String password){
        User user = userRepo.findByEmail(email).orElseThrow(() -> 
        new BadCredentialsException("Invalid email or password"));

        if(!passwordEncoder.matches(password, user.getPassword())){
            throw new BadCredentialsException("Invalid email or password");
        }

        return jwtService.generateToken(user.getEmail());
    }
}
