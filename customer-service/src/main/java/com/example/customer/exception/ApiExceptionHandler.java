package com.example.customer.exception;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.Map;
@RestControllerAdvice
public class ApiExceptionHandler {
  @ExceptionHandler(ResponseStatusException.class)
  ResponseEntity<?> status(ResponseStatusException e, HttpServletRequest r) {
    return ResponseEntity.status(e.getStatusCode()).body(Map.of("timestamp", Instant.now().toString(),
      "status", e.getStatusCode().value(), "message", e.getReason() == null ? "Request failed" : e.getReason(),
      "path", r.getRequestURI()));
  }
  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<?> validation(MethodArgumentNotValidException e, HttpServletRequest r) {
    String msg = e.getBindingResult().getFieldErrors().stream().map(x -> x.getField()+": "+x.getDefaultMessage()).findFirst().orElse("Invalid request");
    return ResponseEntity.badRequest().body(Map.of("timestamp", Instant.now().toString(),"status",400,"message",msg,"path",r.getRequestURI()));
  }
}
