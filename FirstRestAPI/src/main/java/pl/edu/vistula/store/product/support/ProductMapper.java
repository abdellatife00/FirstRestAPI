package pl.edu.vistula.store.product.support;

import org.springframework.stereotype.Component;
import pl.edu.vistula.store.product.api.request.ProductRequest;
import pl.edu.vistula.store.product.api.response.ProductResponse;
import pl.edu.vistula.store.product.domain.Product;

@Component
public class ProductMapper {
    public Product toProduct(ProductRequest request) {
        return new Product(request.name());
    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName());
    }
}
