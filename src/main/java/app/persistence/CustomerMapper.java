package app.persistence;

import app.entities.Customer;
import app.exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;

public class CustomerMapper {
    ConnectionPool connectionPool;
    private static final Logger logger =
            LoggerFactory.getLogger(CustomerMapper.class);

    public CustomerMapper(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    public Customer getCustomerByEmail(String email) throws DatabaseException {
        Customer customer = null;

        String query = """
				
                SELECT id, name, address, zip
				FROM customers
				WHERE email = ?
				""";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement stm = connection.prepareStatement(query)) {
            stm.setString(1, email);

            try (ResultSet rs = stm.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String address = rs.getString("address");
                    String zip = rs.getString("zip");
                    String phone = rs.getString("phone");

                    customer = new Customer(id, email, name, address, zip, phone);
                }
            }
        } catch (SQLException e) {
            logger.error(e.getMessage());
            throw new DatabaseException("Fejl under hentning af kunde");
        }

        return customer;
        }

    // Method to be called in OrderMapper's getOrderById(). This could potentially also be done in that method with a joint call
    public Customer getCustomerById(int id) throws DatabaseException {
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

    public Customer saveCustomer(String name, String email, String address, String zip, String phone) throws DatabaseException{

        Customer customer = null;
        String query = """
				INSERT INTO customers (name, email, address, zip, phone)
				VALUES(?, ?, ?, ?, ?)
				""";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement stm = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            stm.setString(1, name);
            stm.setString(2, email);
            stm.setString(3, address);
            stm.setString(4, zip);
            stm.setString(5, phone);

            stm.executeUpdate();
            try (ResultSet rs = stm.getGeneratedKeys()) {
                if (rs.next()) {
                    //Set getInt to 1 instead of directly looking for the column "id", so it always looks at the first returned column (which should only be id).
                    //Avoids any problems with naming mismatch for returned keys.
                    int customerId = rs.getInt(1);
                    customer = new Customer(customerId, name, email, address, zip, phone);
                } else throw new DatabaseException("Fejl: kunne ikke gemme ordre, ingen genereret id på ordre");
            }

        } catch (SQLException e) {
            throw new DatabaseException("Fejl: kunne ikke gemme ordrelinje");
        }
        return customer;
    }

    public Customer getCustomerByOrderId(int id) throws DatabaseException {
        String query = """
            SELECT name, email, address, zip, phone
            FROM customers c
            JOIN orders o ON o.customer_id = c.id
            WHERE o.id = ?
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
