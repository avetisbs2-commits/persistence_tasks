package com.example.redis.mapper;

import com.example.redis.entity.Product;
import com.google.gson.Gson;

/**
 * Redis does not know Java objects. We store a Product as JSON TEXT.
 *
 * PROVIDED CODE - students do not need to change it.
 */
public final class ProductMapper {

    private static final Gson GSON = new Gson();

    private ProductMapper() {
    }

    public static String toJson(Product product) {
        return GSON.toJson(product);
    }

    public static Product fromJson(String json) {
        return GSON.fromJson(json, Product.class);
    }
}
