import java.time.LocalDate;

/** One zoo ticket booking. */
public class Booking {
    final int id;
    final String name;
    final LocalDate visitDate;
    final int adults;
    final int children;
    String status = "CONFIRMED";

    Booking(int id, String name, LocalDate visitDate, int adults, int children) {
        this.id = id;
        this.name = name;
        this.visitDate = visitDate;
        this.adults = adults;
        this.children = children;
    }

    int total() {
        return adults * BookingService.ADULT_PRICE + children * BookingService.CHILD_PRICE;
    }

    String toJson() {
        return String.format(
            "{\"id\":%d,\"name\":\"%s\",\"visitDate\":\"%s\",\"adults\":%d,\"children\":%d,\"total\":%d,\"status\":\"%s\"}",
            id, Json.escape(name), visitDate, adults, children, total(), status);
    }
}
