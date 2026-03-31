package ui;

import dao.UserDAO;
import java.awt.*;
import javax.swing.*;
import model.User;

public class LoginUI extends JFrame {

    JTextField usernameField;
    JPasswordField passwordField;

    public LoginUI() {

        setTitle("Login");
        setSize(350, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(4, 2, 10, 10));

        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        JButton loginBtn = new JButton("Login");
        JButton signupBtn = new JButton("Sign Up");

        panel.add(loginBtn);
        panel.add(signupBtn);

        add(panel);

        // 🔥 ENTER key works
        getRootPane().setDefaultButton(loginBtn);

        // LOGIN
        loginBtn.addActionListener(e -> {

            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            System.out.println("Login button clicked");

            int uid = UserDAO.loginAndGetUserId(username, password);

            System.out.println("UserID: " + uid);

            if (uid != -1) {

                dispose();

                final int userId = uid; // ✅ now final

                SwingUtilities.invokeLater(() -> {
                    try {
                        new DashboardUI(userId);
                    } catch (Exception ex) {
                        ex.printStackTrace(); // 🔥 THIS WILL SHOW ERROR
                    }
                });

            } else {
                JOptionPane.showMessageDialog(this, "Invalid Credentials!");
            }
        });

        // SIGNUP
        signupBtn.addActionListener(e -> {

            String u = JOptionPane.showInputDialog("Enter Username:");
            String p = JOptionPane.showInputDialog("Enter Password:");

            if (u != null && p != null) {
                boolean created = UserDAO.registerUser(new User(u, p));

                if (created) {
                    JOptionPane.showMessageDialog(this, "User Created!");
                } else {
                    JOptionPane.showMessageDialog(this, "User already exists!");
                }
            }
        });

        setVisible(true);
    }
}
