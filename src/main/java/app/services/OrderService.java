package app.services;

import app.entities.Order;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.persistence.OrderMapper;

import javax.xml.crypto.Data;

public class OrderService {
    private ConnectionPool connectionPool;
    private OrderMapper orderMapper;

    public OrderService(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        this.orderMapper = new OrderMapper(connectionPool);
    }

    public Order createOrder(int height, int width, int depth, String name, String address, String zip, String email, String phonenumber) throws DatabaseException {
        CustomerService customerService = new CustomerService(connectionPool);
        CarportService carportService = new CarportService(connectionPool);

        Order order = new Order();

        //Possible we should call a userService.getCustomerByEmail first, to check if customer already exists.
        //Also possible to do the moment we try and save a customer - in that case not touching the customers table if the user/email already exists.
        Customer customer = customerService.createCustomer();
        //As it's the orderService calling a setter on an Order object. I've decided to call the setter via order.setCustomer.
        //Could create a separate method in our OrderService, that explicitly only does this setter on an order object, although it feels very overkill/redundant.
        order.setCustomer(customer);

        //At the moment, our method creates a Carport via our carportService, then asks our carportService to run all the different calcs for that carport.
        //After calcs have been run, the carport is then set on our order.
        //Could set carport immediately, if that makes a difference.
        //createCarport is not implemented yet.
        Carport carport = carportService.createCarport(depth, width, height);

        //calcAllCarportCalcs is not implemented yet. Need to also make sure how the calcs are set in either carport or partline.
        carportService.calcAllCarportCalcs(carport);
        order.setCarport(carport);

        saveOrder(order);

        return order;
    }

    public void saveOrder(Order order){

    }

    //Creates a "bare-bones" order from an order id, with just depth, width, height, date, status, salePrice and suggestPrice.
    //Then calls our customerMapper to fetch the customer associated with said order id, and sets the returned customer as our customer in the order.
    //Then calls our carportMapper to fetch the order_lines/partLines associated with said order id, creating
    public Order getOrderById(int id) throws DatabaseException {
        Order order = orderMapper.getOrderById(id);

        CustomerMapper customerMapper = new CustomerMapper(connectionPool);
        Customer customer = customerMapper.getCutomerByOrderId(id);
        order.setCustomer(customer);

        CarportMapper carportMapper = new CarportMapper(connectionPool);
        Carport carport = carportMapper.getCarportByOrderId(id);
        order.setCarport(carport);

        return order;
    }


}
