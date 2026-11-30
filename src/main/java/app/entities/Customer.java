package app.entities;

public class Customer {

    private String email;

    public Customer(String email) { //used for simple overview. SSort by Orderstatus
    this.email=email;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
