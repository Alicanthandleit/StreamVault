import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.sql.*;

public class PlayHandler implements HttpHandler {
    public void handle(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();
        String contentId = "0";
        if (query != null) {
            for (String p : query.split("&")) {
                if (p.startsWith("content_id=")) contentId = p.substring(11);
            }
        }

        String response;
        try (Connection conn = DatabaseConnection.getConnection()) {

            // Look up the content title for the confirmation message
            PreparedStatement titleStmt = conn.prepareStatement(
                "SELECT title FROM content_items WHERE content_id = ?");
            titleStmt.setInt(1, Integer.parseInt(contentId));
            ResultSet titleRs = titleStmt.executeQuery();
            String title = titleRs.next() ? titleRs.getString("title") : "Unknown Title";

            // Insert into watch_history — user_id=1 hardcoded for demo (no session exists)
            PreparedStatement insertStmt = conn.prepareStatement(
                "INSERT INTO watch_history (user_id, content_id, episode_id, watch_date, progress_pct, device_type, completed) " +
                "VALUES (1, ?, NULL, NOW(), 50, 'Demo Browser', 0)");
            insertStmt.setInt(1, Integer.parseInt(contentId));
            insertStmt.executeUpdate();

            response = "<html><body style='font-family:Arial;background:#141414;color:white;padding:40px'>" +
                "<h2 style='color:#e50914'>Now Playing: " + title + "</h2>" +
                "<p>Watch session recorded in the database.</p>" +
                "<p style='color:#aaa;font-size:14px'>" +
                "user_id=1 | content_id=" + contentId +
                " | progress_pct=50 | device_type=Demo Browser | completed=0" +
                "</p>" +
                "<br><a style='color:#e50914' href='/browse'>Back to Browse</a> | " +
                "<a style='color:#e50914' href='/dashboard'>My Dashboard</a>" +
                "</body></html>";

        } catch (SQLException e) {
            response = "<html><body style='font-family:Arial;background:#141414;color:white;padding:40px'>" +
                "<h2 style='color:#e50914'>Error</h2>" +
                "<p>" + e.getMessage() + "</p>" +
                "<a style='color:#e50914' href='/browse'>Back to Browse</a>" +
                "</body></html>";
        }

        byte[] bytes = response.getBytes();
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.getResponseBody().close();
    }
}
