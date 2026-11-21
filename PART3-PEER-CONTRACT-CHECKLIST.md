# Part 3 peer API contract checklist

Before using TravelAgent, check each peer's deployed Swagger UI and confirm:

- Base URL (HTTPS route).
- Customer ID created once for the TravelAgent in that peer service.
- `POST /bookings` exact JSON request schema and required fields.
- `POST /bookings` success status and exact response shape containing booking ID.
- `DELETE /bookings/{id}` path and success status.
- Error status codes for invalid commodity/date, unavailable service, timeout and duplicate booking.
- Whether the base paths are prefixed (for example `/api/bookings`) rather than `/bookings`.

Update `TaxiBookingClient`, `FlightBookingClient`, `RemoteBookingRequest`, `RemoteBookingResponse`, and `application.properties` to match the actual peer contracts. Do not guess these values.
