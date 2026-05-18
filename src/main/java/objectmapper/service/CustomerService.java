package objectmapper.service;

import objectmapper.dto.customer.CustomerDTO;
import objectmapper.dto.customer.CustomerRequest;
import objectmapper.dto.customer.MapperCustomer;
import objectmapper.entity.Customer;
import objectmapper.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final MapperCustomer mapperCustomer;

    public CustomerDTO create(CustomerRequest request) {
        Customer customer = mapperCustomer.toEntity(request);
        Customer savedCustomer = customerRepository.save(customer);

        return mapperCustomer.toCustomerDTO(savedCustomer);
    }
}
