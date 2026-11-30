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



    List<Order> getOrderSummariesByStatus (Orderstatus status){
        List <Order> allOrdersByStatus = new ArrayList<>();
//OBS SQL not tested
        String query= """                                                           
                SELECT o.id, o.customer_id, o.order_date, o.area, o.suggested_price
                        c.id, c.email
                FROM orders o
                WHERE o.status = ?
                JOIN customers c ON o.customer_id = c.id 
                """;

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement stm = connection.prepareStatement(query)) {
            stm.setString(1, status.name());

            try (ResultSet rs = stm.executeQuery();) {
                while (rs.next()) {
                    int orderId = rs.getInt("id");
                    String email = rs.getString("email");
                    int area = rs.getInt("area");
                    LocalDate date = rs.getDate("order_date").toLocalDate();
                    double sugggestedPrice = rs.getDouble("price");


                    Customer customer = new Customer(email);  //maybe a little flimsy? should I validate through service or is this ok?

                    Order order = new Order(orderId, date, sugggestedPrice, area, customer);

                    allOrdersByStatus.add(order);

                }
            }
        } catch (SQLException e) {
            logger.error(e.getMessage());
            //throw new DatabaseException("Fejl ved søgning efter forespørgsler");
        }

        return allOrdersByStatus;
    }

}
