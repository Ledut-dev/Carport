package app.entities;

import java.time.LocalDate;

public class Order {

    private int orderId;
    private LocalDate date;
    private double suggestedPrice;
    private int area;
    private Customer customer;


    public Order(int orderId, LocalDate date, double suggestedPrice, int area, Customer customer) {//used for simple overview. sort by Orderstatus
    this.orderId=orderId;
    this.date=date;
    this.suggestedPrice=suggestedPrice;
    this.area=area;
    this.customer=customer;
    }


    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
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

    public int getArea() {
        return area;
    }

    public void setArea(int area) {
        this.area = area;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
}
