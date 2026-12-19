package com.tatastrive.shoppingcart.repository;

import com.tatastrive.shoppingcart.model.Category;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findFirstByNameIgnoreCase(String name);
}
