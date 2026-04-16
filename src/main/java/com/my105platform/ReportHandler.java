
package com.my105platform;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ReportHandler implements HttpHandler {
    private static int caseCounter = 1;

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        // Read UTF-8 JSON body
        InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
        BufferedReader br = new BufferedReader(isr);
        StringBuilder body = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            body.append(line);
        }

        String jsonStr = body.toString();
        
        // Parse profile fields (simple regex JSON parser)
        Profile profile = parseProfile(jsonStr);
        
        if (profile == null || profile.incident_description.isEmpty()) {
            sendError(exchange, "Invalid profile");
            return;
        }

        int priority = SentimentAnalyzer.calculatePriority(profile.incident_description);
        String case_id = "CASE" + String.format("%06d", caseCounter++);
        String status = priority == 5 ? "בטיפול דחוף" : "הפנייה התקבלה";

        String response = String.format(
            "{\"case_id\":\"%s\",\"priority\":%d,\"status\":\"%s\"}",
            case_id, priority, escapeJson(status)
        );

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "POST");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        exchange.sendResponseHeaders(200, response.length());

        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes(StandardCharsets.UTF_8));
        os.close();
        
        // Log full profile (console for demo)
        System.out.println("Case " + case_id + ": " + profile.toString());
    }

    private Profile parseProfile(String json) {
        try {
            Profile p = new Profile();
            
            // Simple regex extraction (production would use JSON lib)
            Pattern pattern = Pattern.compile("\"([^\"]+)\":\"([^\"]+)\"");
            Matcher matcher = pattern.matcher(json);
            
            while (matcher.find()) {
                String key = matcher.group(1);
                String value = matcher.group(2).replace("\\u", "").replace("\\\\", "\\");
                
                switch (key) {
                    case "user_name": p.user_name = value; break;
                    case "user_age": p.user_age = value; break;
                    case "incident_description": p.incident_description = value; break;
                    case "incident_location": p.incident_location = value; break;
                    case "involved_parties": p.involved_parties = value; break;
                }
            }
            
            return p;
        } catch (Exception e) {
            return null;
        }
    }

    private void sendError(HttpExchange exchange, String msg) throws IOException {
        String response = "{\"error\":\"" + msg + "\"}";
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(400, response.length());
        exchange.getResponseBody().write(response.getBytes(StandardCharsets.UTF_8));
        exchange.getResponseBody().close();
    }

    private String escapeJson(String str) {
        return str.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    // Inner class for profile
    static class Profile {
        String user_name = "";
        String user_age = "";
        String incident_description = "";
        String incident_location = "";
        String involved_parties = "";
        
        @Override
        public String toString() {
            return String.format("Name:%s Age:%s Desc:%s Loc:%s Parties:%s", 
                user_name, user_age, incident_description, incident_location, involved_parties);
        }
    }
}

