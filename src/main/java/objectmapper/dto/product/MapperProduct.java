package objectmapper.dto.product;

import objectmapper.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class MapperProduct {

    public ProductDTO toProductDTO(Product product) {
        return new ProductDTO(product.getId(), product.getName(), product.getDescription(),
                product.getPrice(), product.getQuantityInStock());
    }

    public Product toEntity(ProductRequest productDTO) {
        return Product.builder()
                .name(productDTO.name())
                .description(productDTO.description())
                .price(productDTO.price())
                .quantityInStock(productDTO.quantityInStock())
                .build();
    }

    public void updateEntity(ProductRequest productDTO, Product product) {
        product.setName(productDTO.name());
        product.setDescription(productDTO.description());
        product.setPrice(productDTO.price());
        product.setQuantityInStock(productDTO.quantityInStock());
    }
}
