package com.tatastrive.shoppingcart.cart;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongFunction;

/** Stores only quantities. The catalogue supplies prices when building the response. */
public final class Cart {
    public record Item(long id, String name, BigDecimal price, int stock) {}
    public record Line(Item item, int quantity, BigDecimal subtotal) {}
    public record Summary(List<Line> lines, BigDecimal total) {}

    private final Map<Long, Integer> quantities = new LinkedHashMap<>();

    public synchronized void set(Item item, int quantity) {
        if (quantity < 1 || quantity > item.stock()) {
            throw new IllegalArgumentException("Quantity is outside available stock.");
        }
        quantities.put(item.id(), quantity);
    }

    public synchronized void remove(long id) {
        quantities.remove(id);
    }

    public synchronized Summary summary(LongFunction<Item> lookup) {
        var lines = new java.util.ArrayList<Line>();
        BigDecimal total = BigDecimal.ZERO;
        var entries = quantities.entrySet().iterator();
        while (entries.hasNext()) {
            var entry = entries.next();
            Item item = lookup.apply(entry.getKey());
            if (item == null || item.stock() <= 0) {
                entries.remove();
                continue;
            }
            int quantity = Math.min(entry.getValue(), item.stock());
            entry.setValue(quantity);
            BigDecimal subtotal = item.price().multiply(BigDecimal.valueOf(quantity));
            lines.add(new Line(item, quantity, subtotal));
            total = total.add(subtotal);
        }
        return new Summary(List.copyOf(lines), total);
    }
}
