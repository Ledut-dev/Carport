package app.controllers;


import app.DTO.OrderCustomerDTO;
import app.entities.Order;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.services.OrderService;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;

import java.util.ArrayList;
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
        List<OrderCustomerDTO> inquiriesList=new ArrayList<>();
        try {
            inquiriesList = orderService.allInquiriesSummaries();//gets a list of OrderCustomerDTO objects from orders with status INQEURY
                                                                //if list is empty is handled in frontend
        } catch (DatabaseException e) {
            ctx.attribute ("errorMessage", e.getMessage());     //original databaseException message saved as attribute
        }

        ctx.attribute("inquiriesList", inquiriesList);

        ctx.render("inquiries");
    }


}
