package com.tatastrive.shoppingcart.service.product;

import com.tatastrive.shoppingcart.model.Product;
import com.tatastrive.shoppingcart.request.AddProductRequest;
import java.util.List;

public interface IProductService {
    Product addProduct(AddProductRequest input);
    Product getProductById(Long id);
    Product updateProduct(AddProductRequest input, Long id);
    void deleteProductById(Long id);
    List<Product> search(String category, String brand, String name);
    long countProductsByBrandAndName(String brand, String name);
}
