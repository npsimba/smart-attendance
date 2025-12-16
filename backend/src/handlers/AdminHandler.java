package handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import database.*;
import models.*;
import utils.*;
import java.util.ArrayList;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class AdminHandler implements HttpHandler {
    private UserDAO userDAO = new UserDAO();
    private StudentDAO studentDAO = new StudentDAO();
    private TeacherDAO teacherDAO = new TeacherDAO();
    private TimetableDAO timetableDAO = new TimetableDAO();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String sessionId = SessionManager.getSessionIdFromCookie(
                exchange.getRequestHeaders().getFirst("Cookie"));
        User user = SessionManager.getUser(sessionId);

        if (user == null || !user.getRole().equals("admin")) {
            ResponseHelper.redirect(exchange, "/login");
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            switch (path) {
                case "/admin":
                case "/admin/dashboard":
                    handleDashboard(exchange, user);
                    break;
                case "/admin/add-student":
                    handleAddStudent(exchange, method);
                    break;
                case "/admin/add-teacher":
                    handleAddTeacher(exchange, method);
                    break;
                case "/admin/timetable":
                    handleTimetable(exchange, method);
                    break;
                case "/admin/students":
                    handleViewStudents(exchange);
                    break;
                case "/admin/teachers":
                    handleViewTeachers(exchange);
                    break;
                case "/admin/delete-student":
                    handleDeleteStudent(exchange, method);
                    break;
                case "/admin/delete-teacher":
                    handleDeleteTeacher(exchange, method);
                    break;
                case "/admin/delete-timetable":
                    handleDeleteTimetable(exchange, method);
                    break;
                default:
                    ResponseHelper.sendError(exchange, 404, "Page not found");
            }
        } catch (Exception e) {
            e.printStackTrace();
            ResponseHelper.sendError(exchange, 500, "Server error: " + e.getMessage());
        }
    }

    private void handleDashboard(HttpExchange exchange, User user) throws Exception {
        List<Student> students = studentDAO.getAllStudents();
        List<Teacher> teachers = teacherDAO.getAllTeachers();

        String html = FileReader.readFile("public/admin/dashboard.html");
        html = html.replace("{{ADMIN_NAME}}", HtmlEscaper.escape(user.getName()));
        html = html.replace("{{STUDENT_COUNT}}", String.valueOf(students.size()));
        html = html.replace("{{TEACHER_COUNT}}", String.valueOf(teachers.size()));

        ResponseHelper.sendHtml(exchange, html);
    }

    private void handleAddStudent(HttpExchange exchange, String method) throws Exception {
        if (method.equals("GET")) {
            ResponseHelper.sendFile(exchange, "public/admin/add-student.html");
        } else if (method.equals("POST")) {
            Map<String, String> params = RequestParser.parseFormData(exchange);
            String name = params.get("name");
            String username = params.get("username");
            String password = params.get("password");
            String className = params.get("className");
            String rollNumber = params.get("rollNumber");

            if (userDAO.usernameExists(username)) {
                String html = FileReader.readFile("public/admin/add-student.html");
                html = html.replace("<!--MESSAGE-->",
                        "<div class='error-message'>Username already exists!</div>");
                ResponseHelper.sendHtml(exchange, html);
                return;
            }

            int userId = userDAO.createUserAndGetId(username, password, "student", name);
            if (userId > 0) {
                studentDAO.createStudent(userId, className, rollNumber);
                String html = FileReader.readFile("public/admin/add-student.html");
                html = html.replace("<!--MESSAGE-->",
                        "<div class='success-message'>Student added successfully!</div>");
                ResponseHelper.sendHtml(exchange, html);
            } else {
                String html = FileReader.readFile("public/admin/add-student.html");
                html = html.replace("<!--MESSAGE-->",
                        "<div class='error-message'>Failed to add student. Please try again.</div>");
                ResponseHelper.sendHtml(exchange, html);
            }
        }
    }

    private void handleAddTeacher(HttpExchange exchange, String method) throws Exception {
        if (method.equals("GET")) {
            ResponseHelper.sendFile(exchange, "public/admin/add-teacher.html");
        } else if (method.equals("POST")) {
            Map<String, String> params = RequestParser.parseFormData(exchange);
            String name = params.get("name");
            String username = params.get("username");
            String password = params.get("password");
            String subject = params.get("subject");
            String assignedClass = params.get("assignedClass");

            if (userDAO.usernameExists(username)) {
                String html = FileReader.readFile("public/admin/add-teacher.html");
                html = html.replace("<!--MESSAGE-->",
                        "<div class='error-message'>Username already exists!</div>");
                ResponseHelper.sendHtml(exchange, html);
                return;
            }

            int userId = userDAO.createUserAndGetId(username, password, "teacher", name);
            if (userId > 0) {
                teacherDAO.createTeacher(userId, subject, assignedClass);
                String html = FileReader.readFile("public/admin/add-teacher.html");
                html = html.replace("<!--MESSAGE-->",
                        "<div class='success-message'>Teacher added successfully!</div>");
                ResponseHelper.sendHtml(exchange, html);
            } else {
                String html = FileReader.readFile("public/admin/add-teacher.html");
                html = html.replace("<!--MESSAGE-->",
                        "<div class='error-message'>Failed to add teacher. Please try again.</div>");
                ResponseHelper.sendHtml(exchange, html);
            }
        }
    }

    private void handleViewStudents(HttpExchange exchange) throws Exception {
        // Get class filter from URL
        String query = exchange.getRequestURI().getQuery();
        String selectedClass = null;

        if (query != null && !query.isEmpty()) {
            Map<String, String> params = RequestParser.parseQueryString(query);
            if (params.containsKey("class")) {
                selectedClass = params.get("class");
            }
        }

        List<String> allClasses = studentDAO.getAllClasses();
        List<Student> students;

        // If class selected, show only that class. Otherwise show all
        if (selectedClass != null && !selectedClass.isEmpty()) {
            students = studentDAO.getStudentsByClass(selectedClass);
        } else {
            students = studentDAO.getAllStudents();
        }

        // Build class dropdown options
        StringBuilder classOptions = new StringBuilder();
        classOptions.append("<option value=''>-- All Classes --</option>");
        for (String className : allClasses) {
            String selected = (selectedClass != null && className.equals(selectedClass)) ? "selected" : "";
            classOptions.append("<option value='").append(className).append("' ").append(selected).append(">")
                    .append(HtmlEscaper.escape(className)).append("</option>");
        }

        // Build student table rows
        StringBuilder tableRows = new StringBuilder();
        for (Student s : students) {
            tableRows.append("<tr>")
                    .append("<td>").append(HtmlEscaper.escape(s.getRollNumber())).append("</td>")
                    .append("<td>").append(HtmlEscaper.escape(s.getName())).append("</td>")
                    .append("<td>").append(HtmlEscaper.escape(s.getClassName())).append("</td>")
                    .append("<td>").append(HtmlEscaper.escape(s.getUsername())).append("</td>")
                    .append("<td><a href='/admin/delete-student?id=").append(s.getStudentId()).append("' class='btn btn-danger btn-sm' onclick='return confirm(\"Delete this student?\")'>Delete</a></td>")
                    .append("</tr>");
        }

        String html = FileReader.readFile("public/admin/students.html");
        html = html.replace("{{CLASS_OPTIONS}}", classOptions.toString());
        html = html.replace("{{STUDENT_ROWS}}", tableRows.toString());
        ResponseHelper.sendHtml(exchange, html);
    }

    private void handleViewTeachers(HttpExchange exchange) throws Exception {
        // Get class filter from URL
        String query = exchange.getRequestURI().getQuery();
        String selectedClass = null;

        if (query != null && !query.isEmpty()) {
            Map<String, String> params = RequestParser.parseQueryString(query);
            if (params.containsKey("class")) {
                selectedClass = params.get("class");
            }
        }

        List<String> allClasses = studentDAO.getAllClasses();
        List<Teacher> teachers = teacherDAO.getAllTeachers();

        // If class selected, filter teachers by that class
        if (selectedClass != null && !selectedClass.isEmpty()) {
            List<Teacher> filteredTeachers = new ArrayList<>();
            for (Teacher t : teachers) {
                if (t.getAssignedClass() != null && t.getAssignedClass().equals(selectedClass)) {
                    filteredTeachers.add(t);
                }
            }
            teachers = filteredTeachers;
        }

        // Build class dropdown options
        StringBuilder classOptions = new StringBuilder();
        classOptions.append("<option value=''>-- All Classes --</option>");
        for (String className : allClasses) {
            String selected = (selectedClass != null && className.equals(selectedClass)) ? "selected" : "";
            classOptions.append("<option value='").append(className).append("' ").append(selected).append(">")
                    .append(HtmlEscaper.escape(className)).append("</option>");
        }

        // Build teacher table rows
        StringBuilder tableRows = new StringBuilder();
        for (Teacher t : teachers) {
            tableRows.append("<tr>")
                    .append("<td>").append(HtmlEscaper.escape(t.getName())).append("</td>")
                    .append("<td>").append(HtmlEscaper.escape(t.getSubject())).append("</td>")
                    .append("<td>").append(t.getAssignedClass() != null ? HtmlEscaper.escape(t.getAssignedClass()) : "-").append("</td>")
                    .append("<td>").append(HtmlEscaper.escape(t.getUsername())).append("</td>")
                    .append("<td><a href='/admin/delete-teacher?id=").append(t.getTeacherId()).append("' class='btn btn-danger btn-sm' onclick='return confirm(\"Delete this teacher?\")'>Delete</a></td>")
                    .append("</tr>");
        }

        String html = FileReader.readFile("public/admin/teachers.html");
        html = html.replace("{{CLASS_OPTIONS}}", classOptions.toString());
        html = html.replace("{{TEACHER_ROWS}}", tableRows.toString());
        ResponseHelper.sendHtml(exchange, html);
    }

    private void handleTimetable(HttpExchange exchange, String method) throws Exception {
        if (method.equals("GET")) {
            // Get class and day filters from URL
            String query = exchange.getRequestURI().getQuery();
            String selectedClass = null;
            String selectedDay = null;

            if (query != null && !query.isEmpty()) {
                Map<String, String> params = RequestParser.parseQueryString(query);
                if (params.containsKey("class")) {
                    selectedClass = params.get("class");
                }
                if (params.containsKey("day")) {
                    selectedDay = params.get("day");
                }
            }

            List<String> allClasses = studentDAO.getAllClasses();
            List<Timetable> timetables = timetableDAO.getAllTimetable();
            List<Teacher> teachers = teacherDAO.getAllTeachers();

            // Filter timetable by class and/or day if selected
            if (selectedClass != null && !selectedClass.isEmpty()) {
                List<Timetable> filtered = new ArrayList<>();
                for (Timetable tt : timetables) {
                    if (tt.getClassName().equals(selectedClass)) {
                        if (selectedDay == null || selectedDay.isEmpty() || tt.getDayOfWeek().equals(selectedDay)) {
                            filtered.add(tt);
                        }
                    }
                }
                timetables = filtered;
            } else if (selectedDay != null && !selectedDay.isEmpty()) {
                List<Timetable> filtered = new ArrayList<>();
                for (Timetable tt : timetables) {
                    if (tt.getDayOfWeek().equals(selectedDay)) {
                        filtered.add(tt);
                    }
                }
                timetables = filtered;
            }

            // Build class dropdown
            StringBuilder classOptions = new StringBuilder();
            classOptions.append("<option value=''>-- Select Class --</option>");
            for (String className : allClasses) {
                String selected = (selectedClass != null && className.equals(selectedClass)) ? "selected" : "";
                classOptions.append("<option value='").append(className).append("' ").append(selected).append(">")
                        .append(HtmlEscaper.escape(className)).append("</option>");
            }

            // Build day dropdown
            String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
            StringBuilder dayOptions = new StringBuilder();
            dayOptions.append("<option value=''>-- Select Day --</option>");
            for (String day : days) {
                String selected = (selectedDay != null && day.equals(selectedDay)) ? "selected" : "";
                dayOptions.append("<option value='").append(day).append("' ").append(selected).append(">")
                        .append(day).append("</option>");
            }

            // Build teacher dropdown
            StringBuilder teacherOptions = new StringBuilder();
            for (Teacher t : teachers) {
                teacherOptions.append("<option value='").append(t.getTeacherId())
                        .append("'>").append(HtmlEscaper.escape(t.getName())).append(" (").append(HtmlEscaper.escape(t.getSubject()))
                        .append(")</option>");
            }

            // Build timetable rows
            StringBuilder tableRows = new StringBuilder();
            for (Timetable tt : timetables) {
                tableRows.append("<tr>")
                        .append("<td>").append(HtmlEscaper.escape(tt.getClassName())).append("</td>")
                        .append("<td>").append(HtmlEscaper.escape(tt.getDayOfWeek())).append("</td>")
                        .append("<td>").append(HtmlEscaper.escape(tt.getTimeSlot())).append("</td>")
                        .append("<td>").append(HtmlEscaper.escape(tt.getSubject())).append("</td>")
                        .append("<td>").append(tt.getTeacherName() != null ? HtmlEscaper.escape(tt.getTeacherName()) : "-").append("</td>")
                        .append("<td><a href='/admin/delete-timetable?id=").append(tt.getId()).append("' class='btn btn-danger btn-sm' onclick='return confirm(\"Delete this entry?\")'>Delete</a></td>")
                        .append("</tr>");
            }

            String html = FileReader.readFile("public/admin/timetable.html");
            html = html.replace("{{CLASS_OPTIONS}}", classOptions.toString());
            html = html.replace("{{DAY_OPTIONS}}", dayOptions.toString());
            html = html.replace("{{TEACHER_OPTIONS}}", teacherOptions.toString());
            html = html.replace("{{TIMETABLE_ROWS}}", tableRows.toString());

            ResponseHelper.sendHtml(exchange, html);

        } else if (method.equals("POST")) {
            Map<String, String> params = RequestParser.parseFormData(exchange);
            String className = params.get("className");
            String dayOfWeek = params.get("dayOfWeek");
            String timeSlot = params.get("timeSlot");
            String subject = params.get("subject");
            int teacherId = Integer.parseInt(params.get("teacherId"));

            // Check if time slot is already taken
            if (timetableDAO.isTimeSlotTaken(className, dayOfWeek, timeSlot)) {
                String html = FileReader.readFile("public/admin/timetable.html");
                List<Timetable> timetables = timetableDAO.getAllTimetable();
                List<Teacher> teachers = teacherDAO.getAllTeachers();
                List<String> allClasses = studentDAO.getAllClasses();

                StringBuilder classOptions = new StringBuilder();
                classOptions.append("<option value=''>-- Select Class --</option>");
                for (String c : allClasses) {
                    classOptions.append("<option value='").append(c).append("'>").append(HtmlEscaper.escape(c)).append("</option>");
                }

                StringBuilder dayOptions = new StringBuilder();
                String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"};
                dayOptions.append("<option value=''>-- Select Day --</option>");
                for (String d : days) {
                    dayOptions.append("<option value='").append(d).append("'>").append(d).append("</option>");
                }

                StringBuilder teacherOptions = new StringBuilder();
                for (Teacher t : teachers) {
                    teacherOptions.append("<option value='").append(t.getTeacherId())
                            .append("'>").append(HtmlEscaper.escape(t.getName())).append(" (").append(HtmlEscaper.escape(t.getSubject()))
                            .append(")</option>");
                }

                StringBuilder tableRows = new StringBuilder();
                for (Timetable tt : timetables) {
                    tableRows.append("<tr>")
                            .append("<td>").append(HtmlEscaper.escape(tt.getClassName())).append("</td>")
                            .append("<td>").append(HtmlEscaper.escape(tt.getDayOfWeek())).append("</td>")
                            .append("<td>").append(HtmlEscaper.escape(tt.getTimeSlot())).append("</td>")
                            .append("<td>").append(HtmlEscaper.escape(tt.getSubject())).append("</td>")
                            .append("<td>").append(tt.getTeacherName() != null ? HtmlEscaper.escape(tt.getTeacherName()) : "-").append("</td>")
                            .append("<td><a href='/admin/delete-timetable?id=").append(tt.getId()).append("' class='btn btn-danger btn-sm' onclick='return confirm(\"Delete this entry?\")'>Delete</a></td>")
                            .append("</tr>");
                }

                html = html.replace("{{CLASS_OPTIONS}}", classOptions.toString());
                html = html.replace("{{DAY_OPTIONS}}", dayOptions.toString());
                html = html.replace("{{TEACHER_OPTIONS}}", teacherOptions.toString());
                html = html.replace("{{TIMETABLE_ROWS}}", tableRows.toString());
                html = html.replace("<!--MESSAGE-->",
                        "<div class='error-message'>This time slot is already taken for this class! Choose a different time.</div>");
                ResponseHelper.sendHtml(exchange, html);
                return;
            }

            timetableDAO.createTimetableEntry(className, dayOfWeek, subject, teacherId, timeSlot);
            ResponseHelper.redirect(exchange, "/admin/timetable");
        }
    }


    // Delete Student
    private void handleDeleteStudent(HttpExchange exchange, String method) throws Exception {
        if (method.equals("GET")) {
            String query = exchange.getRequestURI().getQuery();
            Map<String, String> params = RequestParser.parseQueryString(query);
            int studentId = Integer.parseInt(params.get("id"));

            Student student = studentDAO.getStudentById(studentId);
            if (student != null) {
                studentDAO.deleteStudent(studentId);
                userDAO.deleteUser(student.getId());
            }

            ResponseHelper.redirect(exchange, "/admin/students");
        }
    }

    // Delete Teacher
    private void handleDeleteTeacher(HttpExchange exchange, String method) throws Exception {
        if (method.equals("GET")) {
            String query = exchange.getRequestURI().getQuery();
            Map<String, String> params = RequestParser.parseQueryString(query);
            int teacherId = Integer.parseInt(params.get("id"));

            Teacher teacher = teacherDAO.getTeacherById(teacherId);
            if (teacher != null) {
                teacherDAO.deleteTeacher(teacherId);
                userDAO.deleteUser(teacher.getId());
            }

            ResponseHelper.redirect(exchange, "/admin/teachers");
        }
    }

    // Delete Timetable
    private void handleDeleteTimetable(HttpExchange exchange, String method) throws Exception {
        if (method.equals("GET")) {
            String query = exchange.getRequestURI().getQuery();
            Map<String, String> params = RequestParser.parseQueryString(query);
            int timetableId = Integer.parseInt(params.get("id"));

            timetableDAO.deleteTimetableEntry(timetableId);

            ResponseHelper.redirect(exchange, "/admin/timetable");
        }
    }
}
