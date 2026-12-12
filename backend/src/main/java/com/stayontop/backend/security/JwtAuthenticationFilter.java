package com.stayontop.backend.security;
import com.stayontop.backend.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService){
        this.jwtService = jwtService;
    }

    @Override
    protected  void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain) throws ServletException, IOException{

            //read auth header
            String authHeader = request.getHeader("Authorization");

            //continue if no brearer tokens supplied
            if(authHeader == null || !authHeader.startsWith("Bearer ")){
                filterChain.doFilter(request, response);
                return;
            }

            //extract jwt from header
            String token = authHeader.substring(7);

            try{
                //read email
                String email = jwtService.extractEmail(token);

                //authenticate user
                if(email != null && SecurityContextHolder.getContext().getAuthentication() == null){
                    if(jwtService.isTokenValid(token, email)){
                        UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(email, null, Collections.emptyList()
                    );

                    authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            }catch(Exception exception){
                //invalid tokens not auth
                SecurityContextHolder.clearContext();
            }

            filterChain.doFilter(request, response);
        }
     
    
    
}
