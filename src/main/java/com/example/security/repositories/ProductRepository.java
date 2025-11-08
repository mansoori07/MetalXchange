package com.example.security.repositories;

import com.example.security.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>  {

    List<Product> findProductByCategory(String category);

    List<Product> findProductByName(String name);

    Optional<Product> findByName(String name);
}
