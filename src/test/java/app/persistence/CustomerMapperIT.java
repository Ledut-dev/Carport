package app.persistence;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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

    @Test
    void getCustomerByEmail() {
    }

    @Test
    void saveCustomer() {
    }
}