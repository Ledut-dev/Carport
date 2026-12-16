package app.persistence;

import app.DTO.OrderWithDimensionsDTO;
import app.entities.*;
import app.entities.Order;
import app.enums.OrderStatus;
import app.exceptions.DatabaseException;
import app.services.CarportService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.sql.*;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class OrderMapperIT {

	// Uses tables orders and order_lines
	private static final ConnectionPool connectionPool = ConnectionPool.getInstance("postgres", "postgres", "jdbc:postgresql://localhost:5432/%s?currentSchema=test", "carport");
	private OrderMapper mapper = new OrderMapper(connectionPool);

	@BeforeAll
	static void setupClass() {
		try (Connection connection = connectionPool.getConnection()) {
			try (Statement stmt = connection.createStatement()) {
				// The test schema is already created, so we only need to delete/create test tables
				stmt.execute("DROP TABLE IF EXISTS test.sheds");
				stmt.execute("DROP SEQUENCE IF EXISTS test.sheds_id_seq CASCADE;");
				stmt.execute("DROP TABLE IF EXISTS test.order_lines");
				stmt.execute("DROP SEQUENCE IF EXISTS test.order_lines_id_seq CASCADE;");
				stmt.execute("DROP TABLE IF EXISTS test.orders");
				stmt.execute("DROP SEQUENCE IF EXISTS test.orders_id_seq CASCADE;");
				stmt.execute("DROP TABLE IF EXISTS test.materials");
				stmt.execute("DROP SEQUENCE IF EXISTS test.materials_id_seq CASCADE;");
				stmt.execute("DROP TABLE IF EXISTS test.types_variants");
				stmt.execute("DROP SEQUENCE IF EXISTS test.types_variants_id_seq CASCADE;");
				stmt.execute("DROP TABLE IF EXISTS test.types");
				stmt.execute("DROP SEQUENCE IF EXISTS test.types_id_seq CASCADE;");
				stmt.execute("DROP TABLE IF EXISTS test.variants");
				stmt.execute("DROP SEQUENCE IF EXISTS test.variants_id_seq CASCADE;");

				// Create tables as copy of original public schema structure
				stmt.execute("CREATE TABLE test.orders AS (SELECT * from public.orders) WITH NO DATA");
				stmt.execute("ALTER TABLE test.orders ADD CONSTRAINT orders_pkey PRIMARY KEY (id)");
				stmt.execute("CREATE TABLE test.order_lines AS (SELECT * from public.order_lines) WITH NO DATA");
				stmt.execute("ALTER TABLE test.order_lines ADD CONSTRAINT order_lines_pkey PRIMARY KEY (id)");
				stmt.execute("CREATE TABLE test.sheds AS (SELECT * from public.sheds) WITH NO DATA");
				stmt.execute("ALTER TABLE test.sheds ADD CONSTRAINT sheds_pkey PRIMARY KEY (id)");
				stmt.execute("CREATE TABLE test.materials AS (SELECT * from public.materials) WITH NO DATA");
				stmt.execute("CREATE TABLE test.types_variants AS (SELECT * from public.types_variants) WITH NO DATA");
				stmt.execute("ALTER TABLE test.types_variants ADD CONSTRAINT types_variants_pkey PRIMARY KEY (id)");
				stmt.execute("ALTER TABLE test.types_variants ADD CONSTRAINT types_variants_type_variant_key UNIQUE (type_id, variant_id)");
				stmt.execute("CREATE TABLE test.types AS (SELECT * from public.types) WITH NO DATA");
				stmt.execute("ALTER TABLE test.types ADD CONSTRAINT types_id_key UNIQUE (id)");
				stmt.execute("CREATE TABLE test.variants AS (SELECT * from public.variants) WITH NO DATA");
				stmt.execute("ALTER TABLE test.variants ADD CONSTRAINT variants_id_key UNIQUE (id)");

				// Create sequences for auto generating id's for orders and orderlines
				stmt.execute("CREATE SEQUENCE test.orders_id_seq OWNED BY test.orders.id");
				stmt.execute("ALTER TABLE test.orders ALTER COLUMN id SET DEFAULT nextval('test.orders_id_seq')");
				stmt.execute("CREATE SEQUENCE test.order_lines_id_seq OWNED BY test.order_lines.id");
				stmt.execute("ALTER TABLE test.order_lines ALTER COLUMN id SET DEFAULT nextval('test.order_lines_id_seq')");
				stmt.execute("CREATE SEQUENCE test.sheds_id_seq OWNED BY test.sheds.id");
				stmt.execute("ALTER TABLE test.sheds ALTER COLUMN id SET DEFAULT nextval('test.sheds_id_seq')");
				stmt.execute("CREATE SEQUENCE test.materials_id_seq OWNED BY materials.id");
				stmt.execute("ALTER TABLE test.materials ALTER COLUMN id SET DEFAULT nextval('test.materials_id_seq')");
				stmt.execute("CREATE SEQUENCE test.types_variants_id_seq OWNED BY types_variants.id");
				stmt.execute("ALTER TABLE test.types_variants ALTER COLUMN id SET DEFAULT nextval('test.types_variants_id_seq')");
				stmt.execute("CREATE SEQUENCE test.types_id_seq OWNED BY types.id");
				stmt.execute("ALTER TABLE test.types ALTER COLUMN id SET DEFAULT nextval('test.types_id_seq')");
				stmt.execute("CREATE SEQUENCE test.variants_id_seq OWNED BY variants.id");
				stmt.execute("ALTER TABLE test.variants ALTER COLUMN id SET DEFAULT nextval('test.variants_id_seq')");


				// Foreign keys
				stmt.execute("""
						ALTER TABLE test.order_lines
						ADD CONSTRAINT order_lines_order_id_fkey FOREIGN KEY (order_id)
						    REFERENCES test.orders (id);
						""");
				stmt.execute("""
						ALTER TABLE test.sheds
						ADD CONSTRAINT sheds_order_id_fkey FOREIGN KEY (order_id)
						    REFERENCES test.orders (id);
						""");
				stmt.execute("""
						ALTER TABLE test.types_variants
						ADD CONSTRAINT types_variants_type_id_fkey
						FOREIGN KEY (type_id) REFERENCES test.types (id);
						""");
				stmt.execute("""
						ALTER TABLE test.types_variants
						ADD CONSTRAINT types_variants_variant_id_fkey
						FOREIGN KEY (variant_id) REFERENCES test.variants (id);
						""");
				stmt.execute("""
						ALTER TABLE test.materials
						ADD CONSTRAINT materials_type_variant_id_fkey
						FOREIGN KEY (type_variant_id) REFERENCES test.types_variants (id);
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
						TRUNCATE TABLE test.orders, test.order_lines, test.sheds, test.types, test.variants,
						    test.types_variants, test.materials
						RESTART IDENTITY
						""");

				// Insert test data
				stmt.executeUpdate("""
						INSERT INTO test.orders (customer_id, width, height, depth, status, order_date, price, suggested_price)
						VALUES (1,  600, 210, 780, 'paid',    '2026-10-02', 24500.00, 23800.00),
						       (2,  540, 210, 600, 'offered', '2026-10-09', 21900.00, 21200.00),
						       (3,  600, 225, 720, 'shipped', '2026-10-15', 26300.00, 25500.00),
						       (4,  480, 200, 540, 'inquiry', '2026-10-21', 18000.00, 17900.00),
						       (5,  600, 210, 600, 'offered', '2026-11-03', 22700.00, 22000.00),
						       (6,  510, 210, 660, 'paid',    '2026-11-10', 22100.00, 21400.00),
						       (7,  570, 220, 780, 'inquiry', '2026-11-18', 25000.00, 25100.00),
						       (8,  390, 200, 480, 'denied',  '2026-11-24', 15000.00, 14800.00),
						       (9,  600, 210, 720, 'shipped', '2026-12-01', 25400.00, 24700.00),
						       (10, 450, 205, 600, 'inquiry', '2026-12-08', 19000.00, 18900.00);
						""");

				stmt.executeUpdate("""
						INSERT INTO order_lines (purpose, order_id, material_id, intended_length, quantity, help_text)
						VALUES ('Stolper',    1,  2,  300, 8,  'Stolper nedgraves 90 cm i jord'          ),
							   ('Rem',        1,  15, 600, 2,  'Remme i sider, sadles ned i stolper'     ),
							   ('Spær',       1,  15, 600, 14, 'Spær monteres på rem'                    ),
							   ('Stern',      1,  24, 540, 4,  'Understernbrædder til forside og bagside'),
							   ('Tag',        1,  27, 600, 12, 'Tagplader monteres på spær'              ),
							   ('Beklædning', 1,  30, 210, 24, 'Beklædning på skur'                      ),
							   ('Stolper',    2,  2,  300, 6,  'Stolper nedgraves 90 cm i jord'          ),
							   ('Rem',        2,  15, 600, 2,  'Remme i sider, sadles ned i stolper'     ),
							   ('Spær',       2,  14, 540, 11, 'Spær monteres på rem'                    ),
							   ('Stern',      2,  24, 540, 4,  'Understernbrædder til forside og bagside'),
							   ('Tag',        2,  27, 600, 10, 'Tagplader monteres på spær'              ),
							   ('Stolper',    3,  3,  330, 8,  'Stolper nedgraves 90 cm i jord'          ),
							   ('Rem',        3,  15, 600, 2,  'Remme i sider, sadles ned i stolper'     ),
							   ('Spær',       3,  15, 600, 13, 'Spær monteres på rem'                    ),
							   ('Stern',      3,  26, 600, 4,  'Understernbrædder til forside og bagside'),
							   ('Tag',        3,  27, 600, 12, 'Tagplader monteres på spær'              ),
							   ('Beklædning', 3,  31, 240, 30, 'Beklædning på skur'                      ),
							   ('Stolper',    4,  1,  270, 6,  'Stolper nedgraves 90 cm i jord'          ),
							   ('Rem',        4,  13, 540, 2,  'Remme i sider, sadles ned i stolper'     ),
							   ('Spær',       4,  11, 480, 10, 'Spær monteres på rem'                    ),
							   ('Stern',      4,  22, 480, 4,  'Understernbrædder til forside og bagside'),
							   ('Tag',        4,  28, 360, 14, 'Tagplader monteres på spær'              ),
							   ('Stolper',    5,  2,  300, 6,  'Stolper nedgraves 90 cm i jord'          ),
							   ('Rem',        5,  15, 600, 2,  'Remme i sider, sadles ned i stolper'     ),
							   ('Spær',       5,  15, 600, 11, 'Spær monteres på rem'                    ),
							   ('Stern',      5,  26, 600, 4,  'Understernbrædder til forside og bagside'),
							   ('Tag',        5,  27, 600, 10, 'Tagplader monteres på spær'              ),
							   ('Stolper',    6,  2,  300, 6,  'Stolper nedgraves 90 cm i jord'          ),
							   ('Rem',        6,  15, 660, 2,  'Remme i sider, sadles ned i stolper'     ),
							   ('Spær',       6,  12, 510, 12, 'Spær monteres på rem'                    ),
							   ('Stern',      6,  23, 510, 4,  'Understernbrædder til forside og bagside'),
							   ('Tag',        6,  27, 600, 11, 'Tagplader monteres på spær'              ),
							   ('Stolper',    7,  4,  360, 8,  'Stolper nedgraves 90 cm i jord'          ),
							   ('Rem',        7,  15, 600, 2,  'Remme i sider, sadles ned i stolper'     ),
							   ('Spær',       7,  14, 570, 14, 'Spær monteres på rem'                    ),
							   ('Stern',      7,  25, 570, 4,  'Understernbrædder til forside og bagside'),
							   ('Tag',        7,  27, 600, 13, 'Tagplader monteres på spær'              ),
							   ('Beklædning', 7,  30, 210, 24, 'Beklædning på skur'                      ),
							   ('Stolper',    8,  1,  270, 4,  'Stolper nedgraves 90 cm i jord'          ),
							   ('Rem',        8,  11, 480, 2,  'Remme i sider, sadles ned i stolper'     ),
							   ('Spær',       8,  8,  390, 9,  'Spær monteres på rem'                    ),
							   ('Stern',      8,  19, 390, 4,  'Understernbrædder til forside og bagside'),
							   ('Tag',        8,  28, 360, 9,  'Tagplader monteres på spær'              ),
							   ('Stolper',    9,  2,  300, 8,  'Stolper nedgraves 90 cm i jord'          ),
							   ('Rem',        9,  15, 600, 2,  'Remme i sider, sadles ned i stolper'     ),
							   ('Spær',       9,  15, 600, 13, 'Spær monteres på rem'                    ),
							   ('Stern',      9,  26, 600, 4,  'Understernbrædder til forside og bagside'),
							   ('Tag',        9,  27, 600, 12, 'Tagplader monteres på spær'              ),
							   ('Beklædning', 9,  30, 210, 36, 'Beklædning på skur'                      ),
							   ('Stolper',    10, 2,  300, 6,  'Stolper nedgraves 90 cm i jord'          ),
							   ('Rem',        10, 15, 600, 2,  'Remme i sider, sadles ned i stolper'     ),
							   ('Spær',       10, 10, 450, 11, 'Spær monteres på rem'                    ),
							   ('Stern',      10, 21, 450, 4,  'Understernbrædder til forside og bagside'),
							   ('Tag',        10, 27, 600, 10, 'Tagplader monteres på spær'              );
						""");

				stmt.executeUpdate("""
						INSERT INTO sheds (depth, width_factor, order_id)
						VALUES (210, 0.50, 1), -- Lars:   600 wide carport -> 300 cm shed
						       (240, 1.00, 3), -- Peter:  full width shed
						       (300, 0.50, 7), -- Jesper: 570 wide carport -> 285 cm shed
						       (210, 1.00, 9); -- Thomas: full width shed
						""");

				stmt.executeUpdate("""
						INSERT INTO test.types (description)
						VALUES ('Trykimprægneret stolpe'),  -- 1
						       ('Trykimprægneret brædt'),   -- 2
						       ('Ubehandlet spærtræ'),      -- 3
						       ('Tagplade');                -- 4
						""");
				stmt.executeUpdate("""
						INSERT INTO test.variants (width, height)
						VALUES (97, 97),    -- 1: Stolpe 97x97
						       (195, 45),   -- 2: Rem og spær 45x195
						       (200, 25),   -- 3: Stern 25x200
						       (1090, 19),  -- 4: Tagplade 19x1090
						       (100, 19);   -- 5: Beklædning 19x100
						""");
				stmt.executeUpdate("""
						INSERT INTO types_variants (type_id, variant_id)
						VALUES (1, 1),  -- 1: Stolpe 97x97
						       (3, 2),  -- 2: Rem og spær 45x195
						       (2, 3),  -- 3: Stern 25x200
						       (4, 4),  -- 4: Tagplade 19x1090
						       (2, 5);  -- 5: Beklædning 19x100
						""");
				stmt.executeUpdate("""
						INSERT INTO materials (type_variant_id, length, cost)
						VALUES (1, 270, 124.95),  -- Stolper
						       (1, 300, 137.95),
						       (1, 330, 151.95),
						       (1, 360, 165.95),
						       (2, 300, 131.95),  -- Rem og spær
						       (2, 330, 144.95),
						       (2, 360, 157.95),
						       (2, 390, 171.95),
						       (2, 420, 184.95),
						       (2, 450, 197.95),
						       (2, 480, 210.95),
						       (2, 510, 223.95),
						       (2, 540, 237.95),
						       (2, 570, 250.95),
						       (2, 600, 263.95),
						       (3, 300, 119.95),  -- Stern
						       (3, 330, 131.95),
						       (3, 360, 143.95),
						       (3, 390, 155.95),
						       (3, 420, 167.95),
						       (3, 450, 179.95),
						       (3, 480, 191.95),
						       (3, 510, 203.95),
						       (3, 540, 215.95),
						       (3, 570, 227.95),
						       (3, 600, 239.95),
						       (4, 600, 549.00),  -- Tagplade
						       (4, 360, 339.00),
						       (5, 180, 19.95),   -- Beklædning
						       (5, 210, 22.95),
						       (5, 240, 26.95),
						       (5, 270, 29.95);
						""");
			}
		} catch (SQLException e) {
			e.printStackTrace();
			fail("Database connection failed");
		}
	}

	@ParameterizedTest
	@CsvSource({
			"1,	600,	210,	780,	'paid',		'2026-10-02',	24500.00,	23800.00, 210, 0.50",
			"2,	540,	210,	600,	'offered',	'2026-10-09',	21900.00,	21200.00, 0, 0",
			"3,	600,	225,	720,	'shipped',	'2026-10-15',	26300.00,	25500.00, 240, 1.00",
			"4,	480,	200,	540,	'inquiry',	'2026-10-21',	18000.00,	17900.00, 0, 0"
	})
	void getOrderById(int id, int width, int height, int depth, String status, String order_date, double price,
					  double suggested_price, int shedDepth, double shedWidthFactor) throws DatabaseException {

		// Define expected OrderWithDimensionsDTO with parameters from CsvSource
		OrderWithDimensionsDTO expected = new OrderWithDimensionsDTO(
				new Order(id, LocalDate.parse(order_date), OrderStatus.valueOf(status.toUpperCase()),
						price, suggested_price),
				depth, width, height, shedDepth, shedWidthFactor);

		// Get actual OrderWithDimensionsDTO from mapper
		OrderWithDimensionsDTO actual = mapper.getOrderById(id);

		// Compare
		assertEquals(expected.getWidth(), actual.getWidth());
		assertEquals(expected.getHeight(), actual.getHeight());
		assertEquals(expected.getDepth(), actual.getDepth());
		assertEquals(expected.getOrder().getId(), actual.getOrder().getId());
		assertEquals(expected.getOrder().getStatus(), actual.getOrder().getStatus());
		assertEquals(expected.getOrder().getDate(), actual.getOrder().getDate());
		assertEquals(expected.getOrder().getPrice(), actual.getOrder().getPrice());
		assertEquals(expected.getOrder().getSuggestedPrice(), actual.getOrder().getSuggestedPrice());
		assertEquals(expected.getShedDepth(), actual.getShedDepth());
		assertEquals(expected.getShedWidthFactor(), actual.getShedWidthFactor());
	}

	@Test
	void saveOrder() throws DatabaseException, SQLException {
		// Create order with carport and customer
		// Order
		LocalDate date = LocalDate.now();
		Order expected = new Order(11, date, OrderStatus.INQUIRY, 19999.00, 21700.00);
		// Carport
		// NB: CarportService.createCarport() calls CarportMapper.getMaterialsByTypeVariantId()
		CarportService cs = new CarportService(connectionPool);
		expected.setCarport(cs.createCarport(550, 350, 210));
		//Customer
		expected.setCustomer(new Customer(11, ""));

		// Save the order and get the order back from db
		int savedId = mapper.saveOrder(expected);
		Order saved = mapper.getOrderById(savedId).getOrder();

		// Check orders table
		assertEquals(11, saved.getId());
		String ordersSql = """
				SELECT customer_id, width, height, depth, status, order_date, price, suggested_price
				FROM test.orders
				WHERE id = ?
				""";
		try (Connection c = connectionPool.getConnection(); PreparedStatement ps = c.prepareStatement(ordersSql)) {
			ps.setInt(1, saved.getId());
			try (ResultSet rs = ps.executeQuery()) {
				assertTrue(rs.next());
				assertEquals(11, rs.getInt("customer_id"));
				assertEquals(350, rs.getInt("width"));
				assertEquals(210, rs.getInt("height"));
				assertEquals(550, rs.getInt("depth"));
				assertEquals(OrderStatus.INQUIRY, OrderStatus.valueOf(rs.getString("status").toUpperCase()));
				assertEquals(date, rs.getDate("order_date").toLocalDate());
				assertEquals(19999.00, rs.getDouble("price"));
				assertEquals(21700.00, rs.getDouble("suggested_price"));
			}
		}

		// Check order_lines table
		String orderLinesSql = """
				SELECT id, purpose, order_id, material_id, intended_length, quantity, help_text
				FROM test.order_lines
				WHERE order_id = ?
				ORDER BY id
				""";
		try (Connection c = connectionPool.getConnection(); PreparedStatement ps = c.prepareStatement(orderLinesSql)) {
			ps.setInt(1, saved.getId());
			try (ResultSet rs = ps.executeQuery()) {
				for (PartLine partLine : expected.getCarport().getPartsList()) {
					assertTrue(rs.next(), "\"" + partLine.getPurpose() + "\" is missing.");
					assertEquals(partLine.getPurpose(), rs.getString("purpose"));
					assertEquals(partLine.getMaterial().getId(), rs.getInt("material_id"));
					assertEquals(partLine.getIntendedLength(), rs.getDouble("intended_length"));
					assertEquals(partLine.getQuantity(), rs.getInt("quantity"));
					assertEquals(partLine.getHelpText(), rs.getString("help_text"));
				}
				assertFalse(rs.next(), "More rows than expected");
			}
		}
	}
}