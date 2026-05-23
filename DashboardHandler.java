import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.sql.*;

public class DashboardHandler implements HttpHandler {
    public void handle(HttpExchange exchange) throws IOException {
        StringBuilder html = new StringBuilder();
        html.append("<html><head><title>StreamVault - My Dashboard</title></head><body>");
        html.append("<h1>My Dashboard</h1>");

        try (Connection conn = DatabaseConnection.getConnection()) {

            // Recent watch history
            html.append("<h2>Recent Watch History</h2>");
            String sql1 = "SELECT ci.title, ci.type, wh.watch_date, wh.progress_pct, wh.completed " +
                "FROM watch_history wh " +
                "JOIN content_items ci ON wh.content_id = ci.content_id " +
                "ORDER BY wh.watch_date DESC LIMIT 10";
            ResultSet rs1 = conn.createStatement().executeQuery(sql1);
            html.append("<table border='1' cellpadding='8'>");
            html.append("<tr><th>Title</th><th>Type</th><th>Date Watched</th><th>Progress %</th><th>Completed</th></tr>");
            while (rs1.next()) {
                html.append("<tr><td>").append(rs1.getString("title")).append("</td>")
                    .append("<td>").append(rs1.getString("type")).append("</td>")
                    .append("<td>").append(rs1.getString("watch_date")).append("</td>")
                    .append("<td>").append(rs1.getDouble("progress_pct")).append("%</td>")
                    .append("<td>").append(rs1.getInt("completed") == 1 ? "Yes" : "No").append("</td></tr>");
            }
            html.append("</table>");

            // Active subscriptions
            html.append("<h2>Active Subscriptions</h2>");
            String sql2 = "SELECT u.full_name, sp.plan_name, sp.monthly_price, " +
                "s.start_date, s.end_date, s.status " +
                "FROM subscriptions s " +
                "JOIN users u ON s.user_id = u.user_id " +
                "JOIN subscription_plans sp ON s.plan_id = sp.plan_id " +
                "WHERE s.status = 'active' LIMIT 5";
            ResultSet rs2 = conn.createStatement().executeQuery(sql2);
            html.append("<table border='1' cellpadding='8'>");
            html.append("<tr><th>User</th><th>Plan</th><th>Price/Month</th><th>Start</th><th>End</th><th>Status</th></tr>");
            while (rs2.next()) {
                html.append("<tr><td>").append(rs2.getString("full_name")).append("</td>")
                    .append("<td>").append(rs2.getString("plan_name")).append("</td>")
                    .append("<td>$").append(rs2.getDouble("monthly_price")).append("</td>")
                    .append("<td>").append(rs2.getString("start_date")).append("</td>")
                    .append("<td>").append(rs2.getString("end_date")).append("</td>")
                    .append("<td>").append(rs2.getString("status")).append("</td></tr>");
            }
            html.append("</table>");

        } catch (SQLException e) {
            html.append("<p>Error: ").append(e.getMessage()).append("</p>");
        }

        html.append("<br><a href='/browse.html'>Browse Content</a> | <a href='/analytics'>Admin Analytics</a>");
        html.append("</body></html>");
        byte[] bytes = html.toString().getBytes();
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.getResponseBody().close();
    }
}