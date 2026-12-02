package app.controllers;


import app.entities.Order;
import app.persistence.ConnectionPool;
import app.services.OrderService;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import java.util.List;

public class AdminController {

    private ConnectionPool connectionPool;
    private OrderService orderService;


    public AdminController(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        orderService = new OrderService(connectionPool);
    }


    public void setRoutes(JavalinConfig config) {

        config.routes.get("all-inquiries", ctx -> renderInquiries(ctx) );
    }




    private void renderInquiries(Context ctx) {

        List<Order> inquiriesList = orderService.allInquiriesSummaries(); //gets a list of order objects from orders with status INQEURY

        ctx.attribute("inquiriesList", inquiriesList);

        ctx.render("inquiries");
    }


}
