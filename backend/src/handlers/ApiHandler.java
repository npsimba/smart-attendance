package handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import database.*;
import models.*;
import utils.*;
import java.io.IOException;
import java.util.List;

public class ApiHandler implements HttpHandler {
    private StudentDAO studentDAO = new StudentDAO();
    private TeacherDAO teacherDAO = new TeacherDAO();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String sessionId = SessionManager.getSessionIdFromCookie(
                exchange.getRequestHeaders().getFirst("Cookie"));
        User user = SessionManager.getUser(sessionId);

        if (user == null) {
            ResponseHelper.sendJson(exchange, "{\"error\": \"Unauthorized\"}");
            return;
        }

        String path = exchange.getRequestURI().getPath();

        try {
            if (path.equals("/api/students")) {
                handleGetStudents(exchange);
            } else if (path.equals("/api/teachers")) {
                handleGetTeachers(exchange);
            } else if (path.equals("/api/classes")) {
                handleGetClasses(exchange);
            } else {
                ResponseHelper.sendJson(exchange, "{\"error\": \"Not found\"}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            ResponseHelper.sendJson(exchange, "{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    private void handleGetStudents(HttpExchange exchange) throws Exception {
        List<Student> students = studentDAO.getAllStudents();
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            json.append("{")
                    .append("\"id\":").append(s.getStudentId()).append(",")
                    .append("\"name\":\"").append(s.getName()).append("\",")
                    .append("\"className\":\"").append(s.getClassName()).append("\",")
                    .append("\"rollNumber\":\"").append(s.getRollNumber()).append("\"")
                    .append("}");
            if (i < students.size() - 1) json.append(",");
        }
        json.append("]");
        ResponseHelper.sendJson(exchange, json.toString());
    }

    private void handleGetTeachers(HttpExchange exchange) throws Exception {
        List<Teacher> teachers = teacherDAO.getAllTeachers();
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < teachers.size(); i++) {
            Teacher t = teachers.get(i);
            json.append("{")
                    .append("\"id\":").append(t.getTeacherId()).append(",")
                    .append("\"name\":\"").append(t.getName()).append("\",")
                    .append("\"subject\":\"").append(t.getSubject()).append("\",")
                    .append("\"assignedClass\":\"").append(t.getAssignedClass() != null ? t.getAssignedClass() : "").append("\"")
                    .append("}");
            if (i < teachers.size() - 1) json.append(",");
        }
        json.append("]");
        ResponseHelper.sendJson(exchange, json.toString());
    }

    private void handleGetClasses(HttpExchange exchange) throws Exception {
        List<String> classes = studentDAO.getAllClasses();
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < classes.size(); i++) {
            json.append("\"").append(classes.get(i)).append("\"");
            if (i < classes.size() - 1) json.append(",");
        }
        json.append("]");
        ResponseHelper.sendJson(exchange, json.toString());
    }
}
