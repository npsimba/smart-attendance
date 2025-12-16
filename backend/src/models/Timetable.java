package models;

public class Timetable {
    private int id;
    private String className;
    private String dayOfWeek;
    private String subject;
    private int teacherId;
    private String timeSlot;
    private String teacherName;

    public Timetable() {}

    public Timetable(int id, String className, String dayOfWeek, String subject,
                     int teacherId, String timeSlot) {
        this.id = id;
        this.className = className;
        this.dayOfWeek = dayOfWeek;
        this.subject = subject;
        this.teacherId = teacherId;
        this.timeSlot = timeSlot;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public int getTeacherId() { return teacherId; }
    public void setTeacherId(int teacherId) { this.teacherId = teacherId; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }

    @Override
    public String toString() {
        return "Timetable{className='" + className + "', day='" + dayOfWeek +
                "', subject='" + subject + "', time='" + timeSlot + "'}";
    }
}