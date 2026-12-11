# Zoo Ticket Booking System

Java REST API using only the JDK (JDK 11 or newer).

## Run
    javac -d out src/*.java
    java -cp out Main

## Test in Postman
Import `Zoo.postman_collection.json`, then run the requests.

| Method | URL | Purpose |
|---|---|---|
| GET | /tickets | Prices and daily capacity |
| POST | /bookings | Book tickets |
| GET | /bookings | List bookings |
| GET | /bookings/{id} | View one booking |
| DELETE | /bookings/{id} | Cancel a booking |

Sample POST body:

    {"name":"Asha","visitDate":"2027-01-15","adults":2,"children":1}

## Files
- Main.java: API server and routes
- BookingService.java: validation, capacity, cancel
- Booking.java: booking model
- Json.java: small JSON helper

Data is held in memory, so it resets when the server restarts.
