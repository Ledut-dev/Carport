package app.persistence;

import app.DTO.OrderCustomerDimensionsDTO;
import app.entities.Orderstatus;
import app.enums.Status;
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

public class OrderMapper {

    ConnectionPool connectionPool;
    private static final Logger logger =
            LoggerFactory.getLogger(OrderMapper.class);

    public OrderMapper(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }



    public List<OrderCustomerDimensionsDTO> getOrderSummariesByStatus (Orderstatus status) throws DatabaseException{
        List <OrderCustomerDimensionsDTO> allOrdersByStatus = new ArrayList<>();
        String query= """                                                           
                SELECT o.id, o.customer_id, o.order_date, o.width, o.depth, o.suggested_price, c.email
                FROM orders o
                JOIN customers c ON o.customer_id = c.id 
                WHERE o.status = ?
                ORDER BY o.order_date
                """;

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement stm = connection.prepareStatement(query)) {
            stm.setString(1, status.name());

            try (ResultSet rs = stm.executeQuery();) {
                while (rs.next()) {
                    int orderId = rs.getInt("id");
                    LocalDate orderDate = rs.getDate("order_date").toLocalDate();
                    int width = rs.getInt("width");
                    int depth = rs.getInt("depth");
                    double suggestedPrice = rs.getDouble("suggested_price");
                    int customerId = rs.getInt("customer_id");
                    String email = rs.getString("email");

                    OrderCustomerDimensionsDTO orderCustomerDimensionsDTO = new OrderCustomerDimensionsDTO(orderId, orderDate, suggestedPrice, width, depth, customerId, email);

                    allOrdersByStatus.add(orderCustomerDimensionsDTO);
                }
            }
        } catch (SQLException e) {
            logger.error(e.getMessage());
            throw new DatabaseException("Fejl ved søgning efter ordre og kunde");
        }
        return allOrdersByStatus;
    }

    public void updateOrderStatus(int id, Status status) throws DatabaseException {
        String query = """
                UPDATE orders
                SET status = ?
                WHERE order_id = ?;""";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement stm = connection.prepareStatement(query)) {
            stm.setString(1, String.valueOf(status));
            stm.setInt(2, id);
            stm.executeQuery();
        } catch (SQLException e) {
            logger.error(e.getMessage());
            throw new DatabaseException("Fejl ved opdatering af ordre.");
        }
    }

}
