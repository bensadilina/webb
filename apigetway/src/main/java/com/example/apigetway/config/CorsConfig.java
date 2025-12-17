package com.example.apigetway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import java.util.Arrays;
import java.util.List;

@Configuration
public class CorsConfig {  // Classe renommée pour éviter le conflit
    
    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration corsConfig = new CorsConfiguration();
        
        // Autoriser toutes les origines en développement
        corsConfig.setAllowedOriginPatterns(List.of("*"));
        
        // Méthodes autorisées
        corsConfig.setAllowedMethods(Arrays.asList(
            "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS", "HEAD"
        ));
        
        // Headers autorisés
        corsConfig.setAllowedHeaders(Arrays.asList(
            "Origin", "Accept", "X-Requested-With", "Content-Type", 
            "Access-Control-Request-Method", "Access-Control-Request-Headers",
            "Authorization", "X-Auth-Token", "X-API-Key", "Cache-Control"
        ));
        
        // Headers exposés
        corsConfig.setExposedHeaders(Arrays.asList(
            "Access-Control-Allow-Origin", "Access-Control-Allow-Credentials",
            "Authorization", "X-Auth-Token", "X-API-Gateway", "X-Service-Instance"
        ));
        
        // Autoriser les credentials
        corsConfig.setAllowCredentials(true);
        
        // Cache des préflight requests
        corsConfig.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfig);
        
        return new CorsWebFilter(source);
    }
}