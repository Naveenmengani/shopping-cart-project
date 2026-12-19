package com.tatastrive.shoppingcart.web;

import com.tatastrive.shoppingcart.cart.Cart;
import com.tatastrive.shoppingcart.model.Product;
import com.tatastrive.shoppingcart.request.AddProductRequest;
import com.tatastrive.shoppingcart.service.product.IProductService;
import com.tatastrive.shoppingcart.service.product.exception.ProductNotFoundException;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class StoreController {
    private final IProductService products;

    public StoreController(IProductService products) {
        this.products = products;
    }

    public record Quantity(@Positive int quantity) {}

    public record ProductView(long id, String name, String brand, BigDecimal price,
                              int inventory, String description, String category) {
        static ProductView of(Product p) {
            String category = p.getCategory() == null ? "" : p.getCategory().getName();
            return new ProductView(p.getId(), p.getName(), p.getBrand(), p.getPrice(),
                    p.getInventory(), p.getDescription(), category);
        }
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("header", token.getHeaderName(), "value", token.getToken());
    }

    @GetMapping("/products")
    public List<ProductView> list(@RequestParam(required = false) String category,
                                  @RequestParam(required = false) String brand,
                                  @RequestParam(required = false) String name) {
        return products.search(category, brand, name).stream().map(ProductView::of).toList();
    }

    @GetMapping("/products/{id}")
    public ProductView get(@PathVariable long id) {
        return ProductView.of(products.getProductById(id));
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductView create(@Valid @RequestBody AddProductRequest input) {
        return ProductView.of(products.addProduct(input));
    }

    @PutMapping("/products/{id}")
    public ProductView replace(@PathVariable long id, @Valid @RequestBody AddProductRequest input) {
        return ProductView.of(products.updateProduct(input, id));
    }

    @DeleteMapping("/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        products.deleteProductById(id);
    }

    private Cart cart(HttpSession session) {
        synchronized (session) {
            Cart cart = (Cart) session.getAttribute("cart");
            if (cart == null) {
                cart = new Cart();
                session.setAttribute("cart", cart);
            }
            return cart;
        }
    }

    private Cart.Item item(long id) {
        Product product = products.getProductById(id);
        return new Cart.Item(id, product.getName(), product.getPrice(), product.getInventory());
    }

    @GetMapping("/cart")
    public Cart.Summary summary(HttpSession session) {
        return cart(session).summary(id -> {
            try {
                return item(id);
            } catch (ProductNotFoundException missing) {
                return null;
            }
        });
    }

    @PutMapping("/cart/{id}")
    public Cart.Summary set(@PathVariable long id, @Valid @RequestBody Quantity body, HttpSession session) {
        try {
            cart(session).set(item(id), body.quantity());
            return summary(session);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, ex.getMessage());
        }
    }

    @DeleteMapping("/cart/{id}")
    public Cart.Summary remove(@PathVariable long id, HttpSession session) {
        cart(session).remove(id);
        return summary(session);
    }
}
