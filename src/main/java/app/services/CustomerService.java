package app.services;

import app.persistence.ConnectionPool;
import app.persistence.CustomerMapper;

public class CustomerService {

    private ConnectionPool connectionPool;
    private CustomerMapper customerMapper;

    public CustomerService(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        this.customerMapper = new CustomerMapper(connectionPool);
    }
}
