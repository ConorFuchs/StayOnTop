package com.stayontop.backend.exception;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice 
public class GlobalExceptionHandler {
    

    //handle invalid req 
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(
        MethodArgumentNotValidException exception){

            String message = exception.getBindingResult()
            .getFieldErrors()
            .stream()
            .findFirst()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .orElse("Invalid request data");

            return buildResponse(HttpStatus.BAD_REQUEST, message);
        }

    @ExceptionHandler (BadCredentialsException.class)
    public ResponseEntity<Map<String,Object>> handleBadCredentials(
        BadCredentialsException exception){
            return buildResponse(HttpStatus.UNAUTHORIZED, exception.getMessage());
        }

    @ExceptionHandler (ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleResponseStatus(
        ResponseStatusException exception){
            return buildResponse(HttpStatus.valueOf(exception.getStatusCode().value()),
             exception.getReason()
            );
        }
    


    

        //build error response
    private ResponseEntity<Map<String, Object>> buildResponse(
        HttpStatus status, String message){

            Map<String, Object> response = Map.of(
                "timestamp", LocalDateTime.now().toString(),
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", message
            );

            return ResponseEntity.status(status).body(response);
        }
    
    
}
