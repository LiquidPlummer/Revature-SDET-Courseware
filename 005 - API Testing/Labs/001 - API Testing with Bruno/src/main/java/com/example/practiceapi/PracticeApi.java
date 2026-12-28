package com.example.practiceapi;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PracticeApi {

    record Product(int id, String name, int price) {
    }

    record ProductRequest(String name, Integer price) {
    }

    private static final ObjectMapper JSON = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private final Map<Integer, Product> products = new LinkedHashMap<>();
    private final Set<Integer> deleted = new HashSet<>();
    private int nextId = 1;

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/products", new PracticeApi()::handle);
        server.start();
        System.out.println("Practice API running at http://localhost:" + port);
    }

    PracticeApi() {
        add("Lamp", 30);
        add("Desk", 120);
    }

    private synchronized void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String[] parts = exchange.getRequestURI().getPath().split("/");
        try {
            if (parts.length == 2 && method.equals("GET")) {
                listProducts(exchange);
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

    private void listProducts(HttpExchange exchange) throws IOException {
        List<Product> current = products.values().stream()
                .filter(product -> !deleted.contains(product.id()))
                .toList();
        send(exchange, 200, current);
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
        if (request.price() < 0 || request.price() > 10000) {
            sendError(exchange, 400, "Price must be from 1 to 10000");
            return;
        }
        boolean taken = products.values().stream()
                .anyMatch(product -> !deleted.contains(product.id()) && product.name().equals(request.name()));
        if (taken) {
            sendError(exchange, 409, "A product named " + request.name() + " already exists");
            return;
        }
        Product product = add(request.name(), request.price());
        exchange.getResponseHeaders().set("Location", "/products/" + product.id());
        send(exchange, 201, product);
    }

    private void deleteProduct(HttpExchange exchange, String id) throws IOException {
        int productId = parseId(id);
        if (!products.containsKey(productId) || deleted.contains(productId)) {
            sendError(exchange, 404, "Product " + id + " not found");
            return;
        }
        deleted.add(productId);
        exchange.sendResponseHeaders(204, -1);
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
