package app.persistence;

import app.entities.Admin;
import app.exceptions.DatabaseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminMapper {
        ConnectionPool connectionPool;
        private static final Logger logger =
                LoggerFactory.getLogger(app.persistence.AdminMapper.class);

        public AdminMapper(ConnectionPool connectionPool) {
            this.connectionPool = connectionPool;
        }


        public Admin getAdminByIdAndPassword(int id, String password)throws DatabaseException{

            Admin admin=null;

            String query="""
                    SELECT *
                    FROM admins
                    WHERE id = ? AND passsword = ?
                    """;

            try (Connection connection = connectionPool.getConnection();
                 PreparedStatement stm = connection.prepareStatement(query)) {

                stm.setInt(1, id);
                stm.setString(2, password);

                try(ResultSet rs = stm.executeQuery();) {

                    if (rs.next()) {
                        int adminId = rs.getInt("id");
                        String name = rs.getString("name");
                        String email = rs.getString("email");

                        admin = new Admin(adminId, name, email); //OBS we have noted phonenumber in classdiagram, but not in ERD?
                        }
                    }
            } catch (SQLException e) {
                    logger.error(e.getMessage());
                    throw new DatabaseException("Søgning efter admin fejlede");
              }
            return admin;
        }






    }
