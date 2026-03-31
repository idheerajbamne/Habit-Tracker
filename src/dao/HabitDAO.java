package dao;

import db.DBConnection;
import java.sql.*;
import java.util.*;
import model.Habit;

public class HabitDAO {

    public static boolean addHabit(Habit habit) {

        Connection con = null;
        PreparedStatement ps = null;

        try {
            con = DBConnection.getConnection();

            String query = "INSERT INTO habits (user_id, habit_name) VALUES (?, ?)";
            ps = con.prepareStatement(query);

            ps.setInt(1, habit.getUserId());
            ps.setString(2, habit.getHabitName());

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;

        } finally {
            try {
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static List<String> getHabits(int userId) {

        List<String> list = new ArrayList<>();

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT habit_name FROM habits WHERE user_id=?");

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(rs.getString("habit_name"));
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public static List<Integer> getHabitIds(int userId) {

        List<Integer> ids = new ArrayList<>();

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT habit_id FROM habits WHERE user_id=?");

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                ids.add(rs.getInt("habit_id"));
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ids;
    }
}