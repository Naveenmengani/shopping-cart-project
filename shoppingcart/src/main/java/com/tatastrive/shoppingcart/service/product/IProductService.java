package com.tatastrive.shoppingcart.service.product;

import com.tatastrive.shoppingcart.model.Product;

import java.util.List;

public interface IProductService {
    Product addProduct(Product product);

    Product getProductById(Long id);
    void deleteProductById(Long id);
    Product updateProduct(Product product,Long productId);
    List<Product> getAllProducts();
    List<Product> getProductsByCategory(String category);
    List<Product> getProductsByBrand(String brand);
    List<Product> getProductsByCategoryAndBrand(String category,String brand);
    List<Product> getProductsByname(String name);
    List<Product> getProductsByBrandAndName(String brand,String name);
    List<Product> getProductsByBrandAndCategory(String brand,String category);
    Long countProductsByBrandAndName(String category);

    Long countProductsByBrandAndName(String brand, String name);
}
