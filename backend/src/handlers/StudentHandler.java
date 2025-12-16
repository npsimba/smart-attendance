package handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import database.*;
import models.*;
import utils.*;
import java.io.IOException;
import java.util.List;

public class StudentHandler implements HttpHandler {
    private StudentDAO studentDAO = new StudentDAO();
    private AttendanceDAO attendanceDAO = new AttendanceDAO();
    private TimetableDAO timetableDAO = new TimetableDAO();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String sessionId = SessionManager.getSessionIdFromCookie(
                exchange.getRequestHeaders().getFirst("Cookie"));
        User user = SessionManager.getUser(sessionId);

        if (user == null || !user.getRole().equals("student")) {
            ResponseHelper.redirect(exchange, "/login");
            return;
        }

        String path = exchange.getRequestURI().getPath();

        try {
            Student student = studentDAO.getStudentByUserId(user.getId());

            if (path.equals("/student/dashboard") || path.equals("/student")) {
                handleDashboard(exchange, student);
            } else if (path.equals("/student/attendance")) {
                handleAttendanceHistory(exchange, student);
            } else if (path.equals("/student/timetable")) {
                handleTimetable(exchange, student);
            } else {
                ResponseHelper.sendError(exchange, 404, "Page not found");
            }
        } catch (Exception e) {
            e.printStackTrace();
            ResponseHelper.sendError(exchange, 500, "Server error: " + e.getMessage());
        }
    }

    private void handleDashboard(HttpExchange exchange, Student student) throws Exception {
        double attendancePercentage = attendanceDAO.getAttendancePercentage(student.getStudentId());
        List<Attendance> recentAttendance = attendanceDAO.getAttendanceByStudent(student.getStudentId());

        String html = FileReader.readFile("public/student/dashboard.html");
        html = html.replace("{{STUDENT_NAME}}", HtmlEscaper.escape(student.getName()));
        html = html.replace("{{CLASS_NAME}}", HtmlEscaper.escape(student.getClassName()));
        html = html.replace("{{ROLL_NUMBER}}", HtmlEscaper.escape(student.getRollNumber()));
        html = html.replace("{{ATTENDANCE_PERCENTAGE}}", String.format("%.1f", attendancePercentage));

        String statusClass = attendancePercentage >= 75 ? "good" :
                attendancePercentage >= 50 ? "warning" : "danger";
        html = html.replace("{{STATUS_CLASS}}", statusClass);

        StringBuilder recentRows = new StringBuilder();
        int count = 0;
        for (Attendance a : recentAttendance) {
            if (count++ >= 10) break;
            recentRows.append("<tr>")
                    .append("<td>").append(a.getAttendanceDate()).append("</td>")
                    .append("<td class='").append(a.getStatus()).append("'>")
                    .append(a.getStatus().substring(0, 1).toUpperCase()).append(a.getStatus().substring(1))
                    .append("</td>")
                    .append("</tr>");
        }
        html = html.replace("{{RECENT_ATTENDANCE}}", recentRows.toString());

        ResponseHelper.sendHtml(exchange, html);
    }

    private void handleAttendanceHistory(HttpExchange exchange, Student student) throws Exception {
        List<Attendance> attendanceList = attendanceDAO.getAttendanceByStudent(student.getStudentId());
        double percentage = attendanceDAO.getAttendancePercentage(student.getStudentId());

        String html = FileReader.readFile("public/student/attendance.html");
        html = html.replace("{{STUDENT_NAME}}", HtmlEscaper.escape(student.getName()));
        html = html.replace("{{ATTENDANCE_PERCENTAGE}}", String.format("%.1f", percentage));

        StringBuilder tableRows = new StringBuilder();
        for (Attendance a : attendanceList) {
            tableRows.append("<tr>")
                    .append("<td>").append(a.getAttendanceDate()).append("</td>")
                    .append("<td class='").append(a.getStatus()).append("'>")
                    .append(a.getStatus().substring(0, 1).toUpperCase()).append(a.getStatus().substring(1))
                    .append("</td>")
                    .append("</tr>");
        }
        html = html.replace("{{ATTENDANCE_ROWS}}", tableRows.toString());

        ResponseHelper.sendHtml(exchange, html);
    }

    private void handleTimetable(HttpExchange exchange, Student student) throws Exception {
        List<Timetable> timetableList = timetableDAO.getTimetableByClass(student.getClassName());

        String html = FileReader.readFile("public/student/timetable.html");
        html = html.replace("{{CLASS_NAME}}", HtmlEscaper.escape(student.getClassName()));

        StringBuilder tableRows = new StringBuilder();
        for (Timetable tt : timetableList) {
            tableRows.append("<tr>")
                    .append("<td>").append(HtmlEscaper.escape(tt.getDayOfWeek())).append("</td>")
                    .append("<td>").append(HtmlEscaper.escape(tt.getTimeSlot())).append("</td>")
                    .append("<td>").append(HtmlEscaper.escape(tt.getSubject())).append("</td>")
                    .append("<td>").append(tt.getTeacherName() != null ? HtmlEscaper.escape(tt.getTeacherName()) : "-").append("</td>")
                    .append("</tr>");
        }
        html = html.replace("{{TIMETABLE_ROWS}}", tableRows.toString());

        ResponseHelper.sendHtml(exchange, html);
    }
}
