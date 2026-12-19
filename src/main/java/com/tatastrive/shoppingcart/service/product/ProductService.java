package com.tatastrive.shoppingcart.service.product;

import com.tatastrive.shoppingcart.repository.CategoryRepository;
import com.tatastrive.shoppingcart.repository.ProductRepository;
import com.tatastrive.shoppingcart.model.Category;
import com.tatastrive.shoppingcart.model.Product;
import com.tatastrive.shoppingcart.request.AddProductRequest;
import com.tatastrive.shoppingcart.service.product.exception.ProductNotFoundException;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductService implements IProductService {
    private final ProductRepository products;
    private final CategoryRepository categories;

    public ProductService(ProductRepository products, CategoryRepository categories) {
        this.products = products;
        this.categories = categories;
    }

    private Product save(Product product, AddProductRequest input) {
        String name = input.category().strip();
        Category category = categories.findFirstByNameIgnoreCase(name).orElseGet(() -> {
            Category created = new Category();
            created.setName(name);
            return categories.save(created);
        });
        input.apply(product);
        product.setCategory(category);
        return products.save(product);
    }

    @Override
    @Transactional
    public Product addProduct(AddProductRequest input) {
        return save(new Product(), input);
    }

    @Override
    @Transactional
    public Product updateProduct(AddProductRequest input, Long id) {
        return save(getProductById(id), input);
    }

    @Override
    public Product getProductById(Long id) {
        return products.findById(id).orElseThrow(() -> new ProductNotFoundException("Product " + id));
    }

    @Override
    @Transactional
    public void deleteProductById(Long id) {
        products.delete(getProductById(id));
    }

    @Override
    public List<Product> search(String category, String brand, String name) {
        List<Product> rows;
        if (category != null && brand != null) {
            rows = products.findByCategoryNameIgnoreCaseAndBrandIgnoreCase(category, brand);
        } else if (category != null) {
            rows = products.findByCategoryNameIgnoreCase(category);
        } else if (brand != null) {
            rows = products.findByBrandIgnoreCase(brand);
        } else {
            return name == null ? products.findAll() : products.findByNameContainingIgnoreCase(name);
        }
        if (name == null) return rows;
        String part = name.toLowerCase(Locale.ROOT);
        return rows.stream().filter(p -> p.getName().toLowerCase(Locale.ROOT).contains(part)).toList();
    }

    @Override
    public long countProductsByBrandAndName(String brand, String name) {
        return products.countByBrandIgnoreCaseAndNameIgnoreCase(brand, name);
    }
}
