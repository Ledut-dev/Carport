package app.services;

import app.DTO.OrderCustomerDimensionsDTO;
import app.enums.OrderStatus;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.persistence.OrderMapper;
import java.util.List;

public class OrderService {
    private ConnectionPool connectionPool;
    private OrderMapper orderMapper;

    public OrderService (ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        this.orderMapper = new OrderMapper(connectionPool);
    }

    public void createOrder(int height, int width, int depth, String name, String address, String zip, String email, String phonenumber) throws DatabaseException {
    }

    public List<OrderCustomerDimensionsDTO> allInquiriesSummaries () throws DatabaseException{
        List <OrderCustomerDimensionsDTO> inquiriesList;
        return inquiriesList = orderMapper.getOrderSummariesByStatus(OrderStatus.INQUIRY);
        }

    public void updateOrderStatus(int id, OrderStatus orderStatus) throws DatabaseException {
        orderMapper.updateOrderStatus(id, orderStatus);
    }
}
