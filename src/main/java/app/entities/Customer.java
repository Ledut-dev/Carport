package app.entities;

public class Customer {

    private int id;
    private String email;

    public Customer(int id, String email) { //used for simple overview. SSort by Orderstatus
        this.id=id;
        this.email=email;
    }


    public String getEmail() {return email;}

    public void setEmail(String email) {
        this.email = email;
    }

    public int getId() {return id;}

    public void setId(int id) {this.id = id;}
}
