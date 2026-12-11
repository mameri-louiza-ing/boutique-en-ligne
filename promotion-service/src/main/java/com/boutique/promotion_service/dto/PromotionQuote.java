package com.boutique.promotion_service.dto;
import java.math.BigDecimal;
public record PromotionQuote(String code, Long productId, String productName, int quantity, int discountPercent,
                             BigDecimal originalTotal, BigDecimal discountAmount, BigDecimal discountedTotal, String currency) {}