package com.boutique.invoice_service.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderDto(Long id, Long customerId, Long productId, Integer quantity, BigDecimal totalPrice, String status) {}