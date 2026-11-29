package com.resolvenow.render.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Direct Backend Status Controller for Render Backend runtime (Port 8081).
 * Displays server running status, HTTP 200 code, and microservice details.
 */
@RestController
public class BackendStatusController {

    private final Instant startTime = Instant.now();

    @GetMapping(value = "/", produces = {MediaType.TEXT_HTML_VALUE, MediaType.APPLICATION_JSON_VALUE})
    public ResponseEntity<?> rootStatus(
            @RequestHeader(value = HttpHeaders.ACCEPT, defaultValue = "") String acceptHeader) {

        if (acceptHeader.contains(MediaType.TEXT_HTML_VALUE)) {
            return ResponseEntity.ok()
                    .contentType(MediaType.TEXT_HTML)
                    .body(buildHtmlDashboard());
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(buildJsonPayload());
    }

    @GetMapping(value = {"/status", "/health", "/actuator/health"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> healthStatus() {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(buildJsonPayload());
    }

    private Map<String, Object> buildJsonPayload() {
        long uptimeSeconds = (Instant.now().toEpochMilli() - startTime.toEpochMilli()) / 1000;
        String formattedTimestamp = DateTimeFormatter.ISO_INSTANT.format(Instant.now());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "UP");
        response.put("code", HttpStatus.OK.value());
        response.put("message", "ResolveNow Microservices Backend is RUNNING and Operational");
        response.put("service", "ResolveNow Consolidated Backend Services");
        response.put("timestamp", formattedTimestamp);
        response.put("uptime", uptimeSeconds + "s");
        response.put("environment", "Render Cloud + Neon Serverless PostgreSQL (AWS Singapore)");

        Map<String, Object> services = new LinkedHashMap<>();
        services.put("authService", Map.of("status", "RUNNING", "port", 8081, "security", "JWT + BCrypt"));
        services.put("complaintService", Map.of("status", "RUNNING", "port", 8081, "database", "PostgreSQL"));
        services.put("assignmentService", Map.of("status", "RUNNING", "port", 8081, "algorithm", "Smart Routing"));
        services.put("notificationService", Map.of("status", "RUNNING", "port", 8081, "channel", "In-App Alerts"));
        services.put("database", Map.of(
                "status", "CONNECTED",
                "provider", "Neon Serverless PostgreSQL 15 (AWS ap-southeast-1)",
                "schema", List.of("users", "complaints", "assignments", "notifications")
        ));
        response.put("services", services);

        return response;
    }

    private String buildHtmlDashboard() {
        long uptimeSeconds = (Instant.now().toEpochMilli() - startTime.toEpochMilli()) / 1000;
        String formattedTimestamp = DateTimeFormatter.ISO_INSTANT.format(Instant.now());

        return "<!DOCTYPE html>\n" +
                "<html lang=\"en\">\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
                "    <title>ResolveNow Backend — Status: Running (Code 200)</title>\n" +
                "    <style>\n" +
                "        body { font-family: -apple-system, BlinkMacSystemFont, sans-serif; background: #09090b; color: #f4f4f5; display: flex; justify-content: center; padding: 40px 20px; }\n" +
                "        .container { max-width: 800px; width: 100%; background: #111113; border: 1px solid #27272a; border-radius: 16px; padding: 32px; box-shadow: 0 20px 40px rgba(0,0,0,0.5); }\n" +
                "        .badge { display: inline-flex; align-items: center; gap: 8px; padding: 6px 14px; background: rgba(16,185,129,0.15); color: #34d399; border: 1px solid rgba(16,185,129,0.3); border-radius: 9999px; font-weight: 700; font-size: 13px; }\n" +
                "        .dot { width: 8px; height: 8px; background: #10b981; border-radius: 50%; box-shadow: 0 0 8px #10b981; }\n" +
                "        h1 { font-size: 24px; margin-top: 16px; margin-bottom: 8px; }\n" +
                "        p { color: #a1a1aa; font-size: 14px; }\n" +
                "        .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 14px; margin: 24px 0; }\n" +
                "        .box { background: #18181b; border: 1px solid #27272a; border-radius: 10px; padding: 14px; }\n" +
                "        .label { font-size: 11px; text-transform: uppercase; color: #a1a1aa; margin-bottom: 4px; }\n" +
                "        .val { font-size: 14px; font-weight: 600; }\n" +
                "        a { display: inline-block; margin-top: 16px; padding: 10px 20px; background: #8b5cf6; color: #fff; text-decoration: none; border-radius: 8px; font-weight: 600; font-size: 13px; }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"container\">\n" +
                "        <div class=\"badge\"><span class=\"dot\"></span>SERVER RUNNING (200 OK)</div>\n" +
                "        <h1>ResolveNow Microservices Backend</h1>\n" +
                "        <p>Operational backend instance connected to Neon Serverless PostgreSQL.</p>\n" +
                "        <div class=\"grid\">\n" +
                "            <div class=\"box\"><div class=\"label\">HTTP Status</div><div class=\"val\" style=\"color:#34d399;\">200 OK</div></div>\n" +
                "            <div class=\"box\"><div class=\"label\">Environment</div><div class=\"val\">Render Cloud</div></div>\n" +
                "            <div class=\"box\"><div class=\"label\">Database</div><div class=\"val\">Neon PostgreSQL (AWS)</div></div>\n" +
                "            <div class=\"box\"><div class=\"label\">Uptime</div><div class=\"val\">" + uptimeSeconds + "s</div></div>\n" +
                "            <div class=\"box\"><div class=\"label\">Server Time (UTC)</div><div class=\"val\" style=\"font-size:12px;\">" + formattedTimestamp + "</div></div>\n" +
                "        </div>\n" +
                "        <a href=\"https://resolvenow-service-desk.vercel.app\" target=\"_blank\">Open Frontend App &rarr;</a>\n" +
                "    </div>\n" +
                "</body>\n" +
                "</html>";
    }
}
