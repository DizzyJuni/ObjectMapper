package objectmapper.service;

import lombok.RequiredArgsConstructor;
import objectmapper.dto.product.MapperProduct;
import objectmapper.dto.product.ProductDTO;
import objectmapper.dto.product.ProductRequest;
import objectmapper.entity.Product;
import objectmapper.exception.ProductNotFoundException;
import objectmapper.repository.OrderRepository;
import objectmapper.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;  // Добавь это
    private final MapperProduct mapperProduct;

    @Transactional(readOnly = true)
    public Page<ProductDTO> findAll(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(mapperProduct::toProductDTO);
    }

    @Transactional(readOnly = true)
    public ProductDTO findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product with id " + id + " not found."));
        return mapperProduct.toProductDTO(product);
    }

    public ProductDTO create(ProductRequest request) {
        Product product = mapperProduct.toEntity(request);
        Product savedProduct = productRepository.save(product);
        return mapperProduct.toProductDTO(savedProduct);
    }

    public ProductDTO update(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product with id " + id + " not found."));
        mapperProduct.updateEntity(request, product);
        Product updatedProduct = productRepository.save(product);
        return mapperProduct.toProductDTO(updatedProduct);
    }

    public void deleteById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product with id " + id + " not found."));

        long orderCount = orderRepository.countByProductsContaining(product);
        if (orderCount > 0) {
            throw new IllegalStateException(
                    "Cannot delete product. It is used in " + orderCount + " order(s). " +
                            "Please remove it from orders first.");
        }

        productRepository.delete(product);
    }
}