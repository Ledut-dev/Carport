package app.persistence;

import app.entities.Material;
import app.exceptions.DatabaseException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CarportMapperIT {

    private static final ConnectionPool connectionPool = ConnectionPool.getInstance(
            "postgres",
            "postgres",
            "jdbc:postgresql://localhost:5432/%s?currentSchema=test",
            "carport");
    private CarportMapper mapper = new CarportMapper(connectionPool);

    @BeforeAll
    static void setupClass() {
        try (Connection connection = connectionPool.getConnection())
        {
            try (Statement stmt = connection.createStatement())
            {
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
                // Truncate tables to remove all rows and restart identity to reset serials
                stmt.executeUpdate("""
                    TRUNCATE TABLE test.materials, test.types_variants, test.types, test.variants
                    RESTART IDENTITY
                    """);

                // Insert test data
                stmt.executeUpdate("""
                    INSERT INTO test.types (description) VALUES
                    ('Trykimprægneret brædt'),
                    ('Ubehandlet spærtræ'),
                    ('Tagplade');
                    """);
                stmt.executeUpdate("""
                    INSERT INTO test.variants (width, height) VALUES
                    (97, 97),
                    (45, 195),
                    (25, 200),
                    (109, 19);
                    """);
                stmt.executeUpdate("""
                    INSERT INTO test.types_variants (type_id, variant_id) VALUES
                    (1, 1),  -- 1: Stolpe 97x97
                    (2, 2),  -- 2: Rem og spær 45x195
                    (1, 3),  -- 3: Stern 25x200
                    (3, 4);  -- 4: Tagplade 109x19
                    """);
                stmt.executeUpdate("""
                    INSERT INTO test.materials (type_variant_id, length, cost) VALUES
                    (1, 300, 389.00),
                    (1, 360, 459.00),
                    (2, 480, 629.00),
                    (2, 600, 789.00),
                    (2, 480, 649.00),
                    (3, 360, 249.00),
                    (4, 600, 329.00);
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
    void findExistingMaterialByTypeVariantId1() throws DatabaseException {
        List<Material> materials = mapper.getMaterialsByTypeVariantId(1);
        assertNotNull(materials);
        // Size, length and cost
        assertEquals(2, materials.size());
        assertEquals(300, materials.get(0).getLength());
        assertEquals(360, materials.get(1).getLength());
        assertEquals(389.00, materials.get(0).getCost());
        assertEquals(459.00, materials.get(1).getCost());

        // Type and variant
        assertEquals("Trykimprægneret brædt", materials.get(0).getType());
        assertEquals("Trykimprægneret brædt", materials.get(1).getType());
        assertEquals("97x97", materials.get(0).getVariant());
        assertEquals("97x97", materials.get(1).getVariant());
    }

    @Test
    void findExistingMaterialByTypeVariantId2() throws DatabaseException {
        List<Material> materials = mapper.getMaterialsByTypeVariantId(2);
        // materials is ordered by length

        assertNotNull(materials);

        // Size, length and cost
        assertEquals(3, materials.size());
        assertEquals(480, materials.get(0).getLength());
        assertEquals(480, materials.get(1).getLength());
        assertEquals(600, materials.get(2).getLength());
        assertEquals(629.00, materials.get(0).getCost());
        assertEquals(649.00, materials.get(1).getCost());
        assertEquals(789.00, materials.get(2).getCost());

        // Type and variant
        assertEquals("Ubehandlet spærtræ", materials.get(0).getType());
        assertEquals("Ubehandlet spærtræ", materials.get(1).getType());
        assertEquals("Ubehandlet spærtræ", materials.get(2).getType());
        assertEquals("45x195", materials.get(0).getVariant());
        assertEquals("45x195", materials.get(1).getVariant());
        assertEquals("45x195", materials.get(2).getVariant());
    }

    @Test
    void findExistingMaterialByTypeVariantId3() throws DatabaseException {
        List<Material> materials = mapper.getMaterialsByTypeVariantId(3);
        // materials is ordered by length

        assertNotNull(materials);

        // Size, length and cost
        assertEquals(1, materials.size());
        assertEquals(360, materials.getFirst().getLength());
        assertEquals(249.00, materials.getFirst().getCost());

        // Type and variant
        assertEquals("Trykimprægneret brædt", materials.getFirst().getType());
        assertEquals("25x200", materials.getFirst().getVariant());
    }

    @Test
    void findExistingMaterialByTypeVariantId4() throws DatabaseException {
        List<Material> materials = mapper.getMaterialsByTypeVariantId(4);
        // materials is ordered by length

        assertNotNull(materials);

        // Size, length and cost
        assertEquals(1, materials.size());
        assertEquals(600, materials.getFirst().getLength());
        assertEquals(329.00, materials.getFirst().getCost());

        // Type and variant
        assertEquals("Tagplade", materials.getFirst().getType());
        assertEquals("109x19", materials.getFirst().getVariant());
    }


    @Test
    void invalidTypeVariantId() throws DatabaseException {
        // Returns an empty arraylist
        // Do we want it to return null instead?
        List<Material> materials = mapper.getMaterialsByTypeVariantId(-1);
        assertEquals(new ArrayList<Material>(), materials);
    }
}