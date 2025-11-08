package com.example.security.controllers;


import com.example.security.models.ApiResponse;
import com.example.security.models.CartItem;
import com.example.security.models.Order;
import com.example.security.services.EmailService;
import com.example.security.services.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/order/")
public class OrderController {

    private final OrderService orderService;
    private final EmailService emailService;

    @PostMapping("place/user/{userId}/{address}")
    public ResponseEntity<?> placeOrder(@PathVariable Long userId, @PathVariable String address){
        try {
            Order order = orderService.placeOrder(userId, address);
            emailService.sendHTMLEmail(order);
            return new ResponseEntity<>(new ApiResponse("SUCCESS", order), HttpStatus.OK);
        } catch (Exception e) {
            if(e.getMessage().startsWith("User") || e.getMessage().startsWith("Cart"))
                return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), HttpStatus.NOT_FOUND);
            return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), HttpStatus.CONFLICT);
        }
    }

    @GetMapping("get/by-user/{userId}")
    public ResponseEntity<?> getOrderByUser(@PathVariable Long userId){
        List<Map<String, Object>> orders = orderService.getOrderByUserId(userId);
        log.info("Order details {}",orders);
        return new ResponseEntity<>(new ApiResponse("SUCCESS", orders), HttpStatus.ACCEPTED);
    }

    @PostMapping("place/user/{userId}/amount/{totalAmount}/{address}")
    public ResponseEntity<?> placeUserOrder(@RequestBody List<CartItem> cartItems, @PathVariable Long userId,
                                            @PathVariable BigDecimal totalAmount, @PathVariable String address){
        try{
            Order order = orderService.checkoutOrder(cartItems, userId, totalAmount, address);
            emailService.sendHTMLEmail(order);
            return new ResponseEntity<>(new ApiResponse("SUCCESS", order), HttpStatus.OK);
        } catch (Exception e){
            log.error("ERROR : {}",String.valueOf(e));
            if(e.getMessage().startsWith("User") || e.getMessage().startsWith("Cart"))
                return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), HttpStatus.NOT_FOUND);
            return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), HttpStatus.CONFLICT);
        }
    }

}

/* Order format

[
    {
        orderItems:
        [
            {
                name: '',
                price: '',
                quantity: ''
            },
            {...}
        ]
        totalAmount: '',
        orderDate: '',
        status: 'PENDING',
        address: ''
    }
]

 */