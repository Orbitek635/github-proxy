package pl.atipera.githubproxy;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleException(ResponseStatusException ex){
        Map<String,Object> handler = new HashMap<>();
        handler.put("status",ex.getStatusCode().value());
        handler.put("message",ex.getReason());
        return ResponseEntity
                .status(ex.getStatusCode()).body(handler);
    }
    }