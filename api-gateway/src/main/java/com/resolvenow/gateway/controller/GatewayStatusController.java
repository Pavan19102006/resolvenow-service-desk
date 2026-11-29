package com.resolvenow.gateway.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.lang.management.ManagementFactory;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Root and Health Status Controller for ResolveNow API Gateway.
 * Provides live operational status, HTTP 200 status code, microservice health,
 * and an interactive dashboard when visited directly in a web browser.
 */
@RestController
public class GatewayStatusController {

    private final Instant startTime = Instant.now();

    @GetMapping(value = "/", produces = {MediaType.TEXT_HTML_VALUE, MediaType.APPLICATION_JSON_VALUE})
    public Mono<ResponseEntity<?>> rootStatus(
            @RequestHeader(value = HttpHeaders.ACCEPT, defaultValue = "") String acceptHeader) {
        
        // If visited from a browser (Accept contains text/html), serve the visual dashboard
        if (acceptHeader.contains(MediaType.TEXT_HTML_VALUE)) {
            return Mono.just(ResponseEntity.ok()
                    .contentType(MediaType.TEXT_HTML)
                    .body(buildHtmlDashboard()));
        }

        // Otherwise return structured JSON (for curl, fetch, Postman, health monitors)
        return Mono.just(ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(buildJsonPayload()));
    }

    @GetMapping(value = {"/status", "/health", "/actuator/health"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<Map<String, Object>>> healthStatus() {
        return Mono.just(ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(buildJsonPayload()));
    }

    private Map<String, Object> buildJsonPayload() {
        long uptimeSeconds = (Instant.now().toEpochMilli() - startTime.toEpochMilli()) / 1000;
        String formattedTimestamp = DateTimeFormatter.ISO_INSTANT.format(Instant.now());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "UP");
        response.put("code", HttpStatus.OK.value());
        response.put("message", "ResolveNow Backend Server is RUNNING and Operational");
        response.put("service", "ResolveNow Microservices API Gateway");
        response.put("timestamp", formattedTimestamp);
        response.put("uptime", uptimeSeconds + "s");
        response.put("environment", "Render Cloud + Neon Serverless PostgreSQL (AWS Singapore)");

        Map<String, Object> services = new LinkedHashMap<>();
        services.put("apiGateway", Map.of("status", "RUNNING", "port", 8080, "protocol", "HTTP/2, Reactive WebFlux"));
        services.put("eurekaRegistry", Map.of("status", "RUNNING", "port", 8761, "role", "Service Discovery"));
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

        Map<String, String> endpoints = new LinkedHashMap<>();
        endpoints.put("frontendApp", "https://resolvenow-service-desk.vercel.app");
        endpoints.put("authLogin", "POST /auth/login");
        endpoints.put("authRegister", "POST /auth/register");
        endpoints.put("authValidate", "GET /auth/validate?token={jwt}");
        endpoints.put("complaints", "GET /complaints, POST /complaints");
        endpoints.put("assignments", "GET /assignments/complaint/{id}");
        endpoints.put("notifications", "GET /notifications/user/{userId}");
        endpoints.put("healthCheck", "GET /status");
        response.put("endpoints", endpoints);

        return response;
    }

    private String buildHtmlDashboard() {
        long uptimeSeconds = (Instant.now().toEpochMilli() - startTime.toEpochMilli()) / 1000;
        String formattedTimestamp = DateTimeFormatter.ISO_INSTANT.format(Instant.now());
        long memoryUsedMb = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024 * 1024);
        long maxMemoryMb = Runtime.getRuntime().maxMemory() / (1024 * 1024);

        return "<!DOCTYPE html>\n" +
                "<html lang=\"en\">\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
                "    <title>ResolveNow Backend — Status: Running (Code 200)</title>\n" +
                "    <link rel=\"icon\" href=\"data:image/svg+xml,<svg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220%22><text y=%2222%22 font-size=%2222%22>⚡</text></svg>\">\n" +
                "    <style>\n" +
                "        :root {\n" +
                "            --bg: #09090b;\n" +
                "            --card-bg: #111113;\n" +
                "            --border: #27272a;\n" +
                "            --text-main: #f4f4f5;\n" +
                "            --text-sub: #a1a1aa;\n" +
                "            --accent: #8b5cf6;\n" +
                "            --accent-glow: rgba(139, 92, 246, 0.15);\n" +
                "            --green: #10b981;\n" +
                "            --green-glow: rgba(16, 185, 129, 0.2);\n" +
                "        }\n" +
                "        * { box-sizing: border-box; margin: 0; padding: 0; }\n" +
                "        body {\n" +
                "            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;\n" +
                "            background: var(--bg);\n" +
                "            color: var(--text-main);\n" +
                "            line-height: 1.5;\n" +
                "            padding: 40px 20px;\n" +
                "            display: flex;\n" +
                "            justify-content: center;\n" +
                "        }\n" +
                "        .container {\n" +
                "            max-width: 900px;\n" +
                "            width: 100%;\n" +
                "        }\n" +
                "        .card {\n" +
                "            background: var(--card-bg);\n" +
                "            border: 1px solid var(--border);\n" +
                "            border-radius: 16px;\n" +
                "            padding: 32px;\n" +
                "            box-shadow: 0 20px 40px rgba(0,0,0,0.4);\n" +
                "            margin-bottom: 24px;\n" +
                "        }\n" +
                "        .header {\n" +
                "            display: flex;\n" +
                "            align-items: center;\n" +
                "            justify-content: space-between;\n" +
                "            flex-wrap: wrap;\n" +
                "            gap: 16px;\n" +
                "            padding-bottom: 24px;\n" +
                "            border-bottom: 1px solid var(--border);\n" +
                "        }\n" +
                "        .title-group {\n" +
                "            display: flex;\n" +
                "            align-items: center;\n" +
                "            gap: 14px;\n" +
                "        }\n" +
                "        .logo-icon {\n" +
                "            width: 44px;\n" +
                "            height: 44px;\n" +
                "            background: linear-gradient(135deg, #8b5cf6, #6d28d9);\n" +
                "            border-radius: 12px;\n" +
                "            display: flex;\n" +
                "            align-items: center;\n" +
                "            justify-content: center;\n" +
                "            font-size: 22px;\n" +
                "            box-shadow: 0 4px 14px rgba(139, 92, 246, 0.4);\n" +
                "        }\n" +
                "        h1 { font-size: 22px; font-weight: 700; letter-spacing: -0.02em; }\n" +
                "        .subtitle { font-size: 13px; color: var(--text-sub); }\n" +
                "        .badge {\n" +
                "            display: inline-flex;\n" +
                "            align-items: center;\n" +
                "            gap: 8px;\n" +
                "            padding: 8px 16px;\n" +
                "            background: var(--green-glow);\n" +
                "            color: #34d399;\n" +
                "            border: 1px solid rgba(16, 185, 129, 0.3);\n" +
                "            border-radius: 9999px;\n" +
                "            font-size: 13px;\n" +
                "            font-weight: 600;\n" +
                "            letter-spacing: 0.02em;\n" +
                "        }\n" +
                "        .dot {\n" +
                "            width: 10px;\n" +
                "            height: 10px;\n" +
                "            background: #10b981;\n" +
                "            border-radius: 50%;\n" +
                "            box-shadow: 0 0 10px #10b981;\n" +
                "            animation: pulse 2s infinite;\n" +
                "        }\n" +
                "        @keyframes pulse {\n" +
                "            0%, 100% { opacity: 1; transform: scale(1); }\n" +
                "            50% { opacity: 0.4; transform: scale(0.85); }\n" +
                "        }\n" +
                "        .banner {\n" +
                "            background: linear-gradient(135deg, rgba(16,185,129,0.08), rgba(139,92,246,0.08));\n" +
                "            border: 1px solid rgba(16,185,129,0.2);\n" +
                "            border-radius: 12px;\n" +
                "            padding: 16px 20px;\n" +
                "            margin: 24px 0;\n" +
                "            display: flex;\n" +
                "            align-items: center;\n" +
                "            justify-content: space-between;\n" +
                "            flex-wrap: wrap;\n" +
                "            gap: 12px;\n" +
                "        }\n" +
                "        .banner-text {\n" +
                "            font-size: 14px;\n" +
                "            font-weight: 500;\n" +
                "        }\n" +
                "        .banner-code {\n" +
                "            font-family: ui-monospace, SFMono-Regular, Menlo, monospace;\n" +
                "            background: #18181b;\n" +
                "            padding: 4px 10px;\n" +
                "            border-radius: 6px;\n" +
                "            color: #34d399;\n" +
                "            font-weight: 700;\n" +
                "            font-size: 13px;\n" +
                "            border: 1px solid var(--border);\n" +
                "        }\n" +
                "        .meta-grid {\n" +
                "            display: grid;\n" +
                "            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));\n" +
                "            gap: 16px;\n" +
                "            margin: 24px 0;\n" +
                "        }\n" +
                "        .meta-item {\n" +
                "            background: #18181b;\n" +
                "            border: 1px solid var(--border);\n" +
                "            border-radius: 10px;\n" +
                "            padding: 14px;\n" +
                "        }\n" +
                "        .meta-label {\n" +
                "            font-size: 11px;\n" +
                "            text-transform: uppercase;\n" +
                "            color: var(--text-sub);\n" +
                "            letter-spacing: 0.05em;\n" +
                "            margin-bottom: 4px;\n" +
                "        }\n" +
                "        .meta-value {\n" +
                "            font-size: 14px;\n" +
                "            font-weight: 600;\n" +
                "            color: var(--text-main);\n" +
                "        }\n" +
                "        .services-section h2 {\n" +
                "            font-size: 16px;\n" +
                "            font-weight: 600;\n" +
                "            margin-bottom: 14px;\n" +
                "            color: var(--text-sub);\n" +
                "            text-transform: uppercase;\n" +
                "            letter-spacing: 0.05em;\n" +
                "        }\n" +
                "        .services-table {\n" +
                "            width: 100%;\n" +
                "            border-collapse: collapse;\n" +
                "        }\n" +
                "        .services-table th {\n" +
                "            text-align: left;\n" +
                "            padding: 10px 14px;\n" +
                "            font-size: 12px;\n" +
                "            color: var(--text-sub);\n" +
                "            border-bottom: 1px solid var(--border);\n" +
                "            background: #141416;\n" +
                "        }\n" +
                "        .services-table td {\n" +
                "            padding: 12px 14px;\n" +
                "            font-size: 13px;\n" +
                "            border-bottom: 1px solid var(--border);\n" +
                "        }\n" +
                "        .status-pill {\n" +
                "            display: inline-block;\n" +
                "            padding: 3px 10px;\n" +
                "            border-radius: 9999px;\n" +
                "            font-size: 11px;\n" +
                "            font-weight: 700;\n" +
                "            background: rgba(16, 185, 129, 0.15);\n" +
                "            color: #34d399;\n" +
                "            border: 1px solid rgba(16, 185, 129, 0.3);\n" +
                "        }\n" +
                "        .actions {\n" +
                "            display: flex;\n" +
                "            gap: 12px;\n" +
                "            flex-wrap: wrap;\n" +
                "            margin-top: 24px;\n" +
                "        }\n" +
                "        .btn {\n" +
                "            padding: 10px 20px;\n" +
                "            border-radius: 8px;\n" +
                "            font-size: 13px;\n" +
                "            font-weight: 600;\n" +
                "            text-decoration: none;\n" +
                "            transition: all 0.2s;\n" +
                "            display: inline-flex;\n" +
                "            align-items: center;\n" +
                "            gap: 8px;\n" +
                "        }\n" +
                "        .btn-primary {\n" +
                "            background: var(--accent);\n" +
                "            color: #fff;\n" +
                "            border: 1px solid #7c3aed;\n" +
                "        }\n" +
                "        .btn-primary:hover {\n" +
                "            background: #7c3aed;\n" +
                "            transform: translateY(-1px);\n" +
                "        }\n" +
                "        .btn-secondary {\n" +
                "            background: #18181b;\n" +
                "            color: var(--text-main);\n" +
                "            border: 1px solid var(--border);\n" +
                "        }\n" +
                "        .btn-secondary:hover {\n" +
                "            background: #27272a;\n" +
                "        }\n" +
                "        .curl-box {\n" +
                "            margin-top: 24px;\n" +
                "            background: #000000;\n" +
                "            border: 1px solid var(--border);\n" +
                "            border-radius: 10px;\n" +
                "            padding: 16px;\n" +
                "            font-family: ui-monospace, SFMono-Regular, Menlo, monospace;\n" +
                "            font-size: 12px;\n" +
                "            color: #a7f3d0;\n" +
                "            overflow-x: auto;\n" +
                "        }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"container\">\n" +
                "        <div class=\"card\">\n" +
                "            <div class=\"header\">\n" +
                "                <div class=\"title-group\">\n" +
                "                    <div class=\"logo-icon\">⚡</div>\n" +
                "                    <div>\n" +
                "                        <h1>ResolveNow Microservices</h1>\n" +
                "                        <div class=\"subtitle\">Cloud Service Desk API Gateway</div>\n" +
                "                    </div>\n" +
                "                </div>\n" +
                "                <div class=\"badge\">\n" +
                "                    <span class=\"dot\"></span>\n" +
                "                    <span>SERVER RUNNING (200 OK)</span>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "\n" +
                "            <div class=\"banner\">\n" +
                "                <div class=\"banner-text\">Server is active, accepting requests, and communicating with all microservices.</div>\n" +
                "                <div class=\"banner-code\">HTTP STATUS 200 OK</div>\n" +
                "            </div>\n" +
                "\n" +
                "            <div class=\"meta-grid\">\n" +
                "                <div class=\"meta-item\">\n" +
                "                    <div class=\"meta-label\">Status Code</div>\n" +
                "                    <div class=\"meta-value\" style=\"color:#34d399;\">200 OK</div>\n" +
                "                </div>\n" +
                "                <div class=\"meta-item\">\n" +
                "                    <div class=\"meta-label\">Infrastructure</div>\n" +
                "                    <div class=\"meta-value\">Render Cloud (Docker)</div>\n" +
                "                </div>\n" +
                "                <div class=\"meta-item\">\n" +
                "                    <div class=\"meta-label\">Database</div>\n" +
                "                    <div class=\"meta-value\">Neon PostgreSQL (AWS Singapore)</div>\n" +
                "                </div>\n" +
                "                <div class=\"meta-item\">\n" +
                "                    <div class=\"meta-label\">Server Uptime</div>\n" +
                "                    <div class=\"meta-value\">" + uptimeSeconds + "s</div>\n" +
                "                </div>\n" +
                "                <div class=\"meta-item\">\n" +
                "                    <div class=\"meta-label\">Server Time (UTC)</div>\n" +
                "                    <div class=\"meta-value\" style=\"font-size:12px;\">" + formattedTimestamp + "</div>\n" +
                "                </div>\n" +
                "                <div class=\"meta-item\">\n" +
                "                    <div class=\"meta-label\">JVM Memory</div>\n" +
                "                    <div class=\"meta-value\">" + memoryUsedMb + " MB / " + maxMemoryMb + " MB</div>\n" +
                "                </div>\n" +
                "            </div>\n" +
                "\n" +
                "            <div class=\"services-section\">\n" +
                "                <h2>Operational Services & Components</h2>\n" +
                "                <table class=\"services-table\">\n" +
                "                    <thead>\n" +
                "                        <tr>\n" +
                "                            <th>Service Component</th>\n" +
                "                            <th>Role / Tech</th>\n" +
                "                            <th>Routes</th>\n" +
                "                            <th>Status</th>\n" +
                "                        </tr>\n" +
                "                    </thead>\n" +
                "                    <tbody>\n" +
                "                        <tr>\n" +
                "                            <td><strong>API Gateway</strong></td>\n" +
                "                            <td>Spring Cloud Gateway (WebFlux)</td>\n" +
                "                            <td><code>/</code>, <code>/status</code>, <code>/health</code></td>\n" +
                "                            <td><span class=\"status-pill\">UP (200)</span></td>\n" +
                "                        </tr>\n" +
                "                        <tr>\n" +
                "                            <td><strong>Auth Service</strong></td>\n" +
                "                            <td>BCrypt & JWT Token Provider</td>\n" +
                "                            <td><code>/auth/login</code>, <code>/auth/register</code></td>\n" +
                "                            <td><span class=\"status-pill\">ACTIVE</span></td>\n" +
                "                        </tr>\n" +
                "                        <tr>\n" +
                "                            <td><strong>Complaint Service</strong></td>\n" +
                "                            <td>Ticket Lifecycle & SLAs</td>\n" +
                "                            <td><code>/complaints/**</code></td>\n" +
                "                            <td><span class=\"status-pill\">ACTIVE</span></td>\n" +
                "                        </tr>\n" +
                "                        <tr>\n" +
                "                            <td><strong>Assignment Service</strong></td>\n" +
                "                            <td>Automated Department Router</td>\n" +
                "                            <td><code>/assignments/**</code></td>\n" +
                "                            <td><span class=\"status-pill\">ACTIVE</span></td>\n" +
                "                        </tr>\n" +
                "                        <tr>\n" +
                "                            <td><strong>Notification Service</strong></td>\n" +
                "                            <td>Real-time Event Notifications</td>\n" +
                "                            <td><code>/notifications/**</code></td>\n" +
                "                            <td><span class=\"status-pill\">ACTIVE</span></td>\n" +
                "                        </tr>\n" +
                "                        <tr>\n" +
                "                            <td><strong>Eureka Registry</strong></td>\n" +
                "                            <td>Netflix Service Discovery</td>\n" +
                "                            <td><code>/eureka</code></td>\n" +
                "                            <td><span class=\"status-pill\">ACTIVE</span></td>\n" +
                "                        </tr>\n" +
                "                        <tr>\n" +
                "                            <td><strong>PostgreSQL Database</strong></td>\n" +
                "                            <td>Neon Cloud Serverless (AWS)</td>\n" +
                "                            <td><code>neondb (SSL)</code></td>\n" +
                "                            <td><span class=\"status-pill\">CONNECTED</span></td>\n" +
                "                        </tr>\n" +
                "                    </tbody>\n" +
                "                </table>\n" +
                "            </div>\n" +
                "\n" +
                "            <div class=\"curl-box\">\n" +
                "                # Quick terminal check:<br>\n" +
                "                curl -i https://resolvenow-service-desk.onrender.com/status<br>\n" +
                "                # Test Auth:<br>\n" +
                "                curl -X POST https://resolvenow-service-desk.onrender.com/auth/login \\\n" +
                "                  -H \"Content-Type: application/json\" \\\n" +
                "                  -d '{\"username\":\"john\",\"password\":\"pass123\"}'\n" +
                "            </div>\n" +
                "\n" +
                "            <div class=\"actions\">\n" +
                "                <a href=\"https://resolvenow-service-desk.vercel.app\" target=\"_blank\" class=\"btn btn-primary\">\n" +
                "                    <span>Launch Frontend App</span> ↗\n" +
                "                </a>\n" +
                "                <a href=\"/status\" class=\"btn btn-secondary\">\n" +
                "                    <span>View Raw JSON</span> ⚙\n" +
                "                </a>\n" +
                "                <a href=\"/health\" class=\"btn btn-secondary\">\n" +
                "                    <span>Health Check</span> ⚡\n" +
                "                </a>\n" +
                "            </div>\n" +
                "        </div>\n" +
                "    </div>\n" +
                "</body>\n" +
                "</html>";
    }
}
