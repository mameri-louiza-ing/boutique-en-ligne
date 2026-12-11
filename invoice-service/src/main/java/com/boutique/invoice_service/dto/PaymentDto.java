package com.boutique.invoice_service.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymentDto(Long orderId, String status, BigDecimal amount, String currency) {}