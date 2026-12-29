
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class AttendanceServer {

    private static final int PORT = 8080;
    private final AttendanceSystem system;

    public AttendanceServer() {
        system = new AttendanceSystem();
    }

    public void start() throws IOException {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(PORT), 0
        );

        server.createContext("/", this::handleRequest);

        server.setExecutor(
                java.util.concurrent.Executors.newFixedThreadPool(10)
        );

        server.start();

        System.out.println("====================================");
        System.out.println(" STUDENT ATTENDANCE SERVER STARTED");
        System.out.println(" Frontend: http://localhost:" + PORT);
        System.out.println("====================================");
    }

    private void handleRequest(HttpExchange exchange)
            throws IOException {

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {

            // Serve frontend
            if (method.equals("GET")
                    && (path.equals("/") || path.equals("/index.html"))) {

                byte[] page = Files.readAllBytes(
                        Path.of("frontend", "index.html")
                );

                exchange.getResponseHeaders().set(
                        "Content-Type", "text/html; charset=UTF-8"
                );

                exchange.sendResponseHeaders(200, page.length);
                exchange.getResponseBody().write(page);
                exchange.close();
                return;
            }

            // Get all students
            if (method.equals("GET")
                    && path.equals("/api/students")) {

                StringBuilder json = new StringBuilder("[");
                List<Student> students = system.getAllStudents();

                for (int i = 0; i < students.size(); i++) {
                    if (i > 0) json.append(",");
                    json.append(studentToJson(students.get(i)));
                }

                json.append("]");
                sendJson(exchange, 200, json.toString());
                return;
            }

            // Register student
            if (method.equals("POST")
                    && path.equals("/api/students")) {

                Map<String, String> data = readForm(exchange);

                int id = Integer.parseInt(data.get("id"));
                String name = data.get("name");
                String department = data.get("department");

                boolean added = system.registerStudent(
                        id, name, department
                );

                if (!added) {
                    sendJson(exchange, 409,
                            "{\"error\":\"Student ID already exists\"}");
                    return;
                }

                sendJson(exchange, 201,
                        "{\"message\":\"Student registered successfully\"}");
                return;
            }

            // Mark attendance
            if (method.equals("POST")
                    && path.equals("/api/attendance")) {

                Map<String, String> data = readForm(exchange);

                int id = Integer.parseInt(data.get("studentId"));
                String date = data.get("date");
                boolean present = Boolean.parseBoolean(
                        data.get("present")
                );

                if (system.getStudent(id) == null) {
                    sendJson(exchange, 404,
                            "{\"error\":\"Student not found\"}");
                    return;
                }

                boolean added = system.recordAttendance(
                        id, date, present
                );

                if (!added) {
                    sendJson(exchange, 409,
                            "{\"error\":\"Attendance already marked for this date\"}");
                    return;
                }

                sendJson(exchange, 201,
                        "{\"message\":\"Attendance marked successfully\"}");
                return;
            }

            // Get individual student or attendance history
            if (method.equals("GET")
        && path.startsWith("/api/students/")) {

    String[] parts = path.split("/");

    // Get attendance history: /api/students/{id}/attendance
    if (parts.length == 5
            && parts[4].equals("attendance")) {

        int id = Integer.parseInt(parts[3]);

        if (system.getStudent(id) == null) {
            sendJson(exchange, 404,
                    "{\"error\":\"Student not found\"}");
            return;
        }

        List<AttendanceRecord> records =
                system.getStudentAttendance(id);

        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < records.size(); i++) {
            AttendanceRecord record = records.get(i);

            if (i > 0) json.append(",");

            json.append("{")
                    .append("\"date\":\"")
                    .append(escapeJson(record.getDate()))
                    .append("\",")
                    .append("\"status\":\"")
                    .append(record.getStatus())
                    .append("\"}");
        }

        json.append("]");
        sendJson(exchange, 200, json.toString());
        return;
    }

    // Get individual student: /api/students/{id}
    if (parts.length == 4) {

        int id = Integer.parseInt(parts[3]);

        Map<String, Object> summary =
                system.getStudentSummary(id);

        if (summary == null) {
            sendJson(exchange, 404,
                    "{\"error\":\"Student not found\"}");
            return;
        }

        sendJson(exchange, 200, mapToJson(summary));
        return;
    }
}

            sendJson(exchange, 404,
                    "{\"error\":\"Endpoint not found\"}");

        } catch (IllegalArgumentException e) {

            sendJson(exchange, 400,
                    "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(exchange, 500,
                    "{\"error\":\"Internal server error\"}");
        }
    }

    // Convert a Student object into JSON
    private String studentToJson(Student student) {

        return "{"
                + "\"studentId\":" + student.getStudentId() + ","
                + "\"name\":\"" + escapeJson(student.getName()) + "\","
                + "\"department\":\"" + escapeJson(student.getDepartment()) + "\","
                + "\"totalSessions\":" + student.getTotalSessions() + ","
                + "\"presentCount\":" + student.getPresentCount() + ","
                + "\"absentCount\":" + student.getAbsentCount() + ","
                + "\"attendancePercentage\":" + student.getAttendancePercentage()
                + "}";
    }

    // Convert summary map into JSON
    private String mapToJson(Map<String, Object> map) {

        StringBuilder json = new StringBuilder("{");
        int count = 0;

        for (Map.Entry<String, Object> entry : map.entrySet()) {

            if (count++ > 0) json.append(",");

            json.append("\"")
                    .append(escapeJson(entry.getKey()))
                    .append("\":");

            Object value = entry.getValue();

            if (value instanceof Number || value instanceof Boolean) {
                json.append(value);
            } else {
                json.append("\"")
                        .append(escapeJson(String.valueOf(value)))
                        .append("\"");
            }
        }

        json.append("}");
        return json.toString();
    }

    // Read URL-encoded form data
    private Map<String, String> readForm(HttpExchange exchange)
            throws IOException {

        String body = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8
        );

        Map<String, String> data = new HashMap<>();

        for (String pair : body.split("&")) {

            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(
                    parts[0], StandardCharsets.UTF_8
            );

            String value = parts.length > 1
                    ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                    : "";

            data.put(key, value);
        }

        return data;
    }

    // Escape special characters in JSON strings
    private String escapeJson(String value) {

        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // Send JSON response
    private void sendJson(
            HttpExchange exchange,
            int status,
            String json
    ) throws IOException {

        byte[] response = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8"
        );

        exchange.sendResponseHeaders(status, response.length);

        exchange.getResponseBody().write(response);
        exchange.close();
    }

    public static void main(String[] args) throws IOException {
        new AttendanceServer().start();
    }
}
