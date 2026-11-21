# CSC8104 implementation status

This package is a Java-only Quarkus implementation draft aligned to the public CSC8104 2026/27 coursework specification and Hotel user stories.

## Implemented in this package
- Hotel-service Customer, Hotel and Booking JPA entities and relationships.
- Customer and Hotel create/list operations.
- Booking create/list/list-by-customer/cancel operations.
- Suggested Hotel-story validation and uniqueness constraints.
- Part 2 customer/hotel deletion with JPA cascade deletion of bookings.
- Separate non-entity GuestBooking request bean and GuestBookingRestService with manual UserTransaction begin/commit/rollback.
- Part 3 TravelAgent aggregate API code with configurable REST clients and compensating cancellation attempts.
- Swagger/OpenAPI enabled and initial REST Assured tests.

## Not yet a final submission
1. The university says the work must be built on its Contacts-Swagger Quickstart release v1.0.4. This package does not contain the full original Quickstart archive, its original contact example and web resources, the `.mvn` Maven Wrapper directory, or `mvnw` / `mvnw.cmd`. The `.s2i/environment` deployment file and the Quickstart H2 `Application.java` entry point are included. Merge these source files into your own university private repository's starter project; do not replace that project with this package.
2. The TravelAgent adapter assumes peer APIs use `POST /bookings`, `DELETE /bookings/{id}`, JSON fields `customer.id`, `taxi.id` or `flight.id`, `date`, and return a JSON `id`. Confirm every assumption against the actual Taxi and Flight Swagger pages and update DTOs/paths if needed.
3. Set the deployed Taxi and Flight URLs and the permanent TravelAgent customer IDs in each peer service before Part 3 can be tested. The current localhost URLs are placeholders.
4. The POM XML and ZIP archive were structurally checked, but the package has not been compiled or executed with Maven because Maven is not installed in the build environment. Run the tests locally and fix any build/runtime issues before relying on it.
5. OpenShift deployment must be completed against your own Red Hat Developer Sandbox and private GitHub repository. The coursework tutorial requires preserving `.mvn` and `.s2i` folders. For Part 3, follow the official database URL and `Application.java` changes described in the specification/tutorial.
6. The TravelAgent cancellation flow handles remote booking creation failures by attempting compensating deletes, but compensation failure needs to be inspected and demonstrated in tests. Add tests for successful aggregate booking, each failure point, and remote service/network unavailability using mocks or a controlled test service.
7. Confirm exact assessment requirements and any changes posted by the module team on Canvas before submission.

## Important academic practice
Understand each class, annotation, transaction boundary, API response and test. The coursework requires an individual demonstration and reflection; do not submit code you cannot explain or have not personally verified.
