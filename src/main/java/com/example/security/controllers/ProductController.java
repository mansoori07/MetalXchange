package com.example.security.controllers;

import com.example.security.models.ApiResponse;
import com.example.security.models.Product;
import com.example.security.models.ProductRequest;
import com.example.security.services.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/api/product/")
public class ProductController {

    private final ProductService productService;

    @PostMapping("create")
    public ResponseEntity<?> createProduct(@RequestBody ProductRequest request){
        Product product = new Product(request);
        log.info("Product : {}",product);
        try{
            Product pro = productService.createProduct(product);
            return ResponseEntity.ok(new ApiResponse("SUCCESS", pro));
        } catch (Exception e) {
            HttpStatus status = e.getMessage().startsWith("Product")? HttpStatus.NOT_FOUND : HttpStatus.CONFLICT;
            return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), status);
        }
    }

    @PutMapping("update/{id}")
    public ResponseEntity<ApiResponse> updateProduct(@PathVariable Long id, @RequestBody Product product){
        try{
            Product pro = productService.updateProduct(id, product);
            return ResponseEntity.ok(new ApiResponse("SUCCESS", pro));
        } catch (Exception e) {
            HttpStatus status = e.getMessage().startsWith("Product")? HttpStatus.NOT_FOUND : HttpStatus.CONFLICT;
            return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), status);
        }
    }

    @PutMapping("update/stocks/{id}/{stock}")
    public ResponseEntity<ApiResponse> updateProductStock(@PathVariable Long id, @PathVariable int stock){
        try{
            Product pro = productService.updateProductStock(id, stock);
            return ResponseEntity.ok(new ApiResponse("SUCCESS", pro));
        } catch (Exception e) {
            HttpStatus status = e.getMessage().startsWith("Product")? HttpStatus.NOT_FOUND : HttpStatus.CONFLICT;
            return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), status);
        }
    }

    @DeleteMapping("delete/{id}")
    public ResponseEntity<ApiResponse> deleteProduct(@PathVariable Long id){
        try{
            String pro = productService.deleteProduct(id);
            return ResponseEntity.ok(new ApiResponse("SUCCESS", pro));
        } catch (Exception e) {
            HttpStatus status = e.getMessage().startsWith("Product")? HttpStatus.NOT_FOUND : HttpStatus.CONFLICT;
            return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), status);
        }
    }

    @GetMapping("get/{id}")
    public ResponseEntity<ApiResponse> getProductById(@PathVariable Long id){
        try{
            Product pro = productService.getProductById(id);
            return ResponseEntity.ok(new ApiResponse("SUCCESS", pro));
        } catch (Exception e) {
            HttpStatus status = e.getMessage().startsWith("Product")? HttpStatus.NOT_FOUND : HttpStatus.CONFLICT;
            return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), status);
        }
    }

    @GetMapping("get/all")
    public ResponseEntity<ApiResponse> getAllProducts(){
        try{
            List<Product> pro = productService.getAllProducts();
            return ResponseEntity.ok(new ApiResponse("SUCCESS", pro));
        } catch (Exception e) {
            HttpStatus status = e.getMessage().startsWith("Product")? HttpStatus.NOT_FOUND : HttpStatus.CONFLICT;
            return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), status);
        }
    }

    @GetMapping("get/by-category/{category}")
    public ResponseEntity<ApiResponse> getProductsByCategory(@PathVariable String category){
        try{
            List<Product> pro = productService.getProductsByCategory(category);
            return ResponseEntity.ok(new ApiResponse("SUCCESS", pro));
        } catch (Exception e) {
            HttpStatus status = e.getMessage().startsWith("Product")? HttpStatus.NOT_FOUND : HttpStatus.CONFLICT;
            return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), status);
        }
    }

    @GetMapping("get/by-name/{name}")
    public ResponseEntity<ApiResponse> searchProductsByName(@PathVariable String name){
        try{
            List<Product> pro = productService.searchProductsByName(name);
            return ResponseEntity.ok(new ApiResponse("SUCCESS", pro));
        } catch (Exception e) {
            HttpStatus status = e.getMessage().startsWith("Product")? HttpStatus.NOT_FOUND : HttpStatus.CONFLICT;
            return new ResponseEntity<>(new ApiResponse("ERROR", e.getMessage()), status);
        }
    }

}
