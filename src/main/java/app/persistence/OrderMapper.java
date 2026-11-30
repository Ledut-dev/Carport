package app.persistence;

import app.entities.Order;
import app.exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class OrderMapper {
    private ConnectionPool connectionPool;
    private static final Logger logger = LoggerFactory.getLogger(OrderMapper.class);

    public OrderMapper(ConnectionPool connectionpool){
        this.connectionPool = connectionpool;
    }

    public Order getOrderById(int id) throws DatabaseException{

        Order order = null;
        String query = """
                
                
                
                """;

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement stm = connection.prepareStatement(query)){
            stm.setInt(1, id);

            try (ResultSet rs = stm.executeQuery()){
                while (rs.next()){
                    LocalDate date = rs.getDate("order_date").toLocalDate();
                    Status status = rs.getString("status");
                    double salePrice = rs.getDouble("sale_price");
                    double suggestedPrice = rs.getDouble("suggested_price");

                    order = new Order(id, status, salePrice, suggestedPrice);
                }
            }
        }
        catch (SQLException e){
            logger.error(e.getMessage());
            throw new DatabaseException("Fejl under hent af ordre");
        }

        return order;
    }
}
