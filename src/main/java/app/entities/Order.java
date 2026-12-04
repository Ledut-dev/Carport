package app.entities;

import java.time.LocalDate;

public class Order {
    private int id;
    private LocalDate date;
    private double suggestedPrice;
    private Customer customer;

    public Order() {}


    public int getId() {return id;}

    public void setId(int id) {this.id = id;}

    public LocalDate getDate() {return date;}

    public void setDate(LocalDate date) {this.date = date;}

    public double getSuggestedPrice() {return suggestedPrice;}

    public void setSuggestedPrice(double suggestedPrice) {this.suggestedPrice = suggestedPrice;}

    public Customer getCustomer() {return customer;}

    public void setCustomer(Customer customer) {this.customer = customer;}



}
