package db;

import java.sql.Connection;
import java.sql.Statement;

public class DatabaseSetup {

    public static void createTables() {
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();

            // USERS TABLE
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS users (" +
                "user_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "username TEXT UNIQUE," +
                "password TEXT," +
                "total_xp INTEGER DEFAULT 0," +
                "level INTEGER DEFAULT 1" +
                ");"
            );

            // HABITS TABLE
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS habits (" +
                "habit_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER," +
                "habit_name TEXT," +
                "FOREIGN KEY(user_id) REFERENCES users(user_id)" +
                ");"
            );

            // HABIT LOG TABLE
            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS habit_log (" +
                "log_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "habit_id INTEGER," +
                "date TEXT," +
                "status INTEGER," +
                "FOREIGN KEY(habit_id) REFERENCES habits(habit_id)" +
                ");"
            );

            System.out.println("Tables created successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}