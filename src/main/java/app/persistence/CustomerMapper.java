package app.persistence;

import app.entities.Customer;
import app.exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerMapper {
    ConnectionPool connectionPool;
    private static final Logger logger =
            LoggerFactory.getLogger(CustomerMapper.class);

    public CustomerMapper(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    // Method to be called in OrderMapper's getOrderByID(). This could potentially also be done in that method with a joint call
    public Customer getCustomerByID(int id) throws DatabaseException {
        String query = """
            SELECT name, email, address, zip, phone
            FROM customers
            WHERE id = ?
            """;
        Customer customer = null;
        try (Connection connection = connectionPool.getConnection();
             PreparedStatement stm = connection.prepareStatement(query)) {
            stm.setInt(1, id);
            try (ResultSet rs = stm.executeQuery()) {
                if (rs.next()) {
                    String name = rs.getString("name");
                    String email = rs.getString("email");
                    String address = rs.getString("address");
                    String zip = rs.getString("zip");
                    String phone = rs.getString("phone");
                    customer = new Customer(id, name, email, address, zip, phone);
                }
            }
        } catch (SQLException e) {
            logger.error(e.getMessage());
            throw new DatabaseException("Kunden kunne ikke findes.");
        }
        return customer;
    }
}
