package handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import utils.SessionManager;
import utils.ResponseHelper;
import java.io.IOException;

public class LogoutHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String sessionId = SessionManager.getSessionIdFromCookie(
                exchange.getRequestHeaders().getFirst("Cookie"));
        SessionManager.destroySession(sessionId);

        String cookie = "sessionId=; Path=/; HttpOnly; Max-Age=0";
        ResponseHelper.redirectWithCookie(exchange, "/login", cookie);
    }
}
