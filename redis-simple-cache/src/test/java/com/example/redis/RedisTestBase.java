package com.example.redis;

import com.example.redis.util.RedisUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import redis.clients.jedis.JedisPooled;

import java.util.UUID;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * PROVIDED CODE - do not change.
 *
 * Every test uses its OWN key prefix and deletes only those keys, so your own data is never touched.
 * If Redis is not running, the tests are SKIPPED (not failed): start Redis first.
 */
abstract class RedisTestBase {

    protected JedisPooled redis;
    protected String prefix;
    private boolean running;

    @BeforeEach
    void connect() {
        redis = RedisUtil.createClient();
        running = RedisUtil.isRunning(redis);
        assumeTrue(running, "Redis is not running at " + RedisUtil.getUri() + ". Install and start it (see README.md).");
        prefix = "test:" + UUID.randomUUID() + ":";
    }

    @AfterEach
    void cleanUp() {
        if (running) {
            // KEYS is fine for a small local test, never use it on a real busy server.
            redis.keys(prefix + "*").forEach(redis::del);
        }
        redis.close();
    }
}
