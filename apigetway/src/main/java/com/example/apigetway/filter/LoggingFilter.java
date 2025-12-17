package com.example.apigetway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.Set;

@Component
public class LoggingFilter implements GlobalFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(LoggingFilter.class);
    private static final Set<String> HEADERS_TO_LOG = Set.of(
        "Authorization", "Content-Type", "User-Agent", "X-Forwarded-For"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        URI uri = request.getURI();
        HttpMethod method = request.getMethod();
        String methodName = method != null ? method.name() : "UNKNOWN"; // Correction ici
        String path = uri.getPath();
        String query = uri.getQuery() != null ? "?" + uri.getQuery() : "";
        
        long startTime = System.currentTimeMillis();
        
        // Log de la requête entrante
        logger.info(">>> Incoming Request: {} {}{}", methodName, path, query);
        
        // Log des headers importants
        request.getHeaders().forEach((header, values) -> {
            if (HEADERS_TO_LOG.contains(header)) {
                logger.debug("    Header {}: {}", header, values);
            }
        });
        
        // Log de l'adresse IP du client
        String clientIp = request.getHeaders().getFirst("X-Forwarded-For");
        if (clientIp == null) {
            clientIp = request.getRemoteAddress() != null ? 
                      request.getRemoteAddress().getAddress().getHostAddress() : "unknown";
        }
        logger.debug("    Client IP: {}", clientIp);
        
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            long duration = System.currentTimeMillis() - startTime;
            int statusCode = exchange.getResponse().getStatusCode() != null ? 
                           exchange.getResponse().getStatusCode().value() : 0;
            
            logger.info("<<< Response: {} {}{} - Status: {} - Duration: {}ms", 
                methodName, path, query, statusCode, duration);
        }));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}