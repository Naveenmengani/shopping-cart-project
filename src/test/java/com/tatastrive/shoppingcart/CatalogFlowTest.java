package com.tatastrive.shoppingcart;

import com.tatastrive.shoppingcart.cart.Cart;
import com.tatastrive.shoppingcart.request.AddProductRequest;
import com.tatastrive.shoppingcart.service.product.IProductService;
import com.tatastrive.shoppingcart.service.product.exception.ProductNotFoundException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CatalogFlowTest {
    @Autowired IProductService service;

    @Test
    @Transactional
    void createEditFilterAndDelete() {
        var input = new AddProductRequest("Notebook", "Field", new BigDecimal("79.50"), 5, "", "Paper");
        long id = service.addProduct(input).getId();
        var edit = new AddProductRequest("Journal", "Field", input.price(), 4, "", "Paper");
        service.updateProduct(edit, id);
        assertEquals(1, service.countProductsByBrandAndName("Field", "Journal"));
        assertEquals(4, service.search("paper", "field", "journ").get(0).getInventory());
        service.deleteProductById(id);
        assertThrows(ProductNotFoundException.class, () -> service.getProductById(id));
    }

    @Test
    void quantitiesUseCurrentStockAndPrices() {
        Cart cart = new Cart();
        Cart.Item book = new Cart.Item(1, "Book", new BigDecimal("79.50"), 5);
        cart.set(book, 3);
        assertEquals(new BigDecimal("238.50"), cart.summary(id -> book).total());
        assertThrows(IllegalArgumentException.class, () -> cart.set(book, 6));
        assertEquals(1, cart.summary(id -> new Cart.Item(1,"Book", BigDecimal.TEN, 1)).lines().get(0).quantity());
        cart.remove(1);
        assertTrue(cart.summary(id -> book).lines().isEmpty());
    }
}
