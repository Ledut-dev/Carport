package app.persistence;

import app.DTO.OrderWithDimensionsDTO;
import app.entities.*;
import app.DTO.OrderCustomerDimensionsDTO;
import app.enums.OrderStatus;
import app.exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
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

	public OrderWithDimensionsDTO getOrderById(int id) throws DatabaseException {

		OrderWithDimensionsDTO orderWithDimensions = null;
		String query = """
				SELECT o.depth, o.width, o.height, o.status, o.order_date, o.price, o.suggested_price, 
				       s.depth AS shed_depth, s.width_factor
				FROM orders o
				LEFT JOIN sheds s ON s.order_id = o.id
				WHERE o.id = ?
				""";

		try (Connection connection = connectionPool.getConnection();
			 PreparedStatement stm = connection.prepareStatement(query)) {
			stm.setInt(1, id);

			try (ResultSet rs = stm.executeQuery()) {
				while (rs.next()) {
					LocalDate date = rs.getDate("order_date").toLocalDate();
					OrderStatus status = OrderStatus.valueOf(rs.getString("status").toUpperCase());
					double price = rs.getDouble("price");
					double suggestedPrice = rs.getDouble("suggested_price");
					int depth = rs.getInt("depth");
					int width = rs.getInt("width");
					int height = rs.getInt("height");
					int shedDepth = rs.getInt("shed_depth"); // sets to 0 if s.depth is null
					double shedWidthFactor = rs.getDouble("width_factor"); // sets to 0 if width_factor is null

					Order order = new Order(id, date, status, price, suggestedPrice);

					orderWithDimensions = new OrderWithDimensionsDTO(order, depth, width, height, shedDepth, shedWidthFactor);
				}
			}
		} catch (SQLException e) {
			logger.error(e.getMessage());
			throw new DatabaseException("Fejl under hentning af ordre");
		}

		return orderWithDimensions;
	}

	//saveOrder called when creating a brand new order. Returns the orderId assigned to the newly generated order.
	public int saveOrder(Order order) throws DatabaseException {
		int shedId = 0;
		if (order.getCarport().getShed() != null) {
			shedId = saveShed(order);
		}
		int orderId = insertOrder(order);

		saveOrderLines(orderId, order.getCarport());

		return orderId;
	}

	//Private method called from saveOrder which inserts our Order into our order table.
	private int insertOrder(Order order) throws DatabaseException {
		int orderId = 0;

		String query = """
				INSERT INTO orders (customer_id, width, height, depth, price, suggested_price, status, order_date)
				VALUES(?, ?, ?, ?, ?, ?, ?, ?)
				""";

		try (Connection connection = connectionPool.getConnection();
			 PreparedStatement stm = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
			stm.setInt(1, order.getCustomer().getId());
			stm.setInt(2, order.getCarport().getWidth());
			stm.setInt(3, order.getCarport().getHeight());
			stm.setInt(4, order.getCarport().getDepth());
			stm.setDouble(5, order.getPrice());
			stm.setDouble(6, order.getSuggestedPrice());
			stm.setString(7, order.getStatus().toLowerCase());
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
	private void saveOrderLines(int orderId, Carport carport) throws DatabaseException {

		String query = """
				INSERT INTO order_lines (order_id, purpose, material_id, intended_length, quantity, help_text)
				VALUES(?, ?, ?, ?, ?, ?)
				""";

		try (Connection connection = connectionPool.getConnection();
			 PreparedStatement stm = connection.prepareStatement(query)) {
			for (PartLine pl : carport.getPartsList()) {
				stm.setInt(1, orderId);
				stm.setString(2, pl.getPurpose());
				stm.setInt(3, pl.getMaterial().getId());
				stm.setDouble(4, pl.getIntendedLength());
				stm.setInt(5, pl.getQuantity());
				stm.setString(6, pl.getHelpText());

				stm.executeUpdate();
			}

		} catch (SQLException e) {
			throw new DatabaseException("Fejl: kunne ikke gemme ordrelinje");
		}
	}

	private void deleteOrderlines(int orderId) throws DatabaseException {
		String query = """
				DELETE FROM order_lines
				WHERE order_id = ?
				""";
		try (Connection connection = connectionPool.getConnection();
			 PreparedStatement stm = connection.prepareStatement(query)) {
			stm.setInt(1, orderId);
			stm.executeUpdate();

		} catch (SQLException e) {
			throw new DatabaseException("Fejl: kunne ikke gemme ordrelinje");
		}
	}

	public void updateOrderlines(Order order) throws DatabaseException {
		deleteOrderlines(order.getId());
		saveOrderLines(order.getId(), order.getCarport());
	}

    public List<OrderCustomerDimensionsDTO> getOrderSummariesByStatus (OrderStatus orderStatus) throws DatabaseException{
        List <OrderCustomerDimensionsDTO> allOrdersByStatus = new ArrayList<>();
        String query= """                                                           
                SELECT o.id, o.customer_id, o.order_date, o.width, o.depth, o.suggested_price, o.price, c.email, s.order_id
                FROM orders o
                JOIN customers c ON o.customer_id = c.id 
                LEFT JOIN sheds s ON o.id = s.order_id
                WHERE o.status = ?
                ORDER BY o.order_date
                """;

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement stm = connection.prepareStatement(query)) {
            stm.setString(1, orderStatus.name().toLowerCase());

			try (ResultSet rs = stm.executeQuery();) {
				while (rs.next()) {
					int orderId = rs.getInt("id");
					LocalDate orderDate = rs.getDate("order_date").toLocalDate();
					int width = rs.getInt("width");
					int depth = rs.getInt("depth");
					double suggestedPrice = rs.getDouble("suggested_price");
					double price = rs.getDouble("price");
					int customerId = rs.getInt("customer_id");
					String email = rs.getString("email");
					boolean hasShed = rs.getInt("order_id") > 0;

					OrderCustomerDimensionsDTO orderCustomerDimensionsDTO = new OrderCustomerDimensionsDTO(orderId, orderDate, suggestedPrice, price, width, depth, customerId, email, hasShed);

                    allOrdersByStatus.add(orderCustomerDimensionsDTO);
                }
            }
        } catch (SQLException e) {
            logger.error(e.getMessage());
            throw new DatabaseException("Fejl ved søgning efter ordre og kunde");
        }
        return allOrdersByStatus;
    }

    public void updateOrderStatus(int id, OrderStatus orderStatus) throws DatabaseException {
        String query = """
                UPDATE orders
                SET status = ?
                WHERE id = ?;""";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement stm = connection.prepareStatement(query)) {
            stm.setString(1, String.valueOf(orderStatus).toLowerCase());
            stm.setInt(2, id);
            stm.executeUpdate();
        } catch (SQLException e) {
            logger.error(e.getMessage());
            throw new DatabaseException("Fejl ved opdatering af ordre.");
        }
    }

	public int saveShed(Order order) throws DatabaseException {
		int shedId = 0;

		String query = """
				INSERT INTO sheds (depth, width_factor, order_id)
				VALUES(?, ?, ?)
				""";

		try (Connection connection = connectionPool.getConnection();
			 PreparedStatement stm = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
			stm.setInt(1, order.getCarport().getShed().getDepth());
			stm.setDouble(2, order.getCarport().getShed().getWidthFactor());
			stm.setInt(3, order.getId());

			stm.executeUpdate();
			try (ResultSet rs = stm.getGeneratedKeys()) {
				if (rs.next()) {
					//Set getInt to 1 instead of directly looking for the column "id", so it always looks at the first returned column (which should only be id).
					//Avoids any problems with naming mismatch for returned keys.
					shedId = rs.getInt(1);
				} else throw new DatabaseException("Fejl: kunne ikke gemme skur, ingen genereret id på skur");
			}
		} catch (SQLException e) {
			throw new DatabaseException("Fejl: kunne ikke gemme skur");
		}
		return shedId;
	}

	public void updateOrderDimensions(int id, int depth, int width, int height) throws DatabaseException {
		String query = """
                UPDATE orders
                SET depth = ?, width = ?, height = ?
                WHERE id = ?;""";

		try (Connection connection = connectionPool.getConnection();
			 PreparedStatement stm = connection.prepareStatement(query)) {
			stm.setInt(1, depth);
			stm.setInt(2, width);
			stm.setInt(3, height);
			stm.setInt(4, id);
			stm.executeUpdate();
		} catch (SQLException e) {
			logger.error(e.getMessage());
			throw new DatabaseException("Fejl ved opdatering af ordre.");
		}
	}

	public void updateOrderPrice(int id, double price) throws DatabaseException {
		String query = """
                UPDATE orders
                SET price = ?
                WHERE id = ?;""";

		try (Connection connection = connectionPool.getConnection();
			 PreparedStatement stm = connection.prepareStatement(query)) {
			stm.setDouble(1, price);
			stm.setInt(2, id);
			stm.executeUpdate();
		} catch (SQLException e) {
			logger.error(e.getMessage());
			throw new DatabaseException("Fejl ved opdatering af ordre.");
		}
	}

	public void updateOrderSuggestedPrice(int id, double suggestedPrice) throws DatabaseException {
		String query = """
                UPDATE orders
                SET suggested_price = ?
                WHERE id = ?;""";

		try (Connection connection = connectionPool.getConnection();
			 PreparedStatement stm = connection.prepareStatement(query)) {
			stm.setDouble(1, suggestedPrice);
			stm.setInt(2, id);
			stm.executeUpdate();
		} catch (SQLException e) {
			logger.error(e.getMessage());
			throw new DatabaseException("Fejl ved opdatering af ordre.");
		}
	}


}
