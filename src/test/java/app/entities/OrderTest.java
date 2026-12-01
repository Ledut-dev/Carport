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
        Customer customer1 = new Customer(1, "olga@mail.dk");
        Order order1 = new Order(10, LocalDate.of(2026, 11, 30), 500.00, 200, 200, customer1);

        assertEquals(4, order1.getArea());
    }
}