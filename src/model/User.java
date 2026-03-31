package model;

public class User {
    private int userId;
    private String username;
    private String password;
    private int totalXp;
    private int level;

    // Constructor
    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Getters
    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
