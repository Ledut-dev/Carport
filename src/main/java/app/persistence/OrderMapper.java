package app.persistence;

import app.entities.Customer;
import app.entities.Order;
import app.entities.Orderstatus;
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



    public List<Order> getOrderSummariesByStatus (Orderstatus status){
        List <Order> allOrdersByStatus = new ArrayList<>();
        String query= """                                                           
                SELECT o.id, o.customer_id, o.order_date, o.width, o.depth, o.suggested_price
                        c.id, c.email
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
                    int customerId = rs.getInt("customer_id");
                    String email = rs.getString("email");
                    int width = rs.getInt("depth");
                    int depth = rs.getInt("width");
                    LocalDate date = rs.getDate("order_date").toLocalDate();
                    double suggestedPrice = rs.getDouble("price");


                    Customer customer = new Customer(customerId, email);  //maybe a little flimsy? should I validate through service or is this ok?

                    Order order = new Order(orderId, date, suggestedPrice, width, depth, customer);

                    allOrdersByStatus.add(order);

                }
            }
        } catch (SQLException e) {
            logger.error(e.getMessage());
            //throw new DatabaseException("Fejl ved søgning efter ordre");
        }

        return allOrdersByStatus;
    }

}
