import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/** REST API for the Zoo Ticket Booking System. */
public class Main {
    private static final BookingService service = new BookingService();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", Main::handle);
        server.start();
        System.out.println("Zoo API running at http://localhost:8080");
    }

    private static void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();
        try {
            if (path.equals("/tickets") && method.equals("GET")) {
                send(ex, 200, String.format("{\"adult\":%d,\"child\":%d,\"dailyCapacity\":%d}",
                    BookingService.ADULT_PRICE, BookingService.CHILD_PRICE, BookingService.DAILY_CAPACITY));
            } else if (path.equals("/bookings") && method.equals("POST")) {
                String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                Map<String, String> in = Json.parse(body);
                Booking b = service.book(in.get("name"), in.get("visitDate"), in.get("adults"), in.get("children"));
                send(ex, 201, b.toJson());
            } else if (path.equals("/bookings") && method.equals("GET")) {
                send(ex, 200, service.all().stream().map(Booking::toJson).collect(Collectors.joining(",", "[", "]")));
            } else if (path.matches("/bookings/\\d{1,9}") && (method.equals("GET") || method.equals("DELETE"))) {
                int id = Integer.parseInt(path.substring("/bookings/".length()));
                Booking b = method.equals("GET") ? service.find(id) : service.cancel(id);
                if (b == null) send(ex, 404, error("booking not found"));
                else send(ex, 200, b.toJson());
            } else {
                send(ex, 404, error("route not found"));
            }
        } catch (IllegalArgumentException e) {
            send(ex, 400, error(e.getMessage()));
        }
    }

    private static String error(String message) {
        return "{\"error\":\"" + Json.escape(message) + "\"}";
    }

    private static void send(HttpExchange ex, int code, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }
}
