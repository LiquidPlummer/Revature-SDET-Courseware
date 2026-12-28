package com.example.catalog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class ProductRepository {

    private final Connection connection;

    public ProductRepository(Connection connection) {
        this.connection = connection;
    }

    public void save(Product product) throws SQLException {
        String sql = "INSERT INTO product (name, price) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, product.name());
            statement.setInt(2, product.price());
            statement.executeUpdate();
        }
    }

    public Optional<Product> findByName(String name) throws SQLException {
        String sql = "SELECT name, price FROM products WHERE name = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    return Optional.of(new Product(results.getString("name"), results.getInt("price")));
                }
                return Optional.empty();
            }
        }
    }

    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM product";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            results.next();
            return results.getInt(1);
        }
    }
}
