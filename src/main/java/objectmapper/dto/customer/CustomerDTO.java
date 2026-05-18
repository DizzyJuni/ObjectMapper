package objectmapper.dto.customer;

import lombok.Builder;

@Builder
public record CustomerDTO(
        Long id,
        String firstName,
        String lastName,
        String email,
        String contactNumber) {
}
