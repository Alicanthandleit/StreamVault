import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.sql.*;

public class AnalyticsHandler implements HttpHandler {
    public void handle(HttpExchange exchange) throws IOException {
        StringBuilder html = new StringBuilder();
        html.append("<html><head><title>StreamVault - Admin Analytics</title></head><body>");
        html.append("<h1>Admin Analytics</h1>");
        try (Connection conn = DatabaseConnection.getConnection()) {

            // Top rated content
            html.append("<h2>Top Rated Content</h2>");
            String sql1 = "SELECT ci.title, ci.type, " +
                "ROUND(AVG(r.rating), 2) as avg_rating, COUNT(r.review_id) as total_reviews " +
                "FROM reviews r JOIN content_items ci ON r.content_id = ci.content_id " +
                "GROUP BY ci.content_id ORDER BY avg_rating DESC LIMIT 5";
            ResultSet rs1 = conn.createStatement().executeQuery(sql1);
            html.append("<table border='1' cellpadding='8'>");
            html.append("<tr><th>Title</th><th>Type</th><th>Avg Rating</th><th>Reviews</th></tr>");
            while (rs1.next()) {
                html.append("<tr><td>").append(rs1.getString("title")).append("</td>")
                    .append("<td>").append(rs1.getString("type")).append("</td>")
                    .append("<td>").append(rs1.getDouble("avg_rating")).append("</td>")
                    .append("<td>").append(rs1.getInt("total_reviews")).append("</td></tr>");
            }
            html.append("</table>");

            // Revenue by plan
            html.append("<h2>Revenue by Subscription Plan</h2>");
            String sql2 = "SELECT sp.plan_name, COUNT(s.subscription_id) as subscribers, " +
                "SUM(p.amount) as total_revenue " +
                "FROM payments p " +
                "JOIN subscriptions s ON p.subscription_id = s.subscription_id " +
                "JOIN subscription_plans sp ON s.plan_id = sp.plan_id " +
                "GROUP BY sp.plan_id ORDER BY total_revenue DESC";
            ResultSet rs2 = conn.createStatement().executeQuery(sql2);
            html.append("<table border='1' cellpadding='8'>");
            html.append("<tr><th>Plan</th><th>Subscribers</th><th>Total Revenue</th></tr>");
            while (rs2.next()) {
                html.append("<tr><td>").append(rs2.getString("plan_name")).append("</td>")
                    .append("<td>").append(rs2.getInt("subscribers")).append("</td>")
                    .append("<td>$").append(rs2.getDouble("total_revenue")).append("</td></tr>");
            }
            html.append("</table>");

            // Most watched content
            html.append("<h2>Most Watched Content</h2>");
            String sql3 = "SELECT ci.title, COUNT(wh.history_id) as watch_count " +
                "FROM watch_history wh JOIN content_items ci ON wh.content_id = ci.content_id " +
                "GROUP BY ci.content_id ORDER BY watch_count DESC LIMIT 5";
            ResultSet rs3 = conn.createStatement().executeQuery(sql3);
            html.append("<table border='1' cellpadding='8'>");
            html.append("<tr><th>Title</th><th>Watch Count</th></tr>");
            while (rs3.next()) {
                html.append("<tr><td>").append(rs3.getString("title")).append("</td>")
                    .append("<td>").append(rs3.getInt("watch_count")).append("</td></tr>");
            }
            html.append("</table>");

        } catch (SQLException e) {
            html.append("<p>Error: ").append(e.getMessage()).append("</p>");
        }
        html.append("<br><a href='/browse.html'>Back to Browse</a>");
        html.append("</body></html>");
        byte[] bytes = html.toString().getBytes();
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.getResponseBody().close();
    }
}