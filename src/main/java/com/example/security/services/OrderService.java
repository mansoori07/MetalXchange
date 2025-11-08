package com.example.security.services;

import com.example.security.models.*;
import com.example.security.repositories.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartService cartService;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @Transactional
    public Order placeOrder(Long userId, String address){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found."));
        Cart cart = cartService.getCartByUserId(userId);
        List<CartItem> cartItems = cart.getItems();

        if(cartItems==null || cartItems.isEmpty())
            throw new RuntimeException("Cart is empty.");

        Order order = new Order();
        order.setUser(user);
        order.setTotalAmount(cart.getTotalPrice());
        order.setAddress(address.replace("-"," "));
        order.setStatus("PENDING");
        order.setOrderDate(LocalDateTime.now());

        cartItems.forEach(items ->{
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(items.getProduct());
            orderItem.setQuantity(items.getQuantity());
            orderItem.setPrice(items.getPrice());
            order.getOrderItems().add(orderItem);
            orderItemRepository.save(orderItem);
        });
        orderRepository.save(order);
        cartService.clearCart(userId);
        return order;
    }

    @Transactional
    public List<Map<String, Object>> getOrderByUserId(Long userId){
        List<Order> orders = orderRepository.findByUserId(userId);
        return getMappedOrder(orders);
    }

    private List<Map<String, Object>> getMappedOrder(List<Order> orders) {
        orders.sort(Comparator.comparing(Order::getOrderDate).reversed());
        List<Map<String, Object>> list = new ArrayList<>();
        orders.forEach(order -> {
            Map<String, Object> orderMap = new HashMap<>();
            List<Map<String, Object>> cartList = new ArrayList<>();
            order.getOrderItems().forEach(item -> {
                Map<String, Object> cartItem = new HashMap<>();
                cartItem.put("id", item.getId());
                cartItem.put("quantity", item.getQuantity());
                cartItem.put("price", item.getPrice());
                cartItem.put("name", item.getProduct().getName());
                cartList.add(cartItem);
            });
            orderMap.put("cartItem", cartList);
            orderMap.put("totalAmount", order.getTotalAmount());
            orderMap.put("orderDate", order.getOrderDate());
            orderMap.put("status", order.getStatus());
            orderMap.put("address", order.getAddress());
            orderMap.put("orderId", order.getId());
            list.add(orderMap);
        });
        return list;
    }


    @Transactional
    public Order checkoutOrder(List<CartItem> cartItems, Long userId, BigDecimal totalAmount, String address){
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found."));
        Order order = new Order();
        order.setUser(user);
        order.setTotalAmount(totalAmount);
        order.setAddress(address.replace("-"," "));
        order.setStatus("PENDING");
        order.setOrderDate(LocalDateTime.now());
        cartItems.forEach(item -> {
            Product product = item.getProduct();
            if(product.getName()==null || product.getName().isEmpty())
                throw new RuntimeException("Product Name can't be empty.");
            if(product.getId() == null) {
                Product exist = productRepository.findByName(product.getName()).orElse(null);
                if (exist != null)
                    product = exist;
                else
                    product = productRepository.save(product);
                item.setProduct(product);
            }
        });
        cartItems.forEach(items ->{
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(items.getProduct());
            orderItem.setQuantity(items.getQuantity());
            orderItem.setPrice(items.getPrice());
            order.getOrderItems().add(orderItem);
            orderItemRepository.save(orderItem);
        });
        return orderRepository.save(order);
    }
    
}
