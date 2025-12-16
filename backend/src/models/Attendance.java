package models;

import java.time.LocalDate;

public class Attendance {
    private int id;
    private int studentId;
    private LocalDate attendanceDate;
    private String status;
    private int markedBy;
    private String studentName;
    private String rollNumber;

    public Attendance() {}

    public Attendance(int id, int studentId, LocalDate attendanceDate, String status, int markedBy) {
        this.id = id;
        this.studentId = studentId;
        this.attendanceDate = attendanceDate;
        this.status = status;
        this.markedBy = markedBy;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public LocalDate getAttendanceDate() { return attendanceDate; }
    public void setAttendanceDate(LocalDate attendanceDate) { this.attendanceDate = attendanceDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getMarkedBy() { return markedBy; }
    public void setMarkedBy(int markedBy) { this.markedBy = markedBy; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }

    @Override
    public String toString() {
        return "Attendance{id=" + id + ", studentId=" + studentId +
                ", date=" + attendanceDate + ", status='" + status + "'}";
    }
}