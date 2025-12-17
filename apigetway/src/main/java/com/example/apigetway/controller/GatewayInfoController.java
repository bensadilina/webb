package com.example.apigetway.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.route.RouteDefinitionLocator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/gateway")
public class GatewayInfoController {

    @Autowired
    private RouteDefinitionLocator routeDefinitionLocator;

    @GetMapping("/routes")
    public Mono<ResponseEntity<Map<String, Object>>> getRoutes() {
        return routeDefinitionLocator.getRouteDefinitions()
            .collectList()
            .map(routes -> {
                Map<String, Object> response = new HashMap<>();
                response.put("timestamp", LocalDateTime.now());
                response.put("totalRoutes", routes.size());
                response.put("routes", routes);
                return ResponseEntity.ok(response);
            });
    }

    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getGatewayInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("name", "API Gateway");
        info.put("port", 8080);
        info.put("status", "running");
        info.put("timestamp", LocalDateTime.now());
        info.put("version", "1.0.0");
        info.put("description", "Gateway pour les microservices Event, Participant et Notification");
        
        // Services configurés
        Map<String, String> services = new HashMap<>();
        services.put("event-service", "http://localhost:8081");
        services.put("participant-service", "http://localhost:8082");
        services.put("notification-service", "http://localhost:8083");
        info.put("services", services);
        
        return ResponseEntity.ok(info);
    }
}