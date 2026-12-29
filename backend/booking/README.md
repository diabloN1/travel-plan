# Booking Service

The Booking service stores traveler bookings for departures, returns booking details, changes booking status, and asks the Travel service to adjust available seats.

## Features

- Create a booking after fetching the departure and checking its canceled/status/date/seat state.
- Reject a duplicate active booking for the same traveler and departure.
- List all bookings (admin-only) or list bookings for the authenticated traveler.
- Retrieve a booking by ID or list bookings for a specified traveler (manager/admin route).
- Change booking status to `PENDING`, `CONFIRMED`, or `CANCELED`.
- On booking creation, set status to `PENDING` and calculate `totalAmount` from departure price and seat count.
- Request seat decreases after creation and request seat increases when a booking is deleted.

Payment processing is not implemented. Seat updates are synchronous Feign calls, not events. The booking flow is not transactional across the database and Travel service.

## API

All routes use the `/api/bookings` base path. The current controller maps the following routes:

| Method | Path | Request | Successful response | Access in controller |
| --- | --- | --- | --- | --- |
| `POST` | `/api/bookings` | `BookingRequest` JSON | `201 Created`, `BookingResponse` | Reads traveler UUID from JWT subject |
| `GET` | `/api/bookings` | — | `200 OK`, array of `BookingSumary` | `ADMIN` |
| `GET` | `/api/bookings/me` | — | `200 OK`, array of `BookingSumary` | Reads traveler UUID from JWT subject |
| `GET` | `/api/bookings/{bookingId}` | — | `200 OK`, `BookingResponse` | Reads traveler UUID from JWT subject |
| `GET` | `/api/bookings/manager/{travelerId}` | — | `200 OK`, array of `BookingSumary` | `ADMIN` or `TRAVEL_MANAGER` |
| `PATCH` | `/api/bookings/{bookingId}` | `UpdateBookingStatusRequest` JSON | `200 OK`, `BookingResponse` | Reads traveler UUID from JWT subject |
| `DELETE` | `/api/bookings/{bookingId}` | — | `204 No Content` | `TRAVEL_MANAGER` or `ADMIN` |

The controller reads the JWT subject for the personal handlers. Only the all-bookings, manager lookup, and delete handlers declare `@PreAuthorize` role checks in this controller. The `GET /api/bookings/dashboard` annotation is on a private helper method rather than a handler, so it is not an implemented route.

### Request DTOs

`BookingRequest` (`POST /api/bookings`):

```json
{
  "departureId": "a1b2c3d4-e5f6-47a8-9012-1234567890ab",
  "numberOfSeats": 2
}
```

The service rejects a non-positive seat count, but the DTO has no Bean Validation annotations.

`UpdateBookingStatusRequest` (`PATCH /api/bookings/{bookingId}`):

```json
{ "status": "CONFIRMED" }
```

`status` is the `BookingStatus` enum: `PENDING`, `CONFIRMED`, or `CANCELED`.

### Response DTOs

`BookingResponse` (returned by create, retrieve-by-ID, and status update):

```json
{
  "bookingId": "b1c2d3e4-f5a6-47a8-9012-1234567890ab",
  "numberOfSeats": 2,
  "status": "PENDING",
  "bookedAt": "2026-12-28T17:00:00",
  "departureDate": "2027-01-15T09:00:00",
  "returnDate": "2027-01-20T09:00:00",
  "departureStatus": "SCHEDULED"
}
```

`BookingSumary` (the Java record is spelled with one “m”) is the list item used by list endpoints:

```json
{
  "bookingId": "b1c2d3e4-f5a6-47a8-9012-1234567890ab",
  "numberOfSeats": 2,
  "status": "PENDING",
  "bookedAt": "2026-12-28T17:00:00"
}
```

`BookingEntity` is the persistence model, not an API DTO. It stores `id`, `travelerId`, `departureId`, `numberOfTravelers`, `totalAmount`, `status`, `bookedAt`, and `canceledAt`.

Currently, the status-update response fills several `BookingResponse` properties with `null`. Also, status-update seat handling and the ownership check do not match the apparent intent: status changes other than `CONFIRMED` request a seat decrease, and the ownership condition rejects the same traveler only when the booking is not canceled. Verify/fix these behaviors before relying on cancellation or access control.

## Travel service integration: required work

The Booking Feign client calls the Travel service, but the Travel source currently has no departure controller or departure API implementation. Implement these contracts (or change the client and booking logic together) for booking flows to work.

### `GET /api/departures/{departureId}`

Return the departure details consumed by `TravelClient.DepartureResponse`:

```json
{
  "id": "a1b2c3d4-e5f6-47a8-9012-1234567890ab",
  "departureDate": "2027-01-15T09:00:00",
  "returnDate": "2027-01-20T09:00:00",
  "price": 125.00,
  "availableSeats": 10,
  "status": "SCHEDULED",
  "canceled": false
}
```

The booking service needs the dates, per-seat price, available seat count, status, and canceled flag to validate and price a booking. The departure date strings must be parseable as `LocalDateTime` by the Booking service.

### `PATCH /api/departures/{departureId}`

Accept `TravelClient.UpdateDepartureRequest`:

```json
{
  "seatsToBeModified": 2,
  "modificationType": "DECREASE"
}
```

`modificationType` is `INCREASE` or `DECREASE`. The endpoint must update availability consistently and reject invalid changes (for example, decreasing below zero or increasing past the departure's capacity). Booking sends `DECREASE` after creation and `INCREASE` when deleting a booking.

The corresponding client contract types are `TravelClient.DepartureResponse`, `TravelClient.UpdateDepartureRequest`, and the `TravelClient.SeatModificationType` enum (`INCREASE`, `DECREASE`).

### Connectivity

The Travel service URL is configurable with `travel.service.url` and defaults to `http://localhost:8082`. Set it to a reachable Travel service address in the deployment environment.

## Run and test

From the backend root:

```bash
./mvnw -pl booking test
./mvnw -pl booking spring-boot:run
```

The service listens on port `8085` by default.
