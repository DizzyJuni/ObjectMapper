package objectmapper.dto.order;

import objectmapper.entity.Customer;
import objectmapper.entity.Order;
import objectmapper.entity.Product;
import objectmapper.enums.OrderStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class MapperOrder {

    public OrderDTO toOrderDTO(Order order) {
        return new OrderDTO(
                order.getId(),
                order.getCustomer().getId(),
                order.getCustomer().getFirstName() + " " + order.getCustomer().getLastName(),
                order.getProducts().stream()
                        .map(Product::getName)
                        .collect(Collectors.toList()),
                order.getOrderDate(),
                order.getShippingAddress(),
                order.getTotalPrice(),
                order.getOrderStatus()
        );
    }

    public Order toEntity(Customer customer, List<Product> products,
                          BigDecimal totalPrice, String shippingAddress) {
        return Order.builder()
                .customer(customer)
                .products(products)
                .orderDate(LocalDate.now())
                .shippingAddress(shippingAddress)
                .totalPrice(totalPrice)
                .orderStatus(OrderStatus.CREATED)
                .build();
    }
}