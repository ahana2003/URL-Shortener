import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.HashMap;
import java.util.Scanner;

public class UrlShortenerServer {
    private static HashMap<String, String> urlMap = new HashMap<>();
    private static int counter = 1000;

    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);
        HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);

        // Handler for redirecting short URLs
        server.createContext("/", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                URI uri = exchange.getRequestURI();
                String path = uri.getPath().substring(1); // remove starting "/"
                String originalUrl = urlMap.get(path);

                if (originalUrl != null) {
                    exchange.getResponseHeaders().add("Location", originalUrl);
                    exchange.sendResponseHeaders(302, -1); // redirect
                } else {
                    String response = "Short URL not found!";
                    exchange.sendResponseHeaders(404, response.getBytes().length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(response.getBytes());
                    os.close();
                }
            }
        });

        server.start();
        System.out.println("Server running at http://localhost:8000");

        while (true) {
            System.out.println("\n1. Shorten a URL");
            System.out.println("2. Exit");
            System.out.print("Choose option: ");
            String option = scanner.nextLine();

            if ("1".equals(option)) {
                System.out.print("Enter long URL: ");
                String longUrl = scanner.nextLine();
                counter++;
                String shortCode = "url" + counter;
                urlMap.put(shortCode, longUrl);
                System.out.println("Short URL: http://localhost:8000/" + shortCode);
            } else if ("2".equals(option)) {
                System.out.println("Exiting...");
                server.stop(0);
                break;
            } else {
                System.out.println("Invalid option!");
            }
        }
        scanner.close();
    }
}