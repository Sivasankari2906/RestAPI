# Online Banking REST API

Spring Boot 3.4 (Java 17) + Spring Data JPA + MySQL REST API for customers, accounts, loans, payments and employees, with Swagger docs and optional email sending.

> **WARNING: this API has no authentication or authorization.** Anyone who can reach the port can read, change and delete every record. Run it only on localhost or a private network (for example `SERVER_ADDRESS=127.0.0.1`), and put real authentication in front of it before any wider use.

## Configuration

No passwords are stored in the repo. Set these environment variables (see `.env.example`):

| Variable | Required | Description |
|---|---|---|
| `DB_PASSWORD` | yes | MySQL password. The app cannot connect to the database without it. |
| `DB_URL`, `DB_USERNAME` | no | Default to `jdbc:mysql://localhost:3306/db` and `root` |
| `MAIL_ENDPOINT_ENABLED` | no | `true` turns on `POST /mail`. Default `false`: the endpoint answers 403. |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | for `/mail` | Gmail address and app password |
| `SERVER_PORT`, `SERVER_ADDRESS` | no | Standard Spring Boot settings (default port 8080) |

Tables are created and updated automatically (`spring.jpa.hibernate.ddl-auto=update`).

## Run

```bash
cd BankApp
export DB_PASSWORD='your-mysql-password'
./mvnw spring-boot:run
```

Swagger UI: http://localhost:8080/swagger-ui/index.html
OpenAPI JSON: http://localhost:8080/v3/api-docs (springdoc-openapi 2.8.6; a regression test fails if this endpoint stops returning 200)

## Test

```bash
cd BankApp
./mvnw -B test
```

Tests run on an in-memory H2 database in MySQL mode (`src/test/resources/application.properties`). They need no MySQL, never touch a real database and never send mail.

## Behaviour

- Update and delete of an id that does not exist return **404**.
- Request bodies are validated; a bad body returns **400** with `{"status":400,"error":"Validation failed","fields":{...}}`.
- Customer `password` is accepted on create/update (8 to 72 characters), stored as a **BCrypt hash** and **never returned** in any response. On `PUT /Custupdate/{id}` an omitted password keeps the current one. Existing plaintext passwords in an old database are not migrated.
- Ids in request bodies are ignored; the database assigns them.
- `PUT` updates the entity's own fields only, not its nested lists.
- `DELETE` of a customer cascades to its accounts, loans and payments; an account cascades to its loans; an employee to its payments.
- `GET /studentpage` requires `page >= 0` and `1 <= size <= 100`, otherwise 400.
- `POST /mail` is off unless `MAIL_ENDPOINT_ENABLED=true`, and the recipient must be the email of an existing customer or employee. It is still unauthenticated, so enable it only on a private network.

## Endpoints

| Entity | Create | Read | Update | Delete |
|---|---|---|---|---|
| Customer | `POST /Custpost` | `GET /Custget` | `PUT /Custupdate/{id}` | `DELETE /Custdelete/{id}` |
| Account | `POST /Accpost` | `GET /Accget` | `PUT /Accput/{id}` | `DELETE /Accdelete/{id}` |
| Employee | `POST /Emppost` | `GET /Empget` | `PUT /Empupdate/{id}` | `DELETE /Empdelete/{id}` |
| Loan | `POST /Loanpost` | `GET /Loanget` | `PUT /Loanupdate/{id}` | `DELETE /Loandelete/{id}` |
| Payment | `POST /Paypost` | `GET /Payget` | `PUT /Payupdate/{id}` | `DELETE /Paydelete/{id}` |

Customer search (query parameter `name` unless noted): `GET /starts`, `/ends`, `/containdata`, `/containing`, `/iscontaining`, `/notcontain`, `/and?name=&email=`, `/or?name=&email=`, `/in?name=a,b`.
Employee search: `GET /empstarts`, `/empends`, `/empcontaindata`, `/empcontaining`, `/empiscontaining`, `/empnotcontain` (all take `name`).
Pagination: `GET /studentpage?page=0&size=10` (customers).
Email: `POST /mail` with form parameters `receiver`, `subject`, `body`.

`/and` and `/or` used to take a plaintext `pass` parameter; they now take `email`, because passwords are hashed and must not travel in URLs.

Example:

```bash
curl -X POST localhost:8080/Custpost -H 'Content-Type: application/json' \
  -d '{"name":"Alice","password":"a-long-password","email":"alice@example.com"}'
```

## Keeping secrets out of the repo

```bash
brew install gitleaks                 # open-source secret scanner
git config core.hooksPath .githooks   # run once per clone
```

Every commit is scanned, and `.gitleaks.toml` also catches literal passwords in config files.
