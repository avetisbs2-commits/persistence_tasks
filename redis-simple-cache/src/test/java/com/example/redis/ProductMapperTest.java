package com.example.redis;

import com.example.redis.entity.Product;
import com.example.redis.mapper.ProductMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** How a Product becomes text, and back. Needs NO server. PROVIDED CODE - do not change. */
class ProductMapperTest {

    @Test
    void aProductMakesARoundTrip() {
        Product product = new Product(7, "Desk", 99.5);

        assertEquals(product, ProductMapper.fromJson(ProductMapper.toJson(product)));
    }
}
