package pl.edu.vistula.store;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:product_tests")
class ProductApiTests {
    private static final String PRODUCTS = "/api/v1/products";
    private final HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL).build();
    private final JsonMapper json = new JsonMapper();

    @LocalServerPort
    int port;

    @Autowired
    JdbcTemplate db;

    @BeforeEach
    void clearProducts() {
        db.update("DELETE FROM products");
    }

    @Test
    void emptyCollectionReturnsAnEmptyArray() throws Exception {
        assertEquals("[]", request("GET", PRODUCTS, null, 200));
    }

    @Test
    void createRenameAndDeleteAreVisibleThroughHttpAndSql() throws Exception {
        JsonNode laptop = create("MacBook");
        JsonNode pixel = create("Google Pixel");
        JsonNode samsung = create("Samsung");
        String url = PRODUCTS + "/" + laptop.get("id").asLong();
        assertEquals(laptop, json.readTree(request("GET", url, null, 200)));
        assertEquals(3, json.readTree(request("GET", PRODUCTS, null, 200)).size());

        JsonNode previous = json.readTree(request("PUT", url, "{\"name\":\"iPhone\"}", 200));
        assertEquals(laptop, previous);
        JsonNode updated = json.readTree(request("GET", url, null, 200));
        assertEquals(laptop.get("id"), updated.get("id"));
        assertEquals("iPhone", updated.get("name").asString());
        assertEquals(List.of("iPhone", "Google Pixel", "Samsung"), storedNames());

        String deleted = PRODUCTS + "/" + samsung.get("id").asLong();
        assertEquals("", request("DELETE", deleted, null, 204));
        request("GET", deleted, null, 404);
        assertEquals(List.of("iPhone", "Google Pixel"), storedNames());
        assertEquals(pixel, json.readTree(request("GET", PRODUCTS + "/" + pixel.get("id"), null, 200)));
    }

    @Test
    void missingProductsReturnTheSameErrorForReadUpdateAndDelete() throws Exception {
        for (String method : List.of("GET", "PUT", "DELETE")) {
            String body = method.equals("PUT") ? "{\"name\":\"iPhone\"}" : null;
            JsonNode error = json.readTree(request(method, PRODUCTS + "/999", body, 404));
            assertEquals("Product with 999 not found", error.get("message").asString());
        }
        assertTrue(storedNames().isEmpty());
    }

    @Test
    void openApiDescribesAllFiveOperations() throws Exception {
        JsonNode paths = json.readTree(request("GET", "/v3/api-docs", null, 200)).get("paths");
        JsonNode collection = paths.get(PRODUCTS);
        assertTrue(collection.get("post").get("responses").has("201"));
        assertTrue(collection.get("get").get("responses").has("200"));
        JsonNode item = paths.get(PRODUCTS + "/{id}");
        for (String verb : List.of("get", "put", "delete")) {
            JsonNode responses = item.get(verb).get("responses");
            assertTrue(responses.has(verb.equals("delete") ? "204" : "200"));
            assertTrue(responses.has("404"));
        }
    }

    @Test
    void swaggerAndH2ConsoleAreAvailable() throws Exception {
        assertTrue(request("GET", "/swagger-ui/index.html", null, 200).contains("Swagger UI"));
        assertTrue(request("GET", "/console/", null, 200).contains("H2 Console"));
    }

    private JsonNode create(String name) throws Exception {
        String body = json.writeValueAsString(java.util.Map.of("name", name));
        JsonNode product = json.readTree(request("POST", PRODUCTS, body, 201));
        assertTrue(product.get("id").asLong() > 0);
        assertEquals(name, product.get("name").asString());
        return product;
    }

    private List<String> storedNames() {
        return db.queryForList("SELECT name FROM products ORDER BY id", String.class);
    }

    private String request(String method, String path, String body, int expected) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (body != null) {
            builder.header("Content-Type", "application/json");
        }
        var content = body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body);
        var response = client.send(builder.method(method, content).build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(expected, response.statusCode(), method + " " + path + " " + response.body());
        return response.body();
    }
}
