# Library API

College library backend built with Spring Boot and PostgreSQL. The database schema is supplied in `schema.sql`; the application only validates it (`spring.jpa.hibernate.ddl-auto=validate`).

## Project layout

Java packages are grouped by library feature, so each feature's controller, service, repository, entity, and DTOs stay together:

```text
src/main/java/com/library/
├── LibraryApplication.java
├── author/
├── book/
├── common/
├── loan/
└── member/
```

## Run

1. Install Java 17+, Maven, and PostgreSQL.
2. In pgAdmin, create a PostgreSQL user and database called `library` (or choose other names and set the environment variables below). Run `schema.sql` **once** against an empty database. It creates four tables, sample rows, and aligns the identity sequences after the explicit seed IDs.
3. Set `DB_URL`, `DB_USER`, and `DB_PASSWORD` if they differ from `jdbc:postgresql://localhost:5432/library`, `library`, and `library`.
4. Run `mvn spring-boot:run` from this directory. Startup fails if the JPA mapping disagrees with the existing schema.

Do not rerun `schema.sql` on a populated database. Credentials in a real deployment should come from environment variables. The defaults above are only for the course's local setup.

## API

| Resource | Operations |
| --- | --- |
| `/api/authors` | GET all, GET `/{id}`, POST, PUT `/{id}`, DELETE `/{id}` |
| `/api/authors/{id}/books` | GET author's books |
| `/api/books` | GET all, GET `/{id}`, POST, PUT `/{id}`, DELETE `/{id}` |
| `/api/members` | GET all, GET `/{id}`, POST, PUT `/{id}`, DELETE `/{id}` |
| `/api/members/{id}/loans` | GET member's loans |
| `/api/loans` | GET all, GET `/{id}`, POST, DELETE `/{id}` |
| `/api/loans/{id}/return` | PUT return a borrowed book |

Book requests use `title`, `isbn`, `publishedYear`, `copies`, `authorId`. Member requests use `name`, `email`, `joinedOn`. Loan creation accepts only `bookId` and `memberId`; the server sets `borrowedOn` to today, `dueOn` to 14 days later, and `returned` to `false`. All responses are DTOs with IDs for relations.

POST returns 201. DELETE returns 204 with no response body, as required by HTTP; successful deletions include a readable confirmation in the `X-Message` response header (in Postman, open the response's **Headers** tab). Unknown IDs return 404. Invalid fields return 400 with a `fields` object and a clear message. Business and deletion conflicts return 409 with an explanation. Error responses follow Eventia's `status`, `error`, `message`, `fields`, `timestamp` shape. A book's ISBN must be unique; active loans cannot exceed copies; a member cannot borrow the same book twice at once; and a returned loan cannot be returned again.

Import `postman/Library.postman_collection.json` into Postman. Its `baseUrl` variable defaults to `http://localhost:8080`. Run the folders in order on a fresh database: create requests capture IDs, error examples come next, and `Cleanup` deletes the test records. Re-running the same create examples without cleanup can hit the ISBN uniqueness rule.

## Course source

- [General instructions](https://github.com/MohamedShehab280/java-spring/blob/week-06/project/README.md)
- [Library requirements](https://github.com/MohamedShehab280/java-spring/blob/week-06/project/01-library/REQUIREMENTS.md)
- [Original schema](https://github.com/MohamedShehab280/java-spring/blob/week-06/project/01-library/schema.sql)
- [Eventia example](https://github.com/MohamedShehab280/java-spring/tree/week-06/eventia)

The course's Eventia uses Spring Boot 4 and Java 21. This project uses Spring Boot 3 and Java 17 for a smaller local setup while keeping the same layered design. Its database setting is `validate` as required by the library assignment, even though the Eventia example uses `update`.
