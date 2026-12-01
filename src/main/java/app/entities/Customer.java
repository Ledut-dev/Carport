package app.entities;

public class Customer {
    private int id;
    private String name;
    private String email;
    private String address;
    private String zipCode;
    private String phone;

    public Customer(int id, String name, String email, String address, String zipCode, String phone) { // Mapper constructor
        this.id = id;
        this.name = name;
        this.email = email;
        this.address = address;
        this.zipCode = zipCode;
        this.phone = phone;
    }
}