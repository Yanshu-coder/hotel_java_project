# Part 3 integration changes made

Based on the supplied Taxi and Flight OpenAPI files:

- Taxi booking uses `POST /bookings` and cancellation uses `DELETE /bookings/{id}`.
- The Taxi booking request contains nested `customer`, `taxi`, and `bookingDate` fields.
- The adapter now fetches the configured Taxi customer (`GET /customers/{id}`) and selected taxi (`GET /taxis/{id}`) before creating the booking. It copies the actual returned fields into the nested request rather than sending hard-coded sample details.
- Flight booking uses `POST /bookings` with `customerId` and `flightId`; cancellation uses `DELETE /bookings/{id}`.
- Taxi and Flight base URLs and peer customer IDs can be overridden with environment variables.

## Still required before submission

1. Confirm `TAXI_CUSTOMER_ID` and `FLIGHT_CUSTOMER_ID` refer to real existing peer-service customers.
2. Confirm the peer Flight POST `/bookings` response actually returns a JSON body with an `id`. Its supplied OpenAPI document declares the 201 response but does not document a response body schema. The current adapter expects `id` in the JSON response; if the deployed service returns an empty body, its response handling must be adjusted using that service's actual response/Location header.
3. Run `mvn test` locally and resolve any build/test failures. Maven was not available in this execution environment, so this ZIP has not been compiled or tested here.
4. Test successful TravelAgent booking, Taxi failure, Flight failure, Hotel failure, compensation failures, retrieval and cancellation against live peer services.
5. Merge into the official university v1.0.4 Quickstart repository; this ZIP does not contain the full original Quickstart wrapper and starter resources. Complete OpenShift deployment separately.
