# Paperlane · a stationery cart

Browse a small catalog, adjust quantities and watch a session cart calculate totals in rupees.
A Java service checks current inventory and prices on the server. When editing a cart line, the browser sends only the product ID and quantity.

**Java 21 · Spring Boot · Spring Security · Spring Data JPA · HTML, CSS and JavaScript**

## Run locally

Use JDK 21 and Maven 3.9. You can also use the included Maven wrapper by replacing `mvn` with `./mvnw` on Linux or macOS, or `.\mvnw.cmd` on Windows. Run from the repository root.

```sh
mvn verify
mvn spring-boot:run
```

Open [the local application](http://127.0.0.1:8080/).
The default H2 database starts empty and resets on restart. Tests use a separate in-memory database.

For an optional MySQL demo, create a new empty database and set `DB_URL`, `DB_USER` and `DB_PASSWORD` in your environment. The default schema mode is `update`. Use a dedicated development database and keep credentials out of Git.

### Run with Docker

Build and run the container from the repository root.

```sh
docker build -t naveen-catalog .
docker run --rm -p 127.0.0.1:8080:8080 naveen-catalog
```

Use fictional records for this local learning project. The workflow in `.github/workflows/checks.yml` runs the Maven build on pushes and pull requests.

## Try the cart

1. Sign in as `user` with the generated startup password printed by Spring Security for the local run. To use your own development credentials, set `SPRING_SECURITY_USER_NAME` and `SPRING_SECURITY_USER_PASSWORD` in your environment before startup.
2. Choose **Load sample products** in the empty catalog.
3. Add two journals at ₹149.50 each. The total should be **₹299.00**. Reduce the quantity or remove the line.
4. Use **Add product** to enter a catalog item. A zero-stock product cannot be added to the cart.

## API

| Method | Route | Use |
| --- | --- | --- |
| GET | `/api/products` | Filter by category, brand or part of a name |
| POST | `/api/products` | Create a product |
| GET, PUT, DELETE | `/api/products/{id}` | Read, replace or delete a product |
| GET | `/api/cart` | Refresh the session totals |
| PUT | `/api/cart/{id}` | Set the quantity with `{"quantity":2}` |
| DELETE | `/api/cart/{id}` | Drop one line |

The UI signs in through Spring Security and uses the header from `GET /api/csrf` on writes.
The local demo has one user role with catalog editing rights. It does not reserve stock, take payments or place orders.
A cart lasts for the current session. A refresh removes unavailable items and caps quantities at the latest stock.

The [OpenAPI specification](openapi.json) documents the request and response types for the main routes. Import it into Swagger Editor or an API client to explore them.
