package server;

import com.sun.net.httpserver.HttpServer;
import handlers.*;
import java.net.InetSocketAddress;

public class HttpServerApp {
    private HttpServer server;
    private int port;

    public HttpServerApp(int port) {
        this.port = port;
    }

    public void start() throws Exception {
        server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);

        server.createContext("/", new StaticFileHandler());
        server.createContext("/login", new LoginHandler());
        server.createContext("/logout", new LogoutHandler());
        server.createContext("/admin", new AdminHandler());
        server.createContext("/teacher", new TeacherHandler());
        server.createContext("/student", new StudentHandler());
        server.createContext("/api", new ApiHandler());

        server.setExecutor(null);
        server.start();

        System.out.println("Server started on http://0.0.0.0:" + port);
        System.out.println("Open your browser and go to: http://localhost:" + port);
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }
}
