package com.tatastrive.shoppingcart.request;

import com.tatastrive.shoppingcart.model.Category;
import lombok.Data;

import java.math.BigDecimal;
@Data
public class AddProductRequest {
    private Long Id;
    private String name;
    private String brand;
    private BigDecimal price;
    private int inventory;
    private String description;
    private Category category;
}
