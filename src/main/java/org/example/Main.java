import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/api/sentiment", Main::handleRequest);
        server.start();

        System.out.println("Server started on port 8080");
    }

    private static void handleRequest(HttpExchange exchange) throws IOException {
        URI uri = exchange.getRequestURI();
        String query = uri.getQuery(); // text=hello
        String text = "";

        if (query != null && query.startsWith("text=")) {
            text = URLDecoder.decode(query.substring(5), StandardCharsets.UTF_8);
        }

        String sentiment = analyzeSentiment(text);
        String response = "{\"sentiment\": \"" + sentiment + "\"}";

        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, response.length());

        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    private static String analyzeSentiment(String text) {
        if (text.toLowerCase().contains("hello") ||
                text.toLowerCase().contains("good")) {
            return "positive";
        }
        return "neutral";
    }
}
