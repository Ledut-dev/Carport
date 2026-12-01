package app.services;

import app.entities.Carport;
import app.entities.Customer;
import app.entities.Order;
import app.entities.OrderWithDimensionsDTO;
import app.exceptions.DatabaseException;
import app.persistence.CarportMapper;
import app.persistence.ConnectionPool;
import app.persistence.CustomerMapper;
import app.persistence.OrderMapper;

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
        //Could "just" create the carport here, if we don't feel the need for it to be a separate method in carportService.
        //carportService.createCarport could also include calling it's own calcAllCarportCalcs() (name pending™), so that it isn't called from here.
        //createCarport is not implemented yet.
        Carport carport = carportService.createCarport(depth, width, height);

        //calcAllCarportCalcs (name pending™) is not implemented yet. Need to also make sure how the calcs are set in either carport or partline.
        carportService.calcAllCarportCalcs(carport);
        //After calcs have been run, the carport is then set on our order.
        //Could set carport immediately, if that makes a difference.
        order.setCarport(carport);

        saveOrder(order);

        return order;
    }

    public void saveOrder(Order order){

    }


    public Order getOrderById(int id) throws DatabaseException {
        OrderWithDimensionsDTO orderWithDimensions = orderMapper.getOrderById(id);
        //Creates a "bare-bones" order from an order id, with just depth, width, height, date, status, salePrice and suggestPrice.
        Order order = orderWithDimensions.getOrder();

        //Then calls our customerMapper to fetch the customer associated with said order id, and sets the returned customer as our customer in the order.
        CustomerMapper customerMapper = new CustomerMapper(connectionPool);
        //This could be changed to calling customerService, which then calls the customerMappers getCustomerByOrderId()
        //getCustomerByOrderId() is not yet implemented, seems fitting to do for US-7
        Customer customer = customerMapper.getCustomerByOrderId();
        order.setCustomer(customer);

        //Then calls our carportMapper to fetch the order_lines/partLines associated with said order id, creating
        CarportMapper carportMapper = new CarportMapper(connectionPool);
        //This could be changed to calling carportService, which then calls the carportMappers getPartLinesByOrderId()
        Carport carport = new Carport(orderWithDimensions.getDepth(), orderWithDimensions.getWidth(), orderWithDimensions.getHeight());
        carport.setPartsList(carportMapper.getPartLinesByOrderId(id));
        order.setCarport(carport);

        return order;
    }




}
