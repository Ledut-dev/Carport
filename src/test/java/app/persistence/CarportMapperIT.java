package app.persistence;

import app.entities.Material;
import app.exceptions.DatabaseException;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CarportMapperIT {

	private static final ConnectionPool connectionPool = ConnectionPool.getInstance("postgres", "postgres", "jdbc:postgresql://localhost:5432/%s?currentSchema=test", "carport");
	private CarportMapper mapper = new CarportMapper(connectionPool);

	@BeforeAll
	static void setupClass() {
		try (Connection connection = connectionPool.getConnection()) {
			try (Statement stmt = connection.createStatement()) {
				// The test schema is already created, so we only need to delete/create test tables
				stmt.execute("DROP TABLE IF EXISTS test.materials");
				stmt.execute("DROP SEQUENCE IF EXISTS test.materials_id_seq CASCADE;");
				stmt.execute("DROP TABLE IF EXISTS test.types_variants");
				stmt.execute("DROP SEQUENCE IF EXISTS test.types_variants_id_seq CASCADE;");
				stmt.execute("DROP TABLE IF EXISTS test.types");
				stmt.execute("DROP SEQUENCE IF EXISTS test.types_id_seq CASCADE;");
				stmt.execute("DROP TABLE IF EXISTS test.variants");
				stmt.execute("DROP SEQUENCE IF EXISTS test.variants_id_seq CASCADE;");
				// Create tables as copy of original public schema structure
				stmt.execute("CREATE TABLE test.materials AS (SELECT * from public.materials) WITH NO DATA");
				stmt.execute("CREATE TABLE test.types_variants AS (SELECT * from public.types_variants) WITH NO DATA");
				stmt.execute("ALTER TABLE test.types_variants ADD CONSTRAINT types_variants_pkey PRIMARY KEY (id)");
				stmt.execute("ALTER TABLE test.types_variants ADD CONSTRAINT types_variants_type_variant_key UNIQUE (type_id, variant_id)");
				stmt.execute("CREATE TABLE test.types AS (SELECT * from public.types) WITH NO DATA");
				stmt.execute("ALTER TABLE test.types ADD CONSTRAINT types_id_key UNIQUE (id)");
				stmt.execute("CREATE TABLE test.variants AS (SELECT * from public.variants) WITH NO DATA");
				stmt.execute("ALTER TABLE test.variants ADD CONSTRAINT variants_id_key UNIQUE (id)");
				// Create sequences for auto generating id's for materials and orders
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
						TRUNCATE TABLE test.materials, test.types_variants, test.types, test.variants
						RESTART IDENTITY
						""");

				// Insert test data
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

	@Test
	void findExistingMaterialByTypeVariantId1() throws DatabaseException {
		// Define expected materials
		ArrayList<Material> expected = new ArrayList<>();
		expected.add(new Material(1, "Trykimprægneret stolpe", 97, 97, 270, 124.95));
		expected.add(new Material(2, "Trykimprægneret stolpe", 97, 97, 300, 137.95));
		expected.add(new Material(3, "Trykimprægneret stolpe", 97, 97, 330, 151.95));
		expected.add(new Material(4, "Trykimprægneret stolpe", 97, 97, 360, 165.95));

		// Get actual materials
		List<Material> actual = mapper.getMaterialsByTypeVariantId(1);

		// Check for null and if size is correct
		assertNotNull(actual);
		assertEquals(expected.size(), actual.size());

		// For each material, compare expected with actual
		assertEquals(expected.getFirst().getId(), actual.getFirst().getId());
		for (int i = 0; i < 4; i++) {
			assertEquals(expected.get(i).getId(), actual.get(i).getId());
			assertEquals(expected.get(i).getType(), actual.get(i).getType());
			assertEquals(expected.get(i).getWidth(), actual.get(i).getWidth());
			assertEquals(expected.get(i).getHeight(), actual.get(i).getHeight());
			assertEquals(expected.get(i).getLength(), actual.get(i).getLength());
			assertEquals(expected.get(i).getCost(), actual.get(i).getCost());
		}
	}

	@Test
	void findExistingMaterialByTypeVariantId2() throws DatabaseException {
		// Define expected materials (rem og spær 45x195)
		ArrayList<Material> expected = new ArrayList<>();
		expected.add(new Material(5, "Ubehandlet spærtræ", 195, 45, 300, 131.95));
		expected.add(new Material(6, "Ubehandlet spærtræ", 195, 45, 330, 144.95));
		expected.add(new Material(7, "Ubehandlet spærtræ", 195, 45, 360, 157.95));
		expected.add(new Material(8, "Ubehandlet spærtræ", 195, 45, 390, 171.95));
		expected.add(new Material(9, "Ubehandlet spærtræ", 195, 45, 420, 184.95));
		expected.add(new Material(10, "Ubehandlet spærtræ", 195, 45, 450, 197.95));
		expected.add(new Material(11, "Ubehandlet spærtræ", 195, 45, 480, 210.95));
		expected.add(new Material(12, "Ubehandlet spærtræ", 195, 45, 510, 223.95));
		expected.add(new Material(13, "Ubehandlet spærtræ", 195, 45, 540, 237.95));
		expected.add(new Material(14, "Ubehandlet spærtræ", 195, 45, 570, 250.95));
		expected.add(new Material(15, "Ubehandlet spærtræ", 195, 45, 600, 263.95));

		// Get actual materials
		List<Material> actual = mapper.getMaterialsByTypeVariantId(2);

		// Check for null and if size is correct
		assertNotNull(actual);
		assertEquals(expected.size(), actual.size());

		// For each material, compare expected with actual
		assertEquals(expected.getFirst().getId(), actual.getFirst().getId());
		for (int i = 0; i < expected.size(); i++) {
			assertEquals(expected.get(i).getId(), actual.get(i).getId());
			assertEquals(expected.get(i).getType(), actual.get(i).getType());
			assertEquals(expected.get(i).getWidth(), actual.get(i).getWidth());
			assertEquals(expected.get(i).getHeight(), actual.get(i).getHeight());
			assertEquals(expected.get(i).getLength(), actual.get(i).getLength());
			assertEquals(expected.get(i).getCost(), actual.get(i).getCost());
		}
	}

	@Test
	void findExistingMaterialByTypeVariantId3() throws DatabaseException {
		// Define expected materials (Stern 25x200)
		ArrayList<Material> expected = new ArrayList<>();
		expected.add(new Material(16, "Trykimprægneret brædt", 200, 25, 300, 119.95));
		expected.add(new Material(17, "Trykimprægneret brædt", 200, 25, 330, 131.95));
		expected.add(new Material(18, "Trykimprægneret brædt", 200, 25, 360, 143.95));
		expected.add(new Material(19, "Trykimprægneret brædt", 200, 25, 390, 155.95));
		expected.add(new Material(20, "Trykimprægneret brædt", 200, 25, 420, 167.95));
		expected.add(new Material(21, "Trykimprægneret brædt", 200, 25, 450, 179.95));
		expected.add(new Material(22, "Trykimprægneret brædt", 200, 25, 480, 191.95));
		expected.add(new Material(23, "Trykimprægneret brædt", 200, 25, 510, 203.95));
		expected.add(new Material(24, "Trykimprægneret brædt", 200, 25, 540, 215.95));
		expected.add(new Material(25, "Trykimprægneret brædt", 200, 25, 570, 227.95));
		expected.add(new Material(26, "Trykimprægneret brædt", 200, 25, 600, 239.95));

		// Get actual materials
		List<Material> actual = mapper.getMaterialsByTypeVariantId(3);

		// Check for null and if size is correct
		assertNotNull(actual);
		assertEquals(expected.size(), actual.size());

		// For each material, compare expected with actual
		for (int i = 0; i < expected.size(); i++) {
			assertEquals(expected.get(i).getId(), actual.get(i).getId());
			assertEquals(expected.get(i).getType(), actual.get(i).getType());
			assertEquals(expected.get(i).getWidth(), actual.get(i).getWidth());
			assertEquals(expected.get(i).getHeight(), actual.get(i).getHeight());
			assertEquals(expected.get(i).getLength(), actual.get(i).getLength());
			assertEquals(expected.get(i).getCost(), actual.get(i).getCost());
		}
	}

	@Test
	void findExistingMaterialByTypeVariantId4() throws DatabaseException {
		// Define expected materials (Tagplade 19x1090)
		ArrayList<Material> expected = new ArrayList<>();
		expected.add(new Material(28, "Tagplade", 1090, 19, 360, 339.00));
		expected.add(new Material(27, "Tagplade", 1090, 19, 600, 549.00));

		// Get actual materials
		List<Material> actual = mapper.getMaterialsByTypeVariantId(4);

		// Check for null and if size is correct
		assertNotNull(actual);
		assertEquals(expected.size(), actual.size());

		// For each material, compare expected with actual
		for (int i = 0; i < expected.size(); i++) {
			assertEquals(expected.get(i).getId(), actual.get(i).getId());
			assertEquals(expected.get(i).getType(), actual.get(i).getType());
			assertEquals(expected.get(i).getWidth(), actual.get(i).getWidth());
			assertEquals(expected.get(i).getHeight(), actual.get(i).getHeight());
			assertEquals(expected.get(i).getLength(), actual.get(i).getLength());
			assertEquals(expected.get(i).getCost(), actual.get(i).getCost());
		}
	}

	@Test
	void findExistingMaterialByTypeVariantId5() throws DatabaseException {
		// Define expected materials (Beklædning 19x100)
		ArrayList<Material> expected = new ArrayList<>();
		expected.add(new Material(29, "Trykimprægneret brædt", 100, 19, 180, 19.95));
		expected.add(new Material(30, "Trykimprægneret brædt", 100, 19, 210, 22.95));
		expected.add(new Material(31, "Trykimprægneret brædt", 100, 19, 240, 26.95));
		expected.add(new Material(32, "Trykimprægneret brædt", 100, 19, 270, 29.95));

		// Get actual materials
		List<Material> actual = mapper.getMaterialsByTypeVariantId(5);

		// Check for null and if size is correct
		assertNotNull(actual);
		assertEquals(expected.size(), actual.size());

		// For each material, compare expected with actual
		for (int i = 0; i < expected.size(); i++) {
			assertEquals(expected.get(i).getId(), actual.get(i).getId());
			assertEquals(expected.get(i).getType(), actual.get(i).getType());
			assertEquals(expected.get(i).getWidth(), actual.get(i).getWidth());
			assertEquals(expected.get(i).getHeight(), actual.get(i).getHeight());
			assertEquals(expected.get(i).getLength(), actual.get(i).getLength());
			assertEquals(expected.get(i).getCost(), actual.get(i).getCost());
		}
	}


	@Test
	void invalidTypeVariantId() throws DatabaseException {
		// Returns an empty arraylist
		List<Material> materials = mapper.getMaterialsByTypeVariantId(-1);
		assertEquals(new ArrayList<Material>(), materials);
	}
}