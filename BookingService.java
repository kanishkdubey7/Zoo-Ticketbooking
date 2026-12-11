import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

/** Business rules. Bookings are kept in memory. */
public class BookingService {
    static final int ADULT_PRICE = 100;
    static final int CHILD_PRICE = 50;
    static final int DAILY_CAPACITY = 200;

    private final Map<Integer, Booking> bookings = new LinkedHashMap<>();
    private int nextId = 1;

    synchronized Booking book(String name, String date, String adultsText, String childrenText) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name is required");

        LocalDate visitDate;
        try {
            visitDate = LocalDate.parse(date == null ? "" : date);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("visitDate must be YYYY-MM-DD");
        }
        if (visitDate.isBefore(LocalDate.now())) throw new IllegalArgumentException("visitDate cannot be in the past");

        int adults = count(adultsText, "adults");
        int children = count(childrenText, "children");
        if (adults + children == 0) throw new IllegalArgumentException("book at least one ticket");
        if (adults + children > available(visitDate)) throw new IllegalArgumentException("not enough tickets for this date");

        Booking b = new Booking(nextId++, name.trim(), visitDate, adults, children);
        bookings.put(b.id, b);
        return b;
    }

    private int count(String text, String field) {
        if (text == null) return 0;
        try {
            int n = Integer.parseInt(text);
            if (n >= 0 && n <= DAILY_CAPACITY) return n;
        } catch (NumberFormatException ignored) {
            // handled below
        }
        throw new IllegalArgumentException(field + " must be a whole number from 0 to " + DAILY_CAPACITY);
    }

    synchronized int available(LocalDate date) {
        int sold = 0;
        for (Booking b : bookings.values()) {
            if (b.visitDate.equals(date) && b.status.equals("CONFIRMED")) sold += b.adults + b.children;
        }
        return DAILY_CAPACITY - sold;
    }

    synchronized List<Booking> all() {
        return new ArrayList<>(bookings.values());
    }

    synchronized Booking find(int id) {
        return bookings.get(id);
    }

    synchronized Booking cancel(int id) {
        Booking b = bookings.get(id);
        if (b != null) b.status = "CANCELLED";
        return b;
    }
}
