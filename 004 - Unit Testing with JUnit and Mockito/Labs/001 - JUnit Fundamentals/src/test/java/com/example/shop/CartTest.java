package com.example.shop;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertAll;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

class CartTest {

    private Cart cart;

    @BeforeEach
    void setUp(){
        cart = new Cart();
        cart.add(45, 1);
    }
    
    @Test
    void addingItemsIncreasesTheCount() {
        // Act
        cart.add(5, 3); // three notebooks at $5

        //Assert
        assertEquals(4, cart.itemCount());
    }

    @Test
    void subtotalIncludesEveryItem() {
        //Act
        cart.add(5, 3);

        //Assert
        assertEquals(60, cart.subtotal());
    }

    @Test
    void zeroQuantityIsRejected() {
        IllegalArgumentException thrown = 
            assertThrows(IllegalArgumentException.class,
                () -> cart.add(5, 0)
            );
        assertEquals("Quantity must be at least 1", thrown.getMessage());
    }

    @Test
    void checkoutProducesAReceipt(){
        // Arrange
        cart.add(5, 3);

        //Act
        Receipt receipt = cart.checkout();

        //Assert
        assertAll(
            () -> assertEquals(4, receipt.itemCount()),
            () -> assertEquals(60, receipt.subtotal()),
            () -> assertEquals(6, receipt.discount()),
            () -> assertEquals(54, receipt.total())
        );
    }
}
