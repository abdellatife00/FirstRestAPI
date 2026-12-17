package pl.edu.vistula.store.product.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.edu.vistula.store.product.domain.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
