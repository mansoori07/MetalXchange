package com.example.security.models;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class ProductRequest {

    private String name;
    private String description;
    private String category;
    private BigDecimal price;
    private Integer stock;

    private List<CartItem> cartItems = new ArrayList<>();
    private List<OrderItem> orderItems = new ArrayList<>();

}
