package app.controllers;

import app.entities.Admin;
import app.exceptions.AdminLoginException;
import app.exceptions.DatabaseException;

public class AdminController {


    //config.routes.get("/login", ctx -> login(ctx));   move to adminController
    //config.routes.get("/login", ctx -> change-user(ctx));   move to adminController

    public void login (Context ctx){ //move to adminController

        String id = ctx.formParam("medarbejderid");
        String password = ctx.formParam("password");

        try{
            Admin admin = adminService.adminLogin(id, password);
            ctx.sessionAttribute("currentAdmin", admin);
        } catch (DatabaseException | AdminLoginException d){
            ctx.attribute("errorMessage", d.getMessage());
            ctx.render(login);
        }
        ctx.render(admin-homepage);
    }

    //both necessary? separation of concern?
    public void changeUser(){
        ctx.sessionAttribute("currentAdmin", null);
        ctx.redirect("/login");
    }

    public void logout(){
        ctx.sessionAttribute("currentAdmin", null);
        ctx.redirect("/login");
    }


}
