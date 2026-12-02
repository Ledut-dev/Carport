package app.controllers;

import app.entities.Admin;
import app.exceptions.AdminLoginException;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.services.AdminService;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import org.jetbrains.annotations.NotNull;

public class AdminController {
    ConnectionPool connectionPool;
    AdminService adminService;


    public AdminController(ConnectionPool connectionPool){
        this.connectionPool=connectionPool;
        this.adminService=new AdminService(connectionPool);

    }

    public void setRoutes(JavalinConfig config){
        config.routes.get("/login", ctx -> renderLogin(ctx));
        config.routes.post("/login", ctx -> login(ctx));

        config.routes.get("/change-user", ctx -> changeUser(ctx));
    }

    private void renderLogin(Context ctx) {
        ctx.render("/login");
    }


    public void login (Context ctx){

        int id = Integer.parseInt(ctx.formParam("medarbejderid"));
        String password = ctx.formParam("password");

        try{
            Admin admin = adminService.adminLogin(id, password);
            ctx.sessionAttribute("currentAdmin", admin);
        } catch (DatabaseException | AdminLoginException d){
            ctx.attribute("errorMessage", d.getMessage());
            ctx.redirect("/login");
        }
        ctx.render("admin-homepage");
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


}
