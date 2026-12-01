package app.persistence;

import app.entities.Order;
import app.entities.OrderWithDimensionsDTO;
import app.entities.Status;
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

    public int saveOrder(Order order) throws DatabaseException {
        int orderId = 0;

        String query="INSERT INTO orders (customer_id, width, height, depth, status, order_date) VALUES(?, ?, ?, ?, ?, ?)";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement stm = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stm.setInt(1, order.getCustomer().getId());
            stm.setString(2, String.valueOf(order.getStatus()));

            try (ResultSet rs = stm.getGeneratedKeys()) {
                if (rs.next()) {
                    orderId = rs.getInt("order_id");
                } else throw new DatabaseException("argument kunne ikke oprettes");
            }
        } catch (SQLException e) {
            throw new DatabaseException("kunne ikke gemme ordre");
        }
        return orderId;
    }
}
