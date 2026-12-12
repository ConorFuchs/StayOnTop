package com.stayontop.backend.service;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey signingKey;

    //read secret from app.props
    public JwtService(@Value("${app.jwt.secret}") String secret){
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    //generate tokens
    public String generateToken(String email){
        long expirationTime = 1000 * 60 * 60; //keep it for 1 hour
        
        return Jwts.builder().subject(email).issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + expirationTime))
        .signWith(signingKey).compact();

    }

    //extract email in token
    public String extractEmail(String token){
        return extractClaims(token).getSubject();
    }

    //check if valid
    public boolean isTokenValid(String token, String email){
        try{
            return extractEmail(token).equals(email) && extractClaims(token)
            .getExpiration().after(new Date());
        }catch(Exception exception){
            return false;
        }
    }

    //verfy token
    private Claims extractClaims(String token){
        return Jwts.parser()
        .verifyWith(signingKey)
        .build()
        .parseSignedClaims(token)
        .getPayload();
    }
    
}
