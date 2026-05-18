package objectmapper.dto.order;

import objectmapper.enums.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record OrderDTO(
        Long id,
        Long customerId,
        String customerName,
        List<String> productNames,
        LocalDate orderDate,
        String shippingAddress,
        BigDecimal totalPrice,
        OrderStatus orderStatus
) {}