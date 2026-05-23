import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.sql.*;
import java.util.stream.Collectors;

public class LoginHandler implements HttpHandler {
    public void handle(HttpExchange exchange) throws IOException {
        if (exchange.getRequestMethod().equals("POST")) {
            String body = new BufferedReader(new InputStreamReader(exchange.getRequestBody()))
                .lines().collect(Collectors.joining());
            String[] params = body.split("&");
            String email = "", password = "";
            for (String p : params) {
                if (p.startsWith("email=")) email = p.substring(6).replace("%40", "@");
                if (p.startsWith("password=")) password = p.substring(9);
            }
            String response;
            try (Connection conn = DatabaseConnection.getConnection()) {
                PreparedStatement stmt = conn.prepareStatement(
                    "SELECT user_id, full_name, country FROM users WHERE email=? AND password_hash=?");
                stmt.setString(1, email);
                stmt.setString(2, password);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    String name = rs.getString("full_name");
                    String country = rs.getString("country");
                    response = "<html><body style='font-family:Arial;background:#141414;color:white;padding:40px'>" +
                        "<h2 style='color:#e50914'>Welcome, " + name + "!</h2>" +
                        "<p>Country: " + country + "</p>" +
                        "<a style='color:#e50914' href='/browse'>Browse Content</a> | " +
                        "<a style='color:#e50914' href='/dashboard'>My Dashboard</a> | " +
                        "<a style='color:#e50914' href='/analytics'>Admin Analytics</a> | " +
                        "<a style='color:#e50914' href='/doLogout'>Logout</a>" +
                        "</body></html>";
                } else {
                    response = "<html><body style='font-family:Arial;background:#141414;color:white;padding:40px'>" +
                        "<h2 style='color:#e50914'>Login Failed</h2>" +
                        "<p>Invalid email or password.</p>" +
                        "<a style='color:#e50914' href='/login.html'>Try again</a>" +
                        "</body></html>";
                }
            } catch (SQLException e) {
                response = "<h2>Database Error</h2><p>" + e.getMessage() + "</p>";
            }
            byte[] bytes = response.getBytes();
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.getResponseBody().close();
        }
    }
}
