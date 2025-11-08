package com.example.security.models;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


@Data
@Entity
@Table(name = "security_product")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private String category;
    private BigDecimal price;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference("product-cart-items")
    @ToString.Exclude
    private List<CartItem> cartItems = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference("product-order-items")
    @ToString.Exclude
    private List<OrderItem> orderItems = new ArrayList<>();

    public Product(){}

    public Product(ProductRequest request){
        this.name = request.getName();
        this.description = request.getDescription()==null?"":request.getDescription();
        this.category = request.getCategory()==null?"":request.getCategory();
        this.price = request.getPrice();
        this.cartItems = request.getCartItems();
        this.orderItems = request.getOrderItems();
    }

    public Product(Product request){
        this.name = request.getName();
        this.description = request.getDescription()==null?"":request.getDescription();
        this.category = request.getCategory()==null?"":request.getCategory();
        this.price = request.getPrice();
        this.cartItems = request.getCartItems();
        this.orderItems = request.getOrderItems();
    }

}