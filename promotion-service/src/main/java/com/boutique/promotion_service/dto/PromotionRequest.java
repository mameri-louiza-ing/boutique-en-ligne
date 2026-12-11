package com.boutique.promotion_service.dto;
import java.time.LocalDate;
public record PromotionRequest(String code, Long productId, Integer discountPercent, LocalDate startDate, LocalDate endDate) {}