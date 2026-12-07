package com.example.redis.entity;

import java.util.Objects;

/**
 * A product of a shop.
 *
 * PROVIDED CODE - students do not need to change it.
 */
public class Product {

    private long id;
    private String name;
    private double price;

    public Product() {
    }

    public Product(long id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Product product
                && id == product.id
                && Double.compare(price, product.price) == 0
                && Objects.equals(name, product.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, price);
    }

    @Override
    public String toString() {
        return "Product{id=" + id + ", " + name + ", price=" + price + "}";
    }
}
