package com.boutique.promotion_service.repository;
import com.boutique.promotion_service.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface PromotionRepository extends JpaRepository<Promotion, Long> {
    Optional<Promotion> findByCode(String code);
    boolean existsByCode(String code);
}