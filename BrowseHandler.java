import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BrowseHandler implements HttpHandler {
    public void handle(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();
        String genre = "", search = "";
        if (query != null) {
            for (String p : query.split("&")) {
                if (p.startsWith("genre=")) genre = p.substring(6);
                if (p.startsWith("search=")) search = p.substring(7).replace("+", " ");
            }
        }

        StringBuilder html = new StringBuilder();
        html.append("<html><head><title>StreamVault - Browse</title></head><body>");
        html.append("<h1>Browse Content</h1>");
        html.append("<form method='get' action='/browse'>");
        html.append("Search: <input name='search' value='").append(search).append("'> ");
        html.append("Genre: <select name='genre'><option value=''>All</option>");
        html.append("<option value='Action'>Action</option><option value='Drama'>Drama</option>");
        html.append("<option value='Comedy'>Comedy</option><option value='Thriller'>Thriller</option>");
        html.append("</select> <button type='submit'>Filter</button></form><hr>");

        try (Connection conn = DatabaseConnection.getConnection()) {

            // Build query with optional filters — PreparedStatement used for all user input
            String baseSql = "SELECT ci.content_id, ci.title, ci.type, ci.release_year, " +
                "GROUP_CONCAT(g.name) as genres " +
                "FROM content_items ci " +
                "LEFT JOIN content_genre cg ON ci.content_id = cg.content_id " +
                "LEFT JOIN genres g ON cg.genre_id = g.genre_id " +
                "WHERE 1=1 ";

            List<String> paramValues = new ArrayList<>();

            if (!search.isEmpty()) {
                baseSql += "AND ci.title LIKE ? ";
                paramValues.add("%" + search + "%");
            }
            if (!genre.isEmpty()) {
                baseSql += "AND g.name = ? ";
                paramValues.add(genre);
            }

            baseSql += "GROUP BY ci.content_id LIMIT 20";

            PreparedStatement stmt = conn.prepareStatement(baseSql);
            for (int i = 0; i < paramValues.size(); i++) {
                stmt.setString(i + 1, paramValues.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            html.append("<table border='1' cellpadding='8'>");
            html.append("<tr><th>Title</th><th>Type</th><th>Year</th><th>Genres</th><th>Action</th></tr>");
            while (rs.next()) {
                int contentId = rs.getInt("content_id");
                html.append("<tr><td>").append(rs.getString("title")).append("</td>")
                    .append("<td>").append(rs.getString("type")).append("</td>")
                    .append("<td>").append(rs.getInt("release_year")).append("</td>")
                    .append("<td>").append(rs.getString("genres")).append("</td>")
                    .append("<td><a href='/doPlay?content_id=").append(contentId)
                    .append("'>&#9654; Play Now</a></td></tr>");
            }
            html.append("</table>");

        } catch (SQLException e) {
            html.append("<p>Error: ").append(e.getMessage()).append("</p>");
        }

        html.append("<br><a href='/dashboard'>My Dashboard</a> | <a href='/doLogout'>Logout</a>");
        html.append("</body></html>");
        byte[] bytes = html.toString().getBytes();
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.getResponseBody().close();
    }
}
