package com.tatastrive.shoppingcart.repository;

import com.tatastrive.shoppingcart.model.Product;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategoryNameIgnoreCase(String category);
    List<Product> findByBrandIgnoreCase(String brand);
    List<Product> findByCategoryNameIgnoreCaseAndBrandIgnoreCase(String category, String brand);
    List<Product> findByNameContainingIgnoreCase(String name);
    List<Product> findByBrandIgnoreCaseAndNameIgnoreCase(String brand, String name);
    long countByBrandIgnoreCaseAndNameIgnoreCase(String brand, String name);
}
