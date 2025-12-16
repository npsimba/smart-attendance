package utils;

import java.io.*;
import java.nio.file.*;

public class FileReader {

    // Helper method to safely get the correct Path object, checking parent directory if needed
    private static Path getSafePath(String filePath) throws FileNotFoundException {
        Path path = Paths.get(filePath);

        // 1. Check the path relative to the current working directory (e.g., backend/public/...)
        if (Files.exists(path)) {
            return path;
        }

        // 2. If not found, and the path looks like a public asset, try looking one level up (../public/...)
        if (filePath.startsWith("public/")) {
            Path parentPath = Paths.get("../" + filePath);
            if (Files.exists(parentPath)) {
                return parentPath;
            }
        }

        // If still not found, throw the error
        throw new FileNotFoundException("File not found: " + filePath);
    }

    public static String readFile(String filePath) throws IOException {
        try {
            Path path = getSafePath(filePath);
            return new String(Files.readAllBytes(path), java.nio.charset.StandardCharsets.UTF_8);
        } catch (FileNotFoundException e) {
            // Re-throw the FileNotFoundException
            throw e;
        }
    }

    public static byte[] readFileBytes(String filePath) throws IOException {
        try {
            Path path = getSafePath(filePath);
            return Files.readAllBytes(path);
        } catch (FileNotFoundException e) {
            // Re-throw the FileNotFoundException
            throw e;
        }
    }

    public static String getContentType(String filePath) {
        if (filePath.endsWith(".html")) return "text/html";
        if (filePath.endsWith(".css")) return "text/css";
        if (filePath.endsWith(".js")) return "application/javascript";
        if (filePath.endsWith(".png")) return "image/png";
        if (filePath.endsWith(".jpg") || filePath.endsWith(".jpeg")) return "image/jpeg";
        if (filePath.endsWith(".gif")) return "image/gif";
        if (filePath.endsWith(".ico")) return "image/x-icon";
        if (filePath.endsWith(".json")) return "application/json";
        return "text/plain";
    }
}