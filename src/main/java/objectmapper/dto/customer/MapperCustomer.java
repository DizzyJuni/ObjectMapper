package objectmapper.dto.customer;

import objectmapper.entity.Customer;
import org.springframework.stereotype.Component;

@Component
public class MapperCustomer {

    public Customer toEntity(CustomerRequest request) {
        return Customer.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .contactNumber(request.contactNumber())
                .build();
    }

    public CustomerDTO toCustomerDTO(Customer customer) {
        return CustomerDTO.builder()
                .id(customer.getId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .email(customer.getEmail())
                .contactNumber(customer.getContactNumber())
                .build();
    }
}
