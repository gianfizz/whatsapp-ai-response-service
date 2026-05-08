package com.example.whatsappairesponseservice.controller;

import com.example.whatsappairesponseservice.application.exception.InvalidChatMessageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(InvalidChatMessageException.class)
    public ResponseEntity<Map<String, String>> handleInvalidChatMessage(InvalidChatMessageException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }
}
