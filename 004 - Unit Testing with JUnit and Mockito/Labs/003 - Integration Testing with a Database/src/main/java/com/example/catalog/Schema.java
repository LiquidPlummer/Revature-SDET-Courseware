package com.example.catalog;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class Schema {

    public static void create(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS product (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        name VARCHAR(100) NOT NULL UNIQUE,
                        price INT NOT NULL
                    )""");
        }
    }
}
