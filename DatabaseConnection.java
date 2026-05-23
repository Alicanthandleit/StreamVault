import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/streamvault";
    private static final String USER = "root";
    private static final String PASSWORD = "1234";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {
        System.out.println("Testing StreamVault database connection...");
        try (Connection conn = getConnection()) {
            System.out.println("SUCCESS: Connected to database!");
            System.out.println("Database: " + conn.getCatalog());
            System.out.println("Server version: " + 
                conn.getMetaData().getDatabaseProductVersion());
        } catch (SQLException e) {
            System.out.println("FAILED: " + e.getMessage());
        }
    }
}