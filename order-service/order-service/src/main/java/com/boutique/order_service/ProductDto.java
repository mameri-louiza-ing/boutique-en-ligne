package com.boutique.order_service;

public record ProductDto(Long id, String name, double price, int stock) {
}