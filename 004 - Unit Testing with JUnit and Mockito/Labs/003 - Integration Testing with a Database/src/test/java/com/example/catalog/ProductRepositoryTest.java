package com.example.catalog;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

class ProductRepositoryTest {

    private Connection connection;
    private ProductRepository repository;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection("jdbc:h2:mem:catalog;DB_CLOSE_DELAY=-1");
        Schema.create(connection);
        repository = new ProductRepository(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        connection.close();
    }
}
