package com.pharmacy.sharing.controller;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import java.util.Map;
@RestControllerAdvice
public class RemoteErrorHandler {
    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<Map<String, String>> handle(RestClientException e) {
        return ResponseEntity.status(503).body(Map.of("error", "A dependent service is unavailable", "detail", String.valueOf(e.getMessage())));
    }
}
