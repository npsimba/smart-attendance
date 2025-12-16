package handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import database.*;
import models.*;
import utils.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class TeacherHandler implements HttpHandler {
    private StudentDAO studentDAO = new StudentDAO();
    private TeacherDAO teacherDAO = new TeacherDAO();
    private AttendanceDAO attendanceDAO = new AttendanceDAO();
    private TimetableDAO timetableDAO = new TimetableDAO();
    private UserDAO userDAO = new UserDAO();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String sessionId = SessionManager.getSessionIdFromCookie(
                    exchange.getRequestHeaders().getFirst("Cookie"));
            User user = SessionManager.getUser(sessionId);

            if (user == null || !user.getRole().equals("teacher")) {
                ResponseHelper.redirect(exchange, "/login");
                return;
            }

            Teacher teacher = teacherDAO.getTeacherByUserId(user.getId());
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if (path.equals("/teacher/dashboard") || path.equals("/teacher")) {
                handleDashboard(exchange, teacher);
            } else if (path.equals("/teacher/mark-attendance")) {
                handleMarkAttendance(exchange, method, teacher, user);
            } else if (path.equals("/teacher/reports")) {
                handleReports(exchange, teacher);
            } else if (path.equals("/teacher/timetable")) {
                handleViewTimetable(exchange, teacher);
            } else if (path.equals("/teacher/add-student")) {
                handleAddStudent(exchange, method, teacher);
            } else {
                ResponseHelper.sendError(exchange, 404, "Page not found");
            }
        } catch (Exception e) {
            e.printStackTrace();
            ResponseHelper.sendError(exchange, 500, "Server error: " + e.getMessage());
        }
    }

    private void handleDashboard(HttpExchange exchange, Teacher teacher) throws Exception {
        String html = FileReader.readFile("public/teacher/dashboard.html");
        html = html.replace("{{TEACHER_NAME}}", HtmlEscaper.escape(teacher.getName()));
        html = html.replace("{{SUBJECT}}", HtmlEscaper.escape(teacher.getSubject()));
        html = html.replace("{{ASSIGNED_CLASS}}",
                teacher.getAssignedClass() != null ? HtmlEscaper.escape(teacher.getAssignedClass()) : "Not Assigned");

        if (teacher.getAssignedClass() != null) {
            List<Student> students = studentDAO.getStudentsByClass(teacher.getAssignedClass());
            html = html.replace("{{STUDENT_COUNT}}", String.valueOf(students.size()));

            List<Timetable> timetables = timetableDAO.getTimetableByClass(teacher.getAssignedClass());
            StringBuilder timetableHtml = new StringBuilder();
            for (Timetable tt : timetables) {
                timetableHtml.append("<tr>")
                        .append("<td>").append(HtmlEscaper.escape(tt.getDayOfWeek())).append("</td>")
                        .append("<td>").append(HtmlEscaper.escape(tt.getTimeSlot())).append("</td>")
                        .append("<td>").append(HtmlEscaper.escape(tt.getSubject())).append("</td>")
                        .append("</tr>");
            }
            html = html.replace("{{TIMETABLE_ROWS}}", timetableHtml.toString());
        } else {
            html = html.replace("{{STUDENT_COUNT}}", "0");
            html = html.replace("{{TIMETABLE_ROWS}}", "");
        }

        ResponseHelper.sendHtml(exchange, html);
    }

    private void handleMarkAttendance(HttpExchange exchange, String method, Teacher teacher, User user) throws Exception {
        if (teacher.getAssignedClass() == null) {
            String html = "<html><head><link rel='stylesheet' href='/css/style.css'></head><body>" +
                    "<div class='container'><h2>No Class Assigned</h2>" +
                    "<p>You don't have any class assigned. Please contact the admin.</p>" +
                    "<a href='/teacher/dashboard' class='btn'>Back to Dashboard</a></div></body></html>";
            ResponseHelper.sendHtml(exchange, html);
            return;
        }

        if (method.equals("GET")) {
            List<Student> students = studentDAO.getStudentsByClass(teacher.getAssignedClass());
            LocalDate today = LocalDate.now();

            String html = FileReader.readFile("public/teacher/mark-attendance.html");
            html = html.replace("{{CLASS_NAME}}", HtmlEscaper.escape(teacher.getAssignedClass()));
            html = html.replace("{{TODAY_DATE}}", today.toString());

            StringBuilder studentRows = new StringBuilder();
            for (Student s : students) {
                studentRows.append("<tr>")
                        .append("<td>").append(HtmlEscaper.escape(s.getRollNumber())).append("</td>")
                        .append("<td>").append(HtmlEscaper.escape(s.getName())).append("</td>")
                        .append("<td>")
                        .append("<label><input type='radio' name='status_").append(s.getStudentId()).append("' value='present'> Present</label> ")
                        .append("<label><input type='radio' name='status_").append(s.getStudentId()).append("' value='absent'> Absent</label>")
                        .append("</td>")
                        .append("</tr>");
            }
            html = html.replace("{{STUDENT_ROWS}}", studentRows.toString());

            ResponseHelper.sendHtml(exchange, html);

        } else if (method.equals("POST")) {
            Map<String, String> params = RequestParser.parseFormData(exchange);
            String dateStr = params.get("attendanceDate");
            LocalDate date = LocalDate.parse(dateStr);

            List<Student> students = studentDAO.getStudentsByClass(teacher.getAssignedClass());
            for (Student s : students) {
                String status = params.get("status_" + s.getStudentId());
                if (status != null) {
                    attendanceDAO.markAttendance(s.getStudentId(), date, status, user.getId());
                }
            }

            String html = FileReader.readFile("public/teacher/mark-attendance.html");
            html = html.replace("{{CLASS_NAME}}", HtmlEscaper.escape(teacher.getAssignedClass()));
            html = html.replace("{{TODAY_DATE}}", date.toString());
            html = html.replace("<!--MESSAGE-->",
                    "<div class='success-message'>Attendance marked successfully for " + date + "!</div>");

            StringBuilder studentRows = new StringBuilder();
            for (Student s : students) {
                studentRows.append("<tr>")
                        .append("<td>").append(HtmlEscaper.escape(s.getRollNumber())).append("</td>")
                        .append("<td>").append(HtmlEscaper.escape(s.getName())).append("</td>")
                        .append("<td>")
                        .append("<label><input type='radio' name='status_").append(s.getStudentId()).append("' value='present'> Present</label> ")
                        .append("<label><input type='radio' name='status_").append(s.getStudentId()).append("' value='absent'> Absent</label>")
                        .append("</td>")
                        .append("</tr>");
            }
            html = html.replace("{{STUDENT_ROWS}}", studentRows.toString());

            ResponseHelper.sendHtml(exchange, html);
        }
    }

    private void handleReports(HttpExchange exchange, Teacher teacher) throws Exception {
        if (teacher.getAssignedClass() == null) {
            String html = "<html><head><link rel='stylesheet' href='/css/style.css'></head><body>" +
                    "<div class='container'><h2>No Class Assigned</h2>" +
                    "<p>You don't have any class assigned. Please contact the admin.</p>" +
                    "<a href='/teacher/dashboard' class='btn'>Back to Dashboard</a></div></body></html>";
            ResponseHelper.sendHtml(exchange, html);
            return;
        }

        String query = exchange.getRequestURI().getQuery();
        Map<String, String> params = RequestParser.parseQueryString(query);

        int month = LocalDate.now().getMonthValue();
        int year = LocalDate.now().getYear();

        if (params.containsKey("month")) {
            month = Integer.parseInt(params.get("month"));
        }
        if (params.containsKey("year")) {
            year = Integer.parseInt(params.get("year"));
        }

        List<Attendance> attendanceList = attendanceDAO.getMonthlyReport(
                teacher.getAssignedClass(), month, year);
        List<Student> students = studentDAO.getStudentsByClass(teacher.getAssignedClass());

        String html = FileReader.readFile("public/teacher/reports.html");
        html = html.replace("{{CLASS_NAME}}", HtmlEscaper.escape(teacher.getAssignedClass()));
        html = html.replace("{{CURRENT_MONTH}}", String.valueOf(month));
        html = html.replace("{{CURRENT_YEAR}}", String.valueOf(year));

        StringBuilder summary = new StringBuilder();
        for (Student s : students) {
            double percentage = attendanceDAO.getAttendancePercentage(s.getStudentId());
            summary.append("<tr>")
                    .append("<td>").append(HtmlEscaper.escape(s.getRollNumber())).append("</td>")
                    .append("<td>").append(HtmlEscaper.escape(s.getName())).append("</td>")
                    .append("<td>").append(String.format("%.1f%%", percentage)).append("</td>")
                    .append("</tr>");
        }
        html = html.replace("{{REPORT_ROWS}}", summary.toString());

        ResponseHelper.sendHtml(exchange, html);
    }

    private void handleViewTimetable(HttpExchange exchange, Teacher teacher) throws Exception {
        if (teacher.getAssignedClass() == null) {
            String html = "<html><head><link rel='stylesheet' href='/css/style.css'></head><body>" +
                    "<div class='container'><h2>No Class Assigned</h2>" +
                    "<p>You don't have any class assigned. Please contact the admin.</p>" +
                    "<a href='/teacher/dashboard' class='btn'>Back to Dashboard</a></div></body></html>";
            ResponseHelper.sendHtml(exchange, html);
            return;
        }

        List<Timetable> timetables = timetableDAO.getTimetableByClass(teacher.getAssignedClass());

        StringBuilder tableRows = new StringBuilder();
        for (Timetable tt : timetables) {
            tableRows.append("<tr>")
                    .append("<td>").append(HtmlEscaper.escape(tt.getDayOfWeek())).append("</td>")
                    .append("<td>").append(HtmlEscaper.escape(tt.getTimeSlot())).append("</td>")
                    .append("<td>").append(HtmlEscaper.escape(tt.getSubject())).append("</td>")
                    .append("<td>").append(tt.getTeacherName() != null ? HtmlEscaper.escape(tt.getTeacherName()) : "-").append("</td>")
                    .append("</tr>");
        }

        String html = FileReader.readFile("public/teacher/timetable.html");
        html = html.replace("{{CLASS_NAME}}", HtmlEscaper.escape(teacher.getAssignedClass()));
        html = html.replace("{{TIMETABLE_ROWS}}", tableRows.toString());

        ResponseHelper.sendHtml(exchange, html);
    }

    private void handleAddStudent(HttpExchange exchange, String method, Teacher teacher) throws Exception {
        if (method.equals("GET")) {
            String html = FileReader.readFile("public/teacher/add-student.html");
            html = html.replace("{{CLASS_NAME}}",
                    teacher.getAssignedClass() != null ? HtmlEscaper.escape(teacher.getAssignedClass()) : "");
            ResponseHelper.sendHtml(exchange, html);
        } else if (method.equals("POST")) {
            UserDAO userDAO = new UserDAO();
            Map<String, String> params = RequestParser.parseFormData(exchange);
            String name = params.get("name");
            String username = params.get("username");
            String password = params.get("password");
            String className = teacher.getAssignedClass();
            String rollNumber = params.get("rollNumber");

            if (className == null) {
                className = params.get("className");
            }

            if (userDAO.usernameExists(username)) {
                String html = FileReader.readFile("public/teacher/add-student.html");
                html = html.replace("{{CLASS_NAME}}", className != null ? HtmlEscaper.escape(className) : "");
                html = html.replace("<!--MESSAGE-->",
                        "<div class='error-message'>Username already exists!</div>");
                ResponseHelper.sendHtml(exchange, html);
                return;
            }

            int userId = userDAO.createUserAndGetId(username, password, "student", name);
            StudentDAO studentDAO = new StudentDAO();
            if (userId > 0) {
                studentDAO.createStudent(userId, className, rollNumber);
                String html = FileReader.readFile("public/teacher/add-student.html");
                html = html.replace("{{CLASS_NAME}}", HtmlEscaper.escape(className));
                html = html.replace("<!--MESSAGE-->",
                        "<div class='success-message'>Student added successfully!</div>");
                ResponseHelper.sendHtml(exchange, html);
            }
        }
    }
}
