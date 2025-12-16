package handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import utils.FileReader;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;

public class StaticFileHandler implements HttpHandler {

    // 👇 Your actual public folder (correct absolute path)
    private static final String PUBLIC_DIR = "C:/Users/admin/Documents/smart-attendance-portal/public";

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        String urlPath = exchange.getRequestURI().getPath();

        // Default: redirect root → login.html
        if (urlPath.equals("/") || urlPath.equals("/login")) {
            urlPath = "/login.html";
        }

        String fullPath = PUBLIC_DIR + urlPath;

        // Check file exists
        if (!Files.exists(Paths.get(fullPath))) {
            String msg = "<h1>404 File Not Found</h1><p>" + fullPath + "</p>";
            exchange.sendResponseHeaders(404, msg.length());
            OutputStream os = exchange.getResponseBody();
            os.write(msg.getBytes());
            os.close();
            return;
        }

        byte[] data = Files.readAllBytes(Paths.get(fullPath));
        String contentType = FileReader.getContentType(fullPath);

        exchange.getResponseHeaders().add("Content-Type", contentType);
        exchange.sendResponseHeaders(200, data.length);

        OutputStream os = exchange.getResponseBody();
        os.write(data);
        os.close();
    }
}
