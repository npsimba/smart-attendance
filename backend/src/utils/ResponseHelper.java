package utils;

import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class ResponseHelper {

    public static void sendResponse(HttpExchange exchange, int statusCode, String contentType, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    public static void sendHtml(HttpExchange exchange, String html) throws IOException {
        sendResponse(exchange, 200, "text/html", html);
    }

    public static void sendJson(HttpExchange exchange, String json) throws IOException {
        sendResponse(exchange, 200, "application/json", json);
    }

    public static void redirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }

    public static void redirectWithCookie(HttpExchange exchange, String location, String cookie) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.getResponseHeaders().add("Set-Cookie", cookie);
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }

    public static void sendError(HttpExchange exchange, int statusCode, String message) throws IOException {
        String html = "<!DOCTYPE html><html><head><title>Error</title>" +
                "<style>body{font-family:Arial;text-align:center;padding:50px;}" +
                ".error{color:#e74c3c;}</style></head>" +
                "<body><h1 class='error'>Error " + statusCode + "</h1>" +
                "<p>" + message + "</p>" +
                "<a href='/'>Go Home</a></body></html>";
        sendResponse(exchange, statusCode, "text/html", html);
    }

    public static void sendFile(HttpExchange exchange, String filePath) throws IOException {
        try {
            String content = FileReader.readFile(filePath);
            String contentType = FileReader.getContentType(filePath);
            sendResponse(exchange, 200, contentType, content);
        } catch (FileNotFoundException e) {
            sendError(exchange, 404, "Page not found");
        }
    }
}