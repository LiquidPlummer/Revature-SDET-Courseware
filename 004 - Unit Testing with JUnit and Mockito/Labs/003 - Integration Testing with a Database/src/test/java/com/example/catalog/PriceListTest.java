package com.example.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.sql.SQLException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PriceListTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private PriceList priceList;

    @Test
    void priceComesFromTheRepository() throws SQLException {
        // Arrange
        when(repository.findByName("Lamp")).thenReturn(Optional.of(new Product("Lamp", 30)));

        // Act
        int price = priceList.priceOf("Lamp");

        // Assert
        assertEquals(30, price);
    }
}
