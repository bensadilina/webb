package com.example.apigetway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/event-service")
    public Mono<ResponseEntity<Map<String, Object>>> eventServiceFallback() {
        return createFallbackResponse("Event Service", "event-service");
    }

    @GetMapping("/participant-service")
    public Mono<ResponseEntity<Map<String, Object>>> participantServiceFallback() {
        return createFallbackResponse("Participant Service", "participant-service");
    }

    @GetMapping("/notification-service")
    public Mono<ResponseEntity<Map<String, Object>>> notificationServiceFallback() {
        return createFallbackResponse("Notification Service", "notification-service");
    }

    @GetMapping("/default")
    public Mono<ResponseEntity<Map<String, Object>>> defaultFallback() {
        return createFallbackResponse("Service", "general");
    }

    private Mono<ResponseEntity<Map<String, Object>>> createFallbackResponse(String serviceName, String serviceCode) {
        return Mono.fromCallable(() -> {
            Map<String, Object> response = new HashMap<>();
            response.put("timestamp", LocalDateTime.now());
            response.put("status", HttpStatus.SERVICE_UNAVAILABLE.value());
            response.put("error", "Service Unavailable");
            response.put("message", serviceName + " is temporarily unavailable. Please try again later.");
            response.put("service", serviceCode);
            response.put("path", "/fallback/" + serviceCode);
            
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(response);
        });
    }
}