package com.example.security.controllers;

import com.example.security.models.ApiResponse;
import com.example.security.models.User;
import com.example.security.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/oauth2/success")
    public ResponseEntity<?> oauthSuccess(OAuth2AuthenticationToken authentication){
        String email = authentication.getPrincipal().getAttribute("email");
        String name = authentication.getPrincipal().getAttribute("name");
        User user = userService.findOrCreateByEmail(email, name);
        if(user.getPassword()!=null)
            return ResponseEntity.ok(new ApiResponse("ERROR", "User already exists"));
        return ResponseEntity.ok(new ApiResponse("SUCCESS", user));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam String email, @RequestParam String password){
        Optional<User> userOptional = userService.findByEmail(email);
        if(userOptional.isPresent()){
            User user = userOptional.get();
            if(userService.checkPassword(password, user.getPassword())){
                return ResponseEntity.ok(new ApiResponse("SUCCESS", user));
            }
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse("ERROR", "Invalid credentials."));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestParam String name, @RequestParam String email, @RequestParam String phone,@RequestParam String password){
        Optional<User> userOptional = userService.findByEmail(email);
        if(userOptional.isPresent())
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiResponse("ERROR","User already exists"));
        User user = userService.registerUser(email, password, name, phone);
        return ResponseEntity.ok(new ApiResponse("SUCCESS",user));
    }

}
