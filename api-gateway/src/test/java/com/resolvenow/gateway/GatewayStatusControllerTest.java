package com.resolvenow.gateway;

import com.resolvenow.gateway.controller.GatewayStatusController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("GatewayStatusController Unit Tests")
class GatewayStatusControllerTest {

    private GatewayStatusController controller;

    @BeforeEach
    void setUp() {
        controller = new GatewayStatusController();
    }

    @Test
    @DisplayName("GET / with HTML Accept header should return HTML status dashboard with 200 OK")
    void testRootReturnsHtmlDashboard() {
        Mono<ResponseEntity<?>> resultMono = controller.rootStatus("text/html,application/xhtml+xml");
        ResponseEntity<?> response = resultMono.block();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(MediaType.TEXT_HTML, response.getHeaders().getContentType());
        assertTrue(response.getBody() instanceof String);

        String html = (String) response.getBody();
        assertTrue(html.contains("SERVER RUNNING (200 OK)"));
        assertTrue(html.contains("ResolveNow Microservices"));
        assertTrue(html.contains("Neon PostgreSQL"));
    }

    @Test
    @DisplayName("GET / with JSON Accept header should return JSON server status payload with 200 OK")
    @SuppressWarnings("unchecked")
    void testRootReturnsJsonPayload() {
        Mono<ResponseEntity<?>> resultMono = controller.rootStatus("application/json");
        ResponseEntity<?> response = resultMono.block();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(MediaType.APPLICATION_JSON, response.getHeaders().getContentType());
        assertTrue(response.getBody() instanceof Map);

        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals("UP", body.get("status"));
        assertEquals(200, body.get("code"));
        assertTrue(body.get("message").toString().contains("RUNNING"));
        assertNotNull(body.get("services"));
        assertNotNull(body.get("endpoints"));
    }

    @Test
    @DisplayName("GET /status or /health should return JSON health status")
    void testHealthStatusEndpoint() {
        Mono<ResponseEntity<Map<String, Object>>> resultMono = controller.healthStatus();
        ResponseEntity<Map<String, Object>> response = resultMono.block();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(MediaType.APPLICATION_JSON, response.getHeaders().getContentType());

        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals("UP", body.get("status"));
        assertEquals(200, body.get("code"));
    }
}
