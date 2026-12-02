package app.entities;

import java.time.LocalDate;

public class Order {

    private int id;
    private LocalDate date;
    private double suggestedPrice;
    private int width;
    private int depth;
    private Customer customer;


    public double getArea(){
        return (double) (this.width * this.depth) /10000;} //returns as sqm

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public double getSuggestedPrice() {
        return suggestedPrice;
    }

    public void setSuggestedPrice(double suggestedPrice) {
        this.suggestedPrice = suggestedPrice;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public int getWidth() {return width;}

    public void setWidth(int width) {this.width = width;}

    public int getDepth() {return depth;}

    public void setDepth(int depth) {this.depth = depth;}


}
