package app.persistence;

import app.DTO.OrderCustomerDTO;
import app.entities.Customer;
import app.entities.Order;
import app.entities.Orderstatus;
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



    public List<OrderCustomerDTO> getOrderSummariesByStatus (Orderstatus status) throws DatabaseException{
        List <OrderCustomerDTO> allOrdersByStatus = new ArrayList<>();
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

                    OrderCustomerDTO orderCustomerDTO = new OrderCustomerDTO(orderId, orderDate, suggestedPrice, width, depth, customerId, email);

                    allOrdersByStatus.add(orderCustomerDTO);
                }
            }
        } catch (SQLException e) {
            logger.error(e.getMessage());
            throw new DatabaseException("Fejl ved søgning efter ordre og kunde");
        }
        return allOrdersByStatus;
    }


}
