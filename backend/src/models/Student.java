package models;

public class Student extends User {
    private int studentId;
    private String className;
    private String rollNumber;

    public Student() {
        super();
    }

    public Student(int id, String username, String password, String name,
                   int studentId, String className, String rollNumber) {
        super(id, username, password, "student", name);
        this.studentId = studentId;
        this.className = className;
        this.rollNumber = rollNumber;
    }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }

    @Override
    public String toString() {
        return "Student{studentId=" + studentId + ", className='" + className +
                "', rollNumber='" + rollNumber + "', name='" + getName() + "'}";
    }
}