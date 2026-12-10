package app.persistence;

import app.entities.Carport;
import app.entities.Material;
import app.entities.PartLine;
import app.exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CarportMapper {
    ConnectionPool connectionPool;
    private static final Logger logger =
            LoggerFactory.getLogger(CarportMapper.class);

    public CarportMapper(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    public List<Material> getMaterialsByTypeVariantId(int typeVariantId) throws DatabaseException {
        List<Material> materials = new ArrayList<>();
        String query = """
            SELECT m.id, t.description, v.width, v.height, m.length, m.cost
            FROM materials m
            JOIN types_variants tv ON m.type_variant_id = tv.id
            JOIN types t ON tv.type_id = t.id
            JOIN variants v ON tv.variant_id = v.id
            WHERE tv.id = ?
            ORDER BY m.length
            """;

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement stm = connection.prepareStatement(query)) {
            stm.setInt(1, typeVariantId);

            try (ResultSet rs = stm.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String type = rs.getString("description");
                    String variant = rs.getInt("width") + "x" + rs.getInt("height"); // May need to be saved as two integers later. Would also require new constructor.
                    int length = rs.getInt("length");
                    double cost = rs.getDouble("cost");

                    materials.add(new Material(id, type, variant, length, cost));
                }
            }
        } catch (SQLException e) {
            logger.error(e.getMessage());
            throw new DatabaseException("Fejl ved søgning efter materialer");
        }
        return materials;
    }

    public List<PartLine> getPartLinesByOrderId(int id) throws DatabaseException{
        List<PartLine> partLines = new ArrayList<>();

        //Can optionally add an "ORDER BY ol.id" if we want to always have the first-saved to be first-loaded. Mostly if it makes a difference in sorting/holding the data in our ArrayList.
        //If we don't do order by, then we actually don't need the order_line id, since our PartLine doesn't have an Id.
        String query = """
                SELECT ol.id AS order_line_id, ol.purpose, ol.material_id, ol.intended_length, ol.quantity, ol.help_text,
                       m.id AS material_id, m.length, m.cost,
                       t.id AS type_id, t.description,
                       v.id AS variant_id, v.width AS variant_width, v.height AS variant_height
                FROM order_lines ol
                JOIN materials m ON m.id = ol.material_id
                JOIN types_variants tv ON tv.id = m.type_variant_id
                JOIN types t ON t.id = tv.type_id
                JOIN variants v ON v.id = tv.variant_id
                WHERE ol.order_id = ?
                """;

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement stm = connection.prepareStatement(query)) {
            stm.setInt(1, id);

            try (ResultSet rs = stm.executeQuery()) {
                while (rs.next()) {
                    int materialId = rs.getInt("material_id");
                    String materialType = rs.getString("description");
                    String materialVariant = rs.getInt("variant_width") + "x" + rs.getInt("variant_height");
                    int length = rs.getInt("length");
                    double cost = rs.getDouble("cost");

                    Material material = new Material(materialId, materialType, materialVariant, length, cost);

                    String purpose = rs.getString("purpose");
                    int quantity = rs.getInt("quantity");
                    int intendedLength = rs.getInt("intended_length");
                    String helpText = rs.getString("help_text");

                    //I'd think our totalCost gets calculated on the PartLine construction, but need to talk through how we wanna do it.

                    partLines.add(new PartLine(purpose, material, quantity, helpText, intendedLength));
                }
            }
        } catch (SQLException e) {
            logger.error(e.getMessage());
            throw new DatabaseException("Fejl under hentning af PartLine");
        }
        return partLines;
    }

}