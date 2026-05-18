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
import objectmapper.exception.OrderNotFoundException;
import objectmapper.exception.ProductNotFoundException;
import objectmapper.repository.CustomerRepository;
import objectmapper.repository.OrderRepository;
import objectmapper.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final MapperOrder mapperOrder;

    public OrderDTO create(OrderRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer not found with id: " + request.customerId()));

        List<Product> products = new ArrayList<>();
        for (Long productId : request.productIds()) {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ProductNotFoundException(
                            "Product not found with id: " + productId));
            products.add(product);
        }

        for (Product product : products) {
            if (product.getQuantityInStock() <= 0) {
                throw new InsufficientStockException(
                        "Product out of stock: " + product.getName());
            }
            product.setQuantityInStock(product.getQuantityInStock() - 1);
            productRepository.save(product);
        }

        BigDecimal totalPrice = products.stream()
                .map(Product::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = Order.builder()
                .customer(customer)
                .products(products)
                .orderDate(LocalDate.now())
                .shippingAddress(request.shippingAddress())
                .totalPrice(totalPrice)
                .orderStatus(OrderStatus.CREATED)
                .build();

        Order savedOrder = orderRepository.save(order);
        return mapperOrder.toOrderDTO(savedOrder);
    }

    @Transactional(readOnly = true)
    public OrderDTO findById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found with id: " + id));
        return mapperOrder.toOrderDTO(order);
    }
}