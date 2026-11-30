package app.services;

import app.entities.Order;
import app.entities.Orderstatus;
import app.persistence.ConnectionPool;
import app.persistence.OrderMapper;

import java.util.ArrayList;
import java.util.List;

public class OrderService {
    private ConnectionPool connectionPool;
    private OrderMapper orderMapper;

    public OrderService (ConnectionPool connectionPool){
        this.connectionPool=connectionPool;
        this.orderMapper = new OrderMapper(connectionPool);
    }



    public List<Order> allInquiriesSummaries (){
        return orderMapper.getOrderSummariesByStatus(Orderstatus.INQUERY);
        }





}
