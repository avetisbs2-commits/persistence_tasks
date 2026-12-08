package com.example.redis.service;

import com.example.redis.cache.ProductCache;
import com.example.redis.database.SlowProductDatabase;
import com.example.redis.entity.Product;
import com.example.redis.mapper.ProductMapper;

/**
 * What the rest of the application uses. It combines the database (the truth) and the cache (a fast copy).
 *
 * STUDENT TASK, Part 2 - complete the TODO methods (3 of them). They use your ProductCache.
 */
public class ProductService {

    private final SlowProductDatabase database;
    private final ProductCache cache;

    public ProductService(SlowProductDatabase database, ProductCache cache) {
        this.database = database;
        this.cache = cache;
    }

    /**
     * CACHE-ASIDE read. Returns the product, or null if there is none.
     */
    public Product findById(long id) {
        // TODO:
        // 1. cache.get(id). If it is not null, return it (a HIT: the database is not asked).
        // 2. If cache.isMarkedMissing(id), return null (we already know that there is no such product).
        // 3. A MISS: ask database.findById(id).
        // 4. null -> cache.putMissing(id).   Otherwise -> cache.put(product).
        // 5. Return what the database gave.

        Product product = cache.get(id);

        if (product != null) {
            return product;
        }

        if (cache.isMarkedMissing(id)) {
            return null;
        }

        product = database.findById(id);

        if (product == null) {
            cache.putMissing(id);
        } else {
            cache.put(product);
        }

        return product;
    }

    /**
     * Saves the product (new or changed). The cache must not keep the OLD value (or an old MISSING marker).
     */
    public void save(Product product) {
        // TODO: first save in the database, THEN evict from the cache. (Why this order? See README.md.)

        database.save(product);
        cache.evict(product.getId());
    }

    /**
     * Deletes the product. True if it existed. The cache must not keep it.
     */
    public boolean deleteById(long id) {
        // TODO
        boolean deleted = database.deleteById(id);
        cache.evict(id);
        return deleted;
    }
}