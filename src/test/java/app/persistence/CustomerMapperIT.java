package app.persistence;

import app.entities.Customer;
import app.exceptions.DatabaseException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class CustomerMapperIT {

    private static final ConnectionPool connectionPool = ConnectionPool.getInstance(
            "postgres",
            "postgres",
            "jdbc:postgresql://localhost:5432/%s?currentSchema=test",
            "carport");
    private CustomerMapper mapper = new CustomerMapper(connectionPool);

    @BeforeAll
    static void setupClass() {
        try (Connection connection = connectionPool.getConnection())
        {
            try (Statement stmt = connection.createStatement())
            {
                // The test schema is already created, so we only need to delete/create test tables
                stmt.execute("DROP TABLE IF EXISTS test.customers");
                stmt.execute("DROP SEQUENCE IF EXISTS test.customers_id_seq CASCADE;");
                // Create tables as copy of original public schema structure
                stmt.execute("CREATE TABLE test.customers AS (SELECT * from public.customers) WITH NO DATA");
                // Create sequences for auto generating id's for customers and orders
                stmt.execute("CREATE SEQUENCE test.customers_id_seq");
                stmt.execute("ALTER TABLE test.customers ALTER COLUMN id SET DEFAULT nextval('test.customers_id_seq')");
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            fail("Database connection failed");
        }
    }

    @BeforeEach
    void setUp() {
        try (Connection connection = connectionPool.getConnection()) {
            try (Statement stmt = connection.createStatement()) {
                stmt.executeUpdate("TRUNCATE TABLE test.customers RESTART IDENTITY");
                stmt.executeUpdate(""" 
                    INSERT INTO test.customers (id, name, email, address, zip, phone)
                    VALUES
                    (1, 'Magnus', 'magnus@mail.com', 'Vejnavn 1', '1234', '12345678'),
                    (2, 'Benny', 'benny@mail.com', 'Vejnavn 2', '2345', '23456789');
                    """);
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            fail("Database connection failed");
        }
    }

    @AfterAll
    static void tearDown() {
        if (connectionPool != null) connectionPool.close();
    }

    @ParameterizedTest
    @CsvSource({
            "'magnus@mail.com', 1, 'Magnus', 'Vejnavn 1', '1234', '12345678'",
            "'benny@mail.com', 2, 'Benny', 'Vejnavn 2', '2345', '23456789'"})
    void findExistingCustomer(String email, int id, String name, String address, String zip, String phone) throws DatabaseException {
        Customer customer = mapper.getCustomerByEmail(email);
        assertNotNull(customer);
        assertEquals(id, customer.getId());
        assertEquals(name, customer.getName());
        assertEquals(address, customer.getAddress());
        assertEquals(zip, customer.getZip());
        assertEquals(phone, customer.getPhone());
    }

    @Test
    void missingCustomer() throws DatabaseException {
        Customer customer = mapper.getCustomerByEmail("invalid@invalid.com");
        assertNull(customer);
    }

    @Test
    void saveCustomer() {
    }
}