# RentMate

A peer-to-peer rental marketplace built with Java 17, Spring Boot, Spring Data JPA, H2, and a responsive HTML/CSS/JavaScript frontend.

## Run locally

Install Java 17+ and Maven, then run from this directory:

```bash
mvn spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080). The H2 database is stored in `./data` and keeps listings and rental requests between restarts. The first run seeds six example items and two rental examples. H2 console: [http://localhost:8080/h2-console](http://localhost:8080/h2-console), JDBC URL `jdbc:h2:file:./data/rentmate`, username `sa`, empty password.

## Included flows

- Browse local items and search by keyword, category, neighborhood, daily price, and requested date range.
- Publish a listing with its category, daily rate, description, neighborhood, owner, and photo URL.
- Request an item for selected dates and see the estimated cost. Approved bookings block overlapping availability and requests.
- Review pending owner requests by approving or declining them.
- Follow a rental from pickup through return request to return confirmation.
- View and search rental history by renter or owner; leave the search field empty to see all demo activity.

## API

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/items?q=&category=&location=&maxPrice=&start=&end=` | Search available listings |
| `POST` | `/api/items` | Create a listing |
| `POST` | `/api/items/{id}/requests` | Request an item with `renter`, `startDate`, and `endDate` |
| `GET` | `/api/rentals?user=` | Get rental history (optional renter/owner filter) |
| `PATCH` | `/api/rentals/{id}/decision?value=APPROVED\|DECLINED` | Owner decision |
| `PATCH` | `/api/rentals/{id}/return?value=PICKED_UP\|RETURN_REQUESTED\|RETURNED` | Track return progress |

This is a course-project demo: renter/owner names represent identities without login, payment, or messaging integration.
