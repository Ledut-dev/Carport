package app.entities;

import app.enums.OrderStatus;

import java.time.LocalDate;

public class Order {
	private int id;
	private LocalDate date;
	private OrderStatus status;
	private Carport carport;
	private double price;
	private double suggestedPrice;
	private Customer customer;

	public Order(int id, LocalDate date, OrderStatus status, double price, double suggestedPrice) {
		this.id = id;
		this.date = date;
		this.status = status;
		this.price = price;
		this.suggestedPrice = suggestedPrice;
	}

	//Secondary constructer that DOESN'T take an id, LocalDate, salePrice, or suggestedPrice. Used when creating an Order for the first time, setting the LocalDate to the current LocalDate.
	//The order gets an id the moment it's saved in our database, since it's dependent on how many other orders already exist.
	public Order(OrderStatus status) {
		this.date = LocalDate.now();
		this.status = status;
	}

	// === Methods ===
	public double getSuggestedWithVat() {
		return suggestedPrice * 1.25;
	}

	public double getPriceWithVat() {
		return price * 1.25;
	}

	public double getContributionRatio() {
		return (price - carport.getTotalCost()) / price * 100;
	}

	// === Getters/setters ===
	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public LocalDate getDate() {
		return this.date;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public String getStatus() {
		return String.valueOf(status);
	}

	public void setStatus(OrderStatus status){
		this.status = status;
	}

	public Carport getCarport() {
		return this.carport;
	}

	public void setCarport(Carport carport) {
		this.carport = carport;
	}

	public double getPrice() {
		return this.price;
	}

	public void setPrice(double price) {
		this.price = price;
	}

	public double getSuggestedPrice() {
		return suggestedPrice;
	}

	public void setSuggestedPrice(double suggestedPrice) {
		this.suggestedPrice = suggestedPrice;
	}

	public Customer getCustomer() {
		return this.customer;
	}

	public void setCustomer(Customer customer) {
		this.customer = customer;
	}


}
