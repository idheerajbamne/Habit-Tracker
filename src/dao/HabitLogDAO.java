package dao;

import db.DBConnection;
import java.sql.*;
import model.HabitLog;

public class HabitLogDAO {

    public static boolean markHabit(HabitLog log) {

        Connection con = null;
        PreparedStatement ps = null;
        PreparedStatement checkPs = null;
        ResultSet rs = null;

        try {
            con = DBConnection.getConnection();

            String check = "SELECT * FROM habit_log WHERE habit_id=? AND date=?";
            checkPs = con.prepareStatement(check);
            checkPs.setInt(1, log.getHabitId());
            checkPs.setString(2, log.getDate());

            rs = checkPs.executeQuery();
            if (rs.next()) return false;

            String insert = "INSERT INTO habit_log (habit_id, date, status) VALUES (?, ?, ?)";
            ps = con.prepareStatement(insert);

            ps.setInt(1, log.getHabitId());
            ps.setString(2, log.getDate());
            ps.setInt(3, log.getStatus());

            ps.executeUpdate();

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;

        } finally {
            try {
                if (rs != null) rs.close();
                if (checkPs != null) checkPs.close();
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static ResultSet getHistory(int habitId) {

        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM habit_log WHERE habit_id=? ORDER BY date DESC"
            );

            ps.setInt(1, habitId);

            return ps.executeQuery();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static int getStreak(int habitId) {

    int streak = 0;

    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;

    try {
        con = DBConnection.getConnection();

        String query = "SELECT date FROM habit_log WHERE habit_id=? AND status=1 ORDER BY date DESC";
        ps = con.prepareStatement(query);
        ps.setInt(1, habitId);

        rs = ps.executeQuery();

        java.time.LocalDate today = java.time.LocalDate.now();

        while (rs.next()) {
            java.time.LocalDate dbDate = java.time.LocalDate.parse(rs.getString("date"));

            if (dbDate.equals(today.minusDays(streak))) {
                streak++;
            } else {
                break;
            }
        }

    } catch (Exception e) {
        e.printStackTrace();

    } finally {
        try {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            if (con != null) con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    return streak;
    }

    public static int getMaxStreak(int habitId) {

    int maxStreak = 0;
    int current = 0;

    try {
        Connection con = DBConnection.getConnection();

        String query = "SELECT date FROM habit_log WHERE habit_id=? AND status=1 ORDER BY date";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, habitId);

        ResultSet rs = ps.executeQuery();

        java.time.LocalDate prev = null;

        while (rs.next()) {
            java.time.LocalDate curr = java.time.LocalDate.parse(rs.getString("date"));

            if (prev != null && curr.equals(prev.plusDays(1))) {
                current++;
            } else {
                current = 1;
            }

            maxStreak = Math.max(maxStreak, current);
            prev = curr;
        }

        rs.close();
        ps.close();
        con.close();

    } catch (Exception e) {
        e.printStackTrace();
    }

    return maxStreak;
    }
}