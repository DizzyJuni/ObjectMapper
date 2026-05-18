package objectmapper.repository;

import objectmapper.entity.Order;
import objectmapper.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    long countByProductsContaining(Product product);
}
