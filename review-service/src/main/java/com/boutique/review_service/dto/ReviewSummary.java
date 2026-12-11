package com.boutique.review_service.dto;

public record ReviewSummary(Long productId, long count, double averageRating) {}