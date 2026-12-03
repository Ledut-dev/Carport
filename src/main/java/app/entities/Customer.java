package app.entities;

public class Customer {
	private int id;
	private String name;
	private String email;
	private String address;
	private String zip;
	private String phone;

	public Customer(int id, String name, String email, String address, String zip, String phone) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.address = address;
		this.zip = zip;
		this.phone = phone;
	}

	public Customer(int id, String email) { //used for simple overview. SSort by Orderstatus
		this.id = id;
		this.email = email;
	}

	public int getId() {
		return this.id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

}
