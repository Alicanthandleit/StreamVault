import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;

public class LogoutHandler implements HttpHandler {
    public void handle(HttpExchange exchange) throws IOException {
        String response = "<html><body style='font-family:Arial;background:#141414;color:white;padding:40px'>" +
            "<h2 style='color:#e50914'>You have been logged out.</h2>" +
            "<a style='color:#e50914' href='/login.html'>Back to Login</a>" +
            "</body></html>";
        byte[] bytes = response.getBytes();
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.getResponseBody().close();
    }
}
