package com.tatastrive.shoppingcart.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import com.tatastrive.shoppingcart.model.Product;

public record AddProductRequest(
        @NotBlank @Size(max = 80) String name,
        @NotBlank @Size(max = 80) String brand,
        @NotNull @Positive @Digits(integer = 12, fraction = 2) BigDecimal price,
        @NotNull @PositiveOrZero Integer inventory,
        @Size(max = 250) String description,
        @NotBlank @Size(max = 80) String category) {

    public void apply(Product product) {
        product.setName(name.strip());
        product.setBrand(brand.strip());
        product.setPrice(price);
        product.setInventory(inventory);
        product.setDescription(description);
    }
}
