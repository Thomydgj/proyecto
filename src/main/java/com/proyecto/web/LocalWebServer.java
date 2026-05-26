package com.proyecto.web;

import com.proyecto.model.SensorData;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

public class LocalWebServer {

    private final SensorData sensorData;
    private final int port;
    private HttpServer server;

    public LocalWebServer(SensorData sensorData, int port) {
        this.sensorData = sensorData;
        this.port = port;
    }

    public void start() {
        try {
            server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
            server.createContext("/", this::handleRoot);
            server.createContext("/styles.css", exchange -> handleStatic(exchange, "/web/styles.css", "text/css; charset=utf-8"));
            server.createContext("/app.js", exchange -> handleStatic(exchange, "/web/app.js", "application/javascript; charset=utf-8"));
            server.createContext("/api/data", this::handleApiData);

            server.setExecutor(Executors.newCachedThreadPool());
            server.start();

            System.out.println("Servidor web levantado en puerto " + port);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo iniciar el servidor web", e);
        }
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private void handleRoot(HttpExchange exchange) throws IOException {
        if (handleOptions(exchange)) {
            return;
        }

        String path = exchange.getRequestURI().getPath();
        if ("/".equals(path) || "/index.html".equals(path)) {
            handleStatic(exchange, "/web/index.html", "text/html; charset=utf-8");
            return;
        }

        sendNotFound(exchange);
    }

    private void handleApiData(HttpExchange exchange) throws IOException {
        if (handleOptions(exchange)) {
            return;
        }

        byte[] body = sensorData.toJson().getBytes(StandardCharsets.UTF_8);
        sendBytes(exchange, 200, "application/json; charset=utf-8", body);
    }

    private void handleStatic(HttpExchange exchange, String resourcePath, String contentType) throws IOException {
        if (handleOptions(exchange)) {
            return;
        }

        byte[] body = readResource(resourcePath);
        if (body == null) {
            sendNotFound(exchange);
            return;
        }

        sendBytes(exchange, 200, contentType, body);
    }

    private byte[] readResource(String resourcePath) throws IOException {
        try (InputStream in = getClass().getResourceAsStream(resourcePath)) {
            if (in == null) {
                return null;
            }
            return in.readAllBytes();
        }
    }

    private boolean handleOptions(HttpExchange exchange) throws IOException {
        if (!"OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            return false;
        }

        addCorsHeaders(exchange);
        exchange.sendResponseHeaders(204, -1);
        exchange.close();
        return true;
    }

    private void sendNotFound(HttpExchange exchange) throws IOException {
        byte[] body = "No encontrado".getBytes(StandardCharsets.UTF_8);
        sendBytes(exchange, 404, "text/plain; charset=utf-8", body);
    }

    private void sendBytes(HttpExchange exchange, int statusCode, String contentType, byte[] body) throws IOException {
        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", contentType);
        addCorsHeaders(exchange);

        exchange.sendResponseHeaders(statusCode, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }

    private void addCorsHeaders(HttpExchange exchange) {
        Headers headers = exchange.getResponseHeaders();
        headers.set("Access-Control-Allow-Origin", "*");
        headers.set("Access-Control-Allow-Methods", "GET, OPTIONS");
        headers.set("Access-Control-Allow-Headers", "Content-Type");
    }
}
