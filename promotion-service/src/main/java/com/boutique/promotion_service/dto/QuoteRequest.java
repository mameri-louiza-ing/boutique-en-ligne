package com.boutique.promotion_service.dto;
public record QuoteRequest(String code, Long productId, Integer quantity) {}