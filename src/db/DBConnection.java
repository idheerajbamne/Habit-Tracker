package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DBConnection {

    public static Connection getConnection() {
        try {
            System.out.println("DB Connected");
            Class.forName("org.sqlite.JDBC");

            Connection con = DriverManager.getConnection("jdbc:sqlite:habit_tracker.db");

            // 🔥 CREATE TABLES IF NOT EXIST

            Statement stmt = con.createStatement();

            // USERS TABLE
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS users (" +
                "user_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE, " +
                "password TEXT)"
            );

            // HABITS TABLE
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS habits (" +
                "habit_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, " +
                "habit_name TEXT)"
            );

            // HABIT LOG TABLE
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS habit_log (" +
                "log_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "habit_id INTEGER, " +
                "date TEXT, " +
                "status INTEGER)"
            );

            stmt.close();

            return con;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}