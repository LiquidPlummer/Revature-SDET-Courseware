package com.example.practiceapi;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class PracticeApi {

    record Product(int id, String name, int price) {
    }

    record ProductRequest(String name, Integer price) {
    }

    record LoginRequest(String username, String password) {
    }

    private static final ObjectMapper JSON = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    private static final String SESSION_COOKIE = "JSESSIONID";

    private final Map<Integer, Product> products = new LinkedHashMap<>();
    private final Set<String> sessions = new HashSet<>();
    private int nextId = 1;

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        start(port);
        System.out.println("Practice API running at http://localhost:" + port);
    }

    /** Starts the API on the given port, or on any free port if the port is 0. */
    public static HttpServer start(int port) throws IOException {
        PracticeApi api = new PracticeApi();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/products", api::handleProducts);
        server.createContext("/login", api::handleLogin);
        server.start();
        return server;
    }

    PracticeApi() {
        add("Lamp", 30);
        add("Desk", 120);
    }

    private synchronized void handleLogin(HttpExchange exchange) throws IOException {
        try {
            if (!exchange.getRequestMethod().equals("POST")) {
                sendError(exchange, 404, "No such endpoint");
                return;
            }
            LoginRequest login;
            try {
                login = JSON.readValue(exchange.getRequestBody(), LoginRequest.class);
            } catch (IOException e) {
                sendError(exchange, 400, "Request body must be valid JSON");
                return;
            }
            if (!"tester".equals(login.username()) || !"secret123".equals(login.password())) {
                sendError(exchange, 401, "Wrong username or password");
                return;
            }
            String session = UUID.randomUUID().toString();
            sessions.add(session);
            exchange.getResponseHeaders().add("Set-Cookie", SESSION_COOKIE + "=" + session + "; Path=/");
            send(exchange, 200, Map.of("message", "Logged in"));
        } finally {
            exchange.close();
        }
    }

    private synchronized void handleProducts(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String[] parts = exchange.getRequestURI().getPath().split("/");
        try {
            if (parts.length == 2 && method.equals("GET")) {
                send(exchange, 200, new ArrayList<>(products.values()));
            } else if (parts.length == 2 && method.equals("POST")) {
                createProduct(exchange);
            } else if (parts.length == 3 && method.equals("GET")) {
                getProduct(exchange, parts[2]);
            } else if (parts.length == 3 && method.equals("DELETE")) {
                deleteProduct(exchange, parts[2]);
            } else {
                sendError(exchange, 404, "No such endpoint");
            }
        } finally {
            exchange.close();
        }
    }

    private void getProduct(HttpExchange exchange, String id) throws IOException {
        Product product = products.get(parseId(id));
        if (product == null) {
            sendError(exchange, 404, "Product " + id + " not found");
            return;
        }
        send(exchange, 200, product);
    }

    private void createProduct(HttpExchange exchange) throws IOException {
        ProductRequest request;
        try {
            request = JSON.readValue(exchange.getRequestBody(), ProductRequest.class);
        } catch (IOException e) {
            sendError(exchange, 400, "Request body must be valid JSON");
            return;
        }
        if (request.name() == null || request.name().isBlank()) {
            sendError(exchange, 400, "Name is required");
            return;
        }
        if (request.price() == null) {
            sendError(exchange, 400, "Price is required");
            return;
        }
        if (request.price() < 1 || request.price() > 10000) {
            sendError(exchange, 400, "Price must be from 1 to 10000");
            return;
        }
        boolean taken = products.values().stream()
                .anyMatch(product -> product.name().equals(request.name()));
        if (taken) {
            sendError(exchange, 409, "A product named " + request.name() + " already exists");
            return;
        }
        Product product = add(request.name(), request.price());
        exchange.getResponseHeaders().set("Location", "/products/" + product.id());
        send(exchange, 201, product);
    }

    private void deleteProduct(HttpExchange exchange, String id) throws IOException {
        if (!isLoggedIn(exchange)) {
            sendError(exchange, 401, "Log in first");
            return;
        }
        if (products.remove(parseId(id)) == null) {
            sendError(exchange, 404, "Product " + id + " not found");
            return;
        }
        exchange.sendResponseHeaders(204, -1);
    }

    private boolean isLoggedIn(HttpExchange exchange) {
        List<String> cookieHeaders = exchange.getRequestHeaders().getOrDefault("Cookie", List.of());
        for (String header : cookieHeaders) {
            for (String cookie : header.split(";")) {
                String[] pair = cookie.trim().split("=", 2);
                if (pair.length == 2 && pair[0].equals(SESSION_COOKIE) && sessions.contains(pair[1])) {
                    return true;
                }
            }
        }
        return false;
    }

    private Product add(String name, int price) {
        Product product = new Product(nextId, name, price);
        products.put(nextId, product);
        nextId++;
        return product;
    }

    private static int parseId(String id) {
        try {
            return Integer.parseInt(id);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void sendError(HttpExchange exchange, int status, String message) throws IOException {
        send(exchange, status, Map.of("error", message));
    }

    private static void send(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] bytes = JSON.writeValueAsBytes(body);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
