package com.boutique.review_service.repository;

import com.boutique.review_service.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByCustomerIdAndProductId(Long customerId, Long productId);
    List<Review> findByProductId(Long productId);
}