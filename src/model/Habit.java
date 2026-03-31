package model;

public class Habit {
    private int userId;
    private String habitName;

    public Habit(int userId, String habitName) {
        this.userId = userId;
        this.habitName = habitName;
    }

    public int getUserId() {
        return userId;
    }

    public String getHabitName() {
        return habitName;
    }
}