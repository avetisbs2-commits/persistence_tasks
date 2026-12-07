package com.example.redis;

import com.example.redis.cache.ProductCache;
import com.example.redis.database.SlowProductDatabase;
import com.example.redis.entity.Product;
import com.example.redis.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Part 2. PROVIDED CODE - do not change. */
class ProductServiceTest extends RedisTestBase {

    private SlowProductDatabase database;
    private ProductService service;

    @BeforeEach
    void createService() {
        database = new SlowProductDatabase(0);
        service = new ProductService(database, new ProductCache(redis, prefix, 60, 10));
    }

    @Test
    void theSecondReadDoesNotAskTheDatabase() {
        assertEquals("Keyboard", service.findById(1).getName());
        assertEquals("Keyboard", service.findById(1).getName());

        assertEquals(1, database.getReads());
    }

    @Test
    void aMissingProductIsAlsoRemembered() {
        assertNull(service.findById(99));
        assertNull(service.findById(99));

        assertEquals(1, database.getReads());
    }

    @Test
    void save_removesTheOldValueFromTheCache() {
        service.findById(1);

        service.save(new Product(1, "Keyboard", 30.0));

        assertEquals(30.0, service.findById(1).getPrice());
    }

    @Test
    void save_ofANewProduct_removesTheMissingMarker() {
        assertNull(service.findById(99));

        service.save(new Product(99, "Lamp", 15.0));

        assertEquals("Lamp", service.findById(99).getName());
    }

    @Test
    void deleteById_removesFromDatabaseAndCache() {
        service.findById(1);

        assertTrue(service.deleteById(1));

        assertNull(service.findById(1));
        assertFalse(service.deleteById(1));
    }
}
