import server.HttpServerApp;
import database.DatabaseConnection; // add this import

public class Main {
    public static void main(String[] args) {
        try {
            // Force static block of DatabaseConnection to run
            Class.forName("database.DatabaseConnection");

            int port = 5001;

            String portEnv = System.getenv("PORT");
            if (portEnv != null && !portEnv.isEmpty()) {
                port = Integer.parseInt(portEnv);
            }

            HttpServerApp server = new HttpServerApp(port);
            server.start();

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("Shutting down server...");
                server.stop();
            }));

        } catch (Exception e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
