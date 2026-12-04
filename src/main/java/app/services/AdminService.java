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

        public Admin adminLogin(int id, String password) throws DatabaseException, AdminLoginException{
            Admin admin = adminMapper.getAdminByIdAndPassword(id, password);
            if (admin==null){
                throw new AdminLoginException("forkert medarbejder ID eller password");
            } return admin;
        }






}
