package com.example.redis;

import com.example.redis.cache.ProductCache;
import com.example.redis.entity.Product;
import com.example.redis.mapper.ProductMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Part 1. PROVIDED CODE - do not change. */
class ProductCacheTest extends RedisTestBase {

    private static final Product DESK = new Product(7, "Desk", 99.5);

    private ProductCache cache;

    @BeforeEach
    void createCache() {
        cache = new ProductCache(redis, prefix, 60, 10);
    }

    @Test
    void put_savesJsonUnderTheKey() {
        cache.put(DESK);

        assertEquals(DESK, ProductMapper.fromJson(redis.get(cache.key(7))));
    }

    @Test
    void put_setsAnExpiryTime() {
        cache.put(DESK);

        long ttl = redis.ttl(cache.key(7));
        assertTrue(ttl > 10 && ttl <= 60, "ttl was " + ttl);
    }

    @Test
    void get_returnsTheCachedProduct_orNull() {
        assertNull(cache.get(7));

        cache.put(DESK);

        assertEquals(DESK, cache.get(7));
    }

    @Test
    void putMissing_savesTheMarker_withTheShortExpiry() {
        cache.putMissing(99);

        assertTrue(cache.isMarkedMissing(99));
        assertNull(cache.get(99));
        long ttl = redis.ttl(cache.key(99));
        assertTrue(ttl > 0 && ttl <= 10, "ttl was " + ttl);
    }

    @Test
    void evict_removesTheEntry_andSaysIfThereWasOne() {
        cache.put(DESK);

        assertTrue(cache.evict(7));
        assertFalse(cache.evict(7));
        assertNull(cache.get(7));
    }

    @Test
    void secondsToLive() {
        assertEquals(-2, cache.secondsToLive(7));

        cache.put(DESK);

        assertTrue(cache.secondsToLive(7) > 10);
    }

    @Test
    void anEntryDisappearsByItself() throws InterruptedException {
        ProductCache shortCache = new ProductCache(redis, prefix, 1, 1);
        shortCache.put(DESK);

        Thread.sleep(1500);

        assertNull(shortCache.get(7));
    }
}
