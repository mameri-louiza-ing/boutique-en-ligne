package com.boutique.review_service.dto;

public record ReviewRequest(Long customerId, Long productId, Integer rating, String comment) {}