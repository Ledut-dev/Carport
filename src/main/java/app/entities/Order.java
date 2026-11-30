package app.entities;

import java.time.LocalDate;

public class Order {
    private int id;
    private LocalDate date;
    private Status status;
    private Carport carport;
    private double salePrice;
    private double suggestedPrice;
    private Customer customer;

    public Order(){

    }



    public void setCustomer(Customer customer){
        this.customer = customer;
    }

    public void setCarport(Carport carport){
        this.carport = carport;
    }
}
