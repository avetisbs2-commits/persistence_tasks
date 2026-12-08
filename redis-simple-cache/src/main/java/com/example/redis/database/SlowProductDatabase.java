package com.example.redis.database;

import com.example.redis.entity.Product;

import java.util.HashMap;
import java.util.Map;

/**
 * Pretends to be a slow database, so you do not need a second server for this module.
 * Every read takes some time and is COUNTED: the counter shows whether your cache really helps.
 *
 * It gives and keeps COPIES, like a real database: changing a Product object does not change the stored data.
 *
 * PROVIDED CODE - students do not need to change it.
 */
public class SlowProductDatabase {

    private final Map<Long, Product> rows = new HashMap<>();
    private final long delayMillis;
    private int reads;

    public SlowProductDatabase(long delayMillis) {
        this.delayMillis = delayMillis;
        save(new Product(1, "Keyboard", 25.0));
        save(new Product(2, "Mouse", 12.5));
        save(new Product(3, "Monitor", 180.0));
    }

    public Product findById(long id) {
        reads++;
        try {
            Thread.sleep(delayMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        Product row = rows.get(id);
        return row == null ? null : copy(row);
    }

    /** Inserts or replaces. */
    public void save(Product product) {
        rows.put(product.getId(), copy(product));
    }

    public boolean deleteById(long id) {
        return rows.remove(id) != null;
    }

    /** How many times findById was called. */
    public int getReads() {
        return reads;
    }

    private static Product copy(Product p) {
        return new Product(p.getId(), p.getName(), p.getPrice());
    }
}
