package com.resolvenow.render;

import com.resolvenow.render.controller.BackendStatusController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BackendStatusController Unit Tests")
class BackendStatusControllerTest {

    private BackendStatusController controller;

    @BeforeEach
    void setUp() {
        controller = new BackendStatusController();
    }

    @Test
    @DisplayName("GET / with HTML Accept header should return HTML dashboard with 200 OK")
    void testRootReturnsHtmlDashboard() {
        ResponseEntity<?> response = controller.rootStatus("text/html,application/xhtml+xml");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(MediaType.TEXT_HTML, response.getHeaders().getContentType());
        assertTrue(response.getBody() instanceof String);

        String html = (String) response.getBody();
        assertTrue(html.contains("SERVER RUNNING (200 OK)"));
        assertTrue(html.contains("ResolveNow Microservices Backend"));
    }

    @Test
    @DisplayName("GET / with JSON Accept header should return JSON status payload with 200 OK")
    @SuppressWarnings("unchecked")
    void testRootReturnsJsonPayload() {
        ResponseEntity<?> response = controller.rootStatus("application/json");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(MediaType.APPLICATION_JSON, response.getHeaders().getContentType());
        assertTrue(response.getBody() instanceof Map);

        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals("UP", body.get("status"));
        assertEquals(200, body.get("code"));
        assertTrue(body.get("message").toString().contains("RUNNING"));
    }

    @Test
    @DisplayName("GET /status should return JSON health status with code 200")
    void testHealthStatusEndpoint() {
        ResponseEntity<Map<String, Object>> response = controller.healthStatus();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(MediaType.APPLICATION_JSON, response.getHeaders().getContentType());

        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals("UP", body.get("status"));
        assertEquals(200, body.get("code"));
    }
}
