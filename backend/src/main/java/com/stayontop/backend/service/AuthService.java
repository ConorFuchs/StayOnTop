package com.stayontop.backend.service;
import com.stayontop.backend.model.User;
import com.stayontop.backend.repository.UserRepo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepo userRepo, PasswordEncoder passwordEncoder){
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    //register user
    public User registerUser(String email, String password){
        if(userRepo.existsByEmail(email)){
            throw new RuntimeException("Email already registered)");

        }
        //hash pass then save
        String hashedPassword = passwordEncoder.encode(password);
        User user = new User(email, hashedPassword);

        return userRepo.save(user);
    }
}
