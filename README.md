# Home Repair Service Hub

Spring Boot Lab 02. A simple REST API for customer profiles and their repair requests.
Each repair request (listing) belongs to one customer profile.

**Built with:** Java 17+, Spring Boot 4.2, Spring Data JPA, H2 database, Maven

## Setup

You need Java 17 or newer and Maven.

```bash
git clone https://github.com/javinarora05/-Home-Repair-Service-Hub.git home-repair-service-hub
cd home-repair-service-hub
mvn spring-boot:run
```

The API runs at `http://localhost:8080`. Press `Ctrl+C` to stop it.

## Database

The app uses H2, so there is nothing to install. Data is saved in the `data/` folder, which is
created on the first run. Tables are created from the entity classes.

- **View the data:** open `http://localhost:8080/h2-console` while the app is running
  - JDBC URL: `jdbc:h2:file:./data/homerepair`
  - User: `sa`, password: empty
- **Start fresh:** stop the app and delete the `data/` folder
- Stop the app with `Ctrl+C`. Force-killing the Java process can lose the most recent changes.

## Project structure

```
controller/   receives HTTP requests and calls the service
service/      rules, checks, and converting between DTOs and entities
repository/   database queries
entity/       classes saved as database tables
dto/          classes for the request and response JSON
```

## Endpoints

| Method | Path | Purpose |
|--------|------|---------|
| POST | `/api/profiles` | Create a profile |
| GET | `/api/profiles` | List profiles |
| GET | `/api/profiles/{id}` | Get one profile |
| PUT | `/api/profiles/{id}` | Replace a profile |
| PATCH | `/api/profiles/{id}` | Change some fields |
| GET | `/api/profiles/search?tag=north-district` | Search by tag |
| POST | `/api/listings` | Create a listing |
| GET | `/api/listings` | List listings |
| GET | `/api/listings/{id}` | Get one listing |
| PUT | `/api/listings/{id}` | Replace a listing |
| PATCH | `/api/listings/{id}` | Change some fields |
| GET | `/api/listings/search?tag=plumbing` | Search by tag |
| GET | `/api/listings/by-owner/{ownerId}` | Listings of one customer |

**Status codes:** 201 created, 200 reads and updates, 400 invalid input,
404 missing record or owner, 409 email already in use.

### Examples

Create a profile with `POST /api/profiles`:

```json
{
  "name": "Sam Patel",
  "email": "sam@example.test",
  "description": "Customer in North District",
  "tags": ["north-district"]
}
```

Create a listing with `POST /api/listings`:

```json
{
  "title": "Leaking kitchen tap",
  "description": "Kitchen tap leaks at the base",
  "tags": ["plumbing"],
  "customerId": 1
}
```

Response (201):

```json
{
  "id": 1,
  "title": "Leaking kitchen tap",
  "description": "Kitchen tap leaks at the base",
  "tags": ["plumbing"],
  "customerId": 1
}
```

Change only the title with `PATCH /api/listings/1`:

```json
{ "title": "Leaking tap" }
```

## DTO decisions

- Each entity has separate Create, Replace, Patch, and Response DTOs. Entities are never returned by the API.
- Request DTOs have no `id`, because the database generates it and it never changes.
- **PUT** needs every field. A missing field gives 400.
- **PATCH** changes only the fields that are sent.
- **Explicit null in PATCH** (`"name": null`) is treated the same as not sending the field: the old value stays.
- Blank text is rejected with 400. An empty tag list `[]` is allowed and clears the tags.
- A listing shows its owner as `customerId`, not the full profile.
- Tag search matches the whole tag and ignores upper/lower case.
- Emails are compared ignoring upper/lower case.

## Verification results

Checked against the running app:

| Check | Result |
|-------|--------|
| Create, list, get, replace, patch, search for both modules | 201 / 200 |
| Patch only the name | Name changed, other fields kept |
| Patch with explicit null | Old value kept |
| Search `NORTH-District` and `PLUMBING` | Record found once |
| Search a tag with no match | 200 with `[]` |
| Blank name, wrong email, missing fields | 400 |
| Unknown profile or listing | 404 |
| Duplicate email, also in different case | 409 |
| Listings for an existing owner | 200 |
| Listings for an unknown owner | 404 |
| Stop and start the app again | Records still there |

To repeat the checks, import `postman_collection.json` into Postman and run it from top to bottom
on an empty database.
