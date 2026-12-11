package com.boutique.order_service;

public record OrderRequest(Long customerId, Long productId, int quantity) {
}