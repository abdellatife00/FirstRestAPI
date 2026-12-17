package pl.edu.vistula.store.product.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.vistula.store.product.api.request.ProductRequest;
import pl.edu.vistula.store.product.api.request.UpdateProductRequest;
import pl.edu.vistula.store.product.api.response.ProductResponse;
import pl.edu.vistula.store.product.domain.Product;
import pl.edu.vistula.store.product.repository.ProductRepository;
import pl.edu.vistula.store.product.support.ProductExceptionSupplier;
import pl.edu.vistula.store.product.support.ProductMapper;

@Service
@Transactional
public class ProductService {
    private final ProductRepository repository;
    private final ProductMapper mapper;

    public ProductService(ProductRepository repository, ProductMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public ProductResponse create(ProductRequest request) {
        Product product = repository.save(mapper.toProduct(request));
        return mapper.toResponse(product);
    }

    public ProductResponse find(Long id) {
        return mapper.toResponse(findProduct(id));
    }

    public List<ProductResponse> findAll() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    public ProductResponse update(Long id, UpdateProductRequest request) {
        Product product = findProduct(id);
        ProductResponse previous = mapper.toResponse(product);
        product.setName(request.name());
        return previous;
    }

    public void delete(Long id) {
        repository.delete(findProduct(id));
    }

    private Product findProduct(Long id) {
        return repository.findById(id).orElseThrow(ProductExceptionSupplier.productNotFound(id));
    }
}
