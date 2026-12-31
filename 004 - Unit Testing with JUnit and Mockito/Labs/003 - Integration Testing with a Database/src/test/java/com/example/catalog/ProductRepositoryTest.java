package com.example.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProductRepositoryTest {

    private Connection connection;
    private ProductRepository repository;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection("jdbc:h2:mem:catalog;DB_CLOSE_DELAY=-1");
        Schema.create(connection);
        try(Statement statement = connection.createStatement()){
            statement.execute("DELETE FROM product");
        }
        repository = new ProductRepository(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        connection.close();
    }

    @Test
    void savedProductCanBeFoundByName() throws SQLException{
        //Arrange
        repository.save(new Product("Lamp", 30));

        //Act
        Optional<Product> found = repository.findByName("Lamp");

        //Assert
        assertEquals(Optional.of(new Product("Lamp", 30)), found);
    }

    @Test
    void savingAProductAddsOneRow() throws SQLException {
        //Act
        repository.save(new Product("Desk", 120));

        //Assert
        assertEquals(1, repository.count());
    }

    @Test
    void duplicateNameIsRefused() throws SQLException{
        //Arrange
        repository.save(new Product("Chair", 45));

        //Act and assert
        assertThrows(SQLIntegrityConstraintViolationException.class, 
            () -> repository.save(new Product("Chair", 50))
        );
    }
}
