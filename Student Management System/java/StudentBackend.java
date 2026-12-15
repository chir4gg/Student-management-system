import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class StudentBackend {

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(8080), 0
        );

        server.createContext("/student", exchange -> {

            // CORS
            exchange.getResponseHeaders().set(
                    "Access-Control-Allow-Origin", "*"
            );

            exchange.getResponseHeaders().set(
                    "Access-Control-Allow-Methods", "POST, OPTIONS"
            );

            exchange.getResponseHeaders().set(
                    "Access-Control-Allow-Headers", "Content-Type"
            );

            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                sendResponse(exchange, 405,
                        "{\"error\":\"Method not allowed\"}");
                return;
            }

            try {

                // Read frontend data
                InputStream inputStream = exchange.getRequestBody();

                String body = new String(
                        inputStream.readAllBytes(),
                        StandardCharsets.UTF_8
                );

                // Parse form data
                Map<String, String> data = new HashMap<>();

                for (String pair : body.split("&")) {

                    String[] parts = pair.split("=", 2);

                    if (parts.length == 2) {

                        String key = URLDecoder.decode(
                                parts[0], StandardCharsets.UTF_8
                        );

                        String value = URLDecoder.decode(
                                parts[1], StandardCharsets.UTF_8
                        );

                        data.put(key, value);
                    }
                }

                // Get student details
                String name = data.getOrDefault("name", "");
                String roll = data.getOrDefault("roll", "");

                int marks1 = Integer.parseInt(data.get("subject1"));
                int marks2 = Integer.parseInt(data.get("subject2"));
                int marks3 = Integer.parseInt(data.get("subject3"));

                // Validate marks
                if (name.isBlank() || roll.isBlank()
                        || marks1 < 0 || marks1 > 100
                        || marks2 < 0 || marks2 > 100
                        || marks3 < 0 || marks3 > 100) {

                    sendResponse(exchange, 400,
                            "{\"error\":\"Enter valid student details and marks (0-100).\"}");

                    return;
                }

                // Calculate result
                int total = marks1 + marks2 + marks3;

                double percentage = total / 3.0;

                // Passing criteria: minimum 33 in every subject
                String result = (
                        marks1 >= 33 &&
                                marks2 >= 33 &&
                                marks3 >= 33
                ) ? "PASS" : "FAIL";

                // JSON response
                String response = String.format(
                        java.util.Locale.US,
                        """
                        {
                            "name": "%s",
                            "roll": "%s",
                            "total": %d,
                            "percentage": %.2f,
                            "result": "%s"
                        }
                        """,
                        escapeJson(name),
                        escapeJson(roll),
                        total,
                        percentage,
                        result
                );

                sendResponse(exchange, 200, response);

                System.out.println("Student Result Generated");
                System.out.println("Name: " + name);
                System.out.println("Roll Number: " + roll);
                System.out.println("Total Marks: " + total);
                System.out.println("Percentage: " + percentage);
                System.out.println("Result: " + result);

            } catch (Exception e) {

                sendResponse(exchange, 400,
                        "{\"error\":\"Invalid input. Please check your details.\"}");

            }

        });

        server.start();

        System.out.println("Student Backend Started!");
        System.out.println("Server running at http://localhost:8080");
    }

    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private static void sendResponse(
            HttpExchange exchange,
            int status,
            String response
    ) throws IOException {

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8"
        );

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}