package com.example.security.services;

import com.example.security.models.Cart;
import com.example.security.models.CartItem;
import com.example.security.models.Product;
import com.example.security.models.User;
import com.example.security.repositories.CartItemRepository;
import com.example.security.repositories.CartRepository;
import com.example.security.repositories.ProductRepository;
import com.example.security.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public Cart getCartByUserId(Long userId){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUser(user);
                    cart.setItems(new ArrayList<>());
                    cart.setTotalPrice(BigDecimal.ZERO);
                    return cartRepository.save(cart);
                });

    }

    @Transactional
    public Cart addProductToCart(Product product, Long userId, int quantity){
        Cart cart = getCartByUserId(userId);

        Optional<CartItem> existItemOpt = cartItemRepository.findByCartAndProduct(cart, product);

        if(existItemOpt.isPresent()){
            CartItem existingItem = existItemOpt.get();
            existingItem.setQuantity(quantity);
            existingItem.setPrice(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
            cartItemRepository.save(existingItem);
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            newItem.setPrice(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
            cart.getItems().add(newItem);
            cartItemRepository.save(newItem);
        }
        return recalculateCartTotal(cart);
    }

    @Transactional
    public void removeProductFromCart(Long userId, Long productId){
        Cart cart = getCartByUserId(userId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        CartItem item = cartItemRepository.findByCartAndProduct(cart, product)
                .orElseThrow(() -> new RuntimeException("Product not in cart"));

        cart.getItems().remove(item);
        cartItemRepository.delete(item);
        recalculateCartTotal(cart);
    }

    @Transactional
    public void clearCart(Long userId){
        Cart cart = getCartByUserId(userId);
        cartItemRepository.deleteByCart(cart);
        cart.setItems(new ArrayList<>());
        cart.setTotalPrice(BigDecimal.ZERO);
        cartRepository.save(cart);
    }
    
    private Cart recalculateCartTotal(Cart cart) {
        BigDecimal total =cart.getItems().stream()
                .map(CartItem::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        cart.setTotalPrice(total);
        return cartRepository.save(cart);
    }

}
