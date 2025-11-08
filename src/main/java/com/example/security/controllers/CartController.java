package com.example.security.controllers;

import com.example.security.models.ApiResponse;
import com.example.security.models.Cart;
import com.example.security.models.Product;
import com.example.security.services.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/cart/")
public class CartController {

    private final CartService cartService;

    @PostMapping("add-or-update/{userId}/{quantity}")
    public ResponseEntity<?> addOrUpdateUserCart(@RequestBody Product product, @PathVariable Long userId,
                                                 @PathVariable int quantity){
        try {
            Cart cart = cartService.addProductToCart(product, userId, quantity);
            log.info("Cart Details ==> {}", cart);
            return new ResponseEntity<>(new ApiResponse("SUCCESS", cart), HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error in Cart add ==> {}", String.valueOf(e));
            if(e.getMessage().startsWith("Product") || e.getMessage().startsWith("User"))
                return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), HttpStatus.NOT_FOUND);
            return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), HttpStatus.CONFLICT);
        }
    }

    @DeleteMapping("remove-cart-item/{userId}/{productId}")
    public ResponseEntity<?> removeProductFromCart(@PathVariable Long userId,
                                                 @PathVariable Long productId){
        try {
            cartService.removeProductFromCart(userId, productId);
            log.info("Cart Details ==> Cart Item Removed.");
            return new ResponseEntity<>(new ApiResponse("SUCCESS", "Item Removed"), HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error in Cart Remove ==> {}", String.valueOf(e));
            if(e.getMessage().startsWith("Product") || e.getMessage().startsWith("User"))
                return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), HttpStatus.NOT_FOUND);
            return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), HttpStatus.CONFLICT);
        }
    }

    @DeleteMapping("clear-cart/{userId}")
    public ResponseEntity<?> clearCart(@PathVariable Long userId){
        try {
            cartService.clearCart(userId);
            log.info("Cart Details ==> Cart Removed.");
            return new ResponseEntity<>(new ApiResponse("SUCCESS", "Cart Removed"), HttpStatus.OK);
        } catch (Exception e) {
            log.error("Error in Cart Delete ==> {}", String.valueOf(e));
            if(e.getMessage().startsWith("Product") || e.getMessage().startsWith("User"))
                return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), HttpStatus.NOT_FOUND);
            return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), HttpStatus.CONFLICT);
        }
    }

    @GetMapping("get/by-user/{userId}")
    public ResponseEntity<?> getCart(@PathVariable Long userId){
        try{
            Cart cart = cartService.getCartByUserId(userId);
            return new ResponseEntity<>(new ApiResponse("SUCCESS", cart), HttpStatus.OK);
        } catch (Exception e){
            return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("get/cart-item/by-user/{userId}")
    public ResponseEntity<?> getCartItems(@PathVariable Long userId){
        try{
            Cart cart = cartService.getCartByUserId(userId);
            return new ResponseEntity<>(new ApiResponse("SUCCESS", cart.getItems()), HttpStatus.OK);
        } catch (Exception e){
            return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
