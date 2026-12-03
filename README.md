# travel-api

REST backend for a travel booking site: browse destinations, book a trip,
leave a review. Built with Spring Boot and MySQL.

Front end: [TravelWebsite](https://github.com/Rithika-22/TravelWebsite)

## Endpoints

| Method | Path | Auth |
|---|---|---|
| `POST` | `/api/auth/register` | public |
| `GET` | `/api/destinations` | public |
| `GET` | `/api/destinations/{id}` | public |
| `GET` | `/api/destinations/{id}/reviews` | public |
| `GET` | `/api/destinations/{id}/rating` | public |
| `POST` | `/api/destinations/{id}/reviews` | required |
| `POST` | `/api/bookings` | required |
| `GET` | `/api/bookings` | required |
| `GET` | `/api/bookings/{id}` | required |
| `POST` | `/api/bookings/{id}/cancel` | required |

## Running it

Needs JDK 17 and MySQL.

```bash
mysql -u root -p -e "CREATE DATABASE travel_api;"
export DB_USER=root DB_PASSWORD=yourpassword
mvn spring-boot:run
```

Five destinations are seeded on first start.

```bash
curl -X POST "http://localhost:8080/api/auth/register?username=demo&password=demo12345"

curl -X POST http://localhost:8080/api/bookings -u demo:demo12345 \
  -H "Content-Type: application/json" \
  -d '{"destinationId":1,"travelDate":"2027-03-14","travellers":2}'
```

## Tests

```bash
mvn test
```

Nine integration tests against in-memory H2, so no MySQL needed to run them.
They cover the booking flow, overbooking, past dates, authentication, and
cancellation releasing capacity.

## Design notes

**Capacity is checked per destination per date.** Only `CONFIRMED` bookings
count, so cancelling a booking returns its places to the pool. There is a test
for exactly that.

**The price is stored on the booking.** If a destination's price changes next
month, existing bookings still show what was agreed.

**Money is `BigDecimal`, not `double`.** Binary floating point cannot represent
0.10 exactly, so prices drift.

**Requests use DTOs, not entities.** Binding straight to `Booking` would let a
caller set `id`, `status` or `customer` from the JSON.

**Ownership is enforced in the query.** `findByIdAndCustomerUsername` means
another customer's booking is never loaded at all, rather than loaded and then
checked.

**A booking that belongs to someone else returns 404, not 403.** A 403 confirms
the id exists, which leaks information.

**Relations are `LAZY`.** Listing twenty bookings with `EAGER` would fire twenty
extra queries for the destination rows -- the N+1 problem.

## Still to do

- Pagination on the bookings list
- JWT instead of HTTP Basic
- A date-range search across destinations
