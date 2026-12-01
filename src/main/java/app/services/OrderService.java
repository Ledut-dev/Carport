package app.services;

import app.enums.Status;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.persistence.OrderMapper;

public class OrderService {
    private ConnectionPool connectionPool;
    private OrderMapper orderMapper;

    public OrderService(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        this.orderMapper = new OrderMapper(connectionPool);
    }

    public void createOrder(int height, int width, int depth, String name, String address, String zip, String email, String phonenumber) throws DatabaseException {
    }

    public void updateOrderStatus(int id, Status status) throws DatabaseException {
        orderMapper.updateOrderStatus(id, status);
    }
}
