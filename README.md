# CraftCommerce

A Spring Boot REST API for an independent makers marketplace. Lab 02 covers seller profiles, product listings, their JPA relationship, and DTO-based CRUD and search endpoints.

## Requirements

- Java 21
- Maven 3.9 or later

## Run the application

```bash
mvn spring-boot:run
```

The API starts at `http://localhost:8080`. H2 stores data in the local `./data` directory.

The H2 console is available at `http://localhost:8080/h2-console`.

- JDBC URL: `jdbc:h2:file:./data/independent-makers-marketplace;DB_CLOSE_ON_EXIT=FALSE`
- Username: `sa`
- Password: leave blank

## Seller profile endpoints

| Method | Endpoint | Purpose |
| --- | --- | --- |
| POST | `/api/profiles` | Create a profile |
| GET | `/api/profiles` | List profiles |
| GET | `/api/profiles/{id}` | Get one profile |
| PUT | `/api/profiles/{id}` | Replace profile fields |
| PATCH | `/api/profiles/{id}` | Update supplied profile fields |
| GET | `/api/profiles/search?tag=ceramics` | Search profiles by tag |

Example:

```json
{
  "shopName": "Clay Studio",
  "email": "clay@example.test",
  "description": "Makes ceramic kitchenware",
  "tags": ["ceramics"]
}
```

## Product listing endpoints

| Method | Endpoint | Purpose |
| --- | --- | --- |
| POST | `/api/listings` | Create a listing |
| GET | `/api/listings` | List products |
| GET | `/api/listings/{id}` | Get one product |
| PUT | `/api/listings/{id}` | Replace product fields |
| PATCH | `/api/listings/{id}` | Update supplied product fields |
| GET | `/api/listings/search?tag=drinkware` | Search listings by tag |
| GET | `/api/listings/by-owner/{ownerId}` | List a seller's products |

Example (use the profile ID returned by the first request):

```json
{
  "name": "Glazed tea mug",
  "description": "Handmade blue stoneware mug",
  "tags": ["drinkware"],
  "ownerId": 1
}
```

## Notes

Controllers use request and response DTOs; JPA entities stay in the service and repository layers. A product belongs to one seller profile through a many-to-one relationship.

PUT requests require the full editable state. PATCH requests update fields supplied with non-null values. Tag searches are case-insensitive and return each matching record once.

Invalid request data returns 400, missing records return 404, and duplicate seller email addresses return 409. Empty search results are returned as empty arrays.

Authentication, pagination, checkout, inventory and order workflows are not part of this Lab 02 implementation.
