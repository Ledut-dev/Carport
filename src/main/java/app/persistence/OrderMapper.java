package app.persistence;

import app.enums.Status;
import app.exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class OrderMapper {
    ConnectionPool connectionPool;
    private static final Logger logger =
            LoggerFactory.getLogger(CarportMapper.class);

    public OrderMapper(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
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
