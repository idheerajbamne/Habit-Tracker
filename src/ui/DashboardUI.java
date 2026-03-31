package ui;

import dao.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.*;

public class DashboardUI extends JFrame {

    DefaultListModel<String> model = new DefaultListModel<>();
    JList<String> list = new JList<>(model);

    List<Integer> habitIds;
    
    int userId;

    public DashboardUI(int userId) {
        this.userId=userId;
        System.out.println("Dashboard constructor called with userId: " + userId);
        
        setTitle("Gamified Habit Tracker");
        setSize(750, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Color bg = new Color(25, 25, 25);
        Color panelBg = new Color(40, 40, 40);

        setLayout(new BorderLayout());
        getContentPane().setBackground(bg);

        JLabel title = new JLabel("Habit Tracker Dashboard", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setBorder(new EmptyBorder(15, 10, 15, 10));
        add(title, BorderLayout.NORTH);

        // LEFT PANEL
        JPanel left = new JPanel(new BorderLayout());
        left.setBackground(panelBg);
        left.setBorder(new EmptyBorder(15, 15, 15, 15));

        list.setBackground(new Color(50, 50, 50));
        list.setForeground(Color.WHITE);
        list.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        list.setFixedCellHeight(35);

        // 🔥 APPLY CUSTOM RENDERER
        list.setCellRenderer(new HabitRenderer());

        left.add(new JScrollPane(list), BorderLayout.CENTER);
        add(left, BorderLayout.CENTER);

        // RIGHT PANEL
        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setBackground(panelBg);
        right.setBorder(new EmptyBorder(20, 20, 20, 20));

        JButton addBtn = createButton("Add Habit", new Color(0, 150, 255));
        JButton doneBtn = createButton("Mark Done", new Color(0, 200, 120));
        JButton historyBtn = createButton("View History", new Color(255, 140, 0));
        JButton logoutBtn = createButton("Logout", new Color(200, 50, 50));

        right.add(addBtn);
        right.add(Box.createVerticalStrut(15));
        right.add(doneBtn);
        right.add(Box.createVerticalStrut(15));
        right.add(historyBtn);
        right.add(Box.createVerticalStrut(20));
        right.add(logoutBtn);

        add(right, BorderLayout.EAST);

        loadHabits();

        // ADD HABIT
        addBtn.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Enter Habit:");

            if (name != null && !name.trim().isEmpty()) {
                HabitDAO.addHabit(new Habit(userId, name));
                loadHabits();
            }
        });

        // MARK DONE
        doneBtn.addActionListener(e -> {

            int index = list.getSelectedIndex();

            if (index == -1) {
                JOptionPane.showMessageDialog(this, "Select a habit!");
                return;
            }

            int habitId = habitIds.get(index);

            HabitLog log = new HabitLog(
                    habitId,
                    LocalDate.now().toString(),
                    1
            );

            boolean success = HabitLogDAO.markHabit(log);

            if (!success) {
                JOptionPane.showMessageDialog(this, "Already marked today!");
                return;
            }

            loadHabits();
        });

        // HISTORY
        historyBtn.addActionListener(e -> {

            int index = list.getSelectedIndex();

            if (index == -1) {
                JOptionPane.showMessageDialog(this, "Select a habit!");
                return;
            }

            int habitId = habitIds.get(index);

            try {
                var rs = HabitLogDAO.getHistory(habitId);

                StringBuilder sb = new StringBuilder();
                boolean hasData = false;

                while (rs.next()) {
                    hasData = true;

                    sb.append(rs.getString("date"))
                      .append(" : ")
                      .append(rs.getInt("status") == 1 ? "Done" : "Missed")
                      .append("\n");
                }

                if (!hasData) {
                    sb.append("No history available for this habit.");
                }

                JTextArea area = new JTextArea(sb.toString());
                area.setEditable(false);

                JOptionPane.showMessageDialog(this, new JScrollPane(area),
                        "Habit History", JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        logoutBtn.addActionListener(e -> {
            dispose(); // close dashboard
            SwingUtilities.invokeLater(() -> {
                new LoginUI(); // go back to login
            });
        });

        setVisible(true);
    }

    // 🔥 LOAD HABITS WITH STREAK + MAX
    void loadHabits() {

        model.clear();

        List<String> habits = HabitDAO.getHabits(userId);
        habitIds = HabitDAO.getHabitIds(userId);

        for (int i = 0; i < habits.size(); i++) {

            int habitId = habitIds.get(i);

            int current = HabitLogDAO.getStreak(habitId);
            int max = HabitLogDAO.getMaxStreak(habitId);

            // store raw data (no formatting)
            String display = habits.get(i) + "|" + current + "|" + max;

            model.addElement(display);
        }
    }

    // BUTTON STYLE
    JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setMaximumSize(new Dimension(220, 45));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setBorder(new EmptyBorder(10, 15, 10, 15));
        return btn;
    }

    class HabitRenderer extends JPanel implements ListCellRenderer<String> {

    JLabel name = new JLabel();
    JLabel streak = new JLabel();
    JLabel max = new JLabel();

    public HabitRenderer() {

        setLayout(new BorderLayout(10, 0));

        name.setForeground(Color.WHITE);
        name.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        streak.setForeground(new Color(255, 140, 0));
        streak.setFont(new Font("Segoe UI", Font.BOLD, 14));

        max.setForeground(new Color(255, 215, 0));
        max.setFont(new Font("Segoe UI", Font.BOLD, 14));

        add(name, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        right.setOpaque(false);

        right.add(streak);
        right.add(max);

        add(right, BorderLayout.EAST);
    }

    @Override
    public Component getListCellRendererComponent(
            JList<? extends String> list,
            String value,
            int index,
            boolean isSelected,
            boolean cellHasFocus) {

        setBackground(isSelected ? new Color(70, 70, 70) : new Color(50, 50, 50));
        setOpaque(true);

        String[] parts = value.split("\\|");

        name.setText(parts[0]);

        // ✅ SAFE SYMBOLS (NO EMOJI ISSUE)
        streak.setText("▲ " + parts[1]);   // current streak
        max.setText("★ " + parts[2]);      // max streak

        return this;
    }
    }
}