package com.example.security.services;

import com.example.security.models.Product;
import com.example.security.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional
    public Product createProduct(Product product){
        if(product.getId()!=null && getProductById(product.getId())!=null)
            throw new RuntimeException("Product "+product.getName()+" is already present.");
        return productRepository.save(product);
    }

    @Transactional
    public Product updateProduct(Long id, Product product){
        Product oldProduct = this.getProductById(id);
        if(oldProduct==null)
            throw new RuntimeException("Product "+product.getName()+" is already present.");
        if(product.getCategory()!=null && !product.getCategory().isEmpty())
            oldProduct.setCategory(product.getCategory());
        if(product.getDescription()!=null && !product.getDescription().isEmpty())
            oldProduct.setDescription(product.getDescription());
        return productRepository.save(oldProduct);
    }

    @Transactional
    public String deleteProduct(Long id){
        Product product = this.getProductById(id);
        if(product==null)
            throw new RuntimeException("Product not found");
        productRepository.delete(product);
        return "Product deleted successfully";
    }

    @Transactional
    public Product getProductById(Long id){
        return productRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Product not found."));
    }

    @Transactional
    public List<Product> getAllProducts(){
        return productRepository.findAll();
    }

    @Transactional
    public List<Product> getProductsByCategory(String category){
        return productRepository.findProductByCategory(category);
    }

    @Transactional
    public List<Product> searchProductsByName(String name){
        return productRepository.findProductByName(name);
    }

    @Transactional
    public Product updateProductStock(Long productId, int newStock){
        Product product = this.getProductById(productId);
        if(product==null)
            throw new RuntimeException("Product not found");
        return productRepository.save(product);
    }

}
