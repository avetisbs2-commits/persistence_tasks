package com.example.redis.cache;

import com.example.redis.entity.Product;
import com.example.redis.mapper.ProductMapper;
import redis.clients.jedis.JedisPooled;



/**
 * Keeps products in Redis.
 *
 * STUDENT TASK, Part 1 - complete the TODO methods (5 of them).
 *
 * The tools:
 *
 *   redis.setex(key, seconds, value)   save a text that Redis DELETES BY ITSELF after "seconds"
 *   redis.get(key)                     the text, or null when there is no such key
 *   redis.del(key)                     delete; returns how many keys were deleted
 *   redis.ttl(key)                     seconds left to live; -2 = no such key, -1 = the key never expires
 *   ProductMapper.toJson(product) / ProductMapper.fromJson(json)      Product <-> text (already written)
 */
public class ProductCache {

    /** The special value that means "we asked the database, and there is no such product". */
    public static final String MISSING = "MISSING";

    private final JedisPooled redis;
    private final String prefix;
    private final long ttlSeconds;
    private final long missingTtlSeconds;

    /**
     * @param prefix             start of every key (the tests use their own, so your data is not touched)
     * @param ttlSeconds         how long a product stays in the cache
     * @param missingTtlSeconds  how long we remember that a product does not exist (shorter)
     */
    public ProductCache(JedisPooled redis, String prefix, long ttlSeconds, long missingTtlSeconds) {
        this.redis = redis;
        this.prefix = prefix;
        this.ttlSeconds = ttlSeconds;
        this.missingTtlSeconds = missingTtlSeconds;
    }

    /** The key of a product, for example "shop:product:1". PROVIDED. */
    public String key(long id) {
        return prefix + "product:" + id;
    }

    /** Saves the product as JSON under key(product.getId()), for ttlSeconds. */
    public void put(Product product) {
        // TODO
        redis.setex( key(product.getId()), ttlSeconds ,ProductMapper.toJson(product));
    }

    /** The cached product, or null when it is not cached. The MISSING marker is not a product: return null for it. */
    public Product get(long id) {
        // TODO
        String value = redis.get(key(id));
        if(MISSING.equals(value) || value == null){
            return null;
        }
        return ProductMapper.fromJson(value);
    }

    /** Remembers that this product does not exist: save MISSING under its key, for missingTtlSeconds. */
    public void putMissing(long id) {
        // TODO
        redis.setex( key(id), missingTtlSeconds , MISSING);
    }

    /** True when the key of this product holds the MISSING marker. PROVIDED. */
    public boolean isMarkedMissing(long id) {
        return MISSING.equals(redis.get(key(id)));
    }

    /** Removes the product from the cache. True if there was something to remove. */
    public boolean evict(long id) {
        // TODO
        return redis.del(key(id)) > 0;
    }

    /** Seconds left before the entry expires (-2 when it is not cached). */
    public long secondsToLive(long id) {
        // TODO
        return redis.ttl(key(id));
    }
}
