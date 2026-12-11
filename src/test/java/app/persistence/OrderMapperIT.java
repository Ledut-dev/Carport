package app.persistence;

import app.entities.Carport;
import app.entities.Customer;
import app.entities.Order;
import app.enums.OrderStatus;
import app.exceptions.DatabaseException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.*;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class OrderMapperIT {

    // Uses tables orders and order_lines
    private static final ConnectionPool connectionPool = ConnectionPool.getInstance(
            "postgres",
            "postgres",
            "jdbc:postgresql://localhost:5432/%s?currentSchema=test",
            "carport");
    private OrderMapper mapper = new OrderMapper(connectionPool);

    @BeforeAll
    static void setupClass() {
        try (Connection connection = connectionPool.getConnection()) {
            try (Statement stmt = connection.createStatement()) {
                // The test schema is already created, so we only need to delete/create test tables
                stmt.execute("DROP TABLE IF EXISTS test.order_lines");
                stmt.execute("DROP SEQUENCE IF EXISTS test.order_lines_id_seq CASCADE;");
                stmt.execute("DROP TABLE IF EXISTS test.orders");
                stmt.execute("DROP SEQUENCE IF EXISTS test.orders_id_seq CASCADE;");

                // Create tables as copy of original public schema structure
                stmt.execute("CREATE TABLE test.orders AS (SELECT * from public.orders) WITH NO DATA");
                stmt.execute("ALTER TABLE test.orders ADD CONSTRAINT orders_pkey PRIMARY KEY (id)");
                stmt.execute("CREATE TABLE test.order_lines AS (SELECT * from public.order_lines) WITH NO DATA");
                stmt.execute("ALTER TABLE test.order_lines ADD CONSTRAINT order_lines_pkey PRIMARY KEY (id)");

                // Create sequences for auto generating id's for orders and orderlines
                stmt.execute("CREATE SEQUENCE test.orders_id_seq OWNED BY test.orders.id");
                stmt.execute("ALTER TABLE test.orders ALTER COLUMN id SET DEFAULT nextval('test.orders_id_seq')");
                stmt.execute("CREATE SEQUENCE test.order_lines_id_seq OWNED BY test.order_lines.id");
                stmt.execute("ALTER TABLE test.order_lines ALTER COLUMN id SET DEFAULT nextval('test.order_lines_id_seq')");

                // Foreign keys
                stmt.execute("""
                        ALTER TABLE test.order_lines
                        ADD CONSTRAINT order_lines_order_id_fkey
                        FOREIGN KEY (order_id) REFERENCES test.orders (id);
                        """);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            fail("Database connection failed");
        }
    }

    @BeforeEach
    void setUp() {
        try (Connection connection = connectionPool.getConnection()) {
            try (Statement stmt = connection.createStatement()) {
                // Truncate tables to remove all rows and restart identity to reset serials
                stmt.executeUpdate("""
                        TRUNCATE TABLE test.orders, test.order_lines
                        RESTART IDENTITY
                        """);

                // Insert test data
                stmt.executeUpdate("""
                        INSERT INTO public.orders
                        (customer_id, width, height, depth, illustration, status, order_date, price, suggested_price) VALUES
                        (1, 600, 210, 780, 'drawing_order1.svg', 'offered',  '2026-11-20', 20000.0, 23748.0),
                        (2, 540, 230, 600, 'drawing_order2.svg', 'paid',     '2026-11-28', 17000.0, 20867.0),
                        (3, 480, 210, 720, 'drawing_order3.svg', 'shipped',  '2026-12-01', 16000.0, 19738.0),
                        (4, 480, 210, 720, 'drawing_order4.svg', 'inquiry',  '2026-12-01', 16000.0, 19738.0),
                        (4, 480, 210, 720, 'drawing_order5.svg', 'inquiry',  '2026-12-01', 16000.0, 19738.0),
                        (4, 480, 210, 720, 'drawing_order6.svg', 'inquiry',  '2026-12-01', 16000.0, 19738.0);
                        """);

                stmt.executeUpdate("""
                        INSERT INTO public.order_lines (purpose, order_id, material_id, intended_length, quantity, help_text) VALUES
                        ('Stolper', 1, 2, 360, 6, 'Stolper nedgraves 90 cm i jord'),
                        ('Remme', 1, 4, 600, 2,'Remme monteres i toppen af stolper'),
                        ('Spær',1, 5, 480, 14,'Spær monteres på rem'),
                        ('Tagplader',1, 7, 600, 10,'Tagplader til taget'),
                        
                        ('Stolper', 2, 1, 300, 6, 'Stolper nedgraves 90 cm i jord'),
                        ('Remme', 2, 3, 480, 2, 'Remme monteres i toppen af stolper'),
                        ('Spær', 2, 6, 360, 10,'Spær monteres på rem'),
                        ('Tagplader', 2, 7, 600, 10,'Tagplader til taget'),
                        
                        ('Stolper', 3, 2, 360, 6, 'Stolper nedgraves 90 cm i jord'),
                        ('Remme', 3, 4, 600, 2,'Remme monteres i toppen af stolper'),
                        ('Spær', 3, 5, 480, 14,'Spær monteres på rem'),
                        ('Tagplader', 3, 7, 600, 10,'Tagplader til taget'),
                        
                        ('Stolper', 4, 2, 360, 6, 'Stolper nedgraves 90 cm i jord'),
                        ('Remme', 4, 4, 600, 2,'Remme monteres i toppen af stolper'),
                        ('Spær', 4, 5, 480, 14,'Spær monteres på rem'),
                        ('Tagplader', 4, 7, 600, 10,'Tagplader til taget'),
                        
                        ('Stolper', 5, 2, 360, 6, 'Stolper nedgraves 90 cm i jord'),
                        ('Remme', 5, 4, 600, 2,'Remme monteres i toppen af stolper'),
                        ('Spær', 5, 5, 480, 14,'Spær monteres på rem'),
                        ('Tagplader', 5, 7, 600, 10,'Tagplader til taget'),
                        
                        ('Stolper', 6, 2, 360, 6, 'Stolper nedgraves 90 cm i jord'),
                        ('Remme', 6, 4, 600, 2,'Remme monteres i toppen af stolper'),
                        ('Spær', 6, 5, 480, 14,'Spær monteres på rem'),
                        ('Tagplader', 6, 7, 600, 10,'Tagplader til taget');
                        """);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            fail("Database connection failed");
        }
    }

    @AfterAll
    static void tearDown() {
        if (connectionPool != null) connectionPool.close();
    }

    @Test
    void saveOrder() {
    }

    @Test
    void insertOrder() throws SQLException, DatabaseException {
        LocalDate date = LocalDate.now();
        Order order = new Order(7, date, OrderStatus.INQUIRY, 19999.00, 21700.00);
        order.setCustomer(new Customer(8, "test@mail.com"));
        order.setCarport(new Carport(300, 100, 200));
        int savedId = mapper.saveOrder(order);
        Order saved = mapper.getOrderById(savedId).getOrder();

        assertTrue(saved.getId() > 6);
        String sql = """
                SELECT customer_id, width, height, depth, illustration, status, order_date, price, suggested_price
                FROM test.orders
                WHERE id = ?
                """;
        try (Connection c = connectionPool.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, saved.getId());
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                assertEquals(8, rs.getInt("customer_id"));
                assertEquals(100, rs.getInt("width"));
                assertEquals(200, rs.getInt("height"));
                assertEquals(300, rs.getInt("depth"));
                assertEquals("", rs.getString("illustration"));
                assertEquals(OrderStatus.INQUIRY, OrderStatus.valueOf(rs.getString("status").toUpperCase()));
                assertEquals(date, rs.getDate("order_date").toLocalDate());
                assertEquals(19999.00, rs.getDouble("price"));
                assertEquals(21700.00, rs.getDouble("suggested_price"));
            }
        }
    }
}