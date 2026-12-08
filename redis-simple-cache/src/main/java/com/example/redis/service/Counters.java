package com.example.redis.service;

import redis.clients.jedis.JedisPooled;

/**
 * Redis is more than a cache of objects: it can count, very fast and safely with many users at once.
 *
 * STUDENT TASK, Part 3 - complete the TODO methods (3 of them).
 *
 * The tools:
 *
 *   redis.incr(key)               adds 1 and returns the new number (a missing key counts as 0). ATOMIC.
 *   redis.get(key)                the number as text, or null
 *   redis.expire(key, seconds)    delete the key after "seconds"
 */
public class Counters {

    private final JedisPooled redis;
    private final String prefix;

    public Counters(JedisPooled redis, String prefix) {
        this.redis = redis;
        this.prefix = prefix;
    }

    /** Counts one more view of a product and returns the total. Key: prefix + "views:" + productId */
    public long recordView(long productId) {
        // TODO
        String key = prefix + "views:" + productId;

        return redis.incr(key);
    }

    /** How many views the product has (0 when nobody looked). */
    public long getViews(long productId) {
        // TODO
        String key = prefix + "views:" + productId;
        String value = redis.get(key);

        if (value == null) {
            return 0;
        }

        return Long.parseLong(value);
    }

    /**
     * RATE LIMITER: a client may make at most "limit" requests in one window of "windowSeconds".
     * Returns true if this request is allowed. Key: prefix + "rate:" + clientId
     */
    public boolean allowRequest(String clientId, int limit, int windowSeconds) {
        // TODO:
        // 1. incr the key.
        // 2. If the result is 1, this is the first request of a new window: expire the key after windowSeconds.
        //    (Only then! If you do it on every request, a busy client never gets a new window.)
        // 3. Allowed when the number is not greater than limit.
        String key = prefix + "rate:" + clientId;
        long count = redis.incr(key);
        if (count == 1){
            redis.expire(key ,windowSeconds);
        }
        if (count > limit){
            return false;
        }

        return true;
    }
}
