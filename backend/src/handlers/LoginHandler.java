package handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import database.UserDAO;
import models.User;
import utils.*;
import java.io.IOException;
import java.util.Map;

public class LoginHandler implements HttpHandler { // This means your class will handle HTTP requests (GET, POST)

    private UserDAO userDAO = new UserDAO(); // For database checking

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();

        // GET happens if user opens http://localhost:8080/login page
        if (method.equals("GET")) {
            // Check if user already has a session
            String sessionId = SessionManager.getSessionIdFromCookie(
                    exchange.getRequestHeaders().getFirst("Cookie")); // Look inside browser cookies
            User user = SessionManager.getUser(sessionId); // Get the user connected to that session

            if (user != null) {
                // If user is already logged in → DO NOT show login page again
                redirectToDashboard(exchange, user);
                return; // Stop here
            }
            // User NOT logged in → Show login.html
            ResponseHelper.sendFile(exchange, "../public/login.html");
        }
        // POST happens if user clicks submit button in login form
        else if (method.equals("POST")) {
            try {
                // Read username & password sent by login form
                Map<String, String> params = RequestParser.parseFormData(exchange);
                String username = params.get("username");
                String password = params.get("password");
                // Check if user exists in DB
                User user = userDAO.authenticate(username, password);

                if (user != null) {
                    // Login success → Create session for user
                    String sessionId = SessionManager.createSession(user);
                    String cookie = "sessionId=" + sessionId + "; Path=/; HttpOnly";

                    // Instead of repeating switch-case here,
                    // we use redirectToDashboard() (cleaner, reusable)
                    ResponseHelper.redirectWithCookie(exchange,
                            getDashboardUrl(user), // Get redirect URL based on role
                            cookie);
                } else {
                    // Login failed → Reload page with error message
                    String html = getLoginPageWithError("Invalid username or password");
                    ResponseHelper.sendHtml(exchange, html);
                }

            } catch (Exception e) {
                // ANY error during login (database issue, null pointer, parsing error)
                e.printStackTrace(); // Shows error in console → helps debugging

                String html = getLoginPageWithError("An error occurred. Please try again.");
                ResponseHelper.sendHtml(exchange, html);
            }
        }
    }
    //  Extracted reusable method to get redirect URL
    private String getDashboardUrl(User user) {
        switch (user.getRole()) {
            case "admin":
                return "/admin/dashboard";
            case "teacher":
                return "/teacher/dashboard";
            case "student":
                return "/student/dashboard";
            default:
                return "/"; // fallback
        }
    }

    // Used for GET when user already logged in
    private void redirectToDashboard(HttpExchange exchange, User user) throws IOException {
        ResponseHelper.redirect(exchange, getDashboardUrl(user));
    }
    //  Loads login page + Inserts error message
    private String getLoginPageWithError(String error) {
        try {
            String html = FileReader.readFile("../public/login.html");
            return html.replace("<!--ERROR_MESSAGE-->",
                    "<div class='error-message'>" + error + "</div>");
        } catch (IOException e) {
            return "<html><body><h1>Error</h1><p>" + error + "</p></body></html>";
        }
    }
}
