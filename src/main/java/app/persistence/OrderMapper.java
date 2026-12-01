package app.persistence;

import app.entities.*;
import app.exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;

public class OrderMapper {
    private ConnectionPool connectionPool;
    private static final Logger logger = LoggerFactory.getLogger(OrderMapper.class);

    public OrderMapper(ConnectionPool connectionpool){
        this.connectionPool = connectionpool;
    }

    public OrderWithDimensionsDTO getOrderById(int id) throws DatabaseException{

        OrderWithDimensionsDTO orderWithDimensions = null;
        String query = """
                SELECT o.depth, o.width, o.height, o.status, o.order_date, o.sale_price, o.suggested_price
                FROM orders o
                WHERE o.id = ?
                """;

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement stm = connection.prepareStatement(query)){
            stm.setInt(1, id);

            try (ResultSet rs = stm.executeQuery()){
                while (rs.next()){
                    LocalDate date = rs.getDate("order_date").toLocalDate();
                    Status status = Status.valueOf(rs.getString("status"));
                    double salePrice = rs.getDouble("sale_price");
                    double suggestedPrice = rs.getDouble("suggested_price");
                    int depth = rs.getInt("depth");
                    int width = rs.getInt("width");
                    int height = rs.getInt("height");

                    Order order = new Order(id, date, status, salePrice, suggestedPrice);

                    //Couple of options on how to handle our carport width, height, and depth being in our orders table.
                    //1. we create our "base" carport as we're creating our order, directly in the OrderMapper
                    //2. We can have getOrderById() return the ResultSet/row itself, then construct both carport and order in our orderService.
                    //3. Current implementation - We have an OrderAndCarportDimensionsDTO, that returns our order as well as the needed width, height, and depth.
                    orderWithDimensions = new OrderWithDimensionsDTO(order, depth, width, height);
                }
            }
        }
        catch (SQLException e){
            logger.error(e.getMessage());
            throw new DatabaseException("Fejl under hentning af ordre");
        }

        return orderWithDimensions;
    }

    //saveOrder called when creating a brand new order. Returns the orderId assigned to the newly generated order.
    public int saveOrder(Order order) throws DatabaseException {
        int orderId = insertOrder(order);

        saveOrderLines(orderId, order.getCarport());

        return orderId;
    }

    //Private method called from saveOrder which inserts our Order into our order table.
    private int insertOrder(Order order) throws DatabaseException {
        int orderId = 0;

        String query="""
        INSERT INTO orders (customer_id, width, height, depth, sale_price, suggested_price, status, order_date)
        VALUES(?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement stm = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stm.setInt(1, order.getCustomer().getId());
            stm.setInt(2, order.getCarport().getWidth());
            stm.setInt(3, order.getCarport().getHeight());
            stm.setInt(4, order.getCarport().getDepth());
            stm.setDouble(5, order.getSalePrice());
            stm.setDouble(6, order.getSuggestedPrice());
            stm.setString(7, order.getStatus());
            stm.setDate(8, Date.valueOf(order.getDate()));

            stm.executeUpdate();
            try (ResultSet rs = stm.getGeneratedKeys()) {
                if (rs.next()) {
                    //Set getInt to 1 instead of directly looking for the column "id", so it always looks at the first returned column (which should only be id).
                    //Avoids any problems with naming mismatch for returned keys.
                    orderId = rs.getInt(1);
                } else throw new DatabaseException("Fejl, ingen genereret id på ordre");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Fejl under gemning af ordre");
        }
        return orderId;
    }

    //Private method called from saveOrder which inserts each respective PartLine from our order into our order_lines table.
    private void saveOrderLines(int orderId, Carport carport) throws DatabaseException{

        String query = """
                INSERT INTO order_line (order_id, material_id, fitted_length, quantity, help_text)
                VALUES(?, ?, ?, ?, ?)
                """;

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement stm = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            for(PartLine pl : carport.getPartsList()){
                stm.setInt(1, orderId);
                stm.setInt(2, pl.getMaterial().getId());
                //How do we know what length to use? At the moment, our PartLine has no direct connection with whether it's a purlin, rafter, stern, or post.
                //Should a PartLine hold it's direct fitted length and quantity as well as Carport having those attributes? If not, how do we best link a PartLine to their corresponding length/quantity?
                //CarportService.addPartsToPartList, specify each material when calling it's getOptimalMaterial, but I can't see we're saving that relation anywhere.
                stm.setInt(3, carport.getMATERIALNAMELength);
                stm.setInt(4, pl.getQuantity());
                stm.setString(5, pl.getDescription());

                stm.executeUpdate();
            }

        } catch (SQLException e) {
            throw new DatabaseException("kunne ikke gemme ordre");
        }
    }
}
