package model;

public class Student extends Person {
    private String studentId;

    public Student(String studentId, String name, String email) {
        super(name, email);
        this.studentId = studentId;
    }

    public String getStudentId() {
        return studentId;
    }

    @Override
    public String displayDetails() {
        return "Student: " + getName() + " (" + studentId + ")";
    }
}