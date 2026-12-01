package app.entities;

public class Customer {
    private int id;
    private String name;
    private String email;
    private String address;
    private String zip;
    private String phone;

    public Customer(int id, String name, String email, String address, String zip, String phone) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.address = address;
        this.zip = zip;
        this.phone = phone;
    }

    public int getId(){
        return this.id;
    }
}
