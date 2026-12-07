package com.example.redis;

import com.example.redis.service.Counters;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Part 3. PROVIDED CODE - do not change. */
class CountersTest extends RedisTestBase {

    private Counters counters;

    @BeforeEach
    void createCounters() {
        counters = new Counters(redis, prefix);
    }

    @Test
    void views_areCountedPerProduct() {
        assertEquals(0, counters.getViews(1));

        assertEquals(1, counters.recordView(1));
        assertEquals(2, counters.recordView(1));

        assertEquals(2, counters.getViews(1));
        assertEquals(0, counters.getViews(2));
    }

    @Test
    void allowRequest_stopsAfterTheLimit_perClient() {
        assertTrue(counters.allowRequest("anna", 2, 60));
        assertTrue(counters.allowRequest("anna", 2, 60));
        assertFalse(counters.allowRequest("anna", 2, 60));

        assertTrue(counters.allowRequest("john", 2, 60));
    }

    @Test
    void allowRequest_startsAgainInANewWindow() throws InterruptedException {
        assertTrue(counters.allowRequest("anna", 1, 2));
        Thread.sleep(1200);
        // A refused request must NOT make the window longer.
        assertFalse(counters.allowRequest("anna", 1, 2));
        Thread.sleep(1500);

        assertTrue(counters.allowRequest("anna", 1, 2));
    }
}
