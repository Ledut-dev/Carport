package app.controllers;

import app.entities.Admin;
import app.entities.Carport;
import app.entities.Illustration;
import app.entities.Order;
import app.exceptions.AdminLoginException;
import app.DTO.OrderCustomerDimensionsDTO;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.services.AdminService;
import app.services.OrderService;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class AdminController {
    private ConnectionPool connectionPool;
    private OrderService orderService;
    private AdminService adminService;


    public AdminController(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        orderService = new OrderService(connectionPool);
        adminService = new AdminService(connectionPool);

    }


    public void setRoutes(JavalinConfig config) {
        config.routes.get("/login", ctx -> renderLogin(ctx));
        config.routes.post("/login", ctx -> login(ctx));

        config.routes.get("/change-user", ctx -> changeUser(ctx));
        config.routes.get("/homepage", ctx -> renderHomepage(ctx));

        config.routes.get("/all-inquiries", ctx -> renderInquiries(ctx));
        config.routes.get("/order-details/{id}", ctx -> renderOrderDetails(ctx));

        config.routes.post("/update-dimensions", ctx -> updateDimensions(ctx));
        config.routes.post("/update-price", ctx -> updatePrice(ctx));
    }

    private void renderHomepage(Context ctx) {
        ctx.render("admin-homepage");
    }

    private void updatePrice(Context ctx) {
        double inputPrice = Double.parseDouble(ctx.formParam("price-input"));
        Order inquiry = getCurrentInquiry(ctx);
        try {
            inquiry = orderService.updateInquiryPrice(inquiry, inputPrice);
        } catch (DatabaseException e) {
            ctx.attribute("errorMessage", e.getMessage());
        }
        ctx.redirect("order-details/" + inquiry.getId());
    }

    private void updateDimensions(Context ctx) {
        int inputDepth = Integer.parseInt(ctx.formParam("depth-input"));
        int inputWidth = Integer.parseInt(ctx.formParam("width-input"));
        int inputHeight = Integer.parseInt(ctx.formParam("height-input"));
        Order inquiry = getCurrentInquiry(ctx);
        try {
            inquiry = orderService.updateInquiryDimensions(inquiry, inputDepth, inputWidth, inputHeight);
        } catch (DatabaseException e) {
            ctx.attribute("errorMessage", e.getMessage());
        }

        ctx.redirect("order-details/" + inquiry.getId());
    }

    private void renderOrderDetails(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        try {
            ctx.sessionAttribute("inquiry", orderService.getOrderById(id));
            resolveIllustration(ctx, 500, 500);
            ctx.render("order-details");
        } catch (DatabaseException e) {
            ctx.result(e.getMessage());
        }
    }


    private void renderLogin(Context ctx) {
        ctx.render("/login");
    }

    private void renderInquiries(Context ctx) {
        List<OrderCustomerDimensionsDTO> inquiriesList=new ArrayList<>();
        try {
            inquiriesList = orderService.allInquiriesSummaries();//gets a list of OrderCustomerDTO objects from orders with status INQEURY
                                                                //if list is empty is handled in frontend
        } catch (DatabaseException e) {
            ctx.attribute ("errorMessage", e.getMessage());     //original databaseException message saved as attribute
        }

        ctx.attribute("ordersList", inquiriesList);

        ctx.render("inquiries");
    }

    public void login(Context ctx) {
        int id;
        try {
            id = Integer.parseInt(ctx.formParam("medarbejderid"));
        } catch (NumberFormatException e) {
            ctx.attribute("errorMessage", "Indtast gyldigt medarbejder-id");
            ctx.render("login");
            return;
        }

        String password = ctx.formParam("password");

        try{
            Admin admin = adminService.adminLogin(id, password);
            ctx.sessionAttribute("currentAdmin", admin);
            ctx.render("admin-homepage");
        } catch (DatabaseException | AdminLoginException d){
            ctx.attribute("errorMessage", d.getMessage());
            ctx.render("login");
        }
    }

    //both necessary? separation of concern? possible different features for each method in the future
    public void changeUser(Context ctx){
        ctx.sessionAttribute("currentAdmin", null);
        ctx.redirect("/login");
    }

    public void logout(Context ctx){
        ctx.sessionAttribute("currentAdmin", null);
        ctx.redirect("/login");
    }

    private Order getCurrentInquiry(Context ctx) {
        if (ctx.sessionAttribute("inquiry") == null) {
            ctx.redirect("/all-inquiries");
            return null;
        } else {
            return ctx.sessionAttribute("inquiry");
        }
    }

    private void resolveIllustration(Context ctx, int svgWidth, int svgHeight){

        Order order = ctx.sessionAttribute("inquiry");
        Carport carport = order.getCarport();

        Illustration illustration = new Illustration(carport, svgWidth, svgHeight);
        ctx.attribute("illustration", illustration);
    }

}
