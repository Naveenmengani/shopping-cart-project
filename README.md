# Paperlane · a stationery cart

[![Build and tests](https://github.com/Naveenmengani/shopping-cart-project/actions/workflows/checks.yml/badge.svg?branch=main)](https://github.com/Naveenmengani/shopping-cart-project/actions/workflows/checks.yml)

[**Try the interactive demo**](https://naveenmengani.github.io/shopping-cart-project/)

The public demo uses sample products and runs entirely in your browser. Reload to reset the catalog and cart. To try the Java API, sign-in and persistence, [run the full app locally](#run-locally).

Browse a small catalog, adjust quantities and watch a session cart calculate totals in rupees.
A Java service checks current inventory and prices on the server. When editing a cart line, the browser sends only the product ID and quantity.

**Java 21 · Spring Boot · Spring Security · Spring Data JPA · HTML, CSS and JavaScript**

[Cart logic](src/main/java/com/tatastrive/shoppingcart/cart/Cart.java) · [API controller](src/main/java/com/tatastrive/shoppingcart/web/StoreController.java) · [OpenAPI](openapi.json)

![Paperlane catalog with two pocket journals in the cart for ₹299.00](docs/paperlane-1280.png)

[Mobile screenshot](docs/paperlane-375.png) · [Desktop screenshot](docs/paperlane-1280.png)

## Run locally

Use JDK 21 and Maven 3.9. You can also use the included Maven wrapper by replacing `mvn` with `./mvnw` on Linux or macOS, or `.\mvnw.cmd` on Windows. Run from the repository root.

```sh
mvn verify
mvn spring-boot:run
```

Open [Paperlane](http://127.0.0.1:8080/). Sign in as `user` with the temporary password from the startup log.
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

To use your own development credentials, set `SPRING_SECURITY_USER_NAME` and `SPRING_SECURITY_USER_PASSWORD` in your environment before startup.

1. Choose **Load sample products** in the empty catalog.
2. Add two journals at ₹149.50 each. The total should be **₹299.00**. Reduce the quantity or remove the line.
3. Use **Add product** to enter a catalog item. A zero-stock product cannot be added to the cart.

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
A cart lasts for the current session. The full app checks stock every 20 seconds while visible, when the tab regains focus and after cart edits. If stock changes during a cart update, the service caps quantities at current stock and removes unavailable items.

## Public demo

[The demo builder](demo/build.py) copies only HTML, CSS and JavaScript. [Its browser adapter](demo/demo.js) keeps sample products and quantities in memory. A successful push to `main` publishes these files to GitHub Pages after Chrome tests verify the demo makes no API calls.

The [OpenAPI specification](openapi.json) documents the request and response types for the main routes. Import it into Swagger Editor or an API client to explore them.

## Verified builds

After Maven verification, [Chrome checks](tests/browser.py) sign in to the packaged app, add and remove items, verify the total after a reload and check zero stock. GitHub Actions saves the JAR and screenshots. Open the [latest successful main run](https://github.com/Naveenmengani/shopping-cart-project/actions/workflows/checks.yml?query=branch%3Amain+is%3Asuccess) while signed in to GitHub. Build downloads expire after seven days.
