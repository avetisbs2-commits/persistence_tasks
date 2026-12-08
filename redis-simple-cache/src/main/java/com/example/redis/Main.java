package com.example.redis;

import com.example.redis.cache.ProductCache;
import com.example.redis.database.SlowProductDatabase;
import com.example.redis.entity.Product;
import com.example.redis.service.Counters;
import com.example.redis.service.ProductService;
import com.example.redis.util.RedisUtil;
import redis.clients.jedis.JedisPooled;

public class Main {

    public static void main(String[] args) {
        try (JedisPooled redis = RedisUtil.createClient()) {
            if (!RedisUtil.isRunning(redis)) {
                System.out.println("Cannot connect to Redis at " + RedisUtil.getUri());
                System.out.println("Is the Redis server installed and started? See README.md, part \"Install Redis\".");
                return;
            }
            System.out.println("Connected to Redis at " + RedisUtil.getUri());
            run(redis);
        }
    }

    private static void run(JedisPooled redis) {
        SlowProductDatabase database = new SlowProductDatabase(500);
        ProductCache cache = new ProductCache(redis, "shop:", 60, 10);
        ProductService service = new ProductService(database, cache);
        Counters counters = new Counters(redis, "shop:");

        // Start clean, so every run looks the same.
        redis.del(cache.key(1), cache.key(99), "shop:views:1", "shop:rate:anna");

        System.out.println();
        System.out.println("Read product 1 three times:");
        for (int i = 0; i < 3; i++) {
            timed(service, 1);
        }
        System.out.println("Seconds to live in the cache: " + cache.secondsToLive(1));

        System.out.println();
        System.out.println("Change the price, then read again (must show the NEW price):");
        service.save(new Product(1, "Keyboard", 30.0));
        timed(service, 1);

        System.out.println();
        System.out.println("A product that does not exist, twice:");
        timed(service, 99);
        timed(service, 99);

        System.out.println();
        System.out.println("Database reads in total: " + database.getReads() + "   (must be 3)");

        System.out.println();
        System.out.println("Counters:");
        counters.recordView(1);
        counters.recordView(1);
        System.out.println("Views of product 1: " + counters.getViews(1) + "   (must be 2)");
        for (int i = 1; i <= 4; i++) {
            System.out.println("Request " + i + " of anna allowed: " + counters.allowRequest("anna", 3, 10));
        }
    }

    private static void timed(ProductService service, long id) {
        long start = System.nanoTime();
        Product product = service.findById(id);
        System.out.println(product + "   " + (System.nanoTime() - start) / 1_000_000 + " ms");
    }
}
