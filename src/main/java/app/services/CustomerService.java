package app.services;

import app.entities.Customer;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.persistence.CustomerMapper;

public class CustomerService {

    private ConnectionPool connectionPool;
    private CustomerMapper customerMapper;

    public CustomerService(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        this.customerMapper = new CustomerMapper(connectionPool);
    }

    public Customer createCustomer(String name, String email, String address, String zip, String phone) throws DatabaseException {

        Customer customer = customerMapper.getCustomerByEmail(email);
        if (customer == null){
            customer = customerMapper.saveCustomer(name, email, address, zip, phone);
        }

        return customer;
    }
}
