package com.polycafe.api.repository;

import com.polycafe.api.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategoryIdAndIsActiveTrue(Long categoryId);
    List<Product> findByIsActiveTrue();
    List<Product> findByNameContainingIgnoreCaseAndIsActiveTrue(String keyword);
}
