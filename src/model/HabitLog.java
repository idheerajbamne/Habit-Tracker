package model;

public class HabitLog {
    private int habitId;
    private String date;
    private int status;

    public HabitLog(int habitId, String date, int status) {
        this.habitId = habitId;
        this.date = date;
        this.status = status;
    }

    public int getHabitId() { return habitId; }
    public String getDate() { return date; }
    public int getStatus() { return status; }
}