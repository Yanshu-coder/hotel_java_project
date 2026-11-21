
package uk.ac.newcastle.enterprisemiddleware.hotel;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class HotelResourceTest {

    // ---------------- HELPER METHODS ----------------

    private String customer(String email) {
        return given()
                .contentType("application/json")
                .body("{\"name\":\"Asha\",\"email\":\"" + email
                        + "\",\"phoneNumber\":\"07123456789\"}")
                .when()
                .post("/customers")
                .then()
                .statusCode(201)
                .extract()
                .path("id")
                .toString();
    }

    private String hotel(String phone) {
        return given()
                .contentType("application/json")
                .body("{\"name\":\"Hilton\",\"phoneNumber\":\""
                        + phone + "\",\"postcode\":\"AB1234\"}")
                .when()
                .post("/hotels")
                .then()
                .statusCode(201)
                .extract()
                .path("id")
                .toString();
    }

    // ---------------- CUSTOMER TESTS ----------------

    @Test
    public void createAndListCustomer() {
        String email = "customer-" + System.nanoTime() + "@example.org";

        customer(email);

        given()
                .when()
                .get("/customers")
                .then()
                .statusCode(200)
                .body("email", hasItem(email));
    }

    @Test
    public void rejectInvalidCustomer() {
        given()
                .contentType("application/json")
                .body("{\"name\":\"Asha Patel\",\"email\":\"bad-email\",\"phoneNumber\":\"123\"}")
                .when()
                .post("/customers")
                .then()
                .statusCode(400);
    }

    @Test
    public void rejectDuplicateEmail() {
        String email = "duplicate-" + System.nanoTime() + "@example.org";

        customer(email);

        given()
                .contentType("application/json")
                .body("{\"name\":\"Asha\",\"email\":\"" + email
                        + "\",\"phoneNumber\":\"07123456780\"}")
                .when()
                .post("/customers")
                .then()
                .statusCode(409);
    }

    // ---------------- HOTEL TESTS ----------------

    @Test
    public void createHotelAndRejectInvalidHotel() {
        String phone = "07123"
                + String.format("%06d", System.nanoTime() % 1000000);

        hotel(phone);

        given()
                .contentType("application/json")
                .body("{\"name\":\"Hotel 1\",\"phoneNumber\":\"123\",\"postcode\":\"ABC\"}")
                .when()
                .post("/hotels")
                .then()
                .statusCode(400);
    }

    // ---------------- BOOKING TESTS ----------------

    @Test
    public void createListAndCancelBooking() {
        String c = customer("booking-" + System.nanoTime() + "@example.org");

        String h = hotel("07234"
                + String.format("%06d", System.nanoTime() % 1000000));

        String date = LocalDate.now().plusDays(10).toString();

        String id = given()
                .contentType("application/json")
                .body("{\"customer\":{\"id\":" + c
                        + "},\"hotel\":{\"id\":" + h
                        + "},\"date\":\"" + date + "\"}")
                .when()
                .post("/bookings")
                .then()
                .statusCode(201)
                .extract()
                .path("id")
                .toString();

        given()
                .when()
                .get("/customers/" + c + "/bookings")
                .then()
                .statusCode(200)
                .body("id", hasItem(Integer.valueOf(id)));

        given()
                .when()
                .delete("/bookings/" + id)
                .then()
                .statusCode(204);
    }

    @Test
    public void rejectDuplicateHotelDate() {
        String c = customer("unique-" + System.nanoTime() + "@example.org");

        String h = hotel("07345"
                + String.format("%06d", System.nanoTime() % 1000000));

        String date = LocalDate.now().plusDays(20).toString();

        String body = "{\"customer\":{\"id\":" + c
                + "},\"hotel\":{\"id\":" + h
                + "},\"date\":\"" + date + "\"}";

        given()
                .contentType("application/json")
                .body(body)
                .when()
                .post("/bookings")
                .then()
                .statusCode(201);

        given()
                .contentType("application/json")
                .body(body)
                .when()
                .post("/bookings")
                .then()
                .statusCode(409);
    }

    @Test
    public void deleteMissingBookingReturns404() {
        given()
                .when()
                .delete("/bookings/99999999")
                .then()
                .statusCode(404);
    }

    // ---------------- CASCADING DELETION TESTS ----------------

    @Test
    public void cascadeDeleteCustomerRemovesBookings() {
        String c = customer("cascade-" + System.nanoTime() + "@example.org");

        String h = hotel("07456"
                + String.format("%06d", System.nanoTime() % 1000000));

        String date = LocalDate.now().plusDays(30).toString();

        given()
                .contentType("application/json")
                .body("{\"customer\":{\"id\":" + c
                        + "},\"hotel\":{\"id\":" + h
                        + "},\"date\":\"" + date + "\"}")
                .when()
                .post("/bookings")
                .then()
                .statusCode(201);

        given()
                .when()
                .delete("/customers/" + c)
                .then()
                .statusCode(204);

        given()
                .when()
                .get("/bookings")
                .then()
                .statusCode(200)
                .body("findAll { it.customer.id == " + c + " }", hasSize(0));
    }

    @Test
    public void cascadeDeleteHotelRemovesBookings() {
        String c = customer("cascadehotel-" + System.nanoTime() + "@example.org");

        String h = hotel("07789"
                + String.format("%06d", System.nanoTime() % 1000000));

        String date = LocalDate.now().plusDays(60).toString();

        given()
                .contentType("application/json")
                .body("{\"customer\":{\"id\":" + c
                        + "},\"hotel\":{\"id\":" + h
                        + "},\"date\":\"" + date + "\"}")
                .when()
                .post("/bookings")
                .then()
                .statusCode(201);

        given()
                .when()
                .delete("/hotels/" + h)
                .then()
                .statusCode(204);

        given()
                .when()
                .get("/bookings")
                .then()
                .statusCode(200)
                .body("findAll { it.hotel.id == " + h + " }", hasSize(0));
    }

    // ---------------- GUEST BOOKING TRANSACTION TESTS ----------------

    @Test
    public void guestBookingCreatesCustomerAndBookingAtomically() {
        String email = "guest-" + System.nanoTime() + "@example.org";

        String h = hotel("07567"
                + String.format("%06d", System.nanoTime() % 1000000));

        String date = LocalDate.now().plusDays(45).toString();

        given()
                .contentType("application/json")
                .body("{\"customer\":{\"name\":\"Guest\",\"email\":\""
                        + email
                        + "\",\"phoneNumber\":\"07123456780\"},"
                        + "\"booking\":{\"hotel\":{\"id\":" + h
                        + "},\"date\":\"" + date + "\"}}")
                .when()
                .post("/guest-bookings")
                .then()
                .statusCode(201)
                .body("id", notNullValue());

        given()
                .when()
                .get("/customers")
                .then()
                .statusCode(200)
                .body("email", hasItem(email));
    }

    @Test
    public void guestBookingRollsBackCustomerWhenBookingInvalid() {
        String email = "rollback-" + System.nanoTime() + "@example.org";

        String h = hotel("07678"
                + String.format("%06d", System.nanoTime() % 1000000));

        String date = LocalDate.now().minusDays(1).toString();

        given()
                .contentType("application/json")
                .body("{\"customer\":{\"name\":\"Rollback\",\"email\":\""
                        + email
                        + "\",\"phoneNumber\":\"07123456781\"},"
                        + "\"booking\":{\"hotel\":{\"id\":" + h
                        + "},\"date\":\"" + date + "\"}}")
                .when()
                .post("/guest-bookings")
                .then()
                .statusCode(400);

        given()
                .when()
                .get("/customers")
                .then()
                .statusCode(200)
                .body("email", not(hasItem(email)));
    }

    // ---------------- ADDITIONAL ROLLBACK TESTS ----------------

    @Test
    public void guestBookingRollsBackWhenHotelDoesNotExist() {
        String email = "missinghotel-" + System.nanoTime() + "@example.org";

        String date = LocalDate.now().plusDays(15).toString();

        String request = "{\"customer\":{\"name\":\"Guest\",\"email\":\"" + email
                + "\",\"phoneNumber\":\"07123456782\"},"
                + "\"booking\":{\"hotel\":{\"id\":99999999},"
                + "\"date\":\"" + date + "\"}}";

        given()
                .contentType("application/json")
                .body(request)
                .when()
                .post("/guest-bookings")
                .then()
                .statusCode(400);

        given()
                .when()
                .get("/customers")
                .then()
                .statusCode(200)
                .body("email", not(hasItem(email)));
    }

    @Test
    public void guestBookingRejectsDuplicateCustomerEmail() {
        String email = "duplicateguest-" + System.nanoTime() + "@example.org";

        // Create an existing customer first.
        customer(email);

        String hotelId = hotel("07890"
                + String.format("%06d", System.nanoTime() % 1000000));

        String date = LocalDate.now().plusDays(25).toString();

        String request = "{\"customer\":{\"name\":\"Guest\",\"email\":\"" + email
                + "\",\"phoneNumber\":\"07123456783\"},"
                + "\"booking\":{\"hotel\":{\"id\":" + hotelId
                + "},\"date\":\"" + date + "\"}}";

        given()
                .contentType("application/json")
                .body(request)
                .when()
                .post("/guest-bookings")
                .then()
                .statusCode(400);

        // The original customer must still exist exactly once.
        given()
                .when()
                .get("/customers")
                .then()
                .statusCode(200)
                .body("findAll { it.email == '" + email + "' }", hasSize(1));
    }
}
