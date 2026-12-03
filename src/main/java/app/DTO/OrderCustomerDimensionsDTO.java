package app.DTO;

import java.time.LocalDate;

public class OrderCustomerDimensionsDTO {
	private int orderId;
	private LocalDate orderDate;
	private double suggestedPrice;
	private double salesPrice;
	private int width;
	private int depth;

	private int customerId;
	private String email;

	public OrderCustomerDimensionsDTO(int orderId, LocalDate orderDate, double suggestedPrice, int width, int depth, int customerId, String email) {
		this.orderId = orderId;
		this.orderDate = orderDate;
		this.suggestedPrice = suggestedPrice;
		this.width = width;
		this.depth = depth;
		this.customerId = customerId;
		this.email = email;
	}

	// === Methods ===
	public int getArea() {
		return width * depth;
	}

	// === Getters/setters ===

	public int getOrderId() {
		return orderId;
	}

	public void setOrderId(int orderId) {
		this.orderId = orderId;
	}

	public LocalDate getOrderDate() {
		return orderDate;
	}

	public void setOrderDate(LocalDate orderDate) {
		this.orderDate = orderDate;
	}

	public double getSuggestedPrice() {
		return suggestedPrice;
	}

	public void setSuggestedPrice(double suggestedPrice) {
		this.suggestedPrice = suggestedPrice;
	}

	public double getSalesPrice() {
		return salesPrice;
	}

	public void setSalesPrice(double salesPrice) {
		this.salesPrice = salesPrice;
	}

	public int getWidth() {
		return width;
	}

	public void setWidth(int width) {
		this.width = width;
	}

	public int getDepth() {
		return depth;
	}

	public void setDepth(int depth) {
		this.depth = depth;
	}

	public int getCustomerId() {
		return customerId;
	}

	public void setCustomerId(int customerId) {
		this.customerId = customerId;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}
}

