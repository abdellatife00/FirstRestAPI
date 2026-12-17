package pl.edu.vistula.store.product.api;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.edu.vistula.store.product.api.request.ProductRequest;
import pl.edu.vistula.store.product.api.request.UpdateProductRequest;
import pl.edu.vistula.store.product.api.response.ProductResponse;
import pl.edu.vistula.store.product.service.ProductService;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a product")
    public ProductResponse create(@RequestBody ProductRequest request) {
        return service.create(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Find a product by ID")
    public ProductResponse find(@PathVariable Long id) {
        return service.find(id);
    }

    @GetMapping
    public List<ProductResponse> findAll() {
        return service.findAll();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Rename a product and return its previous details")
    public ProductResponse update(@PathVariable Long id, @RequestBody UpdateProductRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
