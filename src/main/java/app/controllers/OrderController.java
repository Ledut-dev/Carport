package app.controllers;

import app.entities.Carport;
import app.entities.Illustration;
import app.entities.Order;
import app.enums.OrderStatus;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.services.CarportService;
import app.services.OrderService;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;

import java.util.Objects;

public class OrderController {
    private ConnectionPool connectionPool;
    private OrderService orderService;
    private CarportService carportService;

    public OrderController(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        this.orderService = new OrderService(connectionPool);
        this.carportService= new CarportService(connectionPool);
    }

    public void setRoutes(JavalinConfig config) {
        config.routes.get("/", ctx -> renderOrderForm(ctx));
        config.routes.get("/order-form", ctx -> renderOrderForm(ctx));
        config.routes.get("/order-success", ctx -> renderOrderSuccess(ctx));

        config.routes.post("/create-order", ctx -> createOrder(ctx));
        config.routes.post("/order/{id}/status", ctx -> updateOrderStatus(ctx));

        config.routes.get("/illustration", ctx -> renderIllustration(ctx)); //for viewing purposes only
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

    private void updateOrderStatus(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        OrderStatus orderStatus = OrderStatus.valueOf(ctx.formParam("status"));
        Order order = ctx.attribute("order");
        if (order != null) {
            order.setStatus(orderStatus); // Sets the new status in the Order object in the context
        }
        try {
            orderService.updateOrderStatus(id, orderStatus); // Sets the new status in the database

        } catch (DatabaseException | NullPointerException e) {
            ctx.attribute("error", e.getMessage());
        }
    }

    private void renderIllustration(Context ctx) throws DatabaseException { //renders illustartion.html as a test, which shows both the

        Carport carport = carportService.createCarport(1000, 800, 200, 200, 1); //dummy data
        ctx.sessionAttribute("carport", carport);
        resolveIllustration(ctx, 1000, 500);
        ctx.render("illustration"); //whatever html where you want to use the fragment
    }

    private void resolveIllustration(Context ctx, int svgWidth, int svgHeight){

        Carport carport = ctx.sessionAttribute("carport");
        Illustration illustration =new Illustration(carport, svgWidth, svgHeight);
        ctx.attribute("illustration", illustration);
    }

}