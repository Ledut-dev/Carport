package app.services;

import app.DTO.OrderWithDimensionsDTO;
import app.entities.*;
import app.DTO.OrderCustomerDimensionsDTO;
import app.enums.OrderStatus;
import app.exceptions.DatabaseException;
import app.persistence.CarportMapper;
import app.persistence.ConnectionPool;
import app.persistence.CustomerMapper;
import app.persistence.OrderMapper;
import app.util.EmailSenderHtml;
import jakarta.mail.MessagingException;

import java.util.List;
import java.util.Map;

public class OrderService {
	private ConnectionPool connectionPool;
	private OrderMapper orderMapper;

    public OrderService (ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        this.orderMapper = new OrderMapper(connectionPool);
    }

	public Order createOrder(int height, int width, int depth, String name, String address, String zip, String email, String phone) throws DatabaseException {
		CustomerService customerService = new CustomerService(connectionPool);
		CarportService carportService = new CarportService(connectionPool);

		Order order = new Order(OrderStatus.INQUIRY);

		//Possible we should call a userService.getCustomerByEmail first, to check if customer already exists.
		//Also possible to do the moment we try and save a customer - in that case not touching the customers table if the user/email already exists, but instead mapping the customer from the DB.
		Customer customer = customerService.createCustomer(name, email, address, zip, phone);

		//Set the customer on our order.
		order.setCustomer(customer);

		Carport carport = carportService.createCarport(depth, width, height);

		//After carport has been created, and calcs have been run during creation, the carport is then set on our order.
		order.setCarport(carport);

		order.setSuggestedPrice(order.getCarport().getTotalCost() / (1 - 0.35));
		order.setPrice(order.getSuggestedPrice());

		//Full order is then saved to our DB via saveOrder.
		//orderId is then set in the same call. orderMapper.saveOrder returns the id assigned to the created order by our DB serial.
		//Could have this call a separate method in OrderService called saveOrder instead of directly calling the mapper.
		order.setId(orderMapper.saveOrder(order));

		return order;
	}

	public Order createOrder(int height, int width, int depth, String name, String address, String zip, String email, String phone, int shedDepth, double shedWidthFactor) throws DatabaseException {
		CustomerService customerService = new CustomerService(connectionPool);
		CarportService carportService = new CarportService(connectionPool);

		Order order = new Order(OrderStatus.INQUIRY);

		//Possible we should call a userService.getCustomerByEmail first, to check if customer already exists.
		//Also possible to do the moment we try and save a customer - in that case not touching the customers table if the user/email already exists, but instead mapping the customer from the DB.
		Customer customer = customerService.createCustomer(name, email, address, zip, phone);

		//Set the customer on our order.
		order.setCustomer(customer);

		Carport carport = carportService.createCarport(depth, width, height, shedDepth, shedWidthFactor);

		//After carport has been created, and calcs have been run during creation, the carport is then set on our order.
		order.setCarport(carport);

		order.setSuggestedPrice(order.getCarport().getTotalCost() / (1 - 0.35));
		order.setPrice(order.getSuggestedPrice());

		//Full order is then saved to our DB via saveOrder.
		//orderId is then set in the same call. orderMapper.saveOrder returns the id assigned to the created order by our DB serial.
		//Could have this call a separate method in OrderService called saveOrder instead of directly calling the mapper.
		order.setId(orderMapper.saveOrder(order));

		return order;
	}

	public List<OrderCustomerDimensionsDTO> allInquiriesSummaries() throws DatabaseException {
		return orderMapper.getOrderSummariesByStatus(OrderStatus.INQUIRY);
	}

    public void updateOrderStatus(int id, OrderStatus orderStatus) throws DatabaseException {
        orderMapper.updateOrderStatus(id, orderStatus);
    }

	public Order getOrderById(int id) throws DatabaseException {
		OrderWithDimensionsDTO orderWithDimensions = orderMapper.getOrderById(id);
		//Creates a "bare-bones" order from an order id, with just depth, width, height, date, status, salePrice and suggestPrice.
		Order order = orderWithDimensions.getOrder();

		//Then calls our customerMapper to fetch the customer associated with said order id, and sets the returned customer as our customer in the order.
		CustomerMapper customerMapper = new CustomerMapper(connectionPool);
		//This could be changed to calling customerService, which then calls the customerMappers getCustomerByOrderId()
		//getCustomerByOrderId() is not fully implemented yet. need to either have a getCustomerByOrderId, or maybe a DTO that returns the customer_id, when creating our order.

		Customer customer = customerMapper.getCustomerByOrderId(id);
		order.setCustomer(customer);

		//Then calls our carportMapper to fetch the order_lines/partLines associated with said order id, creating
		CarportMapper carportMapper = new CarportMapper(connectionPool);
		CarportBuilder cb = new CarportBuilder();
		//This could be changed to calling carportService, which then calls the carportMappers getPartLinesByOrderId()
		Carport carport = cb.buildCarport(orderWithDimensions.getDepth(), orderWithDimensions.getWidth(), orderWithDimensions.getHeight());
		if (orderWithDimensions.getShedDepth() > 0) { // OrderMapper sets shedDepth to 0, if there is no shed.
			ShedBuilder shedBuilder = new ShedBuilder();
			carport.setShed(shedBuilder.buildShed(carport, orderWithDimensions.getShedDepth(), orderWithDimensions.getShedWidthFactor()));
		}
		carport.setPartsList(carportMapper.getPartLinesByOrderId(id));
		order.setCarport(carport);

		return order;
	}

	public Order updateInquiryDimensions(Order inquiry, int inputDepth, int inputWidth, int inputHeight) throws DatabaseException {
		// Create a new carport with new dimensions and replaces the old one in the order.
		CarportService carportService = new CarportService(connectionPool);
		Carport carport = carportService.createCarport(inputDepth, inputWidth, inputHeight);
		inquiry.setCarport(carport);
		double newSuggestedPrice = inquiry.getCarport().getTotalCost() / (1 - 0.35);
		inquiry.setSuggestedPrice(newSuggestedPrice);
		orderMapper.updateOrderSuggestedPrice(inquiry.getId(), newSuggestedPrice);
		orderMapper.updateOrderDimensions(inquiry.getId(), inputDepth, inputWidth, inputHeight);
		orderMapper.updateOrderlines(inquiry);
		return inquiry;
	}

	public Order updateInquiryPrice(Order inquiry, double inputPrice) throws DatabaseException {
		// Since input price includes VAT, we set the price to 80 % of that. Rounded to keep 2 decimals. 100.0 to keep IntelliJ happy regarding integer division in floating point
		double priceWithoutVat = Math.round(inputPrice * 0.8 * 100.0) / 100.0;
		inquiry.setPrice(priceWithoutVat);
		orderMapper.updateOrderPrice(inquiry.getId(), priceWithoutVat);
		return inquiry;
	}

	public void sendMail(String recipientEmail, String subject, Map<String, Object> variables, String emailHtmlTemplate) throws MessagingException{
		EmailSenderHtml sender = new EmailSenderHtml();

		String html = sender.renderTemplate(emailHtmlTemplate, variables);

		sender.sendHtmlEmail(recipientEmail, subject, html);
	}

}
