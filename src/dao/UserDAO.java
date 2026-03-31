package dao;

import db.DBConnection;
import java.sql.*;
import model.User;

public class UserDAO {

    // 🔐 Register
    public static boolean registerUser(User user) {
        try {
            Connection con = DBConnection.getConnection();

            String query = "INSERT INTO users (username, password) VALUES (?, ?)";
            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());

            ps.executeUpdate();

            ps.close();
            con.close();

            return true;

        } catch (Exception e) {
            return false;
        }
    }

    // 🔐 Login + return userId
    public static int loginAndGetUserId(String username, String password) {

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = DBConnection.getConnection();

            String query = "SELECT user_id FROM users WHERE username=? AND password=?";
            ps = con.prepareStatement(query);

            ps.setString(1, username);
            ps.setString(2, password);

            rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("user_id");
            }

        } catch (Exception e) {
            e.printStackTrace(); // 🔥 MUST PRINT ERROR
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
                if (con != null) {
                    con.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return -1;
    }
}
