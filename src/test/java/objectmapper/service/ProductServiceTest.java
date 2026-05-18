package objectmapper.service;

import objectmapper.dto.product.MapperProduct;
import objectmapper.dto.product.ProductDTO;
import objectmapper.dto.product.ProductRequest;
import objectmapper.entity.Product;
import objectmapper.exception.ProductNotFoundException;
import objectmapper.repository.OrderRepository;
import objectmapper.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private MapperProduct mapperProduct;

    @InjectMocks
    private ProductService productService;

    @Test
    void findById_shouldReturnProductDTO() {
        Product product = Product.builder()
                .id(1L)
                .name("iPhone")
                .description("Smartphone")
                .price(BigDecimal.valueOf(1000))
                .quantityInStock(5)
                .build();

        ProductDTO expectedDto = new ProductDTO(
                1L,
                "iPhone",
                "Smartphone",
                BigDecimal.valueOf(1000),
                5
        );

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));
        when(mapperProduct.toProductDTO(product))
                .thenReturn(expectedDto);

        ProductDTO result = productService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("iPhone", result.name());
        assertEquals("Smartphone", result.description());
        assertEquals(BigDecimal.valueOf(1000), result.price());
        assertEquals(5, result.quantityInStock());

        verify(productRepository).findById(1L);
        verify(mapperProduct).toProductDTO(product);
    }

    @Test
    void findById_shouldThrowProductNotFoundException() {
        when(productRepository.findById(999L))
                .thenReturn(Optional.empty());

        ProductNotFoundException exception = assertThrows(
                ProductNotFoundException.class,
                () -> productService.findById(999L)
        );

        assertTrue(exception.getMessage().contains("999"));
        verify(productRepository).findById(999L);
        verifyNoInteractions(mapperProduct);
    }

    @Test
    void findAll_shouldReturnPageOfProducts() {
        Product product = Product.builder()
                .id(1L)
                .name("iPhone")
                .description("Smartphone")
                .price(BigDecimal.valueOf(1000))
                .quantityInStock(5)
                .build();

        ProductDTO dto = new ProductDTO(
                1L,
                "iPhone",
                "Smartphone",
                BigDecimal.valueOf(1000),
                5
        );

        Pageable pageable = PageRequest.of(0, 20);
        Page<Product> productPage = new PageImpl<>(List.of(product), pageable, 1);

        when(productRepository.findAll(pageable))
                .thenReturn(productPage);
        when(mapperProduct.toProductDTO(product))
                .thenReturn(dto);

        Page<ProductDTO> result = productService.findAll(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals("iPhone", result.getContent().get(0).name());

        verify(productRepository).findAll(pageable);
        verify(mapperProduct).toProductDTO(product);
    }

    @Test
    void create_shouldSaveAndReturnProduct() {
        ProductRequest request = new ProductRequest(
                "iPhone",
                "Smartphone",
                BigDecimal.valueOf(1000),
                5
        );

        Product productToSave = Product.builder()
                .name("iPhone")
                .description("Smartphone")
                .price(BigDecimal.valueOf(1000))
                .quantityInStock(5)
                .build();

        Product savedProduct = Product.builder()
                .id(1L)
                .name("iPhone")
                .description("Smartphone")
                .price(BigDecimal.valueOf(1000))
                .quantityInStock(5)
                .build();

        ProductDTO expectedDto = new ProductDTO(
                1L,
                "iPhone",
                "Smartphone",
                BigDecimal.valueOf(1000),
                5
        );

        when(mapperProduct.toEntity(request))
                .thenReturn(productToSave);
        when(productRepository.save(productToSave))
                .thenReturn(savedProduct);
        when(mapperProduct.toProductDTO(savedProduct))
                .thenReturn(expectedDto);

        ProductDTO result = productService.create(request);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("iPhone", result.name());
        assertEquals(5, result.quantityInStock());

        verify(mapperProduct).toEntity(request);
        verify(productRepository).save(productToSave);
        verify(mapperProduct).toProductDTO(savedProduct);
    }

    @Test
    void update_shouldUpdateAndReturnProduct() {
        Long productId = 1L;
        ProductRequest request = new ProductRequest(
                "iPhone 15",
                "New smartphone",
                BigDecimal.valueOf(1200),
                10
        );

        Product existingProduct = Product.builder()
                .id(1L)
                .name("iPhone")
                .description("Old smartphone")
                .price(BigDecimal.valueOf(1000))
                .quantityInStock(5)
                .build();

        ProductDTO expectedDto = new ProductDTO(
                1L,
                "iPhone 15",
                "New smartphone",
                BigDecimal.valueOf(1200),
                10
        );

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(existingProduct));
        when(productRepository.save(existingProduct))
                .thenReturn(existingProduct);
        when(mapperProduct.toProductDTO(existingProduct))
                .thenReturn(expectedDto);

        ProductDTO result = productService.update(productId, request);
        assertNotNull(result);
        assertEquals("iPhone 15", result.name());
        assertEquals(BigDecimal.valueOf(1200), result.price());
        assertEquals(10, result.quantityInStock());

        verify(mapperProduct).updateEntity(request, existingProduct);
        verify(productRepository).save(existingProduct);
    }

    @Test
    void update_shouldThrowExceptionWhenProductNotFound() {
        Long productId = 999L;
        ProductRequest request = new ProductRequest(
                "iPhone",
                "Smartphone",
                BigDecimal.valueOf(1000),
                5
        );

        when(productRepository.findById(productId))
                .thenReturn(Optional.empty());
        assertThrows(
                ProductNotFoundException.class,
                () -> productService.update(productId, request)
        );

        verify(productRepository, never()).save(any());
    }

    @Test
    void deleteById_shouldDeleteProduct() {
        Long productId = 1L;
        Product product = Product.builder()
                .id(1L)
                .name("iPhone")
                .description("Smartphone")
                .price(BigDecimal.valueOf(1000))
                .quantityInStock(5)
                .build();

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(product));
        productService.deleteById(productId);

        verify(productRepository).delete(product);
    }

    @Test
    void deleteById_shouldThrowExceptionWhenProductNotFound() {
        Long productId = 999L;
        when(productRepository.findById(productId))
                .thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.deleteById(productId)
        );

        verify(productRepository, never()).delete(any());
    }
}