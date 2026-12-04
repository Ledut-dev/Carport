package app.entities;

public class Customer {

    private int id;
    private String name;
    private String email;
    private String address;
    private String zipCode;
    private String phone;

    public Customer(int id, String email) { //used for simple overview. SSort by Orderstatus
        this.id = id;
        this.email = email;
    }

    public Customer(int id, String name, String email, String address, String zipCode, String phone) { // Mapper constructor
        this.id = id;
        this.name = name;
        this.email = email;
        this.address = address;
        this.zipCode = zipCode;
        this.phone = phone;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}
