# First REST API

A Spring Boot API for a small product catalog. Each product has a generated ID and a name. You can create, list, find, rename and delete products in Swagger UI, then inspect the same records in H2.

[Run locally](#run-locally) · [Endpoints](#endpoints) · [Request examples](FirstRestAPI/requests.http) · [Database](#inspect-the-database) · [Tests](#tests)

![Swagger UI showing the five operations on products](FirstRestAPI/src/main/resources/screenshots/swagger.png)

## Run locally

Install JDK 21 and set `JAVA_HOME` to the JDK directory. The included Maven wrapper downloads Maven and dependencies on the first run.

~~~sh
git clone https://github.com/abdellatife00/FirstRestAPI.git
cd FirstRestAPI/FirstRestAPI
~~~

| Task | Windows PowerShell | macOS or Linux |
| --- | --- | --- |
| Start the API | `.\mvnw.cmd spring-boot:run` | `./mvnw spring-boot:run` |
| Run tests | `.\mvnw.cmd test` | `./mvnw test` |
| Build the executable JAR | `.\mvnw.cmd package` | `./mvnw package` |

Open [Swagger UI](http://localhost:8080/swagger-ui/index.html), expand an operation, select **Try it out**, and click **Execute**. The [OpenAPI document](http://localhost:8080/v3/api-docs) is available as JSON. If you use IntelliJ IDEA, open [pom.xml](FirstRestAPI/pom.xml) as a Maven project and run `FirstRestAPI`.

The server uses port `8080` by default. The screenshots use `18088` for a separate local test run. Stop the application with `Ctrl+C`.

## Endpoints

| Method | Path | Successful result |
| --- | --- | --- |
| POST | `/api/v1/products` | `201` with the new product and its ID |
| GET | `/api/v1/products` | `200` with an array, empty when there are no products |
| GET | `/api/v1/products/{id}` | `200` with the requested product |
| PUT | `/api/v1/products/{id}` | `200` with the product **before** the rename |
| DELETE | `/api/v1/products/{id}` | `204` with no body |

Use `Content-Type: application/json` for POST and PUT. The ID goes in the URL when renaming a product. GET by ID, PUT and DELETE return `404` if the ID does not exist.

## Follow one product through the API

Run [requests.http](FirstRestAPI/requests.http) in order with the IntelliJ HTTP Client, or try the steps below in Swagger UI. The request file saves the ID returned by POST. If you run the requests manually, substitute your generated ID for `5`.

### 1. Create and find a product

Send `{"name":"MacBook"}` to `POST /api/v1/products`. The example run returned `{"id":5,"name":"MacBook"}`. Two more POST requests added Google Pixel and Samsung.

| Create a product | List all products | Find product 5 |
| --- | --- | --- |
| ![POST returned 201 and ID 5](FirstRestAPI/src/main/resources/screenshots/create.png) | ![GET returned three products](FirstRestAPI/src/main/resources/screenshots/list.png) | ![GET by ID returned MacBook](FirstRestAPI/src/main/resources/screenshots/find.png) |

### 2. Rename it and verify the change

Send `{"name":"iPhone"}` to `PUT /api/v1/products/5`. The service takes a copy of the old details before changing the name. The PUT response contains that copy. A second GET confirms the saved name and unchanged ID.

| PUT response | Following GET |
| --- | --- |
| ![PUT returned the previous name MacBook](FirstRestAPI/src/main/resources/screenshots/rename.png) | ![GET returned the saved name iPhone](FirstRestAPI/src/main/resources/screenshots/renamed.png) |

### 3. Delete a product

Deleting Samsung at `/api/v1/products/7` returned `204`. The next GET for ID 7 returned `404` with `{"message":"Product with 7 not found"}`.

| DELETE response | GET after deletion |
| --- | --- |
| ![DELETE returned 204 with no body](FirstRestAPI/src/main/resources/screenshots/delete.png) | ![GET returned a 404 JSON error](FirstRestAPI/src/main/resources/screenshots/missing.png) |

## Inspect the database

While the app is running, open the [H2 Console](http://localhost:8080/console/). Use `org.h2.Driver`, JDBC URL `jdbc:h2:mem:testdb`, username `sa` and an empty password. Click **Connect** and run the query below.

~~~sql
SELECT * FROM PRODUCTS ORDER BY ID;
~~~

| Three products created | MacBook renamed | Samsung deleted |
| --- | --- | --- |
| ![H2 with the three initial products](FirstRestAPI/src/main/resources/screenshots/h2-created.png) | ![H2 with iPhone at ID 5](FirstRestAPI/src/main/resources/screenshots/h2-renamed.png) | ![H2 with iPhone and Google Pixel remaining](FirstRestAPI/src/main/resources/screenshots/h2-deleted.png) |

The [local configuration](FirstRestAPI/src/main/resources/application.properties) uses an in-memory database. Stopping the application clears the catalog. Keep the console and these development settings local.

## Project structure

The [Maven project](FirstRestAPI/) targets Java 21 and uses Spring Boot 4.2.0, Spring Web MVC, Spring Data JPA, H2 and springdoc 3.2.1.

~~~text
FirstRestAPI/src/main/java/pl/edu/vistula/store/
├── FirstRestAPI.java
├── product/
│   ├── api/          Controller, request records and response records
│   ├── domain/       Product entity
│   ├── repository/   Spring Data JPA repository
│   ├── service/      Product operations and transactions
│   └── support/      Mapping and exception handling
└── shared/
    └── api/response/ ErrorMessageResponse
~~~

[ProductController](FirstRestAPI/src/main/java/pl/edu/vistula/store/product/api/ProductController.java) passes requests to [ProductService](FirstRestAPI/src/main/java/pl/edu/vistula/store/product/service/ProductService.java). The service uses [ProductRepository](FirstRestAPI/src/main/java/pl/edu/vistula/store/product/repository/ProductRepository.java) to access H2. When a product is missing, [ProductExceptionHandler](FirstRestAPI/src/main/java/pl/edu/vistula/store/product/support/ProductExceptionHandler.java) returns a JSON message and HTTP status `404`.

## Tests

[ProductApiTests](FirstRestAPI/src/test/java/pl/edu/vistula/store/ProductApiTests.java) starts the server on a random port with a separate in-memory database. Its five tests cover the empty list, the full product lifecycle with SQL checks, missing IDs, OpenAPI response codes, and access to Swagger UI and the H2 Console.
