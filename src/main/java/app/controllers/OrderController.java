package app.controllers;

import app.entities.Order;
import app.enums.OrderStatus;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.services.OrderService;
import app.util.EmailSenderHtml;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import jakarta.mail.MessagingException;

import java.util.Map;
import java.util.Objects;

public class OrderController {
    private ConnectionPool connectionPool;
    private OrderService orderService;

    public OrderController(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        this.orderService = new OrderService(connectionPool);
    }

    public void setRoutes(JavalinConfig config) {
        config.routes.get("/", ctx -> renderOrderForm(ctx));
        config.routes.get("/order-form", ctx -> renderOrderForm(ctx));
        config.routes.get("/order-success", ctx -> renderOrderSuccess(ctx));
        config.routes.get("/order/{id}/payment", ctx -> renderPayment(ctx));

        config.routes.post("/create-order", ctx -> createOrder(ctx));
        config.routes.post("/order/{id}/send-offer", ctx -> sendOffer(ctx));
        config.routes.post("/order/{id}/pay", ctx -> payOffer(ctx));

    }

    //Grabs user inputs in the form, then calls createOrder with the specified data.

    private void createOrder(Context ctx) {
        int height = Integer.parseInt(ctx.formParam("height"));
        int width = Integer.parseInt(ctx.formParam("width"));
        int depth = Integer.parseInt(ctx.formParam("depth"));
        boolean hasShed = Objects.equals(ctx.formParam("hasShed"), "true");
        String name = ctx.formParam("name");
        String address = ctx.formParam("address");
        String zip = ctx.formParam("zip");
        String email = ctx.formParam("email");
        String phone = ctx.formParam("phonenumber");

        //Reloading the page with an error message attribute in our ctx if the DB operation fails, otherwise redirecting to order-success.html.
        try {
            //createOrder is an empty method at the moment, and is just a call here. Need to actually create the createOrder() method.
            if (hasShed) {
                double shedWidthFactor = Double.parseDouble(ctx.formParam("shed-width"));
                int shedDepth = Integer.parseInt(ctx.formParam("shed-depth"));
                orderService.createOrder(height, width, depth, name, address, zip, email, phone, shedDepth, shedWidthFactor);
            } else {
                orderService.createOrder(height, width, depth, name, address, zip, email, phone);
            }
            ctx.redirect("/order-success");
        } catch (DatabaseException e) {
            ctx.attribute("error", e.getMessage());
            ctx.render("/order-form");
        }
    }

    private void renderOrderForm(Context ctx) {
        ctx.render("/order-form");
    }

    private void renderOrderSuccess(Context ctx) {
        ctx.render("/order-success");
    }

    private void updateOrderStatus(Context ctx, OrderStatus orderStatus) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        Order order = ctx.sessionAttribute("inquiry");
        if (order != null) {
            order.setStatus(orderStatus); // Sets the new status in the Order object in the context
        }
        try {
            orderService.updateOrderStatus(id, orderStatus); // Sets the new status in the database

        } catch (DatabaseException | NullPointerException e) {
            ctx.attribute("error", e.getMessage());
        }
    }

    private void sendOffer(Context ctx) {
        EmailSenderHtml sender = new EmailSenderHtml();

        Order order = ctx.sessionAttribute("inquiry");
        String to = order.getCustomer().getEmail();

        String subject = "Tilbud på skræddersyet carport";

        Map<String, Object> variables = Map.of(
                "inquiry", order
        );

        String html = sender.renderTemplate("offer-email", variables);

        try {
            updateOrderStatus(ctx, OrderStatus.OFFERED);
            sender.sendHtmlEmail(to, subject, html);
        } catch (MessagingException e) {
            ctx.result(e.getMessage());

        }
    }

    private void renderPayment(Context ctx){
        int orderId = Integer.parseInt(ctx.pathParam("id"));

        try {
            Order order = orderService.getOrderById(orderId);
            if (order != null){
                ctx.sessionAttribute("inquiry", order);
                ctx.render("payment");
            }
        } catch (DatabaseException e){
            ctx.result(e.getMessage());
        }
    }

    private void payOffer(Context ctx){
        Order order = ctx.sessionAttribute("inquiry");
        System.out.println(order);

        if (order != null) {
            EmailSenderHtml sender = new EmailSenderHtml();
            String to = order.getCustomer().getEmail();

            String subject = "Ordrebekræftesle på ordre - " + order.getId();

            Map<String, Object> variables = Map.of(
                    "inquiry", order
            );

            String html = sender.renderTemplate("order-confirmation-email", variables);

            try {
                updateOrderStatus(ctx, OrderStatus.PAID);
                sender.sendHtmlEmail(to, subject, html);
            } catch (MessagingException e) {
                ctx.result(e.getMessage());

            }
        }
        else{
            System.out.println("wtf? You said you were an actual order and not null");
        }
    }
}