package pl.edu.vistula.store.product.support;

import java.util.function.Supplier;
import pl.edu.vistula.store.product.support.exception.ProductNotFoundException;

public class ProductExceptionSupplier {
    public static Supplier<ProductNotFoundException> productNotFound(Long id) {
        return () -> new ProductNotFoundException(id);
    }
}
