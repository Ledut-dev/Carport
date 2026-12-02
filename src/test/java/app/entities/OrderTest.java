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
        Order order1 = new Order();
        order1.setDepth(200);
        order1.setWidth(200);

        assertEquals(4, order1.getArea());
    }
}