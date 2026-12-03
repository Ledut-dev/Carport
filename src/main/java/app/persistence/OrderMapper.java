package app.persistence;

import app.entities.*;
import app.DTO.OrderCustomerDimensionsDTO;
import app.entities.Orderstatus;
import app.exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderMapper {
    private ConnectionPool connectionPool;
    private static final Logger logger = LoggerFactory.getLogger(OrderMapper.class);

    public OrderMapper(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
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
                } else throw new DatabaseException("Fejl: kunne ikke gemme ordre, ingen genereret id på ordre");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Fejl: kunne ikke gemme ordre");
        }
        return orderId;
    }

    //Private method called from saveOrder which inserts each respective PartLine from our order into our order_lines table.
    private void saveOrderLines(int orderId, Carport carport) throws DatabaseException{

        String query = """
                INSERT INTO order_line (order_id, material_id, quantity, help_text)
                VALUES(?, ?, ?, ?, ?)
                """;

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement stm = connection.prepareStatement(query)) {
            for(PartLine pl : carport.getPartsList()){
                stm.setInt(1, orderId);
                stm.setInt(2, pl.getMaterial().getId());
                stm.setInt(3, pl.getQuantity());
                stm.setString(4, pl.getDescription());

                stm.executeUpdate();
            }

        } catch (SQLException e) {
            throw new DatabaseException("Fejl: kunne ikke gemme ordrelinje");
        }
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
}
