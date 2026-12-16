package app.DTO;

import java.time.LocalDate;

public class OrderCustomerDimensionsDTO {
    private final int orderId;
    private final LocalDate orderDate;
    private final double suggestedPrice;
    private final double price;
    private final int width;
    private final int depth;
    private final boolean hasShed;

	private final int customerId;
	private final String email;

	public OrderCustomerDimensionsDTO(int orderId, LocalDate orderDate, double suggestedPrice, double price, int width, int depth, int customerId, String email, boolean hasShed) {
		this.orderId = orderId;
		this.orderDate = orderDate;
		this.suggestedPrice = suggestedPrice;
		this.width = width;
		this.depth = depth;
		this.customerId = customerId;
		this.email = email;
        this.price = price;
        this.hasShed = hasShed;
	}

	// === Methods ===
	public double getArea() {
		return (width * depth) * 0.0001;
	}

    public double getPriceWithVat(){
        return this.price * 1.25;
    }

    public double getSuggestedPriceWithVat(){
        return this.suggestedPrice * 1.25;
    }


	// === Getters/setters ===

	public int getOrderId() {
		return orderId;
	}

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public double getSuggestedPrice() {
        return suggestedPrice;
    }

    public double getPrice() {
        return price;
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

    public boolean hasShed() {
        return hasShed;
    }
}

