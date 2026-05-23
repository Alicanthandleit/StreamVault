import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.sql.*;

public class StreamVaultApp {
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", new StaticHandler());
        server.createContext("/doLogin", new LoginHandler());
        server.createContext("/doRegister", new RegisterHandler());
        server.createContext("/browse", new BrowseHandler());
        server.createContext("/dashboard", new DashboardHandler());
        server.createContext("/analytics", new AnalyticsHandler());
        server.createContext("/doPlay", new PlayHandler());
        server.createContext("/doLogout", new LogoutHandler());
        server.start();
        System.out.println("StreamVault server running at http://localhost:8080");
        System.out.println("Open your browser and go to http://localhost:8080/login.html");
    }

    static class StaticHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) path = "/login.html";
            File file = new File("web" + path);
            if (file.exists()) {
                byte[] bytes = Files.readAllBytes(file.toPath());
                exchange.sendResponseHeaders(200, bytes.length);
                exchange.getResponseBody().write(bytes);
            } else {
                byte[] bytes = "404 Not Found".getBytes();
                exchange.sendResponseHeaders(404, bytes.length);
                exchange.getResponseBody().write(bytes);
            }
            exchange.getResponseBody().close();
        }
    }
}
