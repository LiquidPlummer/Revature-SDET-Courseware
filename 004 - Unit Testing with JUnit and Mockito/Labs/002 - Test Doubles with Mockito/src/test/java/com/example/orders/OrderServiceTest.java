package com.example.orders;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertFalse;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private StockRepository stock;
    @Mock
    private Notifier notifier;
    @InjectMocks
    private OrderService service;

/*     @BeforeEach
    void setUp() {
        stock = mock(StockRepository.class);
        notifier = mock(Notifier.class);
        service = new OrderService(stock, notifier);
    } */

    @Test
    void canFulfilWhenEnoughStock() {
        // Arrange
        when(stock.unitsInStock("lamp")).thenReturn(10);

        // Act
        boolean result = service.canFulfil("lamp", 3);

        // Assert
        assertTrue(result);
    }
    
    
    @Test
    void cannotFulfilWhenStockIsUnavailable() {
        // Arrange
        when(stock.unitsInStock("lamp"))
                .thenThrow(new StockUnavailableException("Stock database is down"));


        // Act
        boolean result = service.canFulfil("lamp", 3);

        // Assert
        assertFalse(result);
    }

    @Test
    void lowStockSendsAnAlert() {
        // Arrange
        when(stock.unitsInStock("lamp")).thenReturn(4);

        // Act
        service.checkStockLevel("lamp");

        // Assert
        verify(notifier).sendLowStockAlert("lamp");
    }

    @Test
    void healthyStockSendsNoAlert() {
        // Arrange
        when(stock.unitsInStock("lamp")).thenReturn(5);

        // Act
        service.checkStockLevel("lamp");

        // Assert
        verify(notifier, never()).sendLowStockAlert(anyString());
    }

}