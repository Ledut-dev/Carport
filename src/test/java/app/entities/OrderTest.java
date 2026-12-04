package app.entities;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
class OrderTest {

    @BeforeEach
    void setUp() {
    }

    @Test
    void getArea() {
        Carport carport = new Carport(200, 200, 200);


        assertEquals(4, carport.getArea());
    }
}