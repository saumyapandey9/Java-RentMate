# RentMate — Peer-to-Peer Rental Platform

RentMate is a Java full-stack course project for sharing occasionally used items with people nearby. Owners can list items, renters can search dates and submit requests, and rentals can be followed through approval, pickup, and return.

## Technology

- Java 17
- Spring Boot 3.3.5, Spring Web, and Spring Data JPA
- H2 file database
- HTML, CSS, and vanilla JavaScript

## Requirements

Install a JDK 17 or later and Apache Maven 3.6.3 or later. Confirm both commands work in a new terminal:

```text
java -version
mvn -version
```

## Start the application

In PowerShell, change to the project directory and start Spring Boot:

```powershell
cd "C:\Users\saumy\Documents\Codex\2026-11-26\rentmate-peer-to-peer-rental-platform\outputs\rentmate"
mvn spring-boot:run
```

Keep that terminal open while using the app. Visit [http://localhost:8080](http://localhost:8080). To stop the server, press **Ctrl+C** in the terminal running Maven.

Maven downloads dependencies the first time it runs, so the initial startup requires internet access. Port `8080` must be free. If it is in use, stop the other service using that port before starting RentMate.

## Try the demo

The first run creates six sample listings and two sample rentals. Select **My rentals** with the search field empty to see all demo rental activity. You can approve or decline the pending request, then advance an approved rental through pickup, return requested, and returned. Use **List an item** to publish another listing. Item photos use remote Unsplash URLs and need an internet connection to display.

Rentals and listings are stored in `./data/rentmate` and remain after the app stops. To reset the demo database, stop the app and remove the `data` directory; the sample records will be created again on the next launch.

## H2 database console

While the application is running, open [http://localhost:8080/h2-console](http://localhost:8080/h2-console) and use:

| Setting | Value |
| --- | --- |
| JDBC URL | `jdbc:h2:file:./data/rentmate` |
| User name | `sa` |
| Password | leave empty |

## Features

- Search by keyword, category, neighborhood, maximum daily price, and date range.
- Create an item listing with description, neighborhood, category, price, and photo URL.
- Check availability for selected dates and request a rental with an estimated total.
- Approve or decline pending requests; an approved booking prevents overlapping availability and approvals.
- Review rental history and track pickup, return request, and return confirmation.

## REST API

The frontend and API share the same Spring Boot server at `http://localhost:8080`.

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/items?q=&category=&location=&maxPrice=&start=&end=` | Search listings; dates use `YYYY-MM-DD` |
| `POST` | `/api/items` | Create a listing |
| `POST` | `/api/items/{id}/requests` | Request an item |
| `GET` | `/api/rentals?user=` | View all rentals or filter by renter/owner name |
| `PATCH` | `/api/rentals/{id}/decision?value=APPROVED` | Approve or decline a pending request |
| `PATCH` | `/api/rentals/{id}/return?value=PICKED_UP` | Advance the return tracking status |

Example request body for a rental:

```json
{
  "renter": "Sam",
  "startDate": "2026-12-01",
  "endDate": "2026-12-03"
}
```

Return status values must be sent in order: `PICKED_UP`, `RETURN_REQUESTED`, then `RETURNED`.

## Project layout

```text
src/main/java/com/rentmate/             Spring Boot app, entities, API, repositories, demo data
src/main/resources/application.properties
src/main/resources/static/              Marketplace HTML, CSS, and JavaScript
pom.xml                                 Maven project and dependencies
```

## Course-project scope

This demo uses renter and owner names instead of accounts. It does not include authentication, payment processing, chat, or production deployment configuration.
