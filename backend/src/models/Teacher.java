package models;

public class Teacher extends User { //inheritance
    private int teacherId;
    private String subject;
    private String assignedClass;

    public Teacher() {
        super();
    }

    public Teacher(int id, String username, String password, String name,
                   int teacherId, String subject, String assignedClass) {
        super(id, username, password, "teacher", name);
        this.teacherId = teacherId;
        this.subject = subject;
        this.assignedClass = assignedClass;
    }

    public int getTeacherId() { return teacherId; }
    public void setTeacherId(int teacherId) { this.teacherId = teacherId; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getAssignedClass() { return assignedClass; }
    public void setAssignedClass(String assignedClass) { this.assignedClass = assignedClass; }

    @Override
    public String toString() {
        return "Teacher{teacherId=" + teacherId + ", subject='" + subject +
                "', assignedClass='" + assignedClass + "', name='" + getName() + "'}";
    }
}