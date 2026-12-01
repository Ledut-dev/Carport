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

    public Order(int id, LocalDate date, Status status, double salePrice, double suggestedPrice) {
        this.id = id;
        this.date = date;
        this.status = status;
        this.salePrice = salePrice;
        this.suggestedPrice = suggestedPrice;
    }

    public void setCustomer(Customer customer){
        this.customer = customer;
    }

    public void setCarport(Carport carport){
        this.carport = carport;
    }

    public Customer set

}
