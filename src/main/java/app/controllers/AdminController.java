package app.controllers;

import app.entities.Customer;
import app.entities.Order;
import app.entities.Orderstatus;
import app.persistence.ConnectionPool;
import app.services.AdminService;
import app.services.OrderService;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AdminController {

    private ConnectionPool connectionPool;
    private AdminService adminService;
    private OrderService orderService;


    public AdminController(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        adminService = new AdminService(connectionPool);
        orderService = new OrderService(connectionPool);
    }


    public void setRoutes(JavalinConfig config) {
        config.routes.get("/", ctx -> renderAllInqueries(ctx));

        config.routes.get("allInquiries", ctx -> renderInquiries(ctx) );
    }

    private void renderAllInqueries(Context ctx) {
        ctx.render("/seeAllInqueries");
    }

    private void renderInquiries(Context ctx) {

        ArrayList<Order> inquiriesList = new ArrayList<>();

        List<Order> list = orderService.allInquiriesSummaries(); //how it should be picked up from orderservice

        //DUMMY DATA ---------------
       Customer customer1 = new Customer("olga@mail.dk");
       Order order1 = new Order(10, LocalDate.of(2026, 11, 30), 500.00, 10, customer1);

        Customer customer2 = new Customer("alex@mail.dk");
        Order order2 = new Order(9, LocalDate.of(2026, 11, 29), 600.00, 10, customer2);

        Customer customer3 = new Customer("magnus@mail.dk");
        Order order3 = new Order(8, LocalDate.of(2026, 11, 28), 1000.00, 10, customer3);

        Customer customer4 = new Customer("ledut@mail.dk");
        Order order4 = new Order(7, LocalDate.of(2026, 11, 27), 200.00, 10, customer4);

        inquiriesList.add(order1);
        inquiriesList.add(order2);
        inquiriesList.add(order3);
        inquiriesList.add(order4);

        //DUMMY DATA ---------------

        ctx.attribute("inquiriesList", inquiriesList);

        ctx.render("inquiries");
    }


}
