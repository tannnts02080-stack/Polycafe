package com.polycafe.api.repository;

import com.polycafe.api.entity.Product;
import com.polycafe.api.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByProductOrderByCreatedAtDesc(Product product);
    List<Review> findByUserIdOrderByCreatedAtDesc(Long userId);
}
