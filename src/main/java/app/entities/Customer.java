package app.entities;

public class Customer {

    private int id;
    private String name;
    private String email;
    private String address;
    private String zipCode;
    private String phone;

    public Customer(int id, String email) { //used for simple overview. SSort by Orderstatus
        this.id = id;
        this.email = email;
    }

    public Customer(int id, String name, String email, String address, String zipCode, String phone) { // Mapper constructor
        this.id = id;
        this.name = name;
        this.email = email;
        this.address = address;
        this.zipCode = zipCode;
        this.phone = phone;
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

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getZip() {
		return zip;
	}

	public void setZip(String zip) {
		this.zip = zip;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}
}
