package objectmapper.service;

import objectmapper.dto.order.MapperOrder;
import objectmapper.dto.order.OrderDTO;
import objectmapper.dto.order.OrderRequest;
import objectmapper.entity.Customer;
import objectmapper.entity.Order;
import objectmapper.entity.Product;
import objectmapper.enums.OrderStatus;
import objectmapper.exception.CustomerNotFoundException;
import objectmapper.exception.InsufficientStockException;
import objectmapper.exception.ProductNotFoundException;
import objectmapper.repository.CustomerRepository;
import objectmapper.repository.OrderRepository;
import objectmapper.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private MapperOrder mapperOrder;

    @InjectMocks
    private OrderService orderService;

    @Test
    void create_shouldCreateOrderSuccessfully() {
        Customer customer = Customer.builder()
                .id(1L)
                .firstName("Ivan")
                .lastName("Petrov")
                .build();

        Product product = Product.builder()
                .id(1L)
                .name("iPhone")
                .description("Smartphone")
                .price(BigDecimal.valueOf(1000))
                .quantityInStock(5)
                .build();

        OrderRequest request = new OrderRequest(
                1L,
                List.of(1L),
                "Moscow"
        );

        Order savedOrder = Order.builder()
                .id(1L)
                .customer(customer)
                .products(List.of(product))
                .orderDate(LocalDate.now())
                .shippingAddress("Moscow")
                .totalPrice(BigDecimal.valueOf(1000))
                .orderStatus(OrderStatus.CREATED)
                .build();

        OrderDTO expectedDto = new OrderDTO(
                1L,
                1L,
                "Ivan Petrov",
                List.of("iPhone"),
                LocalDate.now(),
                "Moscow",
                BigDecimal.valueOf(1000),
                OrderStatus.CREATED
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);
        when(mapperOrder.toOrderDTO(any(Order.class))).thenReturn(expectedDto);

        OrderDTO result = orderService.create(request);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Ivan Petrov", result.customerName());
        assertEquals(BigDecimal.valueOf(1000), result.totalPrice());
        assertEquals(OrderStatus.CREATED, result.orderStatus());
        assertEquals(List.of("iPhone"), result.productNames());

        assertEquals(4, product.getQuantityInStock());

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(orderCaptor.capture());
        Order capturedOrder = orderCaptor.getValue();
        assertEquals(customer, capturedOrder.getCustomer());
        assertEquals(BigDecimal.valueOf(1000), capturedOrder.getTotalPrice());
        assertEquals(OrderStatus.CREATED, capturedOrder.getOrderStatus());

        verify(productRepository).save(product);
        verify(mapperOrder).toOrderDTO(any(Order.class));
    }

    @Test
    void create_shouldThrowInsufficientStockException() {
        Customer customer = Customer.builder()
                .id(1L)
                .firstName("Ivan")
                .build();

        Product product = Product.builder()
                .id(1L)
                .name("iPhone")
                .description("Smartphone")
                .price(BigDecimal.valueOf(1000))
                .quantityInStock(0)
                .build();

        OrderRequest request = new OrderRequest(
                1L,
                List.of(1L),
                "Moscow"
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        InsufficientStockException exception = assertThrows(
                InsufficientStockException.class,
                () -> orderService.create(request)
        );

        assertTrue(exception.getMessage().contains("out of stock"));

        verify(orderRepository, never()).save(any());
        verify(productRepository, never()).save(any());
    }

    @Test
    void create_shouldThrowCustomerNotFoundException() {
        OrderRequest request = new OrderRequest(
                999L,
                List.of(1L),
                "Moscow"
        );

        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        CustomerNotFoundException exception = assertThrows(
                CustomerNotFoundException.class,
                () -> orderService.create(request)
        );

        assertTrue(exception.getMessage().contains("999"));

        verify(productRepository, never()).findById(any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void create_shouldThrowProductNotFoundException() {
        Customer customer = Customer.builder()
                .id(1L)
                .build();

        OrderRequest request = new OrderRequest(
                1L,
                List.of(999L),
                "Moscow"
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        ProductNotFoundException exception = assertThrows(
                ProductNotFoundException.class,
                () -> orderService.create(request)
        );

        assertTrue(exception.getMessage().contains("999"));

        verify(orderRepository, never()).save(any());
    }

    @Test
    void create_shouldCalculateTotalPriceForMultipleProducts() {
        Customer customer = Customer.builder()
                .id(1L)
                .build();

        Product product1 = Product.builder()
                .id(1L)
                .name("iPhone")
                .price(BigDecimal.valueOf(1000))
                .quantityInStock(5)
                .build();

        Product product2 = Product.builder()
                .id(2L)
                .name("MacBook")
                .price(BigDecimal.valueOf(2000))
                .quantityInStock(3)
                .build();

        OrderRequest request = new OrderRequest(
                1L,
                List.of(1L, 2L),
                "Moscow"
        );

        Order savedOrder = Order.builder()
                .id(1L)
                .customer(customer)
                .products(List.of(product1, product2))
                .totalPrice(BigDecimal.valueOf(3000))
                .orderStatus(OrderStatus.CREATED)
                .build();

        OrderDTO expectedDto = new OrderDTO(
                1L,
                1L,
                null,
                List.of("iPhone", "MacBook"),
                LocalDate.now(),
                "Moscow",
                BigDecimal.valueOf(3000),
                OrderStatus.CREATED
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(productRepository.findById(2L)).thenReturn(Optional.of(product2));
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);
        when(mapperOrder.toOrderDTO(any(Order.class))).thenReturn(expectedDto);

        OrderDTO result = orderService.create(request);

        assertEquals(BigDecimal.valueOf(3000), result.totalPrice());
        assertEquals(2, result.productNames().size());

        assertEquals(4, product1.getQuantityInStock());
        assertEquals(2, product2.getQuantityInStock());

        verify(productRepository).save(product1);
        verify(productRepository).save(product2);
    }
}