import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.sql.*;
import java.util.stream.Collectors;

public class RegisterHandler implements HttpHandler {
    public void handle(HttpExchange exchange) throws IOException {
        if (exchange.getRequestMethod().equals("POST")) {
            String body = new BufferedReader(new InputStreamReader(exchange.getRequestBody()))
                .lines().collect(Collectors.joining());
            String[] params = body.split("&");
            String name = "", email = "", password = "", plan = "";
            for (String p : params) {
                if (p.startsWith("name=")) name = p.substring(5).replace("+", " ");
                if (p.startsWith("email=")) email = p.substring(6).replace("%40", "@");
                if (p.startsWith("password=")) password = p.substring(9);
                if (p.startsWith("plan=")) plan = p.substring(5);
            }

            String response;
            Connection conn = null;
            try {
                conn = DatabaseConnection.getConnection();
                conn.setAutoCommit(false);

                // Step 1: Insert the new user
                PreparedStatement insertUser = conn.prepareStatement(
                    "INSERT INTO users (full_name, email, password_hash, country, join_date, is_active) " +
                    "VALUES (?, ?, ?, 'UAE', CURDATE(), 1)",
                    Statement.RETURN_GENERATED_KEYS);
                insertUser.setString(1, name);
                insertUser.setString(2, email);
                insertUser.setString(3, password);
                insertUser.executeUpdate();

                ResultSet keys = insertUser.getGeneratedKeys();
                keys.next();
                int newUserId = keys.getInt(1);

                // Step 2: Look up the plan_id by name (case-insensitive)
                PreparedStatement lookupPlan = conn.prepareStatement(
                    "SELECT plan_id FROM subscription_plans WHERE LOWER(plan_name) = LOWER(?) LIMIT 1");
                lookupPlan.setString(1, plan);
                ResultSet planRs = lookupPlan.executeQuery();

                if (planRs.next()) {
                    int planId = planRs.getInt("plan_id");

                    // Step 3: Insert the subscription record
                    PreparedStatement insertSub = conn.prepareStatement(
                        "INSERT INTO subscriptions (user_id, plan_id, start_date, status, auto_renew) " +
                        "VALUES (?, ?, CURDATE(), 'active', 1)");
                    insertSub.setInt(1, newUserId);
                    insertSub.setInt(2, planId);
                    insertSub.executeUpdate();
                }
                // If plan not found — skip subscription insert, still show success

                conn.commit();

                response = "<html><body style='font-family:Arial;background:#141414;color:white;padding:40px'>" +
                    "<h2 style='color:#e50914'>Registration Successful!</h2>" +
                    "<p>Welcome, " + name + "! Your plan: " + plan + "</p>" +
                    "<a style='color:#e50914' href='/login.html'>Login here</a>" +
                    "</body></html>";

            } catch (SQLException e) {
                if (conn != null) {
                    try { conn.rollback(); } catch (SQLException ex) { /* ignore */ }
                }
                response = "<html><body style='font-family:Arial;background:#141414;color:white;padding:40px'>" +
                    "<h2 style='color:#e50914'>Registration Failed</h2>" +
                    "<p>" + e.getMessage() + "</p>" +
                    "<a style='color:#e50914' href='/register.html'>Back</a>" +
                    "</body></html>";
            } finally {
                if (conn != null) {
                    try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ex) { /* ignore */ }
                }
            }

            byte[] bytes = response.getBytes();
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.getResponseBody().close();
        }
    }
}
