package com.example.redis.util;

import redis.clients.jedis.JedisPooled;
import redis.clients.jedis.exceptions.JedisException;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.Properties;

/**
 * Connects to Redis. The address comes from the file src/main/resources/redis.properties.
 *
 * PROVIDED CODE - students do not need to change it.
 */
public final class RedisUtil {

    private RedisUtil() {
    }

    /** The address of the server (a system property -Dredis.uri=... wins). */
    public static String getUri() {
        Properties properties = new Properties();
        try (InputStream in = RedisUtil.class.getResourceAsStream("/redis.properties")) {
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read redis.properties", e);
        }
        return System.getProperty("redis.uri", properties.getProperty("redis.uri", "redis://localhost:6379"));
    }

    /** A client with a pool of connections. Close it when you are done. */
    public static JedisPooled createClient() {
        return new JedisPooled(URI.create(getUri()));
    }

    /** True when the Redis server answers. */
    public static boolean isRunning(JedisPooled redis) {
        try {
            redis.exists("ping-check");
            return true;
        } catch (JedisException e) {
            return false;
        }
    }
}
