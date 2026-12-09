package app.DTO;

import java.time.LocalDate;

public class OrderCustomerDimensionsDTO {
    private final int orderId;
    private final LocalDate orderDate;
    private final double suggestedPrice;
    private final int width;
    private final int depth;

    private int customerId;
    private String email;

    public OrderCustomerDimensionsDTO(int orderId, LocalDate orderDate, double suggestedPrice, int width, int depth, int customerId, String email){
        this.orderId=orderId;
        this.orderDate=orderDate;
        this.suggestedPrice=suggestedPrice;
        this.width=width;
        this.depth=depth;
        this.customerId=customerId;
        this.email=email;
    }


    public int getOrderId() {
        return orderId;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public double getSuggestedPrice() {
        return suggestedPrice;
    }

    public int getWidth() {
        return width;
    }

    public int getDepth() {
        return depth;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getEmail() {
        return email;
    }

}

