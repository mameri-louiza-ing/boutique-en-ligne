package com.boutique.notification_service.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderDto(Long id, Long customerId, String status) {}