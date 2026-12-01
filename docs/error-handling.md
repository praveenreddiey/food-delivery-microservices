# Error handling

One approach, used by every service.

## Approach in one line

Business code throws **typed exceptions** from a small hierarchy; one
`@RestControllerAdvice` per service turns them into **RFC 9457 Problem Details**
responses. Nothing else builds error responses.

## Response format

Every error response has `Content-Type: application/problem+json`:

```json
{
  "type": "https://fooddelivery.example/problems/restaurant-not-found",
  "title": "Restaurant not found",
  "status": 404,
  "detail": "No restaurant exists with id 3f2c...e91",
  "instance": "/v1/restaurants/3f2c...e91",
  "code": "RESTAURANT_NOT_FOUND",
  "traceId": "a1b2c3d4e5f6"
}
```

- `code`: stable, machine-readable. Clients branch on this, never on `detail`.
- `detail`: specific and actionable for a human. Says *what* is wrong and, where
  useful, how to fix it. "Something went wrong" is not allowed.
- `traceId`: lets anyone find every log line for the failed request.
- Validation errors (`400`) add `"errors": [{"field": "name", "message": "must not be blank"}]`.

The Problem Details schema is defined once in each service's OpenAPI contract and
referenced by every operation's error responses.

## Exception hierarchy

```
ApplicationException (abstract)        — has: errorCode, httpStatus, detail
├── ResourceNotFoundException          → 404   e.g. RESTAURANT_NOT_FOUND
├── ConflictException                  → 409   e.g. ORDER_ALREADY_CANCELLED
├── BusinessRuleViolationException     → 422   e.g. MENU_ITEM_OUT_OF_STOCK
└── DependencyUnavailableException     → 503   e.g. PAYMENT_SERVICE_UNAVAILABLE
```

Error codes for a service live in one enum (`<Service>ErrorCode`) so they are
listed in one place.

## Rules

- **Throw, don't return error values.** Service methods return the happy-path result
  or throw an `ApplicationException` subclass.
- **Don't catch to hide.** Catch only to (a) add context and rethrow as a typed
  exception, or (b) actually recover. Never catch-log-and-continue silently.
- **Wrap infrastructure failures at the edge.** A failed HTTP call to another service
  becomes `DependencyUnavailableException` in the client class, so callers never
  see transport exceptions.
- **Unknown exceptions → 500** with code `INTERNAL_ERROR`, a generic `detail`, and
  the full stack trace logged at `ERROR` with the `traceId`. Internals are never
  leaked in the response.
- **Expected errors (4xx) are logged at `INFO` or `WARN`**, without stack traces.
- Each service has its own copy of this small error package (see "No shared
  business-logic library" in [architecture.md](architecture.md)).
