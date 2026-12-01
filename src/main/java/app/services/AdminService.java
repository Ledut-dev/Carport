package app.services;

import app.entities.Admin;
import app.exceptions.AdminLoginException;
import app.exceptions.DatabaseException;
import app.persistence.AdminMapper;
import app.persistence.ConnectionPool;

public class AdminService {

        private ConnectionPool connectionPool;
        private AdminMapper adminMapper;

        public AdminService(ConnectionPool connectionPool) {
            this.connectionPool = connectionPool;
            this.adminMapper = new AdminMapper(connectionPool);
        }



        public Admin adminLogin(int id, String password) throws AdminLoginException{
            Admin admin;
            try {
                return admin = adminMapper.getAdminByIdAndPassword(id, password);
            } catch (DatabaseException d) {
                throw new AdminLoginException("fejl ved login");
            }
        }


        public void login (Context ctx){

            ctx.formParam...

            try{
            Admin admin = adminService.adminLogin(id, password);
            ctx.sessionAttribute("currentAdmin", admin);
            } catch (AdminLoginException a){
                ctx.attribute("errorMessage", a.getMessage());
                ctx.render(login);
            }

            ctx.render(admin-Homepage);


        }


}
