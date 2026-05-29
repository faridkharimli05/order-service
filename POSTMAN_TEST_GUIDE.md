## Order Service Postman Test Guide

### Base URLs

- Order service: `http://localhost:8082`
- Courier service: `http://localhost:8081`

### Suggested Variables

- `baseUrl` -> `http://localhost:8082`
- `courierBaseUrl` -> `http://localhost:8081`
- `orderId` -> set automatically from the create response

### Test Flow

1. Create an order with `POST {{baseUrl}}/orders`.
2. Copy the returned `id` into `{{orderId}}` if you are running requests manually.
3. Assign a courier with `PATCH {{baseUrl}}/orders/{{orderId}}/assign`.
4. Mark the order as picked up with `PATCH {{baseUrl}}/orders/{{orderId}}/picked-up`.
5. Mark the order as delivered with `PATCH {{baseUrl}}/orders/{{orderId}}/delivered`.
6. Optionally inspect the final order with `GET {{baseUrl}}/orders/{{orderId}}`.

### Expected Results

- Create returns `201 Created`.
- Assign returns `200 OK` and a `courierId`.
- Picked up returns `200 OK` and status `PICKED_UP`.
- Delivered returns `200 OK` and status `DELIVERED`.
- Validation errors return `400 Bad Request`.
- Missing orders return `404 Not Found`.
- Invalid lifecycle transitions return `409 Conflict`.

### Notes

- The order service publishes lifecycle events after commit.
- The delivery price is calculated on create and returned in both API responses and events.
- The courier service is a separate process and must be running for assignment flows.
