package com.example.security.controllers;

import com.example.security.services.MetalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class MetalController {

    @Autowired
    MetalService metalService;

    @GetMapping("/getMetal")
    private ResponseEntity<Map<String, Object>> getMetalPrice() {
        return new ResponseEntity<>(metalService.getPrice(), HttpStatus.OK);
    }
}
